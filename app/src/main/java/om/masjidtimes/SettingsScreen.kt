package om.masjidtimes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import om.masjidtimes.core.*

private val Gold = Color(0xFFD4AF37)

@Composable
private fun Item(label: String, value: String, onDec: () -> Unit, onInc: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .background(if (focused) Color(0x44D4AF37) else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }.focusable()
            .onKeyEvent {
                if (it.type != KeyEventType.KeyDown) false else when (it.key) {
                    Key.DirectionRight, Key.DirectionCenter, Key.Enter -> { onInc(); true }
                    Key.DirectionLeft -> { onDec(); true }
                    else -> false
                }
            }.padding(horizontal = 16.dp, vertical = 10.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 26.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("−", color = Gold, fontSize = 36.sp, modifier = Modifier.clickable { onDec() }.padding(horizontal = 22.dp, vertical = 6.dp))
            Text(value, color = Gold, fontSize = 26.sp)
            Text("+", color = Gold, fontSize = 36.sp, modifier = Modifier.clickable { onInc() }.padding(horizontal = 22.dp, vertical = 6.dp))
        }
    }
}

private fun LazyListScope.row(label: String, value: String, dec: () -> Unit, inc: () -> Unit) = item { Item(label, value, dec, inc) }
private fun LazyListScope.toggle(label: String, v: Boolean, set: (Boolean) -> Unit) =
    row(label, if (v) "مفعّل" else "متوقف", { set(!v) }, { set(!v) })
private fun LazyListScope.cycle(label: String, names: List<String>, idx: Int, set: (Int) -> Unit) =
    row(label, names[idx.coerceIn(0, names.lastIndex)], { set((idx - 1).mod(names.size)) }, { set((idx + 1).mod(names.size)) })
private fun LazyListScope.stepInt(label: String, v: Int, lo: Int, hi: Int, unit: String, step: Int = 1, set: (Int) -> Unit) =
    row(label, "$v$unit", { set((v - step).coerceIn(lo, hi)) }, { set((v + step).coerceIn(lo, hi)) })
private fun LazyListScope.title(t: String) = item { Text(t, color = Color.White, fontSize = 30.sp, modifier = Modifier.padding(top = 20.dp, bottom = 6.dp)) }

private val modeNames = listOf("مسجد", "منزل", "عرض متنوع")
private val wpNames = listOf("يومي", "كل ساعة", "مدة مخصصة", "ثابتة")
private val orientNames = listOf("تلقائي", "أفقي", "عمودي")

