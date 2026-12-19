package com.example.data.repository

import com.example.data.model.RevelationType
import com.example.data.model.Surah
import com.example.data.model.Verse

object QuranData {

    val surahs: List<Surah> by lazy {
        listOf(
            Surah(1, "الفاتحة", "Al-Fatiha", "L'Ouverture", 7, RevelationType.MAKKI, listOf(
                Verse(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux.", "Bismi Allāhi ar-raḥmāni ar-raḥīm"),
                Verse(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Louange à Allah, Seigneur de l'univers.", "Al-ḥamdu lillāhi rabbi al-ʿālamīn"),
                Verse(3, "الرَّحْمَٰنِ الرَّحِيمِ", "Le Tout Miséricordieux, le Très Miséricordieux,", "Ar-raḥmāni ar-raḥīm"),
                Verse(4, "مَالِكِ يَوْمِ الدِّينِ", "Maître du Jour de la rétribution.", "Māliki yawmi ad-dīn"),
                Verse(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "C'est Toi [Seul] que nous adorons, et c'est Toi [Seul] dont nous implorons secours.", "Iyyāka naʿbudu wa-iyyāka nastaʿīn"),
                Verse(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide-nous dans le droit chemin,", "Ihdinā aṣ-ṣirāṭa al-mustaqīm"),
                Verse(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.", "Ṣirāṭa allaḏīna anʿamta ʿalayhim ġayri al-maġḍūbi ʿalayhim walā aḍ-ḍāllīn")
            )),
            Surah(2, "البقرة", "Al-Baqarah", "La Vache", 286, RevelationType.MADANI, listOf(
                Verse(1, "الم", "Alif, Lam, Mim.", "Alif-Lām-Mīm"),
                Verse(2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "C'est le Livre au sujet duquel il n'y a aucun doute, c'est un guide pour les pieux.", "Ḏālika al-kitābu lā rayba fīhi hudan lil-muttaqīn"),
                Verse(3, "الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنفِقُونَ", "qui croient à l'invisible et accomplissent la Salât et font largesse de ce que Nous leur avons attribué,", "Allaḏīna yu'minūna bil-ġaybi wayuqīmūna aṣ-ṣalāta wamimmā razaqnāhum yunfiqūn"),
                Verse(255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ", "Allah! Point de divinité à part Lui, le Vivant, Celui qui subsiste par Lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre.", "Allāhu lā ilāha illā huwa al-ḥayyu al-qayyūm (Âyat Al-Kursi)")
            )),
            Surah(3, "آل عمران", "Ali 'Imran", "La Famille d'Imran", 200, RevelationType.MADANI),
            Surah(4, "النساء", "An-Nisa", "Les Femmes", 176, RevelationType.MADANI),
            Surah(5, "المائدة", "Al-Ma'idah", "La Table Servie", 120, RevelationType.MADANI),
            Surah(6, "الأنعام", "Al-An'am", "Les Bestiaux", 165, RevelationType.MAKKI),
            Surah(7, "الأعراف", "Al-A'raf", "Les Murailles", 206, RevelationType.MAKKI),
            Surah(8, "الأنفال", "Al-Anfal", "Le Butin", 75, RevelationType.MADANI),
            Surah(9, "التوبة", "At-Tawbah", "Le Repentir", 129, RevelationType.MADANI),
            Surah(10, "يونس", "Yunus", "Jonas", 109, RevelationType.MAKKI),
            Surah(11, "هود", "Hud", "Houd", 123, RevelationType.MAKKI),
            Surah(12, "يوسف", "Yusuf", "Joseph", 111, RevelationType.MAKKI),
            Surah(13, "الرعد", "Ar-Ra'd", "Le Tonnerre", 43, RevelationType.MADANI),
            Surah(14, "إبراهيم", "Ibrahim", "Abraham", 52, RevelationType.MAKKI),
            Surah(15, "الحجر", "Al-Hijr", "Al-Hijr", 99, RevelationType.MAKKI),
            Surah(16, "النحل", "An-Nahl", "Les Abeilles", 128, RevelationType.MAKKI),
            Surah(17, "الإسراء", "Al-Isra", "Le Voyage Nocturne", 111, RevelationType.MAKKI),
            Surah(18, "الكهف", "Al-Kahf", "La Caverne", 110, RevelationType.MAKKI, listOf(
                Verse(1, "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجًا", "Louange à Allah qui a fait descendre sur Son serviteur le Livre, et n'y a point introduit de tortuosité !", "Al-ḥamdu lillāhi allaḏī anzala ʿalā ʿabdihi al-kitāba")
            )),
            Surah(19, "مريم", "Maryam", "Marie", 98, RevelationType.MAKKI),
            Surah(20, "طه", "Ta-Ha", "Ta-Ha", 135, RevelationType.MAKKI),
            Surah(21, "الأنبياء", "Al-Anbiya", "Les Prophètes", 112, RevelationType.MAKKI),
            Surah(22, "الحج", "Al-Hajj", "Le Pèlerinage", 78, RevelationType.MADANI),
            Surah(23, "المؤمنون", "Al-Mu'minun", "Les Croyants", 118, RevelationType.MAKKI),
            Surah(24, "النور", "An-Nur", "La Lumière", 64, RevelationType.MADANI),
            Surah(25, "الفرقان", "Al-Furqan", "Le Discernement", 77, RevelationType.MAKKI),
            Surah(26, "الشعراء", "Ash-Shu'ara", "Les Poètes", 227, RevelationType.MAKKI),
            Surah(27, "النمل", "An-Naml", "Les Fourmis", 93, RevelationType.MAKKI),
            Surah(28, "القصص", "Al-Qasas", "Le Récit", 88, RevelationType.MAKKI),
            Surah(29, "العنكبوت", "Al-'Ankabut", "L'Araignée", 69, RevelationType.MAKKI),
            Surah(30, "الروم", "Ar-Rum", "Les Romains", 60, RevelationType.MAKKI),
            Surah(31, "لقمان", "Luqman", "Louqman", 34, RevelationType.MAKKI),
            Surah(32, "السجدة", "As-Sajdah", "La Prosternation", 30, RevelationType.MAKKI),
            Surah(33, "الأحزاب", "Al-Ahzab", "Les Coalisés", 73, RevelationType.MADANI),
            Surah(34, "سبأ", "Saba", "Saba", 54, RevelationType.MAKKI),
            Surah(35, "فاطر", "Fatir", "Le Créateur", 45, RevelationType.MAKKI),
            Surah(36, "يس", "Ya-Sin", "Ya-Sin", 83, RevelationType.MAKKI, listOf(
                Verse(1, "يس", "Ya-Sin.", "Yā-Sīn"),
                Verse(2, "وَالْقُرْآنِ الْحَكِيمِ", "Par le Coran plein de sagesse.", "Wal-qur'āni al-ḥakīm"),
                Verse(3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "Tu es certes du nombre des messagers.", "Innaka lamina al-mursalīn")
            )),
            Surah(37, "الصافات", "As-Saffat", "Les Rangés", 182, RevelationType.MAKKI),
            Surah(38, "ص", "Sad", "Sad", 88, RevelationType.MAKKI),
            Surah(39, "الزمر", "Az-Zumar", "Les Groupes", 75, RevelationType.MAKKI),
            Surah(40, "غافر", "Ghafir", "Le Pardonneur", 85, RevelationType.MAKKI),
            Surah(41, "فصلت", "Fussilat", "Les Versets Détaillés", 54, RevelationType.MAKKI),
            Surah(42, "الشورى", "Ash-Shura", "La Consultation", 53, RevelationType.MAKKI),
            Surah(43, "الزخرف", "Az-Zukhruf", "L'Ornement", 89, RevelationType.MAKKI),
            Surah(44, "الدخان", "Ad-Dukhan", "La Fumée", 59, RevelationType.MAKKI),
            Surah(45, "الجاثية", "Al-Jathiyah", "L'Agenouillée", 37, RevelationType.MAKKI),
            Surah(46, "الأحقاف", "Al-Ahqaf", "Les Dunes", 35, RevelationType.MAKKI),
            Surah(47, "محمد", "Muhammad", "Muhammad", 38, RevelationType.MADANI),
            Surah(48, "الفتح", "Al-Fath", "La Victoire Éclatante", 29, RevelationType.MADANI),
            Surah(49, "الحجرات", "Al-Hujurat", "Les Appartements", 18, RevelationType.MADANI),
            Surah(50, "ق", "Qaf", "Qaf", 45, RevelationType.MAKKI),
            Surah(51, "الذاريات", "Adh-Dhariyat", "Qui Éparpillent", 60, RevelationType.MAKKI),
            Surah(52, "الطور", "At-Tur", "Le Mont", 49, RevelationType.MAKKI),
            Surah(53, "النجم", "An-Najm", "L'Étoile", 62, RevelationType.MAKKI),
            Surah(54, "القمر", "Al-Qamar", "La Lune", 55, RevelationType.MAKKI),
            Surah(55, "الرحمن", "Ar-Rahman", "Le Tout Miséricordieux", 78, RevelationType.MADANI, listOf(
                Verse(1, "الرَّحْمَٰنُ", "Le Tout Miséricordieux.", "Ar-raḥmān"),
                Verse(2, "عَلَّمَ الْقُرْآنَ", "A enseigné le Coran.", "ʿallama al-qur'ān"),
                Verse(3, "خَلَقَ الْإِنسَانَ", "A créé l'homme.", "Khalaqa al-insān")
            )),
            Surah(56, "الواقعة", "Al-Waqi'ah", "L'Événement", 96, RevelationType.MAKKI),
            Surah(57, "الحديد", "Al-Hadid", "Le Fer", 29, RevelationType.MADANI),
            Surah(58, "المجادلة", "Al-Mujadilah", "La Discussion", 22, RevelationType.MADANI),
            Surah(59, "الحشر", "Al-Hashr", "L'Exode", 24, RevelationType.MADANI),
            Surah(60, "الممتحنة", "Al-Mumtahanah", "L'Éprouvée", 13, RevelationType.MADANI),
            Surah(61, "الصف", "As-Saff", "Le Rang", 14, RevelationType.MADANI),
            Surah(62, "الجمعة", "Al-Jumu'ah", "Le Vendredi", 11, RevelationType.MADANI),
            Surah(63, "المنافقون", "Al-Munafiqun", "Les Hypocrites", 11, RevelationType.MADANI),
            Surah(64, "التغابن", "At-Taghabun", "La Grande Perte", 18, RevelationType.MADANI),
            Surah(65, "الطلاق", "At-Talaq", "Le Divorce", 12, RevelationType.MADANI),
            Surah(66, "التحريم", "At-Tahrim", "L'Interdiction", 12, RevelationType.MADANI),
            Surah(67, "الملك", "Al-Mulk", "La Royauté", 30, RevelationType.MAKKI, listOf(
                Verse(1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Béni soit celui dans la main de qui est la royauté, et Il est Omnipotent.", "Tabāraka allaḏī biyadihi al-mulku wahuwa ʿalā kulli shay'in qadīr")
            )),
            Surah(68, "القلم", "Al-Qalam", "La Plume", 52, RevelationType.MAKKI),
            Surah(69, "الحاقة", "Al-Haqqah", "L'Inévitable", 52, RevelationType.MAKKI),
            Surah(70, "المعارج", "Al-Ma'arij", "Les Voies d'Ascension", 44, RevelationType.MAKKI),
            Surah(71, "نوح", "Nuh", "Noé", 28, RevelationType.MAKKI),
            Surah(72, "الجن", "Al-Jinn", "Les Djinns", 28, RevelationType.MAKKI),
            Surah(73, "المزمل", "Al-Muzzammil", "L'Enveloppé", 20, RevelationType.MAKKI),
            Surah(74, "المدثر", "Al-Muddaththir", "Le Revêtu d'un Manteau", 56, RevelationType.MAKKI),
            Surah(75, "القيامة", "Al-Qiyamah", "La Résurrection", 40, RevelationType.MAKKI),
            Surah(76, "الإنسان", "Al-Insan", "L'Homme", 31, RevelationType.MADANI),
            Surah(77, "المرسلات", "Al-Mursalat", "Les Envoyés", 50, RevelationType.MAKKI),
            Surah(78, "النبأ", "An-Naba", "La Nouvelle", 40, RevelationType.MAKKI),
            Surah(79, "النازعات", "An-Nazi'at", "Les Anges qui Arrachent", 46, RevelationType.MAKKI),
            Surah(80, "عبس", "'Abasa", "Il s'est Renfrogné", 42, RevelationType.MAKKI),
            Surah(81, "التكوير", "At-Takwir", "L'Obscurcissement", 29, RevelationType.MAKKI),
            Surah(82, "الانفطار", "Al-Infitar", "La Rupture", 19, RevelationType.MAKKI),
            Surah(83, "المطففين", "Al-Mutaffifin", "Les Fraudeurs", 36, RevelationType.MAKKI),
            Surah(84, "الانشقاق", "Al-Inshiqaq", "La Déchirure", 25, RevelationType.MAKKI),
            Surah(85, "البروج", "Al-Buruj", "Les Constellations", 22, RevelationType.MAKKI),
            Surah(86, "الطارق", "At-Tariq", "L'Astre Nocturne", 17, RevelationType.MAKKI),
            Surah(87, "الأعلى", "Al-A'la", "Le Très-Haut", 19, RevelationType.MAKKI),
            Surah(88, "الغاشية", "Al-Ghashiyah", "L'Enveloppante", 26, RevelationType.MAKKI),
            Surah(89, "الفجر", "Al-Fajr", "L'Aube", 30, RevelationType.MAKKI),
            Surah(90, "البلد", "Al-Balad", "La Cité", 20, RevelationType.MAKKI),
            Surah(91, "الشمس", "Ash-Shams", "Le Soleil", 15, RevelationType.MAKKI),
            Surah(92, "الليل", "Al-Layl", "La Nuit", 21, RevelationType.MAKKI),
            Surah(93, "الضحى", "Ad-Duha", "Le Jour Montant", 11, RevelationType.MAKKI),
            Surah(94, "الشرح", "Ash-Sharh", "L'Ouverture du Cœur", 8, RevelationType.MAKKI),
            Surah(95, "التين", "At-Tin", "Le Figuier", 8, RevelationType.MAKKI),
            Surah(96, "العلق", "Al-'Alaq", "L'Adhérence", 19, RevelationType.MAKKI),
            Surah(97, "القدر", "Al-Qadr", "La Destinée", 5, RevelationType.MAKKI, listOf(
                Verse(1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Nous l'avons certes, fait descendre pendant la nuit d'Al-Qadr.", "Innā anzalnāhu fī laylati al-qadr"),
                Verse(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "Et qui te dira ce qu'est la nuit d'Al-Qadr ?", "Wamā adrāka mā laylatu al-qadr"),
                Verse(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "La nuit d'Al-Qadr est meilleure que mille mois.", "Laylatu al-qadri khayrun min alfi shahr")
            )),
            Surah(98, "البينة", "Al-Bayyinah", "La Preuve", 8, RevelationType.MADANI),
            Surah(99, "الزلزلة", "Az-Zalzalah", "La Secousse", 8, RevelationType.MADANI),
            Surah(100, "العاديات", "Al-'Adiyat", "Les Coursiers", 11, RevelationType.MAKKI),
            Surah(101, "القارعة", "Al-Qari'ah", "Le Fracas", 11, RevelationType.MAKKI),
            Surah(102, "التكاثر", "At-Takathur", "La Course aux Richesses", 8, RevelationType.MAKKI),
            Surah(103, "العصر", "Al-'Asr", "Le Temps", 3, RevelationType.MAKKI, listOf(
                Verse(1, "وَالْعَصْرِ", "Par le Temps !", "Wal-ʿaṣr"),
                Verse(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "L'homme est certes, en perdition,", "Inna al-insāna lafī khusr"),
                Verse(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "sauf ceux qui croient et accomplissent les bonnes œuvres, s'enjoignent mutuellement la vérité et s'enjoignent mutuellement l'endurance.", "Illā allaḏīna āmanū waʿamilū aṣ-ṣāliḥāti watawāṣaw bil-ḥaqqi watawāṣaw biṣ-ṣabr")
            )),
            Surah(104, "الهمزة", "Al-Humazah", "Les Calomniateurs", 9, RevelationType.MAKKI),
            Surah(105, "الفيل", "Al-Fil", "L'Éléphant", 5, RevelationType.MAKKI, listOf(
                Verse(1, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ", "N'as-tu pas vu comment ton Seigneur a agi envers les gens de l'Éléphant ?", "Alam tara kayfa faʿala rabbuka bi'aṣḥābi al-fīl")
            )),
            Surah(106, "قريش", "Quraysh", "Coraïsh", 4, RevelationType.MAKKI, listOf(
                Verse(1, "لِإِيلَافِ قُرَيْشٍ", "À cause du pacte des Quraysh,", "Li'īlāfi quraysh"),
                Verse(2, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "De leur pacte [concernant] les voyages d'hiver et d'été.", "Īlāfihim riḥlata ash-shitā'i waṣ-ṣayf")
            )),
            Surah(107, "الماعون", "Al-Ma'un", "L'Ustensile", 7, RevelationType.MAKKI, listOf(
                Verse(1, "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ", "Vois-tu celui qui traite de mensonge la Rétribution ?", "Ara'ayta allaḏī yukaḏḏibu bid-dīn")
            )),
            Surah(108, "الكوثر", "Al-Kawthar", "L'Abondance", 3, RevelationType.MAKKI, listOf(
                Verse(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Nous t'avons certes accordé l'Abondance.", "Innā aʿṭaynāka al-kawthar"),
                Verse(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Accomplis donc la Salât pour ton Seigneur et sacrifie.", "Faṣalli lirabbika wan-ḥar"),
                Verse(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Celui qui te hait sera certes, sans postérité.", "Inna shāni'aka huwa al-abtar")
            )),
            Surah(109, "الكافرون", "Al-Kafirun", "Les Infidèles", 6, RevelationType.MAKKI, listOf(
                Verse(1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Dis: « Ô vous les infidèles !", "Qul yā ayyuhā al-kāfirūn"),
                Verse(2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "Je n'adore pas ce que vous adorez.", "Lā aʿbudu mā taʿbudūn"),
                Verse(6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "À vous votre religion, et à moi ma religion. »", "Lakum dīnukum waliya dīn")
            )),
            Surah(110, "النصر", "An-Nasr", "Le Secours", 3, RevelationType.MADANI, listOf(
                Verse(1, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "Lorsque vient le secours d'Allah ainsi que la victoire,", "Iḏā jā'a naṣru Allāhi wal-fatḥ"),
                Verse(2, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "et que tu vois les gens entrer en foule dans la religion d'Allah,", "Wara'ayta an-nāsa yadkhulūna fī dīni Allāhi afwājā"),
                Verse(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "alors, par la louange, célèbre la gloire de ton Seigneur et implore Son pardon. Car c'est Lui le grand Accueillant au repentir.", "Fasabbiḥ biḥamdi rabbika wastaġfirhu innahu kāna tawwābā")
            )),
            Surah(111, "المسد", "Al-Masad", "Les Fibres", 5, RevelationType.MAKKI, listOf(
                Verse(1, "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "Que périssent les deux mains d'Abû-Lahab et que lui-même périsse !", "Tabbat yadā Abī Lahabin watabb")
            )),
            Surah(112, "الإخلاص", "Al-Ikhlas", "Le Monothéisme Pur", 4, RevelationType.MAKKI, listOf(
                Verse(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Dis: « Il est Allah, Unique.", "Qul huwa Allāhu aḥad"),
                Verse(2, "اللَّهُ الصَّمَدُ", "Allah, Le Seul à être imploré pour ce que nous désirons.", "Allāhu aṣ-ṣamad"),
                Verse(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Il n'a jamais engendré, n'a pas été engendré non plus.", "Lam yalid walam yūlad"),
                Verse(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Et nul n'est égal à Lui. »", "Walam yakun lahu kufuwan aḥad")
            )),
            Surah(113, "الفلق", "Al-Falaq", "L'Aube Naissante", 5, RevelationType.MAKKI, listOf(
                Verse(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Dis: « Je cherche protection auprès du Seigneur de l'aube naissante,", "Qul aʿūḏu birabbi al-falaq"),
                Verse(2, "مِن شَرِّ مَا خَلَقَ", "contre le mal des êtres qu'Il a créés,", "Min sharri mā khalaq"),
                Verse(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "contre le mal de l'obscurité quand elle s'approfondit,", "Wamin sharri ġāsiqin iḏā waqab"),
                Verse(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "contre le mal de celles qui soufflent sur les nœuds,", "Wamin sharri an-naffāthāti fī al-ʿuqad"),
                Verse(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "et contre le mal de l'envieux quand il envie. »", "Wamin sharri ḥāsidin iḏā ḥasad")
            )),
            Surah(114, "الناس", "An-Nas", "Les Hommes", 6, RevelationType.MAKKI, listOf(
                Verse(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Dis: « Je cherche protection auprès du Seigneur des hommes,", "Qul aʿūḏu birabbi an-nās"),
                Verse(2, "مَلِكِ النَّاسِ", "Le Souverain des hommes,", "Maliki an-nās"),
                Verse(3, "إِلَٰهِ النَّاسِ", "Dieu des hommes,", "Ilāhi an-nās"),
                Verse(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "contre le mal du mauvais conseiller, furtif,", "Min sharri al-waswāsi al-khannās"),
                Verse(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "qui souffle le mal dans les poitrines des hommes,", "Allaḏī yuwaswisu fī ṣudūri an-nās"),
                Verse(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "qu'il soit d'entre les djinns ou les hommes. »", "Mina al-jinnati wan-nās")
            ))
        )
    }

    @Volatile
    private var cachedVersesBySurah: Map<Int, List<Verse>>? = null

    fun getSurah(number: Int): Surah? {
        return surahs.find { it.number == number }
    }

    fun preload(context: android.content.Context) {
        loadAllVerses(context)
    }

    fun getVersesForSurah(context: android.content.Context, surahNumber: Int): List<Verse> {
        val surah = getSurah(surahNumber)
        val annotationsByNumber = surah?.sampleVerses?.associateBy { it.number }.orEmpty()
        val allVerses = loadAllVerses(context)[surahNumber]
        if (!allVerses.isNullOrEmpty()) {
            return allVerses.map { verse ->
                val annotation = annotationsByNumber[verse.number]
                if (annotation != null) {
                    verse.copy(
                        translation = annotation.translation,
                        transliteration = annotation.transliteration
                    )
                } else {
                    verse
                }
            }
        }
        return surah?.sampleVerses.orEmpty()
    }

    private fun loadAllVerses(context: android.content.Context): Map<Int, List<Verse>> {
        cachedVersesBySurah?.let { return it }
        return synchronized(this) {
            cachedVersesBySurah?.let { return@synchronized it }
            val parsed = mutableMapOf<Int, List<Verse>>()
            try {
                val jsonText = context.assets.open("quran_verses.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = org.json.JSONObject(jsonText)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val surahNum = key.toIntOrNull() ?: continue
                    val arr = root.getJSONArray(key)
                    val verses = ArrayList<Verse>(arr.length())
                    for (i in 0 until arr.length()) {
                        val pair = arr.getJSONArray(i)
                        val verseNum = pair.getInt(0)
                        val arabicText = pair.getString(1)
                        verses.add(Verse(number = verseNum, arabicText = arabicText))
                    }
                    parsed[surahNum] = verses
                }
            } catch (_: Exception) {
                // Fallback gracefully to sampleVerses if assets unavailable
            }
            if (parsed.isNotEmpty()) {
                cachedVersesBySurah = parsed
            }
            parsed
        }
    }
}
