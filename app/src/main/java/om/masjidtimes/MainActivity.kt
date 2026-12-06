package om.masjidtimes

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import om.masjidtimes.core.*
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val TextColors = listOf(Color.White, Color(0xFFFFF4D6), Color(0xFFD4AF37))
internal val TextColorNames = listOf("أبيض", "عاجي", "ذهبي")
internal val Fonts = listOf(FontFamily.Default, FontFamily.Serif, FontFamily.SansSerif)
internal val FontNames = listOf("افتراضي", "نسخ (Serif)", "واضح (Sans)")
private val Gold = Color(0xFFD4AF37)

class MainActivity : ComponentActivity() {
    private lateinit var store: SettingsStore
    private lateinit var sound: SoundPlayer
    private val cfg = mutableStateOf(AppSettings())
    private val inSettings = mutableStateOf(false)
    private val gps = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) applyGps() else toast("لم يُمنح إذن الموقع")
    }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()
    private fun update(s: AppSettings) { cfg.value = s; store.save(s); applyOrientation(s) }
    private fun applyOrientation(s: AppSettings) {
        requestedOrientation = when (s.orientationIdx) {
            1 -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            2 -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            else -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        }
    }
    private fun applyGps() {
        val l = LocationHelper.lastKnown(this)
        if (l == null) toast("لا يوجد موقع محفوظ في الجهاز؛ فعّل خدمة الموقع ثم أعد المحاولة أو أدخل الإحداثيات يدوياً")
        else update(cfg.value.copy(manualLat = l.latitude, manualLng = l.longitude))
    }
    private fun requestGps() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) applyGps()
        else gps.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }
    private fun hideBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = SettingsStore(this); sound = SoundPlayer(this)
        cfg.value = store.load(); applyOrientation(cfg.value)
        setContent {
            val s by cfg
            val open by inSettings
            BackHandler(enabled = open) { inSettings.value = false }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                if (open) SettingsScreen(s, ::update, ::requestGps)
                else Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures(onLongPress = { inSettings.value = true }) }) {
                    DisplayScreen(s, sound)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideBars() }
    override fun onDestroy() { sound.release(); super.onDestroy() }

    // Remote: MENU or long-press OK opens settings; Back closes it.
    override fun onKeyDown(k: Int, e: KeyEvent?): Boolean {
        if (k == KeyEvent.KEYCODE_MENU) { inSettings.value = true; return true }
        if (k == KeyEvent.KEYCODE_DPAD_CENTER) e?.startTracking()
        return super.onKeyDown(k, e)
    }
    override fun onKeyLongPress(k: Int, e: KeyEvent?): Boolean {
        if (k == KeyEvent.KEYCODE_DPAD_CENTER && !inSettings.value) { inSettings.value = true; return true }
        return super.onKeyLongPress(k, e)
    }
}

private fun hm(m: Int) = "%02d:%02d".format(m / 60, m % 60)
private fun cd(s: Long) = if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s % 3600 / 60, s % 60) else "%02d:%02d".format(s / 60, s % 60)

