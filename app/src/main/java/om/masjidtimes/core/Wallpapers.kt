package om.masjidtimes.core

/** Built-in wallpapers are generated gradients (no photos shipped). Real photos (Kaaba, mosques...) must be
 *  licensed images added by you under res/drawable and registered here with [imageRes]. */
enum class WpCategory { ISLAMIC, NATURE, MOSQUE }

data class Wallpaper(val id: String, val name: String, val category: WpCategory,
                     val top: Long, val bottom: Long, val occasion: Occasion? = null, val imageRes: Int? = null)

object Wallpapers {
    val catalog = listOf(
        Wallpaper("g1", "أخضر ملكي", WpCategory.MOSQUE, 0xFF0B3D2E, 0xFF04180F),
        Wallpaper("g2", "زمرد هادئ", WpCategory.MOSQUE, 0xFF145A44, 0xFF0A2A20),
        Wallpaper("g3", "ليل الصحراء", WpCategory.NATURE, 0xFF1B2A41, 0xFF0A1220),
        Wallpaper("g4", "غروب الجبال", WpCategory.NATURE, 0xFF5A2E1F, 0xFF1A0E0A),
        Wallpaper("g5", "زخرفة ذهبية", WpCategory.ISLAMIC, 0xFF3A2F0B, 0xFF120E03),
        Wallpaper("r1", "رمضان", WpCategory.ISLAMIC, 0xFF2A1B4D, 0xFF0D0820, Occasion.RAMADAN),
        Wallpaper("h1", "موسم الحج", WpCategory.ISLAMIC, 0xFF1F1F1F, 0xFF050505, Occasion.HAJJ),
        Wallpaper("h2", "يوم عرفة", WpCategory.ISLAMIC, 0xFF6B4A1E, 0xFF1D1308, Occasion.ARAFAH),
        Wallpaper("e1", "عيد الفطر", WpCategory.ISLAMIC, 0xFF0F5A4A, 0xFF062B24, Occasion.EID_FITR),
        Wallpaper("e2", "عيد الأضحى", WpCategory.ISLAMIC, 0xFF0F4A5A, 0xFF06242B, Occasion.EID_ADHA),
        Wallpaper("n1", "رأس السنة الهجرية", WpCategory.ISLAMIC, 0xFF2F3E1C, 0xFF0E1408, Occasion.HIJRI_NEW_YEAR),
        Wallpaper("i1", "الإسراء والمعراج", WpCategory.ISLAMIC, 0xFF14264D, 0xFF060D20, Occasion.ISRA_MIRAJ),
        Wallpaper("m1", "المولد النبوي", WpCategory.ISLAMIC, 0xFF1C5A3A, 0xFF08241A, Occasion.MAWLID)
    )

    /** Deterministic: same time slot -> same wallpaper, so it survives restarts. [localEpochMin] = minutes since epoch in local time. */
    fun pick(s: AppSettings, occasion: Occasion?, localEpochMin: Long): Wallpaper {
        s.fixedWallpaper?.takeIf { s.wallpaperMode == WallpaperMode.FIXED }
            ?.let { id -> catalog.find { it.id == id }?.let { return it } }
        val themed = if (s.occasionThemes && occasion != null) catalog.filter { it.occasion == occasion } else emptyList()
        val pool = themed.ifEmpty { catalog.filter { it.occasion == null } }
        val slotMin = when (s.wallpaperMode) {
            WallpaperMode.HOURLY -> 60L; WallpaperMode.CUSTOM -> maxOf(1, s.wallpaperMinutes).toLong()
            else -> 1440L
        }
        return pool[((localEpochMin / slotMin) % pool.size).toInt()]
    }
}