/** Right/Left (or +/− on touch) change values; Back returns. Every change is saved immediately. */
@Composable
fun SettingsScreen(s: AppSettings, onChange: (AppSettings) -> Unit, onGps: () -> Unit) {
    val place = Oman.places[s.placeIndex]
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFF04180F)).padding(horizontal = 48.dp, vertical = 24.dp)) {
        title("الإعدادات — يمين/يسار للتغيير، رجوع للخروج")
        cycle("الوضع", modeNames, s.mode.ordinal) { onChange(s.copy(mode = Mode.values()[it])) }

        title("الموقع")
        row("المحافظة", place.governorate + " — " + place.wilaya,
            { onChange(s.copy(placeIndex = (s.placeIndex - 1).mod(Oman.places.size), manualLat = null, manualLng = null)) },
            { onChange(s.copy(placeIndex = (s.placeIndex + 1).mod(Oman.places.size), manualLat = null, manualLng = null)) })
        row("GPS (يمين = تحديد، يسار = إلغاء)", if (s.manualLat != null) "محفوظ" else "غير مفعّل", { onChange(s.copy(manualLat = null, manualLng = null)) }, onGps)
        val lat = s.manualLat ?: place.lat; val lng = s.manualLng ?: place.lng
        row("خط العرض", "%.3f".format(lat), { onChange(s.copy(manualLat = lat - 0.05, manualLng = lng)) }, { onChange(s.copy(manualLat = lat + 0.05, manualLng = lng)) })
        row("خط الطول", "%.3f".format(lng), { onChange(s.copy(manualLat = lat, manualLng = lng - 0.05)) }, { onChange(s.copy(manualLat = lat, manualLng = lng + 0.05)) })

        title("طريقة الحساب")
        row("زاوية الفجر", "${s.fajrAngle}°", { onChange(s.copy(fajrAngle = (s.fajrAngle - 0.5).coerceIn(10.0, 22.0))) }, { onChange(s.copy(fajrAngle = (s.fajrAngle + 0.5).coerceIn(10.0, 22.0))) })
        stepInt("العشاء بعد المغرب", s.ishaMinutesAfterMaghrib, 30, 150, " د", 5) { onChange(s.copy(ishaMinutesAfterMaghrib = it)) }
        val a = s.adjust
        stepInt("تعديل الفجر", a.fajr, -30, 30, " د") { onChange(s.copy(adjust = a.copy(fajr = it))) }
        stepInt("تعديل الشروق", a.sunrise, -30, 30, " د") { onChange(s.copy(adjust = a.copy(sunrise = it))) }
        stepInt("تعديل الظهر", a.dhuhr, -30, 30, " د") { onChange(s.copy(adjust = a.copy(dhuhr = it))) }
        stepInt("تعديل العصر", a.asr, -30, 30, " د") { onChange(s.copy(adjust = a.copy(asr = it))) }
        stepInt("تعديل المغرب", a.maghrib, -30, 30, " د") { onChange(s.copy(adjust = a.copy(maghrib = it))) }
        stepInt("تعديل العشاء", a.isha, -30, 30, " د") { onChange(s.copy(adjust = a.copy(isha = it))) }

        title("الأذان والإقامة")
        PrayerId.values().forEach { p ->
            stepInt("الإقامة بعد أذان ${p.ar}", s.iqamaMinutes.getValue(p), 1, 60, " د") { onChange(s.copy(iqamaMinutes = s.iqamaMinutes + (p to it))) }
        }
        stepInt("تنبيه قبل الأذان (0 = إيقاف)", s.preAdhanMinutes, 0, 30, " د") { onChange(s.copy(preAdhanMinutes = it)) }
        toggle("الصوت", s.soundOn) { onChange(s.copy(soundOn = it)) }

        title("التاريخ والمحتوى")
        stepInt("تصحيح التاريخ الهجري", s.hijriOffsetDays, -3, 3, " يوم") { onChange(s.copy(hijriOffsetDays = it)) }
        toggle("عرض التاريخ الميلادي", s.showGregorian) { onChange(s.copy(showGregorian = it)) }
        toggle("الأذكار والأحاديث والأدعية", s.showAdhkar) { onChange(s.copy(showAdhkar = it)) }
        toggle("الآيات", s.showAyat) { onChange(s.copy(showAyat = it)) }

        title("الخلفيات")
        cycle("تغيير الخلفية", wpNames, s.wallpaperMode.ordinal) { onChange(s.copy(wallpaperMode = WallpaperMode.values()[it])) }
        stepInt("المدة المخصصة", s.wallpaperMinutes, 1, 1440, " د", 5) { onChange(s.copy(wallpaperMinutes = it)) }
        val ids = Wallpapers.catalog.map { it.id }
        cycle("الخلفية الثابتة", Wallpapers.catalog.map { it.name }, ids.indexOf(s.fixedWallpaper).coerceAtLeast(0)) { onChange(s.copy(fixedWallpaper = ids[it])) }
        toggle("سمات المناسبات الدينية", s.occasionThemes) { onChange(s.copy(occasionThemes = it)) }

        title("المظهر")
        row("حجم الخط", "${(s.fontScale * 100).toInt()}%", { onChange(s.copy(fontScale = (s.fontScale - 0.1f).coerceIn(0.7f, 1.5f))) }, { onChange(s.copy(fontScale = (s.fontScale + 0.1f).coerceIn(0.7f, 1.5f))) })
        cycle("نوع الخط", FontNames, s.fontIdx) { onChange(s.copy(fontIdx = it)) }
        cycle("لون النص", TextColorNames, s.textColorIdx) { onChange(s.copy(textColorIdx = it)) }
        row("شفافية صناديق المواقيت", "${(s.boxAlpha * 100).toInt()}%", { onChange(s.copy(boxAlpha = (s.boxAlpha - 0.05f).coerceIn(0f, 0.9f))) }, { onChange(s.copy(boxAlpha = (s.boxAlpha + 0.05f).coerceIn(0f, 0.9f))) })
        cycle("اتجاه الشاشة", orientNames, s.orientationIdx) { onChange(s.copy(orientationIdx = it)) }
    }
}
