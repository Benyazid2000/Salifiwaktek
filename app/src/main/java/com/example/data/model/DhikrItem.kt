package com.example.data.model

data class DhikrItem(
    val id: String,
    val arabicText: String,
    val transliteration: String,
    val frenchMeaning: String,
    val defaultTarget: Int = 33,
    val reward: String = ""
) {
    companion object {
        val PRESETS = listOf(
            DhikrItem(
                id = "subhanallah",
                arabicText = "سُبْحَانَ اللَّهِ",
                transliteration = "Subhan'Allah",
                frenchMeaning = "Gloire et pureté à Allah",
                defaultTarget = 33,
                reward = "Efface les péchés comme l'écume de la mer"
            ),
            DhikrItem(
                id = "alhamdulillah",
                arabicText = "الْحَمْدُ لِلَّهِ",
                transliteration = "Al-Hamdulillah",
                frenchMeaning = "Louange et gratitude à Allah",
                defaultTarget = 33,
                reward = "Remplit la balance des bonnes actions"
            ),
            DhikrItem(
                id = "allahuakbar",
                arabicText = "اللَّهُ أَكْبَرُ",
                transliteration = "Allahu Akbar",
                frenchMeaning = "Allah est le Plus Grand",
                defaultTarget = 33,
                reward = "Plante des arbres au Paradis"
            ),
            DhikrItem(
                id = "lailahaillallah",
                arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ",
                transliteration = "La ilaha illa Allah",
                frenchMeaning = "Nulle divinité digne d'adoration sauf Allah",
                defaultTarget = 100,
                reward = "La meilleure des paroles prononcées"
            ),
            DhikrItem(
                id = "astaghfirullah",
                arabicText = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
                transliteration = "Astaghfirullaha wa atubu ilayh",
                frenchMeaning = "J'implore le pardon d'Allah et me repens à Lui",
                defaultTarget = 100,
                reward = "Ouvre les portes de la subsistance et du soulagement"
            ),
            DhikrItem(
                id = "salat_ala_nabi",
                arabicText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
                transliteration = "Allahumma salli wa sallim 'ala nabiyyina Muhammad",
                frenchMeaning = "Ô Allah, prie et accorde la paix à notre Prophète Muhammad",
                defaultTarget = 100,
                reward = "Allah prie dix fois sur quiconque prie sur le Prophète"
            ),
            DhikrItem(
                id = "hawqala",
                arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
                transliteration = "La hawla wa la quwwata illa billah",
                frenchMeaning = "Il n'y a de force ni de puissance qu'en Allah",
                defaultTarget = 33,
                reward = "Un trésor parmi les trésors du Paradis"
            )
        )
    }
}