@Composable
fun DisplayScreen(cfg: AppSettings, sound: SoundPlayer) {
    val zone = remember { ZoneId.of("Asia/Muscat") }
    var now by remember { mutableStateOf(ZonedDateTime.now(zone)) }
    LaunchedEffect(Unit) { while (true) { now = ZonedDateTime.now(zone); delay(1005L - System.currentTimeMillis() % 1000L) } }

    val eff = effective(cfg)
    val place = Oman.places[cfg.placeIndex]
    val date = now.toLocalDate()
    val times = remember(date, cfg) {
        PrayerEngine.compute(date, cfg.manualLat ?: place.lat, cfg.manualLng ?: place.lng, Oman.TZ_HOURS,
            Method("custom", cfg.fajrAngle, null, cfg.ishaMinutesAfterMaghrib), cfg.adjust)
    }
    val sc = SessionConfig(cfg.iqamaMinutes, eff.preAdhanMinutes, iqamaEnabled = cfg.mode != Mode.HOME)
    val nowSec = now.toLocalTime().toSecondOfDay().toLong()
    val st = Session.at(nowSec, times, sc)
    val hj = HijriCalendar.fromGregorian(date, cfg.hijriOffsetDays)

    // sound on phase change (skipped for the phase already running when the app starts)
    val started = remember { mutableStateOf(false) }
    LaunchedEffect(st.phase, st.prayer) {
        if (!started.value) { started.value = true; return@LaunchedEffect }
        if (cfg.soundOn) when (st.phase) {
            Phase.BEFORE_ADHAN -> sound.play(SoundPlayer.Event.PRE)
            Phase.ADHAN -> sound.play(SoundPlayer.Event.ADHAN)
            Phase.IQAMA -> sound.play(SoundPlayer.Event.IQAMA)
            else -> {}
        }
    }

    val wp = Wallpapers.pick(eff, HijriCalendar.occasionFor(hj), now.toEpochSecond() / 60 + now.offset.totalSeconds / 60)
    val tc = TextColors[cfg.textColorIdx.coerceIn(0, TextColors.lastIndex)]
    val ff = Fonts[cfg.fontIdx.coerceIn(0, Fonts.lastIndex)]
    fun sz(x: Int) = (x * cfg.fontScale).sp
    val portrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val afterPrayer = Session.sinceIqama(nowSec, times, sc)?.let { it in 600..2100 } ?: false
    val showTicker = st.phase != Phase.IQAMA && st.phase != Phase.PRAYER
    val item = if (showTicker) Content.pick(eff, times, (nowSec / 60).toInt(), afterPrayer, nowSec / 20) else null

    Crossfade(wp, animationSpec = tween(1500), modifier = Modifier.fillMaxSize()) { w ->
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(w.top), Color(w.bottom)))))
    }

    val rows = listOf(
        Triple("الفجر", times.fajr, PrayerId.FAJR), Triple("الشروق", times.sunrise, null), Triple("الظهر", times.dhuhr, PrayerId.DHUHR),
        Triple("العصر", times.asr, PrayerId.ASR), Triple("المغرب", times.maghrib, PrayerId.MAGHRIB), Triple("العشاء", times.isha, PrayerId.ISHA))
    val table: @Composable (Modifier) -> Unit = { m ->
        Column(m.background(Color.Black.copy(alpha = cfg.boxAlpha), RoundedCornerShape(24.dp)).padding(20.dp), Arrangement.SpaceEvenly) {
            if (cfg.mode != Mode.HOME) Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("", fontSize = sz(22)); Text("الأذان", color = tc, fontSize = sz(22), fontFamily = ff); Text("الإقامة", color = tc, fontSize = sz(22), fontFamily = ff)
            }
            rows.forEach { (n, m2, id) ->
                val hot = id != null && id == st.prayer
                Row(Modifier.fillMaxWidth().background(if (hot) Color(0x33D4AF37) else Color.Transparent, RoundedCornerShape(12.dp)).padding(8.dp), Arrangement.SpaceBetween) {
                    Text(n, color = tc, fontSize = sz(36), fontFamily = ff)
                    Text(hm(m2), color = Gold, fontSize = sz(36), fontWeight = FontWeight.Bold, fontFamily = ff)
                    if (cfg.mode != Mode.HOME) Text(if (id != null) hm(m2 + cfg.iqamaMinutes.getValue(id)) else "", color = tc, fontSize = sz(30), fontFamily = ff)
                }
            }
        }
    }
    val center: @Composable (Modifier) -> Unit = { m ->
        Column(m, Arrangement.Center, Alignment.CenterHorizontally) {
            Text("${hj.day} ${hj.monthName} ${hj.year} هـ", color = tc, fontSize = sz(40), fontFamily = ff)
            if (cfg.showGregorian) Text(date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale("ar"))), color = tc, fontSize = sz(28), fontFamily = ff)
            Text(place.wilaya, color = Gold, fontSize = sz(30), fontFamily = ff)
            Text(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")), color = tc, fontSize = sz(64), fontFamily = ff)
            val label = when (st.phase) {
                Phase.BEFORE_ADHAN -> "اقترب أذان ${st.prayer?.ar}"; Phase.ADHAN -> "أذان ${st.prayer?.ar}"
                Phase.WAITING_IQAMA -> "الإقامة لصلاة ${st.prayer?.ar} بعد"; Phase.IQAMA -> "حان وقت الإقامة"
                Phase.PRAYER -> "الصلاة قائمة — سوّوا صفوفكم"; Phase.TIMETABLE -> "الصلاة القادمة: ${st.prayer?.ar}"
            }
            Text(label, color = Gold, fontSize = sz(60), fontWeight = FontWeight.Bold, fontFamily = ff, textAlign = TextAlign.Center)
            if (st.phase != Phase.IQAMA && st.phase != Phase.PRAYER)
                Text(cd(st.secondsToNext), color = tc, fontSize = sz(130), fontWeight = FontWeight.Bold, fontFamily = ff)
        }
    }

    Box(Modifier.fillMaxSize().padding(32.dp)) {
        if (portrait) Column(Modifier.fillMaxSize().padding(bottom = 120.dp)) {
            center(Modifier.weight(0.55f).fillMaxWidth()); table(Modifier.weight(0.45f).fillMaxWidth())
        } else Row(Modifier.fillMaxSize().padding(bottom = 120.dp)) {
            table(Modifier.weight(0.36f).fillMaxHeight()); Spacer(Modifier.width(32.dp)); center(Modifier.weight(0.64f).fillMaxHeight())
        }
        Crossfade(item, animationSpec = tween(800), modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) { it ->
            if (it != null) Column(Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(20.dp)).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(it.text, color = tc, fontSize = sz(34), fontFamily = ff, textAlign = TextAlign.Center)
                Text(it.source, color = Gold, fontSize = sz(22), fontFamily = ff)
            }
        }
    }
}
