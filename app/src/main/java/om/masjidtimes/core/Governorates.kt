package om.masjidtimes.core

/** Approximate coordinates of each governorate's capital. Wilayat list is TO BE COMPLETED from an official source. */
data class Place(val governorate: String, val wilaya: String, val lat: Double, val lng: Double)

object Oman {
    const val TZ_HOURS = 4.0 // Asia/Muscat, no DST
    val places = listOf(
        Place("مسقط", "مسقط", 23.588, 58.383), Place("ظفار", "صلالة", 17.015, 54.092),
        Place("مسندم", "خصب", 26.180, 56.250), Place("البريمي", "البريمي", 24.250, 55.790),
        Place("الداخلية", "نزوى", 22.930, 57.530), Place("شمال الباطنة", "صحار", 24.350, 56.710),
        Place("جنوب الباطنة", "الرستاق", 23.390, 57.420), Place("جنوب الشرقية", "صور", 22.570, 59.530),
        Place("شمال الشرقية", "إبراء", 22.690, 58.530), Place("الظاهرة", "عبري", 23.230, 56.520),
        Place("الوسطى", "هيماء", 19.960, 56.280)
    )
}
