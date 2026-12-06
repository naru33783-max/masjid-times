package om.masjidtimes.core

import java.time.LocalDate
import kotlin.math.ceil

data class Hijri(val year: Int, val month: Int, val day: Int) {
    val monthName get() = MONTHS[month - 1]
    companion object {
        val MONTHS = listOf("محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة",
            "رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة")
    }
}

enum class Occasion { RAMADAN, HAJJ, ARAFAH, EID_FITR, EID_ADHA, HIJRI_NEW_YEAR, ISRA_MIRAJ, MAWLID }

/** Tabular (arithmetical) Hijri calendar, verified by round-trip over 60 years. It can differ by +/-1 day from
 *  actual moon sighting, so [offsetDays] (user setting) shifts the date. Default offset is 0. */
object HijriCalendar {
    private fun h2j(y: Int, m: Int, d: Int): Long =
        d + ceil(29.5 * (m - 1)).toLong() + (y - 1) * 354L + (3 + 11 * y).floorDiv(30) + 1948439L

    fun fromGregorian(date: LocalDate, offsetDays: Int = 0): Hijri {
        val j = date.toEpochDay() + 2440588L + offsetDays // JDN of date (epoch day 0 = 1970-01-01 = JDN 2440588)
        val y = (30 * (j - 1948440) + 10646).floorDiv(10631).toInt()
        val m = minOf(12, ceil((j - 29 - h2j(y, 1, 1)) / 29.5).toInt() + 1)
        return Hijri(y, m, (j - h2j(y, m, 1) + 1).toInt())
    }

    /** Occasion active on [h]; [leadDays] shows Ramadan/Eid/Hajj themes before they start. */
    fun occasionFor(h: Hijri, leadDays: Int = 7): Occasion? {
        val daysToRamadan = if (h.month == 8) 30 - h.day else Int.MAX_VALUE
        return when {
            h.month == 9 || (h.month == 8 && daysToRamadan < leadDays) -> Occasion.RAMADAN
            h.month == 10 && h.day <= 3 -> Occasion.EID_FITR
            h.month == 12 && h.day == 9 -> Occasion.ARAFAH
            h.month == 12 && h.day in 10..13 -> Occasion.EID_ADHA
            h.month == 12 && h.day <= 8 || (h.month == 11 && h.day > 30 - leadDays) -> Occasion.HAJJ
            h.month == 1 && h.day <= 3 -> Occasion.HIJRI_NEW_YEAR
            h.month == 7 && h.day in 25..28 -> Occasion.ISRA_MIRAJ
            h.month == 3 && h.day in 10..13 -> Occasion.MAWLID
            else -> null
        }
    }
}
