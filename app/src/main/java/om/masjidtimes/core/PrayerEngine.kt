package om.masjidtimes.core

import java.time.LocalDate
import kotlin.math.*

/** Calculation profile. Oman default is UNVERIFIED against the Ministry's printed tables (see README). */
data class Method(
    val name: String,
    val fajrAngle: Double,
    val ishaAngle: Double? = null,        // used when ishaMinutesAfterMaghrib == null
    val ishaMinutesAfterMaghrib: Int? = null,
    val asrFactor: Int = 1                // 1 = Shafi'i, 2 = Hanafi
) {
    companion object {
        // Matches a third-party "Oman – Ministry of Awqaf" listing for Muscat (Fajr 18°, Isha = Maghrib+90).
        val OMAN_PROVISIONAL = Method("Oman (provisional)", 18.0, null, 90)
    }
}

data class Adjust(val fajr: Int = 0, val sunrise: Int = 0, val dhuhr: Int = 0,
                  val asr: Int = 0, val maghrib: Int = 0, val isha: Int = 0)

/** Times as minutes-from-midnight in local time (Asia/Muscat = UTC+4, no DST). */
data class DayTimes(val date: LocalDate, val fajr: Int, val sunrise: Int, val dhuhr: Int,
                    val asr: Int, val maghrib: Int, val isha: Int)

object PrayerEngine {
    private const val D2R = PI / 180
    private fun sind(x: Double) = sin(x * D2R)
    private fun cosd(x: Double) = cos(x * D2R)
    private fun fix(a: Double, m: Double) = a - m * floor(a / m)

    private fun julian(y: Int, m: Int, d: Int): Double {
        var yy = y; var mm = m
        if (mm <= 2) { yy -= 1; mm += 12 }
        val a = floor(yy / 100.0); val b = 2 - a + floor(a / 4)
        return floor(365.25 * (yy + 4716)) + floor(30.6001 * (mm + 1)) + d + b - 1524.5
    }

    /** returns (declination°, equation of time in hours) */
    private fun sun(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * sind(g) + 0.020 * sind(2 * g), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = fix(atan2(cosd(e) * sind(l), cosd(l)) / D2R / 15, 24.0)
        return Pair(asin(sind(e) * sind(l)) / D2R, q / 15 - ra)
    }

    fun compute(date: LocalDate, lat: Double, lng: Double, tzHours: Double,
                method: Method, adj: Adjust = Adjust()): DayTimes {
        val j = julian(date.year, date.monthValue, date.dayOfMonth) - lng / 360.0
        val off = tzHours - lng / 15
        fun at(angle: Double, hour: Double, after: Boolean): Double {
            val (dec, eq) = sun(j + hour / 24)
            val x = (-sind(angle) - sind(lat) * sind(dec)) / (cosd(lat) * cosd(dec))
            val h = acos(x.coerceIn(-1.0, 1.0)) / D2R / 15
            val noon = 12 - eq
            return (if (after) noon + h else noon - h) + off
        }
        val (decN, eqN) = sun(j + 0.5)
        val asrAngle = -atan2(1.0, method.asrFactor + tan(abs(lat - decN) * D2R)) / D2R
        val maghrib = at(0.833, 18.0, true)
        val isha = method.ishaMinutesAfterMaghrib?.let { maghrib + it / 60.0 }
            ?: at(method.ishaAngle!!, 19.0, true)
        fun m(h: Double, add: Int) = (fix(h, 24.0) * 60).roundToInt() + add
        return DayTimes(date,
            m(at(method.fajrAngle, 5.0, false), adj.fajr), m(at(0.833, 6.0, false), adj.sunrise),
            m(12 - eqN + off, adj.dhuhr), m(at(asrAngle, 15.0, true), adj.asr),
            m(maghrib, adj.maghrib), m(isha, adj.isha))
    }
}
