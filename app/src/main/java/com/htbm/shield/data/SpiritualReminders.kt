package com.htbm.shield.data

/**
 * Localized display projection of a Quranic verse or Hadith reminder.
 */
data class LocalizedReminder(
    val title: String,
    val arabicText: String,
    val meaning: String,
    val source: String,
    val hopeMessage: String
)

/**
 * Represents a verified Quranic verse or Hadith reminder with Turkish, English, and Arabic texts.
 */
data class SpiritualReminder(
    val titleTr: String,
    val titleEn: String,
    val titleAr: String,
    val arabicText: String,
    val turkishMeal: String,
    val englishMeal: String,
    val arabicMeaning: String,
    val source: String,
    val sourceEn: String,
    val sourceAr: String,
    val hopeMessageTr: String,
    val hopeMessageEn: String,
    val hopeMessageAr: String
) {
    fun localize(langCode: String): LocalizedReminder = when (langCode) {
        "ar" -> LocalizedReminder(
            title = titleAr,
            arabicText = arabicText,
            meaning = arabicMeaning,
            source = sourceAr,
            hopeMessage = hopeMessageAr
        )
        "en" -> LocalizedReminder(
            title = titleEn,
            arabicText = arabicText,
            meaning = englishMeal,
            source = sourceEn,
            hopeMessage = hopeMessageEn
        )
        else -> LocalizedReminder(
            title = titleTr,
            arabicText = arabicText,
            meaning = turkishMeal,
            source = source,
            hopeMessage = hopeMessageTr
        )
    }
}

enum class ReminderCategory {
    ADULT_AND_GAZE,
    SHORT_FORM_TIME
}

/**
 * Curated reminders approved by the user for +18 gaze/repentance/hereafter motivation
 * and Reels/Shorts time-value awareness.
 */
object SpiritualReminders {

    val NUR_GAZE_VERSE = SpiritualReminder(
        titleTr = "Gözünü ve İffetini Koru",
        titleEn = "Guard Your Gaze & Chastity",
        titleAr = "غضّ البصر وحفظ الفرج",
        arabicText = "قُل لِّلْمُؤْمِنِينَ يَغُضُّوا مِنْ أَبْصَارِهِمْ وَيَحْفَظُوا فُرُوجَهُمْ ۚ ذَٰلِكَ أَزْكَىٰ لَهُمْ ۗ إِنَّ اللَّهَ خَبِيرٌ بِمَا يَصْنَعُونَ * وَقُل لِّلْمُؤْمِنَاتِ يَغْضُضْنَ مِنْ أَبْصَارِهِنَّ وَيَحْفَظْنَ فُرُوجَهُنَّ",
        turkishMeal = "Mümin erkeklere söyle, gözlerini haramdan sakınsınlar ve iffetlerini korusunlar. Bu onlar için daha temiz ve arındırıcıdır. Şüphesiz Allah yaptıklarından hakkıyla haberdardır. Mümin kadınlara da söyle, gözlerini haramdan sakınsınlar ve iffetlerini korusunlar.",
        englishMeal = "Tell the believing men to lower their gaze and guard their chastity. That is purer for them. Surely Allah is All-Aware of what they do. And tell the believing women to lower their gaze and guard their chastity.",
        arabicMeaning = "أمرٌ رباني كريم بغضّ البصر وحفظ الفرج؛ فيه طهارة القلب وزكاة النفس، والله خبيرٌ مطّلع على كل ما يصنع العبد في خلواته.",
        source = "Nûr Suresi, 30-31",
        sourceEn = "Surah An-Nur, 24:30-31",
        sourceAr = "سورة النور: 30-31",
        hopeMessageTr = "Bu adımı atlayıp geri döndüğün her an, kalbin arınır ve Rabbine bir adım daha yaklaşırsın.",
        hopeMessageEn = "Every moment you turn away and return, your heart grows purer and closer to Allah.",
        hopeMessageAr = "في كل لحظة تغضّ فيها بصرك وترجع، يزداد قلبك طهارةً وتقترب من الله خطوةً."
    )

