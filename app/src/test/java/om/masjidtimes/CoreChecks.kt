package om.masjidtimes

import om.masjidtimes.core.*
import java.time.LocalDate

private fun eq(a: Any?, b: Any?, what: String) { check(a == b) { "FAIL $what: got $a expected $b" } }
private fun hm(h: Int, m: Int, s: Int = 0) = h * 3600L + m * 60 + s

fun runCoreChecks() {
    // 1. engine vs third-party Oman listing for Muscat (UNVERIFIED reference, see README)
    val muscat = Oman.places[0]
    val t = PrayerEngine.compute(LocalDate.of(2026, 11, 18), muscat.lat, muscat.lng, Oman.TZ_HOURS, Method.OMAN_PROVISIONAL)
    eq(listOf(t.fajr, t.sunrise, t.dhuhr, t.asr, t.maghrib, t.isha),
        listOf(5 * 60 + 4, 6 * 60 + 23, 11 * 60 + 52, 14 * 60 + 59, 17 * 60 + 20, 18 * 60 + 50), "muscat times")
    val adj = PrayerEngine.compute(LocalDate.of(2026, 11, 18), muscat.lat, muscat.lng, 4.0, Method.OMAN_PROVISIONAL, Adjust(fajr = 2))
    eq(adj.fajr, t.fajr + 2, "manual adjust")
    // 2. Hijri
    eq(HijriCalendar.fromGregorian(LocalDate.of(2026, 6, 17)), Hijri(1448, 1, 1), "hijri new year")
    eq(HijriCalendar.fromGregorian(LocalDate.of(2027, 2, 8)).month, 9, "ramadan month")
    eq(HijriCalendar.fromGregorian(LocalDate.of(2027, 2, 9), -1).day, 1, "offset")
    eq(HijriCalendar.occasionFor(Hijri(1448, 9, 5)), Occasion.RAMADAN, "ramadan")
    eq(HijriCalendar.occasionFor(Hijri(1448, 8, 27)), Occasion.RAMADAN, "ramadan lead")
    eq(HijriCalendar.occasionFor(Hijri(1448, 12, 9)), Occasion.ARAFAH, "arafah")
    eq(HijriCalendar.occasionFor(Hijri(1448, 6, 15)), null, "none")
    // 3. Session state machine (Dhuhr 11:52, iqama 15 min)
    val c = SessionConfig()
    val a = hm(11, 52); val iq = a + 15 * 60
    eq(Session.at(a - 301, t, c).phase, Phase.TIMETABLE, "before pre")
    eq(Session.at(a - 300, t, c), SessionState(Phase.BEFORE_ADHAN, PrayerId.DHUHR, 300), "pre adhan")
    eq(Session.at(a + 30, t, c).phase, Phase.ADHAN, "adhan")
    eq(Session.at(a + 300, t, c), SessionState(Phase.WAITING_IQAMA, PrayerId.DHUHR, iq - a - 300), "waiting")
    eq(Session.at(iq, t, c).phase, Phase.IQAMA, "iqama")
    eq(Session.at(iq + 61, t, c).phase, Phase.PRAYER, "prayer")
    eq(Session.at(iq + 61 + 600, t, c), SessionState(Phase.TIMETABLE, PrayerId.ASR, hm(14, 59) - (iq + 661)), "back to timetable")
    eq(Session.at(hm(23, 0), t, c).prayer, PrayerId.FAJR, "after isha -> next fajr")
    eq(Session.at(a + 30, t, c.copy(preAdhanMinutes = 0)).phase, Phase.ADHAN, "no pre")
    eq(Session.at(a + 300, t, c.copy(iqamaEnabled = false)).phase, Phase.TIMETABLE, "home mode")
    eq(Session.at(a + 125, t, c.copy(iqamaMinutes = PrayerId.values().associateWith { 1 })).phase, Phase.WAITING_IQAMA, "1-min iqama clamp")
    eq(Session.sinceIqama(iq + 120, t, c), 120L, "sinceIqama")
    // 4. wallpapers
    val s = AppSettings()
    eq(Wallpapers.pick(s, null, 100000), Wallpapers.pick(s, null, 100000), "deterministic")
    eq(Wallpapers.pick(s, Occasion.RAMADAN, 5).occasion, Occasion.RAMADAN, "ramadan wallpaper")
    eq(Wallpapers.pick(s.copy(occasionThemes = false), Occasion.RAMADAN, 5).occasion, null, "themes off")
    eq(Wallpapers.pick(s.copy(wallpaperMode = WallpaperMode.FIXED, fixedWallpaper = "g3"), Occasion.HAJJ, 9).id, "g3", "fixed")
    check(Wallpapers.pick(s.copy(wallpaperMode = WallpaperMode.HOURLY), null, 0).id != Wallpapers.pick(s.copy(wallpaperMode = WallpaperMode.HOURLY), null, 60).id) { "hourly rotates" }
    // 5. content
    check(Content.pick(s, t, 6 * 60, false, 0) != null) { "content" }
    eq(Content.pick(s.copy(showAyat = false, showAdhkar = false), t, 600, false, 0), null, "content off")
    eq(Content.pick(s, t, 700, true, 0)?.slot, Slot.AFTER_PRAYER, "after prayer slot")
    check(Content.items.all { it.source.isNotBlank() && it.text.isNotBlank() }) { "sources present" }
    println("ALL CORE CHECKS PASSED")
}
