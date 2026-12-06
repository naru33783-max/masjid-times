package om.masjidtimes.core

enum class Mode { MOSQUE, HOME, VARIED }
enum class WallpaperMode { DAILY, HOURLY, CUSTOM, FIXED }

data class AppSettings(
    val mode: Mode = Mode.MOSQUE,
    val placeIndex: Int = 0,
    val manualLat: Double? = null, val manualLng: Double? = null,
    val fajrAngle: Double = 18.0, val ishaMinutesAfterMaghrib: Int = 90,
    val adjust: Adjust = Adjust(),
    val iqamaMinutes: Map<PrayerId, Int> = PrayerId.values().associateWith { 15 },
    val preAdhanMinutes: Int = 5,
    val soundOn: Boolean = true,
    val hijriOffsetDays: Int = 0,
    val fontScale: Float = 1f, val fontIdx: Int = 0, val textColorIdx: Int = 0, val boxAlpha: Float = 0.35f,
    val showGregorian: Boolean = true, val orientationIdx: Int = 0, // 0 auto, 1 landscape, 2 portrait
    val showAdhkar: Boolean = true, val showAyat: Boolean = true,
    val wallpaperMode: WallpaperMode = WallpaperMode.DAILY, val wallpaperMinutes: Int = 30,
    val fixedWallpaper: String? = null, val occasionThemes: Boolean = true
)

/** Mode behaviour: HOME = no iqama/pre-adhan flow; VARIED = wallpaper rotates at least every 10 min and content always on. */
fun effective(s: AppSettings): AppSettings = when (s.mode) {
    Mode.MOSQUE -> s
    Mode.HOME -> s.copy(preAdhanMinutes = 0)
    Mode.VARIED -> s.copy(
        showAdhkar = true, showAyat = true,
        wallpaperMode = if (s.wallpaperMode == WallpaperMode.FIXED) WallpaperMode.FIXED else WallpaperMode.CUSTOM,
        wallpaperMinutes = minOf(s.wallpaperMinutes, 10))
}