    val ADULT_REMINDERS: List<SpiritualReminder> = listOf(
        NUR_GAZE_VERSE,
        SpiritualReminder(
            titleTr = "Tövbe Kapısı Daima Açık",
            titleEn = "Never Despair of Allah's Mercy",
            titleAr = "باب التوبة مفتوح دائماً",
            arabicText = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ",
            turkishMeal = "De ki: Ey kendilerine karşı haddi aşan kullarım! Allah'ın rahmetinden ümit kesmeyin. Şüphesiz Allah bütün günahları bağışlar. Çünkü O, çok bağışlayandır, çok merhamet edendir.",
            englishMeal = "Say: O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins. Indeed, it is He who is the Forgiving, the Merciful.",
            arabicMeaning = "نداء رحمةٍ عظيم ألا ييأس العبد مهما كثرت ذنوبه؛ فالتوبة الصادقة تمحو ما قبلها وتفتح صفحةً بيضاء.",
            source = "Zümer Suresi, 53",
            sourceEn = "Surah Az-Zumar, 39:53",
            sourceAr = "سورة الزمر: 53",
            hopeMessageTr = "Ne kadar düşmüş olursan ol, samimi bir tövbe her şeyi tertemiz bir sayfaya çevirir. Asla ümitsizliğe kapılma.",
            hopeMessageEn = "No matter how many times you stumbled, sincere repentance opens a clean new page. Never lose hope.",
            hopeMessageAr = "مهما تعثرت، فالتوبة الصادقة تمحو الماضي وتفتح لك صفحةً نقيةً جديدة. لا تيأس أبداً."
        ),
        SpiritualReminder(
            titleTr = "Kötülükleri İyiliğe Çeviren Rahmet",
            titleEn = "Sins Turned into Good Deeds",
            titleAr = "تبديل السيئات حسنات",
            arabicText = "إِلَّا مَن تَابَ وَآمَنَ وَعَمِلَ عَمَلًا صَالِحًا فَأُولَٰئِكَ يُبَدِّلُ اللَّهُ سَيِّئَاتِهِمْ حَسَنَاتٍ ۗ وَكَانَ اللَّهُ غَفُورًا رَّحِيمًا",
            turkishMeal = "Ancak tövbe edip iman eden ve salih amel işleyenler başka; işte Allah onların kötülüklerini iyiliklere çevirir. Allah çok bağışlayıcı ve çok merhametlidir.",
            englishMeal = "Except for those who repent, believe and do righteous work. For them Allah will replace their evil deeds with good. And ever is Allah Forgiving and Merciful.",
            arabicMeaning = "بشارة قرآنية بأن التوبة والعمل الصالح لا يمحوان الذنب فحسب، بل يبدل الله بهما السيئات إلى حسنات.",
            source = "Furkân Suresi, 70",
            sourceEn = "Surah Al-Furqan, 25:70",
            sourceAr = "سورة الفرقان: 70",
            hopeMessageTr = "Şu an geri adım atman bile samimi bir başlangıçtır; Allah rızası için vazgeçtiğin her günah sevaba dönüşür.",
            hopeMessageEn = "Stepping back right now is a sincere start; every sin you abandon for Allah becomes a reward.",
            hopeMessageAr = "تراجعك الآن بداية صادقة؛ فكل ذنب تتركه لله يُبدّل خيراً وأجراً."
        ),
        SpiritualReminder(
            titleTr = "İyilikler Kötülükleri Siler",
            titleEn = "Good Deeds Erase Bad Deeds",
            titleAr = "إن الحسنات يذهبن السيئات",
            arabicText = "وَأَقِمِ الصَّلَاةَ طَرَفَيِ النَّهَارِ وَزُلَفًا مِّنَ اللَّيْلِ ۚ إِنَّ الْحَسَنَاتِ يُذْهِبْنَ السَّيِّئَاتِ ۚ ذَٰلِكَ ذِكْرَىٰ لِلذَّاكِرِينَ",
            turkishMeal = "Gündüzün iki ucunda ve gecenin gündüze yakın saatlerinde namazı dosdoğru kıl. Şüphesiz iyilikler kötülükleri (günahları) giderir. Bu, öğüt alanlar için bir hatırlatmadır.",
            englishMeal = "And establish prayer at the two ends of the day and at the approach of the night. Indeed, good deeds do away with misdeeds. That is a reminder for those who remember.",
            arabicMeaning = "توجيه نبوي وقرآني بأن إتباع الخطأ بالصلاة والطاعة والعمل الصالح يمحو أثر المعصية من القلب.",
            source = "Hûd Suresi, 114",
            sourceEn = "Surah Hud, 11:114",
            sourceAr = "سورة هود: 114",
            hopeMessageTr = "Hata yaptığında hemen abdest alıp iki rekât namaz kıl veya bir iyilik yap; iyilikler kötülüklerin izini siler.",
            hopeMessageEn = "Whenever you feel tempted or slip, make wudu, pray two rak'ahs, or do a good deed; good erases evil.",
            hopeMessageAr = "إذا ضعفت أو أخطأت فبادر بالوضوء وصلاة ركعتين أو عملٍ صالح؛ فإن الحسنات تمحو أثر السيئات."
        ),
        SpiritualReminder(
            titleTr = "Ahiret Kazancı: Firdevs Cenneti",
            titleEn = "Inheritors of Paradise Al-Firdaws",
            titleAr = "الفوز بالفردوس الأعلى",
            arabicText = "قَدْ أَفْلَحَ الْمُؤْمِنُونَ ... وَالَّذِينَ هُمْ لِفُرُوجِهِمْ حَافِظُونَ ... أُولَٰئِكَ هُمُ الْوَارِثُونَ * الَّذِينَ يَرِثُونَ الْفِرْدَوْسَ هُمْ فِيهَا خَالِدُونَ",
            turkishMeal = "Müminler gerçekten kurtuluşa ermiştir... Ve onlar iffetlerini koruyanlardır... İşte onlar Firdevs cennetine varis olanlardır; orada ebedî kalacaklardır.",
            englishMeal = "Certainly will the believers have succeeded... And they who guard their chastity... Those are the inheritors who will inherit al-Firdaws. They will abide therein eternally.",
            arabicMeaning = "وعد الله الصادق لحافظي فروجهم بالفلاح الكامل ووراثة أعلى درجات الجنة خالدين فيها.",
            source = "Mü'minûn Suresi, 1, 5, 10-11",
            sourceEn = "Surah Al-Mu'minun, 23:1, 5, 10-11",
            sourceAr = "سورة المؤمنون: 1، 5، 10-11",
            hopeMessageTr = "Geçici ve aldatıcı birkaç dakikalık şehvet yerine, ebedî Firdevs cennetini seçiyorsun.",
            hopeMessageEn = "Instead of a fleeting illusion, you are choosing eternal Paradise al-Firdaws.",
            hopeMessageAr = "أنت الآن تختار الفردوس الأعلى والنعيم الدائم بدلاً من متعةٍ زائلة."
        ),
        SpiritualReminder(
            titleTr = "Allah İçin Terk Edilenin Karşılığı",
            titleEn = "Allah Replaces It with Something Better",
            titleAr = "من ترك شيئاً لله عوضه الله خيراً منه",
            arabicText = "إِنَّكَ لَنْ تَدَعَ شَيْئًا لِلَّهِ عَزَّ وَجَلَّ إِلَّا بَدَّلَكَ اللَّهُ بِهِ مَا هُوَ خَيْرٌ لَكَ مِنْهُ",
            turkishMeal = "Şüphesiz Allah rızası için terk ettiğin her şeyin yerine Allah sana ondan daha hayırlısını verir.",
            englishMeal = "You will never leave something for the sake of Allah except that Allah will replace it for you with something better.",
            arabicMeaning = "قاعدة نبوية عظيمة: كل شهوة أو معصية يتركها العبد ابتغاء وجه الله يعوّضه الله خيراً منها في قلبه ودينه ودنياه.",
            source = "Hadis-i Şerif (Ahmed b. Hanbel)",
            sourceEn = "Hadith (Ahmad ibn Hanbal)",
            sourceAr = "حديث شريف (مسند أحمد)",
            hopeMessageTr = "Allah için haramdan yüz çevirdiğinde, O kalbine daha büyük bir huzur, bereket ve hayırlı bir gelecek nasip eder.",
            hopeMessageEn = "Turn away from haram for Allah's sake, and He will bless your heart with deeper peace and goodness.",
            hopeMessageAr = "إذا تركت الحرام لله عوّضك الله طمأنينةً في القلب وبركةً في الرزق والعمل."
        ),
        SpiritualReminder(
            titleTr = "Kıyamet Günü Arş'ın Gölgesi",
            titleEn = "Under Allah's Shade on Judgment Day",
            titleAr = "الظل تحت عرش الرحمن يوم القيامة",
            arabicText = "وَرَجُلٌ دَعَتْهُ امْرَأَةٌ ذَاتُ مَنْصِبٍ وَجَمَالٍ فَقَالَ إِنِّي أَخَافُ اللَّهَ",
            turkishMeal = "Hiçbir gölgenin bulunmadığı kıyamet gününde Allah'ın Arş'ının gölgesinde gölgelenecek yedi sınıftan biri de; harama çağrıldığında 'Ben Allah'tan korkarım' diyerek geri duran kimsedir.",
            englishMeal = "One of the seven whom Allah will shade on the Day when there is no shade but His is a person tempted into sin who says: 'Indeed, I fear Allah.'",
            arabicMeaning = "من أعظم أسباب الفوز بظل الله يوم القيامة استحضار مراقبة الله وقول (إني أخاف الله) في لحظة الفتنة.",
            source = "Hadis-i Şerif (Buhârî & Müslim)",
            sourceEn = "Hadith (Al-Bukhari & Muslim)",
            sourceAr = "حديث شريف (متفق عليه)",
            hopeMessageTr = "Kimsenin görmediği anda Allah'tan korkup durmak, ahiretin en büyük şereflerindendir.",
            hopeMessageEn = "Stopping out of fear of Allah when nobody is watching is one of the highest honors in the Hereafter.",
            hopeMessageAr = "أن تقف خوفاً من الله حيث لا يراك أحد هو من أعظم شرف الآخرة ونجاتها."
        )
    )

