package om.masjidtimes.core

enum class Phase { BEFORE_ADHAN, ADHAN, WAITING_IQAMA, IQAMA, PRAYER, TIMETABLE }
enum class PrayerId(val ar: String) { FAJR("الفجر"), DHUHR("الظهر"), ASR("العصر"), MAGHRIB("المغرب"), ISHA("العشاء") }

data class SessionConfig(
    val iqamaMinutes: Map<PrayerId, Int> = PrayerId.values().associateWith { 15 },
    val preAdhanMinutes: Int = 5,        // 0 disables
    val adhanSeconds: Int = 120,
    val prayerMinutes: Int = 10,
    val iqamaEnabled: Boolean = true     // false in home mode
)
data class SessionState(val phase: Phase, val prayer: PrayerId?, val secondsToNext: Long)

object Session {
    private fun adhanMap(t: DayTimes) = mapOf(PrayerId.FAJR to t.fajr, PrayerId.DHUHR to t.dhuhr, PrayerId.ASR to t.asr,
        PrayerId.MAGHRIB to t.maghrib, PrayerId.ISHA to t.isha).mapValues { it.value * 60L }

    private fun iqamaAt(a: Long, p: PrayerId, c: SessionConfig) =
        maxOf(a + c.iqamaMinutes.getValue(p) * 60L, a + c.adhanSeconds + 10L)

    /** Pure function of the device clock (seconds from local midnight) -> countdown survives offline/restarts. */
    fun at(nowSec: Long, t: DayTimes, c: SessionConfig): SessionState {
        val adhan = adhanMap(t)
        for ((p, a) in adhan.entries.sortedBy { it.value }) {
            val aEnd = a + c.adhanSeconds
            val pre = a - c.preAdhanMinutes * 60L
            if (c.preAdhanMinutes > 0 && nowSec in pre until a) return SessionState(Phase.BEFORE_ADHAN, p, a - nowSec)
            if (nowSec in a until aEnd) return SessionState(Phase.ADHAN, p, aEnd - nowSec)
            if (!c.iqamaEnabled) continue
            val iq = iqamaAt(a, p, c)
            val end = iq + 60 + c.prayerMinutes * 60L
            if (nowSec in aEnd until iq) return SessionState(Phase.WAITING_IQAMA, p, iq - nowSec)
            if (nowSec in iq until iq + 60) return SessionState(Phase.IQAMA, p, 0)
            if (nowSec in (iq + 60) until end) return SessionState(Phase.PRAYER, p, end - nowSec)
        }
        val next = adhan.entries.filter { it.value > nowSec }.minByOrNull { it.value }
        return SessionState(Phase.TIMETABLE, next?.key ?: PrayerId.FAJR, (next?.value ?: (t.fajr * 60L + 86400)) - nowSec)
    }

    /** Seconds since the most recent iqama (null before the first one today). Used to show after-prayer adhkar. */
    fun sinceIqama(nowSec: Long, t: DayTimes, c: SessionConfig): Long? =
        adhanMap(t).map { (p, a) -> iqamaAt(a, p, c) }.filter { it <= nowSec }.maxOrNull()?.let { nowSec - it }
}
