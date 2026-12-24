package com.example.data.model

enum class KnowledgeCategory(val titleEn: String, val titleBn: String) {
    DAILY_DUA("Daily Duas", "দৈনন্দিন দোয়া"),
    SALAH_GUIDE("Salah Rules", "নামাজের নিয়ম"),
    WUDU_GUIDE("Wudu Rules", "ওযুর নিয়ম"),
    GHUSL_GUIDE("Ghusl Rules", "গোসলের নিয়ম"),
    MORNING_EVENING_DHIKR("Morning & Evening Dhikr", "সকাল-সন্ধ্যার যিকির"),
    KEY_SURAH("Important Surahs", "গুরুত্বপূর্ণ সূরা"),
    SELECTED_HADITH("Selected Hadith", "নির্বাচিত হাদিস"),
    ADAB_AKHLAQ("Adab & Akhlaq", "ইসলামিক আদব ও আখলাক")
}

data class IslamicKnowledgeItem(
    val id: String,
    val category: KnowledgeCategory,
    val titleEn: String,
    val titleBn: String,
    val arabicText: String,
    val banglaPronunciation: String,
    val meaningBn: String,
    val meaningEn: String,
    val reference: String
)

object VerifiedIslamicLibrary {
    val items: List<IslamicKnowledgeItem> = listOf(
        IslamicKnowledgeItem(
            id = "dua_1",
            category = KnowledgeCategory.DAILY_DUA,
            titleEn = "Before Sleeping",
            titleBn = "ঘুমানোর আগে দোয়া",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            banglaPronunciation = "বিসমিকাল্লাহুম্মা আমূতু ওয়া আহ্‌ইয়া।",
            meaningBn = "হে আল্লাহ! আপনার নামেই আমি মৃত্যুবরণ করি (ঘুমাই) এবং আপনার নামেই জীবিত হই (জাগ্রত হই)।",
            meaningEn = "O Allah, in Your name I die and I live.",
            reference = "Sahih al-Bukhari 6324"
        ),
        IslamicKnowledgeItem(
            id = "dua_2",
            category = KnowledgeCategory.DAILY_DUA,
            titleEn = "Entering the Mosque",
            titleBn = "মসজিদে প্রবেশের দোয়া",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            banglaPronunciation = "আল্লাহুম্মাফতাহ্‌ লী আবওয়াবা রাহমাতিক।",
            meaningBn = "হে আল্লাহ! আমার জন্য আপনার রহমতের দরজাসমূহ খুলে দিন।",
            meaningEn = "O Allah, open the gates of Your mercy for me.",
            reference = "Sahih Muslim 713"
        ),
        IslamicKnowledgeItem(
            id = "dua_3",
            category = KnowledgeCategory.DAILY_DUA,
            titleEn = "Dua for Knowledge",
            titleBn = "উপকারী ইলম বৃদ্ধির দোয়া",
            arabicText = "رَبِّ زِدْنِي عِلْمًا",
            banglaPronunciation = "রাব্বি যিদনী ইলমা।",
            meaningBn = "হে আমার রব! আমার জ্ঞান বৃদ্ধি করে দিন।",
            meaningEn = "My Lord, increase me in knowledge.",
            reference = "Surah Taha (20:114)"
        ),
        IslamicKnowledgeItem(
            id = "salah_1",
            category = KnowledgeCategory.SALAH_GUIDE,
            titleEn = "7 Fard Inside Salah (Arkan)",
            titleBn = "নামাজের ভেতরের ৭টি ফরজ (আরকান)",
            arabicText = "حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ",
            banglaPronunciation = "১. তাকবীরে তাহরীমা বলা, ২. দাঁড়িয়ে নামাজ পড়া, ৩. কিরাআত পড়া, ৪. রুকু করা, ৫. দুই সিজদা করা, ৬. শেষ বৈঠকে বসা, ৭. সালামের মাধ্যমে নামাজ শেষ করা (মাজহাবভেদে বিন্যাসে সামান্য পার্থক্য থাকতে পারে)।",
            meaningBn = "তোমরা সালাতগুলোর প্রতি এবং বিশেষ করে মধ্যবর্তী সালাতের প্রতি যত্নবান হও এবং আল্লাহর উদ্দেশ্যে বিনীতভাবে দাঁড়াও।",
            meaningEn = "Maintain with care the obligatory prayers and the middle prayer, and stand before Allah devoutly obedient.",
            reference = "Surah Al-Baqarah (2:238) & Classical Fiqh Consensus"
        ),
        IslamicKnowledgeItem(
            id = "salah_2",
            category = KnowledgeCategory.SALAH_GUIDE,
            titleEn = "Witr Prayer Overview",
            titleBn = "বিতর নামাজের নিয়ম",
            arabicText = "اجْعَلُوا آخِرَ صَلَاتِكُمْ بِاللَّيْلِ وِتْرًا",
            banglaPronunciation = "ইজআলূ আখিরা সালাতিকুম বিল্লাইলি বিত্রা।",
            meaningBn = "রাতের শেষ নামাজ বিতর হিসেবে আদায় করো। (হানাফি মাজহাবে ৩ রাকাত এক সালামে ও তৃতীয় রাকাতে দুআ কুনুত; শাফেয়ী/হাম্বলি মাজহাবে ১ বা ৩ রাকাত পড়া যায়)।",
            meaningEn = "Make Witr the last of your night prayers.",
            reference = "Sahih al-Bukhari 998, Sahih Muslim 751"
        ),
        IslamicKnowledgeItem(
            id = "wudu_1",
            category = KnowledgeCategory.WUDU_GUIDE,
            titleEn = "Four Fard Acts of Wudu",
            titleBn = "ওযুর ৪টি ফরজ ও সুন্নত নিয়ম",
            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ",
            banglaPronunciation = "বিসমিল্লাহ বলে নিয়তসহ: ১. সমস্ত মুখমণ্ডল ধোয়া, ২. কনুইসহ উভয় হাত ধোয়া, ৩. মাথার এক-চতুর্থাংশ/সম্পূর্ণ মাসেহ করা, ৪. টাখনুসহ উভয় পা ধোয়া।",
            meaningBn = "হে ঈমানদারগণ! যখন তোমরা সালাতের জন্য দাঁড়াবে, তখন তোমাদের মুখমণ্ডল এবং কনুই পর্যন্ত হাত ধুয়ে নাও, মাথা মাসেহ করো এবং টাখনু পর্যন্ত পা ধুয়ে নাও।",
            meaningEn = "When you rise to perform prayer, wash your faces and your forearms to the elbows, wipe over your heads and wash your feet to the ankles.",
            reference = "Surah Al-Ma'idah (5:6)"
        ),
        IslamicKnowledgeItem(
            id = "ghusl_1",
            category = KnowledgeCategory.GHUSL_GUIDE,
            titleEn = "Three Fard Acts of Ghusl",
            titleBn = "ফরজ গোসলের নিয়ম",
            arabicText = "وَإِن كُنتُمْ جُنُبًا فَاطَّهَّرُوا",
            banglaPronunciation = "১. গড়গড়াসহ কুলি করা, ২. নাকের নরম স্থান পর্যন্ত পানি পৌঁছানো, ৩. সারা শরীর ভালোভাবে ধৌত করা যেন একটি লোমও শুষ্ক না থাকে।",
            meaningBn = "আর যদি তোমরা অপবিত্র (জুনুব) অবস্থায় থাকো, তবে ভালোভাবে পবিত্রতা অর্জন করো।",
            meaningEn = "And if you are in a state of janabah, then purify yourselves thoroughly.",
            reference = "Surah Al-Ma'idah (5:6) & Sunan Abu Dawud 245"
        ),
        IslamicKnowledgeItem(
            id = "dhikr_1",
            category = KnowledgeCategory.MORNING_EVENING_DHIKR,
            titleEn = "Sayyidul Istighfar",
            titleBn = "সাইয়্যিদুল ইস্তিগফার (সকাল-সন্ধ্যা)",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ",
            banglaPronunciation = "আল্লাহুম্মা আনতা রাব্বী লা ইলাহা ইল্লা আনতা, খালাকতানী ওয়া আনা আবদুকা ওয়া আনা আলা আহদিকা ওয়া ওয়া'দিকা মাসতাতা'তু...",
            meaningBn = "হে আল্লাহ! আপনি আমার রব, আপনি ছাড়া কোনো ইলাহ নেই। আপনি আমাকে সৃষ্টি করেছেন এবং আমি আপনার বান্দা। আমি আমার সাধ্যমতো আপনার অঙ্গীকার ও প্রতিশ্রুতির ওপর অটল আছি।",
            meaningEn = "O Allah, You are my Lord, there is no deity worthy of worship except You. You created me and I am Your servant, abiding by Your covenant as best I can.",
            reference = "Sahih al-Bukhari 6306"
        ),
        IslamicKnowledgeItem(
            id = "dhikr_2",
            category = KnowledgeCategory.MORNING_EVENING_DHIKR,
            titleEn = "Subhanallahi wa bihamdihi",
            titleBn = "সকাল-সন্ধ্যায় ১০০ বার তাসবিহ",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            banglaPronunciation = "সুবহানাল্লাহি ওয়া বিহামদিহি।",
            meaningBn = "আমি আল্লাহর পবিত্রতা ও প্রশংসা ঘোষণা করছি। (সকালে ও সন্ধ্যায় ১০০ বার পাঠ করলে গুনাহ মাফ হয়)।",
            meaningEn = "Glory be to Allah and praise Him.",
            reference = "Sahih al-Bukhari 6405, Sahih Muslim 2692"
        ),
        IslamicKnowledgeItem(
            id = "surah_1",
            category = KnowledgeCategory.KEY_SURAH,
            titleEn = "Surah Al-Ikhlas (112)",
            titleBn = "সূরা আল-ইখলাস",
            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            banglaPronunciation = "কুল হুওয়াল্লাহু আহাদ। আল্লাহুস্ সামাদ। লাম ইয়ালিদ ওয়া লাম ইউলাদ। ওয়া লাম ইয়াকুল্লাহু কুফুওয়ান আহাদ।",
            meaningBn = "বলুন, তিনি আল্লাহ, এক ও অদ্বিতীয়। আল্লাহ অমুখাপেক্ষী। তিনি কাউকে জন্ম দেননি এবং কারো থেকে জন্মগ্রহণ করেননি। আর তাঁর সমতুল্য কেউ নেই।",
            meaningEn = "Say, He is Allah, the One. Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent.",
            reference = "Surah Al-Ikhlas (112:1-4) & Sahih al-Bukhari 5013"
        ),
        IslamicKnowledgeItem(
            id = "surah_2",
            category = KnowledgeCategory.KEY_SURAH,
            titleEn = "Ayat al-Kursi (2:255)",
            titleBn = "আয়াতুল কুরসি",
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            banglaPronunciation = "আল্লাহু লা ইলাহা ইল্লা হুওয়াল হাইয়্যুল কাইয়্যূম, লা তা'খুযুহু সিনাতুওঁ ওয়া লা নাউম...",
            meaningBn = "আল্লাহ—তিনি ছাড়া কোনো সত্য ইলাহ নেই; তিনি চিরঞ্জীব, সর্বসত্তার ধারক। তাঁকে তন্দ্রাও স্পর্শ করে না এবং নিদ্রাও নয়। (প্রতি ফরজ নামাজের পর পাঠ করা অত্যন্ত ফজিলতপূর্ণ)।",
            meaningEn = "Allah—there is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep.",
            reference = "Surah Al-Baqarah (2:255) & Sunan an-Nasa'i al-Kubra 9928"
        ),
        IslamicKnowledgeItem(
            id = "hadith_1",
            category = KnowledgeCategory.SELECTED_HADITH,
            titleEn = "Consistency in Good Deeds",
            titleBn = "নিয়মিত অল্প আমলের মর্যাদা",
            arabicText = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ تَعَالَى أَدْوَمُهَا وَإِنْ قَلَّ",
            banglaPronunciation = "আহাব্বুল আ'মালি ইলাল্লাহি তা'আলা আদওয়ামুহা ওয়া ইন কাল্লা।",
            meaningBn = "আল্লাহ তাআলার নিকট সর্বাধিক প্রিয় আমল হলো যা নিয়মিত করা হয়, যদিও তা পরিমাণে অল্প হয়।",
            meaningEn = "The most beloved deeds to Allah are those done consistently, even if they are small.",
            reference = "Sahih al-Bukhari 6464, Sahih Muslim 783"
        ),
        IslamicKnowledgeItem(
            id = "hadith_2",
            category = KnowledgeCategory.SELECTED_HADITH,
            titleEn = "Excellence of Congregational Prayer",
            titleBn = "জামাতে নামাজের ফজিলত",
            arabicText = "صَلَاةُ الْجَمَاعَةِ تَفْضُلُ صَلَاةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً",
            banglaPronunciation = "সালাতুল জামাআতি তাফদুলু সালাতাল ফায্‌যি বিসাব'ইন ওয়া ইশরীনা দারাজাহ।",
            meaningBn = "জামাতে আদায়কৃত নামাজ একাকী আদায়কৃত নামাজের চেয়ে ২৭ গুণ বেশি মর্যাদাপূর্ণ।",
            meaningEn = "Prayer in congregation is twenty-seven degrees superior to prayer offered alone.",
            reference = "Sahih al-Bukhari 645, Sahih Muslim 650"
        ),
        IslamicKnowledgeItem(
            id = "adab_1",
            category = KnowledgeCategory.ADAB_AKHLAQ,
            titleEn = "Kindness & Gentle Speech",
            titleBn = "উত্তম চরিত্র ও বিনয়",
            arabicText = "وَقُولُوا لِلنَّاسِ حُسْنًا",
            banglaPronunciation = "ওয়া কূলূ লিন্‌নাসি হুসনা।",
            meaningBn = "মানুষের সাথে উত্তম ও সুন্দর ভাষায় কথা বলো। সত্যবাদিতা, পিতা-মাতার সেবা ও প্রতিবেশীর প্রতি সদাচরণ মুমিনের ভূষণ।",
            meaningEn = "And speak to people good and kind words.",
            reference = "Surah Al-Baqarah (2:83)"
        )
    )
}