    val TIME_REMINDERS: List<SpiritualReminder> = listOf(
        SpiritualReminder(
            titleTr = "Zamanını Ziyan Etme",
            titleEn = "Do Not Waste Your Time in Loss",
            titleAr = "لا تضيّع عمرك في الخسران",
            arabicText = "وَالْعَصْرِ * إِنَّ الْإِنسَانَ لَفِي خُسْرٍ * إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
            turkishMeal = "Asra (zamana) yemin olsun ki insan gerçekten ziyan içindedir. Ancak iman edip salih amel işleyenler, birbirine hakkı ve sabrı tavsiye edenler müstesna.",
            englishMeal = "By time, indeed mankind is in loss, except for those who have believed and done righteous deeds and advised each other to truth and patience.",
            arabicMeaning = "يقسم الله بالزمن ليبين أن عمر الإنسان رأس ماله، ولا ينجو من الخسران إلا من استثمر وقته في الإيمان والعمل النافع.",
            source = "Asr Suresi, 1-3",
            sourceEn = "Surah Al-Asr, 103:1-3",
            sourceAr = "سورة العصر: 1-3",
            hopeMessageTr = "Kısa videolarda akıp giden her dakika ömründen eksiliyor; vaktini faydalı işlere çevir.",
            hopeMessageEn = "Every minute lost to endless feeds slips away from your life; invest your time in what benefits you.",
            hopeMessageAr = "كل دقيقة تضيع في المقاطع القصيرة والبث الفارغ تنقص من عمرك؛ استثمر وقتك فيما ينفعك."
        ),
        SpiritualReminder(
            titleTr = "Boş Kalınca Hayra Yönel",
            titleEn = "When Free, Strive for Good",
            titleAr = "فإذا فرغت فانصب",
            arabicText = "فَإِذَا فَرَغْتَ فَانصَبْ * وَإِلَىٰ رَبِّكَ فَارْغَب",
            turkishMeal = "Öyleyse bir işi bitirince (boş kalınca) hemen başka bir hayırlı işe koyul ve yalnızca Rabbine yönel.",
            englishMeal = "So when you have finished your duties, then stand up for worship and effort, and to your Lord direct your longing.",
            arabicMeaning = "إرشاد إلهي لاستثمار أوقات الفراغ في الجد والعبادة والعمل المثمر بدلاً من اللهو والضياع.",
            source = "İnşirâh Suresi, 7-8",
            sourceEn = "Surah Ash-Sharh, 94:7-8",
            sourceAr = "سورة الشرح: 7-8",
            hopeMessageTr = "Can sıkıntısını sonsuz kaydırmayla değil; seni geliştiren, dinlendiren gerçek bir meşguliyetle doldur.",
            hopeMessageEn = "Fill boredom with real growth and peaceful purpose, not mindless scrolling.",
            hopeMessageAr = "املأ وقت فراغك بما يرفعك ويقويك، لا بالتصفح اللاواعي."
        ),
        SpiritualReminder(
            titleTr = "Aldanılan İki Büyük Nimet",
            titleEn = "Two Blessings Many People Neglect",
            titleAr = "نعمتان مغبون فيهما كثير من الناس",
            arabicText = "نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ: الصِّحَّةُ وَالْفَرَاغُ",
            turkishMeal = "İki nimet vardır ki insanların çoğu bunların kıymetini bilmeyip aldanmıştır: Sağlık ve boş vakit.",
            englishMeal = "There are two blessings which many people lose: health and free time.",
            arabicMeaning = "تنبيه نبوي على أن الصحة والفراغ نعمة عظيمة يغفل عنها الكثير حتى تضيع دون فائدة.",
            source = "Hadis-i Şerif (Buhârî, Rikâk 1)",
            sourceEn = "Hadith (Al-Bukhari)",
            sourceAr = "حديث شريف (صحيح البخاري)",
            hopeMessageTr = "Sağlığın ve boş vaktin varken bunları kalbini yoran ekranlara kaptırma.",
            hopeMessageEn = "While you still have health and free time, do not trade them for exhausting feeds.",
            hopeMessageAr = "اغتنم صحتك وفراغك قبل أن تسرقهما الشاشات دون فائدة."
        ),
        SpiritualReminder(
            titleTr = "Ömrün ve Gençliğin Hesabı",
            titleEn = "Asked About Your Life and Youth",
            titleAr = "السؤال عن العمر والشباب",
            arabicText = "لَا تَزُولُ قَدَمَا عَبْدٍ يَوْمَ الْقِيَامَةِ حَتَّى يُسْأَلَ عَنْ عُمُرِهِ فِيمَا أَفْنَاهُ، وَعَنْ شَبَابِهِ فِيمَا أَبْلَاهُ",
            turkishMeal = "Kıyamet günü kul; ömrünü nerede tükettiğinden ve gençliğini nerede yıprattığından hesaba çekilmedikçe ayakları yerden ayrılmaz.",
            englishMeal = "The feet of a servant will not move on the Day of Resurrection until he is asked about his life—how he spent it—and about his youth—how he used it.",
            arabicMeaning = "تذكير بمسؤولية الإنسان عن سنوات شبابه وعمره يوم القيامة فيمَ قضاها.",
            source = "Hadis-i Şerif (Tirmizî, Kıyâmet 1)",
            sourceEn = "Hadith (At-Tirmidhi)",
            sourceAr = "حديث شريف (سنن الترمذي)",
            hopeMessageTr = "Gençliğin en kıymetli sermayen. Bugünü yarın gururla hatırlayacağın şekilde yaşa.",
            hopeMessageEn = "Your youth is your greatest capital. Spend today in a way you will be proud of tomorrow.",
            hopeMessageAr = "شبابك أغلى ما تملك؛ عش يومك بما يسرك أن تلقى الله به غداً."
        ),
        SpiritualReminder(
            titleTr = "Faydasız Olanı Terk Etmek",
            titleEn = "Leaving What Does Not Benefit You",
            titleAr = "ترك ما لا يعني",
            arabicText = "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ",
            turkishMeal = "Kişinin Müslümanlığının güzelliğinden biri de kendisine faydası olmayan boş şeyleri terk etmesidir.",
            englishMeal = "Part of the perfection of a person's Islam is leaving alone that which does not concern or benefit him.",
            arabicMeaning = "من علامات كمال الإيمان ورقي العقل ترك الفضول والمحتوى الذي لا ينفع في دين ولا دنيا.",
            source = "Hadis-i Şerif (Tirmizî & İbn Mâce)",
            sourceEn = "Hadith (At-Tirmidhi & Ibn Majah)",
            sourceAr = "حديث شريف (الترمذي وابن ماجه)",
            hopeMessageTr = "Sana dünya ve ahiretçe fayda vermeyen akışı kapatıp zihnini berrak tut.",
            hopeMessageAr = "أغلق ما لا ينفعك في دينك ولا دنياك، وحافظ على صفاء ذهنك ووقتك.",
            hopeMessageEn = "Close streams that add no value to your faith or life, and keep your mind clear."
        )
    )

    fun getReminder(category: ReminderCategory, index: Int): SpiritualReminder {
        val list = when (category) {
            ReminderCategory.ADULT_AND_GAZE -> ADULT_REMINDERS
            ReminderCategory.SHORT_FORM_TIME -> TIME_REMINDERS
        }
        val safeIndex = ((index % list.size) + list.size) % list.size
        return list[safeIndex]
    }
}
