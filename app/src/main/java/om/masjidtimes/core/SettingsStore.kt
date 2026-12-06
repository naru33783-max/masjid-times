package om.masjidtimes.core

import android.content.Context

/** Local persistence (SharedPreferences): survives restarts, works fully offline. */
class SettingsStore(ctx: Context) {
    private val sp = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            mode = runCatching { Mode.valueOf(sp.getString("mode", "")!!) }.getOrDefault(d.mode),
            placeIndex = sp.getInt("place", 0).coerceIn(0, Oman.places.lastIndex),
            manualLat = if (sp.contains("lat")) sp.getFloat("lat", 0f).toDouble() else null,
            manualLng = if (sp.contains("lng")) sp.getFloat("lng", 0f).toDouble() else null,
            fajrAngle = sp.getFloat("fajrAngle", d.fajrAngle.toFloat()).toDouble(),
            ishaMinutesAfterMaghrib = sp.getInt("isha90", d.ishaMinutesAfterMaghrib),
            adjust = Adjust(sp.getInt("adjFajr", 0), sp.getInt("adjSunrise", 0), sp.getInt("adjDhuhr", 0),
                sp.getInt("adjAsr", 0), sp.getInt("adjMaghrib", 0), sp.getInt("adjIsha", 0)),
            iqamaMinutes = PrayerId.values().associateWith { sp.getInt("iqama_${it.name}", 15) },
            preAdhanMinutes = sp.getInt("pre", d.preAdhanMinutes), soundOn = sp.getBoolean("sound", true),
            hijriOffsetDays = sp.getInt("hijriOff", 0), fontScale = sp.getFloat("font", 1f),
            fontIdx = sp.getInt("fontIdx", 0), textColorIdx = sp.getInt("textColor", 0), boxAlpha = sp.getFloat("boxAlpha", d.boxAlpha),
            showGregorian = sp.getBoolean("greg", true), orientationIdx = sp.getInt("orient", 0),
            showAdhkar = sp.getBoolean("adhkar", true), showAyat = sp.getBoolean("ayat", true),
            wallpaperMode = runCatching { WallpaperMode.valueOf(sp.getString("wpMode", "")!!) }.getOrDefault(d.wallpaperMode),
            wallpaperMinutes = sp.getInt("wpMin", 30), fixedWallpaper = sp.getString("wpFixed", null),
            occasionThemes = sp.getBoolean("occTheme", true)
        )
    }

    fun save(s: AppSettings) = sp.edit().apply {
        putString("mode", s.mode.name); putInt("place", s.placeIndex)
        if (s.manualLat != null) putFloat("lat", s.manualLat.toFloat()) else remove("lat")
        if (s.manualLng != null) putFloat("lng", s.manualLng.toFloat()) else remove("lng")
        putFloat("fajrAngle", s.fajrAngle.toFloat()); putInt("isha90", s.ishaMinutesAfterMaghrib)
        putInt("adjFajr", s.adjust.fajr); putInt("adjSunrise", s.adjust.sunrise); putInt("adjDhuhr", s.adjust.dhuhr)
        putInt("adjAsr", s.adjust.asr); putInt("adjMaghrib", s.adjust.maghrib); putInt("adjIsha", s.adjust.isha)
        s.iqamaMinutes.forEach { (p, v) -> putInt("iqama_${p.name}", v) }
        putInt("pre", s.preAdhanMinutes); putBoolean("sound", s.soundOn); putInt("hijriOff", s.hijriOffsetDays)
        putFloat("font", s.fontScale); putInt("fontIdx", s.fontIdx); putInt("textColor", s.textColorIdx)
        putFloat("boxAlpha", s.boxAlpha); putBoolean("greg", s.showGregorian); putInt("orient", s.orientationIdx)
        putBoolean("adhkar", s.showAdhkar); putBoolean("ayat", s.showAyat)
        putString("wpMode", s.wallpaperMode.name); putInt("wpMin", s.wallpaperMinutes)
        putString("wpFixed", s.fixedWallpaper); putBoolean("occTheme", s.occasionThemes)
    }.apply()
}
