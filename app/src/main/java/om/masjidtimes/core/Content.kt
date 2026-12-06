package om.masjidtimes.core

enum class Kind { AYAH, HADITH, DHIKR, DUA }
enum class Slot { ANY, MORNING, EVENING, AFTER_PRAYER }
data class Item(val kind: Kind, val slot: Slot, val text: String, val source: String)

/** Texts were entered from memory with their sources; they MUST be proofread against a printed mushaf / hadith
 *  collection by a qualified reviewer before public release. Add more items here; nothing else is generated. */
object Content {
    val items = listOf(
        Item(Kind.AYAH, Slot.ANY, "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا", "النساء: 103"),
        Item(Kind.AYAH, Slot.ANY, "حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ", "البقرة: 238"),
        Item(Kind.AYAH, Slot.ANY, "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "الرعد: 28"),
        Item(Kind.AYAH, Slot.ANY, "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ", "البقرة: 152"),
        Item(Kind.AYAH, Slot.ANY, "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا", "الطلاق: 2"),
        Item(Kind.AYAH, Slot.ANY, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا", "الشرح: 5-6"),
        Item(Kind.AYAH, Slot.ANY, "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ", "البقرة: 45"),
        Item(Kind.AYAH, Slot.ANY, "إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنكَرِ", "العنكبوت: 45"),
        Item(Kind.HADITH, Slot.ANY, "الطُّهُورُ شَطْرُ الْإِيمَانِ", "رواه مسلم (223)"),
        Item(Kind.HADITH, Slot.ANY, "أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ", "متفق عليه: البخاري (6464)، مسلم (783)"),
        Item(Kind.HADITH, Slot.ANY, "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ", "متفق عليه: البخاري (13)، مسلم (45)"),
        Item(Kind.HADITH, Slot.ANY, "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ", "رواه مسلم (2699)"),
        Item(Kind.HADITH, Slot.ANY, "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "متفق عليه: البخاري (6406)، مسلم (2694)"),
        Item(Kind.HADITH, Slot.ANY, "الدُّعَاءُ هُوَ الْعِبَادَةُ", "رواه الترمذي (3372) وقال: حسن صحيح"),
        Item(Kind.DHIKR, Slot.MORNING, "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ", "رواه الترمذي (3391)"),
        Item(Kind.DHIKR, Slot.MORNING, "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ (ثلاثًا)", "رواه أبو داود (5088) والترمذي (3388)"),
        Item(Kind.DHIKR, Slot.MORNING, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ (مِائَةَ مَرَّةٍ)", "رواه البخاري (6405)"),
        Item(Kind.DHIKR, Slot.EVENING, "اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ أَصْبَحْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِيرُ", "رواه الترمذي (3391)"),
        Item(Kind.DHIKR, Slot.EVENING, "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ (ثلاثًا)", "رواه أبو داود (5088) والترمذي (3388)"),
        Item(Kind.DHIKR, Slot.AFTER_PRAYER, "أَسْتَغْفِرُ اللَّهَ (ثلاثًا)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ", "رواه مسلم (591)"),
        Item(Kind.DHIKR, Slot.AFTER_PRAYER, "سُبْحَانَ اللَّهِ (33)، الْحَمْدُ لِلَّهِ (33)، اللَّهُ أَكْبَرُ (33)", "رواه مسلم (597)"),
        Item(Kind.DUA, Slot.AFTER_PRAYER, "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ", "رواه أبو داود (1522)"),
        Item(Kind.DUA, Slot.ANY, "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "البقرة: 201"),
        Item(Kind.DUA, Slot.ANY, "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي", "طه: 25-26")
    )

    /** Chooses the ticker item. Time-of-day slot items are mixed with general items; [tick] advances the rotation. */
    fun pick(s: AppSettings, t: DayTimes, nowMin: Int, afterPrayer: Boolean, tick: Long): Item? {
        val allowed = items.filter {
            when (it.kind) { Kind.AYAH -> s.showAyat; Kind.HADITH -> s.showAdhkar; else -> s.showAdhkar }
        }
        val slot = when {
            afterPrayer -> Slot.AFTER_PRAYER
            nowMin in t.fajr until t.dhuhr -> Slot.MORNING
            nowMin in t.asr until t.isha -> Slot.EVENING
            else -> Slot.ANY
        }
        val slotItems = if (slot == Slot.ANY) emptyList() else allowed.filter { it.slot == slot }
        val general = allowed.filter { it.slot == Slot.ANY }
        // two of every three ticks show the time-appropriate item, the third a general one
        if (slotItems.isNotEmpty() && (tick % 3 != 2L || general.isEmpty()))
            return slotItems[((tick - tick / 3) % slotItems.size).toInt()]
        return if (general.isEmpty()) null else general[((tick / 3) % general.size).toInt()]
    }
}
