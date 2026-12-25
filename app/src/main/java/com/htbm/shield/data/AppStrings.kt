package com.htbm.shield.data

import androidx.compose.runtime.staticCompositionLocalOf
import com.htbm.shield.accessibility.ShortFormTarget
import java.util.Locale

/**
 * Supported display languages for HTBM Shield.
 */
enum class AppLanguage(val code: String, val pillLabel: String) {
    SYSTEM("system", "Oto"),
    TR("tr", "TR"),
    EN("en", "EN"),
    AR("ar", "عربي");

    fun pillLabelFor(langCode: String): String = when (this) {
        SYSTEM -> when (langCode) {
            "ar" -> "تلقائي"
            "en" -> "Auto"
            else -> "Oto"
        }
        else -> pillLabel
    }

    fun resolveCode(systemLanguage: String = Locale.getDefault().language): String {
        return when (this) {
            SYSTEM -> when (systemLanguage.lowercase(Locale.ROOT)) {
                "tr" -> "tr"
                "ar" -> "ar"
                else -> "en"
            }
            TR -> "tr"
            EN -> "en"
            AR -> "ar"
        }
    }

    fun isRtl(systemLanguage: String = Locale.getDefault().language): Boolean {
        return resolveCode(systemLanguage) == "ar"
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings.TR }

data class LocalizedHelp(
    val title: String,
    val body: String
)

/**
 * Localized (!) explanation dialogs across all sections (TR / EN / AR).
 */
enum class HelpTopic(
    private val trTitle: String,
    private val trBody: String,
    private val enTitle: String,
    private val enBody: String,
    private val arTitle: String,
    private val arBody: String
) {
    OVERVIEW(
        trTitle = "Koruma Katmanları & Özet",
        trBody = "HTBM 3 temel katmanla çalışır: (1) Erişilebilirlik ile Reels/Shorts/yayın ve Ayarlar kilidi, (2) Yerel VPN ile +18 ve güvenli arama DNS filtresi, (3) Cihaz Yöneticisi ile kaldırma koruması. Üstteki rozet kaç katmanın aktif olduğunu gösterir.",
        enTitle = "Protection Layers & Overview",
        enBody = "HTBM works through 3 layers: (1) Accessibility for Reels/Shorts, streams, and Settings lock, (2) Local VPN for +18 & SafeSearch DNS filtering, and (3) Device Admin anti-uninstall protection. The top badge shows how many layers are active.",
        arTitle = "طبقات الحماية والملخص",
        arBody = "يعمل HTBM عبر 3 طبقات: (1) إمكانية الوصول لحظر الريلز والشورتس وقفل الإعدادات، (2) VPN محلي لتصفية +18 والبحث الآمن، (3) مشرف الجهاز لمنع الحذف. الشارة العلوية توضح عدد الطبقات النشطة."
    ),
    CLEAN_STREAK(
        trTitle = "Temiz Yolculuk & Farkındalık Notu",
        trBody = "Kaç gündür temiz kaldığını, engellenen tuzaklardan kazandığın tahmini vakti ve zorlandığın tetikleyicileri (can sıkıntısı, stres vb.) yalnızca cihaz içinde takip eder; hiçbir yere göndermez.",
        enTitle = "Clean Journey & Trigger Notes",
        enBody = "Tracks your clean streak, estimated time saved from blocked traps, and personal urge triggers strictly on your device—nothing leaves your phone.",
        arTitle = "رحلة النقاء وملاحظات المحفزات",
        arBody = "يتتبع أيام نقائك والوقت المحفوظ ومحفزات الضعف (كالملل أو التوتر) على جهازك فقط دون إرسال أي بيانات."
    ),
    CALM_BREAK(
        trTitle = "Sakinleşme Molası & Nefes",
        trBody = "Anlık dürtü geldiğinde 5/10/15 dakikalık sakinleşme molası başlatır; mola bitene kadar sosyal medya ve tarayıcıları duraklatıp 4-4-6 nefes rehberi açar.",
        enTitle = "Calm Break & Breathing",
        enBody = "Pauses high-risk apps and browsers for 5/10/15 minutes when a sudden urge hits, and guides you through a 4-4-6 breathing exercise until the wave passes.",
        arTitle = "استراحة الهدوء والتنفس",
        arBody = "يُوقف التطبيقات المشتتة والمتصفحات لمدة 5 أو 10 أو 15 دقيقة عند لحظات الضعف مع تمرين تنفس 4-4-6 حتى تهدأ موجة الرغبة."
    ),
    CONTENT_SHIELDS(
        trTitle = "İçerik Kalkanları Nasıl Çalışır?",
        trBody = "• Reels & Shorts: DM ve uzun videoları açık bırakıp sadece dikey kısa video akışlarını keser.\n• Canlı Yayın: Kick, Twitch, Bigo vb. site ve uygulamaları engeller.\n• Play Store Kilidi: Yeni uygulama/oyun indirmeyi ve sildiğin oyunları geri yüklemeyi durdurur.\n• +18 DNS & SafeSearch: +18 siteleri, +18 aramaları ve proxy tarayıcıları (Yandex, Opera Mini, Tor vb.) engeller.\n• Ayarlar Kalkanı: Ayarlar normal açılır, yalnızca HTBM'yi kapatma veya kaldırma engellenir.",
        enTitle = "How Content Shields Work",
        enBody = "• Reels & Shorts: Keeps DMs and long videos working while blocking vertical short feeds.\n• Live Streams: Blocks Kick, Twitch, Bigo, etc.\n• Play Store Lock: Blocks new installs and re-downloading deleted addictive games.\n• +18 DNS & SafeSearch: Filters +18 domains, explicit searches, and bypass browsers (Yandex, Opera Mini, Tor).\n• Settings Guard: Settings opens normally; only stopping or uninstalling HTBM is blocked while locked.",
        arTitle = "كيف تعمل دروع المحتوى؟",
        arBody = "• الريلز والشورتس: يغلق المقاطع القصيرة مع إبقاء الرسائل والفيديوهات الطويلة.\n• البث المباشر: يحظر Kick وTwitch وغيرها.\n• قفل المتجر: يمنع تنزيل الألعاب/التطبيقات الجديدة أو إعادة تحميل الألعاب المحذوفة.\n• درع +18 والبحث الآمن: يصفي المواقع والبحث الحساس والمتصفحات البديلة.\n• حماية الإعدادات: تُفتح الإعدادات بشكل طبيعي، ويُمنع فقط إيقاف أو حذف HTBM."
    ),
    BANNED_LISTS(
        trTitle = "Özel Yasaklı Listeler & Tek Tık Paylaşım",
        trBody = "Bağımlı olduğun YouTube kanallarını, oyun/uygulamaları ve siteleri ekleyebilirsin. Şahit Kilidi aktifken yeni yasak her zaman eklenebilir ama kilit açılmadan silinemez. Ayrıca 'Paylaş > HTBM ile Yasakla' ile tek dokunuşta ekleyebilirsin.",
        enTitle = "Custom Banned Lists & Quick Share",
        enBody = "Add addictive YouTube channels, games/apps, or websites. While Witness Lock is active, new bans can always be added, never removed. You can also use Android's 'Share > Block with HTBM'.",
        arTitle = "قوائم الحظر الخاصة والمشاركة السريعة",
        arBody = "أضف أي قناة يوتيوب أو لعبة أو موقع يضيع وقتك. أثناء القفل يمكنك دائماً إضافة حظر جديد ولا يمكن حذفه. يمكنك أيضاً استخدام قائمة 'مشاركة > حظر عبر HTBM'."
    ),
    BEDTIME_LOCK(
        trTitle = "Gece Dinlenme Kilidi",
        trBody = "Seçtiğin uyku saatleri arasında (ör. 23:00–06:00) sosyal medya ve tarayıcıları otomatik duraklatarak geç saatlerdeki zafiyeti önler.",
        enTitle = "Bedtime Rest Lock",
        enBody = "Automatically pauses social media and browsers during your chosen night hours (e.g. 23:00–06:00) to prevent late-night slips.",
        arTitle = "قفل النوم الليلي",
        arBody = "يُوقف تطبيقات التواصل والمتصفحات تلقائياً خلال ساعات الليل المحددة لمنع السهر والانتكاس."
    ),
    PERMISSIONS(
        trTitle = "Temel İzinler & Özel DNS",
        trBody = "• Erişilebilirlik: Reels/Shorts, yasaklı kanal/oyun ve Ayarlar koruması için şarttır (şifre veya mesaj okumaz).\n• Yerel VPN: Dış sunucu kullanmaz, sadece DNS ile +18 siteleri keser. Ayarlar > Özel DNS varsa 'Kapalı' yapın.\n• Bildirim & Pil Muafiyeti: Sistemin servisi kapatmaması ve gizli ikonda açabilmen için gereklidir.",
        enTitle = "Core Permissions & Private DNS",
        enBody = "• Accessibility: Needed for Reels/Shorts, banned channels/apps, and Settings guard (never reads passwords or messages).\n• Local VPN: No external server—filters DNS on-device. Turn Private DNS Off in Android Network Settings if prompted.\n• Notifications & Battery: Keeps the shield alive and reachable when the app icon is hidden.",
        arTitle = "الأذونات الأساسية وDNS الخاص",
        arBody = "• إمكانية الوصول: مطلوبة لحظر الريلز والألعاب وحماية الإعدادات (لا تقرأ الرسائل أو كلمات المرور).\n• VPN محلي: يعمل محلياً دون خادم خارجي. أوقف إعداد DNS الخاص في الشبكة إن طُلب ذلك.\n• الإشعارات والبطارية: تمنع النظام من إغلاق الدرع وتسمح بفتحه عند إخفاء الأيقونة."
    ),
    MOTIVATION(
        trTitle = "Kişisel Motivasyon Sözü & 5× Ceza",
        trBody = "1 saatte 3 kez +18 girişimi olursa tarayıcılar 1 saat kilitlenir. Aynı gün 2. kez 1 saatlik kilit tetiklenirse, yazdığın bu sözü kopyala-yapıştır yapmadan klavyeden 5 kez yazmadan tarayıcılar açılmaz.",
        enTitle = "Personal Pledge & 5× Penalty",
        enBody = "3 +18 attempts within 1 hour lock browsers for 1 hour. Triggering two 1-hour locks on the same day forces you to type this pledge 5 times without copy-paste before browsers reopen.",
        arTitle = "عبارة التحفيز وعقوبة الكتابة 5 مرات",
        arBody = "عند رصد 3 محاولات +18 خلال ساعة يُقفل المتصفح ساعة كاملة، وإذا تكرر القفل مرتين في يوم واحد يجب كتابة هذه العبارة 5 مرات يدوياً دون نسخ ولصق."
    ),
    PERMANENT_LOCK(
        trTitle = "Kalıcı Kalkan Kilidi (Şifre veya Süreyle Açılmaz!)",
        trBody = "Kalıcı Kilit aktifleştirildiğinde kalkanları kapatma, listeden silme, zamanlayıcı ve Şahit PIN gibi geri dönüş yolları tamamen kapalıdır. Yeni yasaklı kanal/oyun/site her zaman eklenebilir; kilit ise uygulama içinden bir daha kapatılamaz.",
        enTitle = "Permanent Shield Lock (No PIN or Timer Unlock!)",
        enBody = "Once activated, there is NO timer, NO PIN, and NO button inside the app to turn shields off or delete banned items. New bans can still always be added, while protection remains permanently locked.",
        arTitle = "قفل الدرع الدائم (لا يُفتح برمز أو مؤقت!)",
        arBody = "بعد تفعيل القفل الدائم، لا يوجد أي رمز أو مؤقت أو زر داخل التطبيق لإيقاف الدروع أو حذف المحظورات. يمكنك دائماً إضافة حظر جديد بينما تبقى الحماية مقفلة بشكل دائم."
    ),
    TAMPER_PROOF(
        trTitle = "Silinemezlik & İkon Gizleme",
        trBody = "• İkon Gizleme: Uygulama çekmecesinden gizlendiğinde bile Hızlı Ayarlar (Quick Settings) kutucuğundan, kalıcı VPN bildiriminden veya 'Paylaş > HTBM ile Yasakla' menüsünden açılır.\n• Cihaz Yöneticisi / Device Owner: Normal kurulumda Cihaz Yöneticisi + Erişilebilirlik korur; bilgisayardan ADB ile Device Owner verilirse sistem seviyesinde Kaldır butonu tamamen kilitlenir.",
        enTitle = "Anti-Uninstall & Hidden Icon",
        enBody = "• Hide Icon: Even when hidden from the launcher, reopen HTBM from the Quick Settings tile, VPN notification, or 'Share > Block with HTBM'.\n• Device Admin / Device Owner: Device Admin + Accessibility Guard protect standard installs; optional PC ADB Device Owner locks the OS Uninstall button completely.",
        arTitle = "منع الحذف وإخفاء الأيقونة",
        arBody = "• إخفاء الأيقونة: حتى عند إخفاء الأيقونة يمكنك فتح HTBM من مربع الإعدادات السريعة أو إشعار VPN أو قائمة المشاركة.\n• مشرف الجهاز / Device Owner: يحمي التثبيت العادي، وعند تفعيل Device Owner عبر الكمبيوتر يُقفل زر الحذف على مستوى النظام بالكامل."
    );

    fun resolve(langCode: String): LocalizedHelp = when (langCode) {
        "ar" -> LocalizedHelp(arTitle, arBody)
        "en" -> LocalizedHelp(enTitle, enBody)
        else -> LocalizedHelp(trTitle, trBody)
    }
}

/**
 * Complete UI and service localization bundle for Turkish, English, and Arabic.
 */
data class AppStrings(
    val langCode: String,
    val appSubtitle: String,
    val tabHome: String,
    val tabShields: String,
    val tabLock: String,
    val fullProtectionPill: String,
    val layersOpenFmt: String,
    val setupPendingPill: String,
    val languageCardTitle: String,
    val settingsLockedToast: String,
    // Overview & Stats
    val todaySummaryTitle: String,
    val btnGuide: String,
    val btnFeedback: String,
    val btnConfigure: String,
    val statReelsShorts: String,
    val statAdultShield: String,
    val statUninstallLock: String,
    val stateLocked: String,
    val stateOpen: String,
    val btnAdultReminders: String,
    val btnTimeReminders: String,
    // Wellness & Panic & Bedtime
    val cleanJourneyLabel: String,
    val daySuffixFmt: String,
    val savedTimeLabel: String,
    val trapsStoppedFmt: String,
    val btnTakeNote: String,
    val awarenessNotesFmt: String,
    val triggerDialogTitle: String,
    val triggerDialogDesc: String,
    val triggerResetCheck: String,
    val btnSave: String,
    val btnCancel: String,
    val btnClose: String,
    val panicActiveTitleFmt: String,
    val panicIdleTitle: String,
    val panicActiveDesc: String,
    val panicIdleDesc: String,
    val minuteShort: String,
    val startPanicFmt: String,
    val openBreathingBtn: String,
    val breathingTitle: String,
    val remainingBreakFmt: String,
    val breathInhale: String,
    val breathHold: String,
    val breathExhale: String,
    val breathingAdvice: String,
    val btnFeelingBetter: String,
    val bedtimeTitleFmt: String,
    val bedtimeInsideNow: String,
    val bedtimeIdleDesc: String,
    // Shields tab
    val shieldsLockedTitle: String,
    val shieldsTitle: String,
    val reelsToggleTitle: String,
    val reelsToggleDesc: String,
    val chipIgReels: String,
    val chipIgExplore: String,
    val chipYtShorts: String,
    val chipTiktok: String,
    val chipBrowser: String,
    val streamingToggleTitle: String,
    val streamingToggleDesc: String,
    val playStoreToggleTitle: String,
    val playStoreToggleDesc: String,
    val adultToggleTitle: String,
    val adultToggleDesc: String,
    val chipForceSafeSearch: String,
    val chipNsfwSearch: String,
    val chipAltBrowsers: String,
    val grayscaleTitle: String,
    val grayscaleReadyDesc: String,
    val grayscaleNeedsAdbDesc: String,
    val settingsGuardTitle: String,
    val settingsGuardDesc: String,
    // Custom blocklists
    val bannedChannelsTitleFmt: String,
    val bannedChannelsDesc: String,
    val bannedChannelsHint: String,
    val bannedChannelsEmpty: String,
    val lockDeleteBlockedNote: String,
    val btnBan: String,
    val bannedAppsTitleFmt: String,
    val btnPickInstalled: String,
    val bannedAppsDesc: String,
    val bannedAppsHint: String,
    val btnAdd: String,
    val bannedDomainsTitleFmt: String,
    val bannedDomainsDesc: String,
    val bannedDomainsHint: String,
    val pickerTitle: String,
    val pickerSearchHint: String,
    val pickerBanned: String,
    // Lock & Setup tab
    val permissionsTitle: String,
    val btnSecurityFeedback: String,
    val permAccessibility: String,
    val permVpn: String,
    val permNotifications: String,
    val permBattery: String,
    val btnOpenSettings: String,
    val btnStart: String,
    val btnGrant: String,
    val stateActive: String,
    val stateSetupNeeded: String,
    val stateReady: String,
    val privateDnsWarningFmt: String,
    val privateDnsAdvice: String,
    val btnOpenNetworkSettings: String,
    val motivationTitleLocked: String,
    val motivationTitle: String,
    val motivationDesc: String,
    val motivationLabel: String,
    val btnSaveMotivation: String,
    val strictLockActiveTitle: String,
    val strictLockTitle: String,
    val permanentLockWarnNote: String,
    val btnActivateLock: String,
    val btnReleaseMaintenance: String,
    val lockProtectedNote: String,
    val confirmLockDialogTitle: String,
    val confirmLockDialogDesc: String,
    val btnConfirmLockForever: String,
    val deviceOwnerTitle: String,
    val hideLauncherTitle: String,
    val hideLauncherDesc: String,
    val deviceOwnerActiveDesc: String,
    val deviceOwnerInactiveDesc: String,
    val btnSyncPolicies: String,
    val btnEnableAdmin: String,
    // Penalty banner & Intervention screen
    val penaltyMandatoryTitleFmt: String,
    val penaltyTimedTitleFmt: String,
    val penaltyMandatoryDesc: String,
    val penaltyTimedDesc: String,
    val btnOpen5xChallenge: String,
    val btnOpenReminder: String,
    val interventionAdultBadge: String,
    val interventionTimeBadge: String,
    val stoppedLabelFmt: String,
    val sourceLabelFmt: String,
    val nextReminderBtnFmt: String,
    val hopeAndHereafterTitle: String,
    val mandatoryTaskTitleFmt: String,
    val mandatoryTaskDesc: String,
    val pasteDisabledMsg: String,
    val writeMotivationHint: String,
    val confirmRepetitionBtnFmt: String,
    val browserLocked1hTitle: String,
    val browserLocked1hDescFmt: String,
    val recentAttemptsNoteFmt: String,
    val btnRepentedBack: String,
    // ShareBanActivity
    val shareBanTitle: String,
    val shareBanDesc: String,
    val shareBanHint: String,
    val btnBanAsApp: String,
    val btnBanAsChannel: String,
    val btnBanAsDomain: String,
    // Service notifications & overlays
    val vpnChannelName: String,
    val vpnNotifTitle: String,
    val vpnNotifBody: String,
    val overlayFocusTitle: String,
    val overlayFocusBodyFmt: String,
    val overlayAdultTitle: String,
    val overlayAdultBody: String,
    val overlayChannelTitle: String,
    val overlayChannelBodyFmt: String,
    val overlayPlayStoreTitle: String,
    val overlayPlayStoreBody: String,
    val overlayBannedAppTitle: String,
    val overlayBannedAppStoreBodyFmt: String,
    val overlayBannedAppLaunchBodyFmt: String,
    val overlayAltBrowserTitle: String,
    val overlayAltBrowserBody: String,
    val overlayStreamingTitle: String,
    val overlayStreamingBody: String,
    val overlayCustomSiteTitle: String,
    val overlayCustomSiteBodyFmt: String,
    val overlayPanicTitle: String,
    val overlayPanicBodyFmt: String,
    val overlayBedtimeTitle: String,
    val overlayBedtimeBodyFmt: String
) {
    fun shortFormLabel(target: ShortFormTarget): String = when (langCode) {
        "ar" -> when (target) {
            ShortFormTarget.INSTAGRAM_REELS -> "ريلز إنستغرام"
            ShortFormTarget.INSTAGRAM_EXPLORE -> "استكشاف إنستغرام"
            ShortFormTarget.YOUTUBE_SHORTS -> "شورتس يوتيوب"
            ShortFormTarget.TIKTOK -> "تيك توك"
            ShortFormTarget.BROWSER_SHORT_VIDEO -> "فيديو قصير بالمتصفح"
            ShortFormTarget.STREAMING_SITE -> "موقع بث مباشر"
        }
        "en" -> when (target) {
            ShortFormTarget.INSTAGRAM_REELS -> "Instagram Reels"
            ShortFormTarget.INSTAGRAM_EXPLORE -> "Instagram Explore"
            ShortFormTarget.YOUTUBE_SHORTS -> "YouTube Shorts"
            ShortFormTarget.TIKTOK -> "TikTok"
            ShortFormTarget.BROWSER_SHORT_VIDEO -> "Browser Short Video"
            ShortFormTarget.STREAMING_SITE -> "Live Streaming Site"
        }
        else -> target.labelTr
    }

    fun triggerLabel(trigger: UrgeTrigger): String = when (langCode) {
        "ar" -> when (trigger) {
            UrgeTrigger.STRESS -> "توتر / قلق"
            UrgeTrigger.BOREDOM -> "ملل"
            UrgeTrigger.LONELINESS -> "وحدة"
            UrgeTrigger.LATE_NIGHT -> "سهر متأخر"
        }
        "en" -> when (trigger) {
            UrgeTrigger.STRESS -> "Stress / Anxiety"
            UrgeTrigger.BOREDOM -> "Boredom"
            UrgeTrigger.LONELINESS -> "Loneliness"
            UrgeTrigger.LATE_NIGHT -> "Late Night"
        }
        else -> trigger.labelTr
    }

    fun milestoneTitle(cleanDays: Int): String = when (langCode) {
        "ar" -> when {
            cleanDays >= 90 -> "90+ يوم: حرية كاملة وحياة جديدة"
            cleanDays >= 30 -> "30+ يوم: صفاء الذهن والقلب"
            cleanDays >= 21 -> "21+ يوم: عادة جديدة راسخة"
            cleanDays >= 7 -> "7+ أيام: الدوبامين يستعيد توازنه"
            cleanDays >= 3 -> "3+ أيام: تجاوزت الموجة الأولى"
            cleanDays >= 1 -> "1+ يوم: بداية قوية"
            else -> "اليوم الأول: خطوة العزيمة"
        }
        "en" -> when {
            cleanDays >= 90 -> "90+ Days: Full Freedom & New Life"
            cleanDays >= 30 -> "30+ Days: Clarity of Mind"
            cleanDays >= 21 -> "21+ Days: New Habit Built"
            cleanDays >= 7 -> "7+ Days: Dopamine Rebalancing"
            cleanDays >= 3 -> "3+ Days: Passed the First Wave"
            cleanDays >= 1 -> "1+ Day: Strong Start"
            else -> "Day 0: Step of Resolve"
        }
        else -> WellnessTracker.milestoneTitle(cleanDays)
    }

    fun formatSavedTime(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return when (langCode) {
            "ar" -> if (hours > 0) "$hours س $mins د" else "$mins د"
            "en" -> if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
            else -> WellnessTracker.formatSavedTime(totalMinutes)
        }
    }

    fun formatDuration(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return when (langCode) {
            "ar" -> if (hours > 0L) "%02d س %02d د %02d ث".format(hours, minutes, seconds) else "%02d د %02d ث".format(minutes, seconds)
            "en" -> if (hours > 0L) "%02dh %02dm %02ds".format(hours, minutes, seconds) else "%02dm %02ds".format(minutes, seconds)
            else -> LockPolicyEngine.formatDuration(millis)
        }
    }

    companion object {
        fun forCode(code: String): AppStrings = when (code) {
            "en" -> EN
            "ar" -> AR
            else -> TR
        }

        val TR = AppStrings(
            langCode = "tr",
            appSubtitle = "Odak ve Özgürlük Alanın",
            tabHome = "Özet",
            tabShields = "Kalkanlar",
            tabLock = "Kilit & Kurulum",
            fullProtectionPill = "Tam Koruma",
            layersOpenFmt = "%d/3 Katman Açık",
            setupPendingPill = "Kurulum Bekliyor",
            languageCardTitle = "Dil / Language / اللغة",
            settingsLockedToast = "HTBM kalıcı olarak kilitli: Korumayı ve Erişilebilirliği kapatamazsın.",
            todaySummaryTitle = "Bugünkü Kalkan Özeti",
            btnGuide = "Rehber",
            btnFeedback = "Geri Bildirim",
            btnConfigure = "Ayarla",
            statReelsShorts = "Reels / Shorts",
            statAdultShield = "+18 Kalkan",
            statUninstallLock = "Silme Kilidi",
            stateLocked = "Kilitli",
            stateOpen = "Açık",
            btnAdultReminders = "İffet & Tövbe (7)",
            btnTimeReminders = "Zaman Hadisleri (5)",
            cleanJourneyLabel = "Temiz Yolculuk",
            daySuffixFmt = "%d. Gün",
            savedTimeLabel = "kazanılan vakit",
            trapsStoppedFmt = "Kesilen tuzak: %d",
            btnTakeNote = "Not Al",
            awarenessNotesFmt = "Farkındalık notların: %s",
            triggerDialogTitle = "Dürtü Farkındalık Notu",
            triggerDialogDesc = "Kendini suçlamadan tetikleyiciyi işaretle; en zayıf anlarını tanımak seni güçlendirir.",
            triggerResetCheck = "Nüks oldu, temiz gün serisini bugünden başlat",
            btnSave = "Kaydet",
            btnCancel = "Vazgeç",
            btnClose = "Kapat",
            panicActiveTitleFmt = "Sakinleşme Molası Aktif • %s",
            panicIdleTitle = "Zorlandığın Anlar İçin Destek",
            panicActiveDesc = "Dürtü dalgası geçene kadar dikkat dağıtıcı uygulamalar dinlenmeye alındı. Derin bir nefes al.",
            panicIdleDesc = "Anlık bir dürtü geldiyse kendine kısa bir mola ver. Uygulamaları geçici kilitleyip nefesine odaklan.",
            minuteShort = "dk",
            startPanicFmt = "%d Dk Sakinleşme Molası Başlat",
            openBreathingBtn = "Nefes Egzersizini Aç",
            breathingTitle = "Nefes ve Sakinleşme",
            remainingBreakFmt = "Kalan mola: %s",
            breathInhale = "Nefes Al (4 sn)",
            breathHold = "Tut (4 sn)",
            breathExhale = "Yavaşça Ver (6 sn)",
            breathingAdvice = "Dürtü geçici bir dalgadır. Bir bardak su iç, yerinden kalk veya sevdiğin birine mesaj at.",
            btnFeelingBetter = "Daha İyiyim",
            bedtimeTitleFmt = "Gece Dinlenme Kilidi (%s)",
            bedtimeInsideNow = "Şu an dinlenme saatindesin, dikkat dağıtıcılar kapalı.",
            bedtimeIdleDesc = "Gece geç saatlerde sosyal medya ve tarayıcıları otomatik dinlendirir.",
            shieldsLockedTitle = "İçerik Kalkanları (Kilitli)",
            shieldsTitle = "İçerik Kalkanları",
            reelsToggleTitle = "Reels & Shorts Cerrahi Engeli",
            reelsToggleDesc = "DM ve uzun videolar açık kalır, dikey akışlar durdurulur",
            chipIgReels = "IG Reels",
            chipIgExplore = "IG Keşfet",
            chipYtShorts = "YT Shorts",
            chipTiktok = "TikTok",
            chipBrowser = "Tarayıcı",
            streamingToggleTitle = "Canlı Yayın & Boş Vakit Siteleri",
            streamingToggleDesc = "Kick, Twitch, Bigo, Trovo, Nimo ve DLive uygulama/sitelerini kapatır",
            playStoreToggleTitle = "Play Store & APK İndirme Kilidi",
            playStoreToggleDesc = "Yeni oyun/uygulama indirmeyi ve silinen bağımlılık oyunlarını geri yüklemeyi durdurur",
            adultToggleTitle = "+18 DNS & Güvenli Arama",
            adultToggleDesc = "Tarayıcı ve uygulamalarda +18 alan adlarını filtreler",
            chipForceSafeSearch = "SafeSearch Zorla",
            chipNsfwSearch = "+18 Arama Kalkanı",
            chipAltBrowsers = "Alternatif Tarayıcılar",
            grayscaleTitle = "Sosyal Medyada Gri Ekran (Odak)",
            grayscaleReadyDesc = "Instagram, YouTube, X ve Reddit açılınca ekran siyah-beyaza döner",
            grayscaleNeedsAdbDesc = "Tek seferlik ADB izni ile açılır (dopamini azaltır)",
            settingsGuardTitle = "Ayarlar Kurcalama Kalkanı",
            settingsGuardDesc = "Kilit aktifken servislerin kapatılmasını engeller",
            bannedChannelsTitleFmt = "Yasaklı Kanallar & Hesaplar (%d)",
            bannedChannelsDesc = "Bağımlı olduğun YouTube kanalı, Instagram hesabı veya yayıncıyı ekle; açıldığı an kesilir. Katı kilit aktifken yeni yasak ekleyebilirsin ama silemezsin.",
            bannedChannelsHint = "Kanal adı, @hesap veya link",
            bannedChannelsEmpty = "Henüz yasaklı kanal yok. Örnek: @kanaladi, kick.com/yayinci",
            lockDeleteBlockedNote = "Katı kilit aktif olduğu için listeden silme kilitlidir.",
            btnBan = "Yasakla",
            bannedAppsTitleFmt = "Yasaklı Oyun & Uygulamalar (%d)",
            btnPickInstalled = "Yüklüden Seç",
            bannedAppsDesc = "Sildiğin bir oyunu tekrar indirmemek için adını buraya yaz veya yüklü uygulamalardan seç. Kilitliyken eklenir, silinmez.",
            bannedAppsHint = "Oyun veya uygulama adı (ör. PUBG)",
            btnAdd = "Ekle",
            bannedDomainsTitleFmt = "Yasaklı Özel Siteler (%d)",
            bannedDomainsDesc = "Vaktini alan herhangi bir site adresini ekle; hem VPN hem tarayıcıda kesilir. Kilitliyken eklenir, silinmez.",
            bannedDomainsHint = "Site adresi (ör. ornek.com)",
            pickerTitle = "Yüklü Uygulama / Oyun Seç",
            pickerSearchHint = "Uygulama veya oyun ara",
            pickerBanned = "Yasaklı",
            permissionsTitle = "Temel İzinler",
            btnSecurityFeedback = "Güvenlik & Görüş",
            permAccessibility = "Erişilebilirlik (Reels/Shorts & Ayarlar)",
            permVpn = "Yerel +18 DNS VPN Kalkanı",
            permNotifications = "Kalıcı Kalkan Bildirimi",
            permBattery = "Arka Plan Pil Muafiyeti",
            btnOpenSettings = "Ayarları Aç",
            btnStart = "Başlat",
            btnGrant = "İzin Ver",
            stateActive = "Aktif",
            stateSetupNeeded = "Kurulum gerekli",
            stateReady = "Hazır",
            privateDnsWarningFmt = "Özel DNS Uyarısı: %s",
            privateDnsAdvice = "Bu ayar +18 VPN filtresini atlayabilir. Ağ ayarlarından Özel DNS'i 'Kapalı' yapın.",
            btnOpenNetworkSettings = "Ağ / Özel DNS Ayarını Aç",
            motivationTitleLocked = "Kişisel Motivasyon Sözüm (Kilitli)",
            motivationTitle = "Kişisel Motivasyon Sözüm",
            motivationDesc = "Günde 2 kez +18 tarayıcı kilidi tetiklenirse, bu sözü 5 kez elinle yazman zorunlu olur.",
            motivationLabel = "Kendine verdiğin söz",
            btnSaveMotivation = "Motivasyon Sözünü Kaydet",
            strictLockActiveTitle = "Kalıcı Kalkan Kilidi: Aktif",
            strictLockTitle = "Kalıcı Kalkan Kilidi",
            permanentLockWarnNote = "Süre veya Şahit PIN yoktur! Önce tüm izinleri (Erişilebilirlik, VPN, Yönetici) aç; aktifleştirdikten sonra kalkanlar uygulama içinden kapatılamaz.",
            btnActivateLock = "Kalıcı Kilidi Aktifleştir",
            btnReleaseMaintenance = "Bakım Modu: Silme Kilidini Kaldır",
            lockProtectedNote = "Kalıcı kilit aktif. Modüller, Ayarlar ve Erişilebilirlik korunuyor; yalnızca yeni yasaklı kanal/oyun/site ekleyebilirsin.",
            confirmLockDialogTitle = "Kalıcı Kilidi Aktifleştir?",
            confirmLockDialogDesc = "Bu kilit kalıcıdır: uygulama içinden bir daha kapatılamaz, zamanlayıcı ve PIN yoktur. Tüm izinleri ve motivasyon sözünü kontrol ettiysen onayla.",
            btnConfirmLockForever = "Evet, Kalıcı Kilitle",
            deviceOwnerTitle = "Silinemez Koruma & Görünürlük",
            hideLauncherTitle = "Ana Ekrandan İkonu Gizle",
            hideLauncherDesc = "Gizliyken Hızlı Ayarlar kutucuğu, VPN bildirimi veya 'Paylaş > HTBM ile Yasakla' ile açılır",
            deviceOwnerActiveDesc = "Device Owner aktif. Uygulama sistem seviyesinde silinemez ve VPN kapatılamaz.",
            deviceOwnerInactiveDesc = "Kaldır butonunun sistem tarafından kilitlenmesi için bilgisayardan tek seferlik ADB scriptini (scripts/setup-device-owner.ps1) çalıştır.",
            btnSyncPolicies = "Politikaları Senkronize Et",
            btnEnableAdmin = "Cihaz Yöneticisini Aç",
            penaltyMandatoryTitleFmt = "Zorunlu Odak Kilidi (%d/5)",
            penaltyTimedTitleFmt = "Tarayıcı Cezası Aktif (%s)",
            penaltyMandatoryDesc = "Aynı gün 2 kez 1 saatlik kilit oluştu. Kendi motivasyon sözünü 5 kez yazmadan tarayıcılar açılmaz.",
            penaltyTimedDesc = "1 saatte 3 kez +18 girişimi nedeniyle tarayıcılar geçici olarak kapatıldı.",
            btnOpen5xChallenge = "5× Yazma Görevini Aç",
            btnOpenReminder = "Hatırlatmayı Aç",
            interventionAdultBadge = "Gözünü, Kalbini ve İffetini Koru",
            interventionTimeBadge = "Vaktini ve Gençliğini Koru",
            stoppedLabelFmt = "Durdurulan: %s",
            sourceLabelFmt = "Kaynak: %s",
            nextReminderBtnFmt = "Sonraki Ayet / Hadis (%d/%d)",
            hopeAndHereafterTitle = "Ümit ve Ahiret Kazancı",
            mandatoryTaskTitleFmt = "Zorunlu Odak Görevi (%d / %d)",
            mandatoryTaskDesc = "Bugün 2 kez 1 saatlik tarayıcı kilidi tetiklendi. Tarayıcıların tekrar açılması için kendi motivasyon sözünü kopyala-yapıştır yapmadan 5 kez yaz:",
            pasteDisabledMsg = "Kopyala-yapıştır devre dışı. Lütfen klavyeden kendin yaz.",
            writeMotivationHint = "Motivasyon sözünü buraya yaz",
            confirmRepetitionBtnFmt = "Onayla (%d/5)",
            browserLocked1hTitle = "Tarayıcı Erişimi 1 Saat Kilitli",
            browserLocked1hDescFmt = "1 saat içinde 3 kez +18 girişimi algılandı. Kalan süre: %s",
            recentAttemptsNoteFmt = "Son 1 saatteki +18 uyarı sayısı: %d / %d (3 olursa tarayıcılar 1 saat kilitlenir)",
            btnRepentedBack = "Tövbe Ettim, Geri Dön",
            shareBanTitle = "HTBM ile Hızlı Yasakla",
            shareBanDesc = "Paylaşılan içeriği tek dokunuşla yasaklı listene ekle (kilit aktifken de ekleme açık):",
            shareBanHint = "Kanal, Uygulama/Oyun veya Site",
            btnBanAsApp = "Oyun / Uygulama Olarak Yasakla",
            btnBanAsChannel = "Kanal / Hesap Olarak Yasakla",
            btnBanAsDomain = "Site / Domain Olarak Yasakla",
            vpnChannelName = "HTBM +18 Kalkan Servisi",
            vpnNotifTitle = "HTBM Kalkan Aktif",
            vpnNotifBody = "Dokunarak kontrol panelini açabilirsin.",
            overlayFocusTitle = "Odak Korundu",
            overlayFocusBodyFmt = "%s akışı nazikçe kapatıldı.\nVaktin senin elinde.",
            overlayAdultTitle = "HTBM +18 & Hassas İçerik Kalkanı",
            overlayAdultBody = "Hassas / +18 içerik engellendi.\nİraden senden yana, devam etme.",
            overlayChannelTitle = "Yasaklı Kanal Durduruldu",
            overlayChannelBodyFmt = "'%s' kanalı öz-kontrol listende. Vaktini koru.",
            overlayPlayStoreTitle = "Play Store İndirme Kilidi",
            overlayPlayStoreBody = "Yeni uygulama veya oyun indirme engellendi.",
            overlayBannedAppTitle = "Yasaklı Oyun / Uygulama",
            overlayBannedAppStoreBodyFmt = "'%s' tekrar indirilemez.",
            overlayBannedAppLaunchBodyFmt = "'%s' öz-kontrol listende kilitli.",
            overlayAltBrowserTitle = "HTBM Tarayıcı Kalkanı",
            overlayAltBrowserBody = "Bypass riski nedeniyle alternatif tarayıcı engellendi.",
            overlayStreamingTitle = "HTBM Boş Yayın Kalkanı",
            overlayStreamingBody = "Kick / Twitch gibi yayın platformları engellendi. Vaktini koru.",
            overlayCustomSiteTitle = "Yasaklı Site Durduruldu",
            overlayCustomSiteBodyFmt = "'%s' özel yasaklı siteler listende.",
            overlayPanicTitle = "HTBM Kriz Kalkanı",
            overlayPanicBodyFmt = "Dürtü dalgası geçene kadar kilitli. Kalan: %s",
            overlayBedtimeTitle = "HTBM Gece Kilidi",
            overlayBedtimeBodyFmt = "Gece kilidi aktif (%s). Dinlenme zamanı."
        )

        val EN = AppStrings(
            langCode = "en",
            appSubtitle = "Your Focus & Freedom Space",
            tabHome = "Overview",
            tabShields = "Shields",
            tabLock = "Lock & Setup",
            fullProtectionPill = "Full Protection",
            layersOpenFmt = "%d/3 Layers Active",
            setupPendingPill = "Setup Needed",
            languageCardTitle = "Language / Dil / اللغة",
            settingsLockedToast = "HTBM is permanently locked: protection and Accessibility cannot be disabled.",
            todaySummaryTitle = "Today's Shield Summary",
            btnGuide = "Guide",
            btnFeedback = "Feedback",
            btnConfigure = "Edit",
            statReelsShorts = "Reels / Shorts",
            statAdultShield = "+18 Shield",
            statUninstallLock = "Uninstall Lock",
            stateLocked = "Locked",
            stateOpen = "Open",
            btnAdultReminders = "Modesty & Hope (7)",
            btnTimeReminders = "Time Hadiths (5)",
            cleanJourneyLabel = "Clean Journey",
            daySuffixFmt = "Day %d",
            savedTimeLabel = "time saved",
            trapsStoppedFmt = "Traps blocked: %d",
            btnTakeNote = "Log Note",
            awarenessNotesFmt = "Trigger log: %s",
            triggerDialogTitle = "Urge Awareness Log",
            triggerDialogDesc = "Tag what triggered the urge without self-judgment; knowing your weak spots makes you stronger.",
            triggerResetCheck = "Relapse occurred, restart clean streak from today",
            btnSave = "Save",
            btnCancel = "Cancel",
            btnClose = "Close",
            panicActiveTitleFmt = "Calm Break Active • %s",
            panicIdleTitle = "Support for Hard Moments",
            panicActiveDesc = "Distracting apps are paused until the urge wave passes. Take a deep breath.",
            panicIdleDesc = "Feeling a sudden urge? Take a short break: pause distracting apps and focus on breathing.",
            minuteShort = "min",
            startPanicFmt = "Start %d Min Calm Break",
            openBreathingBtn = "Open Breathing Guide",
            breathingTitle = "Breathe & Refocus",
            remainingBreakFmt = "Remaining break: %s",
            breathInhale = "Inhale (4s)",
            breathHold = "Hold (4s)",
            breathExhale = "Exhale Slowly (6s)",
            breathingAdvice = "An urge is a temporary wave. Drink a glass of water, stand up, or call a friend.",
            btnFeelingBetter = "I'm Better Now",
            bedtimeTitleFmt = "Bedtime Rest Lock (%s)",
            bedtimeInsideNow = "You are inside your rest window; distracting apps are paused.",
            bedtimeIdleDesc = "Automatically pauses social media and browsers late at night.",
            shieldsLockedTitle = "Content Shields (Locked)",
            shieldsTitle = "Content Shields",
            reelsToggleTitle = "Surgical Reels & Shorts Block",
            reelsToggleDesc = "DMs and long videos stay open; vertical short feeds are stopped",
            chipIgReels = "IG Reels",
            chipIgExplore = "IG Explore",
            chipYtShorts = "YT Shorts",
            chipTiktok = "TikTok",
            chipBrowser = "Browser",
            streamingToggleTitle = "Live Streaming & Time-Waster Sites",
            streamingToggleDesc = "Blocks Kick, Twitch, Bigo, Trovo, Nimo, and DLive apps & websites",
            playStoreToggleTitle = "Play Store & APK Install Lock",
            playStoreToggleDesc = "Blocks installing new apps/games and re-downloading deleted addictive games",
            adultToggleTitle = "+18 DNS & SafeSearch Shield",
            adultToggleDesc = "Filters +18 domains across all browsers and apps",
            chipForceSafeSearch = "Force SafeSearch",
            chipNsfwSearch = "+18 Search Guard",
            chipAltBrowsers = "Alternate Browsers",
            grayscaleTitle = "Grayscale in Social Media",
            grayscaleReadyDesc = "Screen turns monochrome when Instagram, YouTube, X, or Reddit opens",
            grayscaleNeedsAdbDesc = "Requires one-time ADB permission (reduces dopamine pull)",
            settingsGuardTitle = "Settings Anti-Tamper Guard",
            settingsGuardDesc = "Prevents stopping Accessibility or uninstalling HTBM while locked",
            bannedChannelsTitleFmt = "Banned Channels & Accounts (%d)",
            bannedChannelsDesc = "Add any addictive YouTube channel, Instagram account, or streamer. New bans can always be added even while locked, never deleted.",
            bannedChannelsHint = "Channel name, @handle, or URL",
            bannedChannelsEmpty = "No banned channels yet. Example: @channel, kick.com/streamer",
            lockDeleteBlockedNote = "Removal is locked while the strict lock is active.",
            btnBan = "Ban",
            bannedAppsTitleFmt = "Banned Games & Apps (%d)",
            btnPickInstalled = "Pick Installed",
            bannedAppsDesc = "Type the name of a deleted game so you can't re-download it, or pick an installed app. Additions always allowed while locked.",
            bannedAppsHint = "Game or app name (e.g. PUBG)",
            btnAdd = "Add",
            bannedDomainsTitleFmt = "Custom Banned Websites (%d)",
            bannedDomainsDesc = "Add any distracting domain; blocked in both VPN DNS and browsers.",
            bannedDomainsHint = "Domain (e.g. example.com)",
            pickerTitle = "Pick Installed App / Game",
            pickerSearchHint = "Search app or game",
            pickerBanned = "Banned",
            permissionsTitle = "Core Permissions",
            btnSecurityFeedback = "Security & Feedback",
            permAccessibility = "Accessibility (Reels/Shorts & Settings)",
            permVpn = "Local +18 DNS VPN Shield",
            permNotifications = "Persistent Shield Notification",
            permBattery = "Battery Optimization Exemption",
            btnOpenSettings = "Open Settings",
            btnStart = "Start",
            btnGrant = "Allow",
            stateActive = "Active",
            stateSetupNeeded = "Setup needed",
            stateReady = "Ready",
            privateDnsWarningFmt = "Private DNS Warning: %s",
            privateDnsAdvice = "This setting can bypass the +18 VPN filter. Set Private DNS to 'Off' in Network Settings.",
            btnOpenNetworkSettings = "Open Network / Private DNS",
            motivationTitleLocked = "Personal Motivation Pledge (Locked)",
            motivationTitle = "Personal Motivation Pledge",
            motivationDesc = "If two 1-hour browser locks trigger in one day, typing this pledge 5 times becomes mandatory.",
            motivationLabel = "Your pledge to yourself",
            btnSaveMotivation = "Save Motivation Pledge",
            strictLockActiveTitle = "Permanent Shield Lock: Active",
            strictLockTitle = "Permanent Shield Lock",
            permanentLockWarnNote = "No PIN or timer bypass! Enable Accessibility, VPN & Admin first; once locked, shields cannot be turned off inside the app.",
            btnActivateLock = "Activate Permanent Lock",
            btnReleaseMaintenance = "Maintenance: Release Uninstall Lock",
            lockProtectedNote = "Permanent lock is active. Shields, Settings, and Accessibility stay locked; you can still add new bans anytime.",
            confirmLockDialogTitle = "Activate Permanent Lock?",
            confirmLockDialogDesc = "This lock has no PIN and no timer unlock inside the app. Make sure permissions and your motivation pledge are ready before confirming.",
            btnConfirmLockForever = "Yes, Lock Permanently",
            deviceOwnerTitle = "Tamper-Proof & Visibility",
            hideLauncherTitle = "Hide Icon from App Drawer",
            hideLauncherDesc = "When hidden, open HTBM via Quick Settings tile, VPN notification, or 'Share > Block with HTBM'",
            deviceOwnerActiveDesc = "Device Owner is active. OS-level uninstall block and Always-On VPN are enabled.",
            deviceOwnerInactiveDesc = "To lock the OS uninstall button completely, run the one-time ADB script (scripts/setup-device-owner.ps1) from a PC.",
            btnSyncPolicies = "Sync Policies",
            btnEnableAdmin = "Enable Device Admin",
            penaltyMandatoryTitleFmt = "Mandatory Focus Lock (%d/5)",
            penaltyTimedTitleFmt = "Browser Penalty Active (%s)",
            penaltyMandatoryDesc = "Two 1-hour locks occurred today. Type your motivation pledge 5 times to reopen browsers.",
            penaltyTimedDesc = "Browsers are temporarily locked due to 3 +18 attempts within 1 hour.",
            btnOpen5xChallenge = "Open 5× Typing Challenge",
            btnOpenReminder = "Open Reminder",
            interventionAdultBadge = "Guard Your Gaze, Heart & Chastity",
            interventionTimeBadge = "Guard Your Time & Youth",
            stoppedLabelFmt = "Stopped: %s",
            sourceLabelFmt = "Source: %s",
            nextReminderBtnFmt = "Next Verse / Hadith (%d/%d)",
            hopeAndHereafterTitle = "Hope & Hereafter Reward",
            mandatoryTaskTitleFmt = "Mandatory Focus Task (%d / %d)",
            mandatoryTaskDesc = "Two 1-hour browser locks triggered today. Type your personal motivation pledge 5 times without copy-paste to unlock browsers:",
            pasteDisabledMsg = "Copy-paste is disabled. Please type it with your keyboard.",
            writeMotivationHint = "Type your motivation pledge here",
            confirmRepetitionBtnFmt = "Confirm (%d/5)",
            browserLocked1hTitle = "Browser Access Locked for 1 Hour",
            browserLocked1hDescFmt = "3 +18 attempts detected within 1 hour. Remaining: %s",
            recentAttemptsNoteFmt = "+18 warnings in the past hour: %d / %d (3 triggers a 1-hour browser lock)",
            btnRepentedBack = "I Repented, Go Back",
            shareBanTitle = "Quick Block with HTBM",
            shareBanDesc = "Add the shared item to your blocklist with one tap (always allowed even while locked):",
            shareBanHint = "Channel, App/Game, or Website",
            btnBanAsApp = "Block as Game / App",
            btnBanAsChannel = "Block as Channel / Account",
            btnBanAsDomain = "Block as Website / Domain",
            vpnChannelName = "HTBM +18 Shield Service",
            vpnNotifTitle = "HTBM Shield Active",
            vpnNotifBody = "Tap to open the control dashboard.",
            overlayFocusTitle = "Focus Protected",
            overlayFocusBodyFmt = "%s feed gently closed.\nYour time is yours.",
            overlayAdultTitle = "HTBM +18 & Sensitive Shield",
            overlayAdultBody = "Sensitive / +18 content blocked.\nStay strong and turn back.",
            overlayChannelTitle = "Banned Channel Stopped",
            overlayChannelBodyFmt = "'%s' is on your blocklist. Guard your time.",
            overlayPlayStoreTitle = "Play Store Install Lock",
            overlayPlayStoreBody = "Installing new apps or games is locked.",
            overlayBannedAppTitle = "Banned Game / App",
            overlayBannedAppStoreBodyFmt = "'%s' cannot be re-installed.",
            overlayBannedAppLaunchBodyFmt = "'%s' is locked on your self-control list.",
            overlayAltBrowserTitle = "HTBM Browser Shield",
            overlayAltBrowserBody = "Alternate browser blocked to prevent filter bypass.",
            overlayStreamingTitle = "HTBM Streaming Shield",
            overlayStreamingBody = "Live streaming platforms like Kick/Twitch are blocked.",
            overlayCustomSiteTitle = "Banned Website Stopped",
            overlayCustomSiteBodyFmt = "'%s' is on your banned sites list.",
            overlayPanicTitle = "HTBM Calm Break",
            overlayPanicBodyFmt = "Paused until the urge passes. Remaining: %s",
            overlayBedtimeTitle = "HTBM Bedtime Lock",
            overlayBedtimeBodyFmt = "Bedtime lock active (%s). Time to rest."
        )

        val AR = AppStrings(
            langCode = "ar",
            appSubtitle = "مساحة تركيزك وحريتك",
            tabHome = "الملخص",
            tabShields = "الدروع",
            tabLock = "القفل والإعداد",
            fullProtectionPill = "حماية كاملة",
            layersOpenFmt = "%d/3 طبقات نشطة",
            setupPendingPill = "بحاجة للإعداد",
            languageCardTitle = "اللغة / Language / Dil",
            settingsLockedToast = "HTBM مقفل بشكل دائم: لا يمكن إيقاف الحماية أو إمكانية الوصول.",
            todaySummaryTitle = "ملخص الحماية اليوم",
            btnGuide = "الدليل",
            btnFeedback = "ملاحظات",
            btnConfigure = "ضبط",
            statReelsShorts = "ريلز / شورتس",
            statAdultShield = "درع +18",
            statUninstallLock = "قفل الحذف",
            stateLocked = "مقفل",
            stateOpen = "مفتوح",
            btnAdultReminders = "العفة والتوبة (7)",
            btnTimeReminders = "أحاديث الوقت (5)",
            cleanJourneyLabel = "رحلة النقاء",
            daySuffixFmt = "اليوم %d",
            savedTimeLabel = "وقت محفوظ",
            trapsStoppedFmt = "المشتتات الموقفة: %d",
            btnTakeNote = "دوّن ملاحظة",
            awarenessNotesFmt = "ملاحظات المحفزات: %s",
            triggerDialogTitle = "ملاحظة الوعي بالمحفز",
            triggerDialogDesc = "حدد المحفز دون جلد للذات؛ معرفة أوقات ضعفك تمنحك القوة.",
            triggerResetCheck = "حدثت انتكاسة، أعد عدّاد الأيام من اليوم",
            btnSave = "حفظ",
            btnCancel = "إلغاء",
            btnClose = "إغلاق",
            panicActiveTitleFmt = "استراحة الهدوء نشطة • %s",
            panicIdleTitle = "دعم لحظات الضعف",
            panicActiveDesc = "تم إيقاف التطبيقات المشتتة مؤقتاً حتى تهدأ موجة الرغبة. خذ نفساً عميقاً.",
            panicIdleDesc = "إذا داهمتك رغبة مفاجئة، خذ استراحة قصيرة وأغلق المشتتات وركز على التنفس.",
            minuteShort = "د",
            startPanicFmt = "بدء استراحة هدوء %d د",
            openBreathingBtn = "افتح تمرين التنفس",
            breathingTitle = "التنفس والسكينة",
            remainingBreakFmt = "الوقت المتبقي: %s",
            breathInhale = "شهيق (4 ث)",
            breathHold = "احبس (4 ث)",
            breathExhale = "زفير ببطء (6 ث)",
            breathingAdvice = "الشهوة موجة عابرة وتضعف خلال دقائق. اشرب ماءً، انهض من مكانك، أو تواصل مع صديق.",
            btnFeelingBetter = "أشعر بتحسن",
            bedtimeTitleFmt = "قفل النوم الليلي (%s)",
            bedtimeInsideNow = "أنت الآن في وقت الراحة، التطبيقات المشتتة متوقفة.",
            bedtimeIdleDesc = "يوقف التواصل الاجتماعي والمتصفحات تلقائياً في ساعات الليل المتأخرة.",
            shieldsLockedTitle = "دروع المحتوى (مقفلة)",
            shieldsTitle = "دروع المحتوى",
            reelsToggleTitle = "حظر الريلز والشورتس الدقيق",
            reelsToggleDesc = "تبقى الرسائل والفيديوهات الطويلة مفتوحة وتُغلق المقاطع القصيرة فوراً",
            chipIgReels = "ريلز إنستغرام",
            chipIgExplore = "استكشاف",
            chipYtShorts = "شورتس يوتيوب",
            chipTiktok = "تيك توك",
            chipBrowser = "المتصفح",
            streamingToggleTitle = "مواقع وتطبيقات البث المباشر",
            streamingToggleDesc = "يغلق تطبيقات ومواقع Kick وTwitch وBigo وTrovo وNimo وDLive",
            playStoreToggleTitle = "قفل متجر Play وتثبيت APK",
            playStoreToggleDesc = "يمنع تنزيل الألعاب/التطبيقات الجديدة وإعادة تحميل الألعاب المحذوفة",
            adultToggleTitle = "درع +18 عبر DNS والبحث الآمن",
            adultToggleDesc = "يصفّي مواقع +18 في جميع المتصفحات والتطبيقات",
            chipForceSafeSearch = "فرض البحث الآمن",
            chipNsfwSearch = "درع بحث +18",
            chipAltBrowsers = "المتصفحات البديلة",
            grayscaleTitle = "تدرج الرمادي في التواصل الاجتماعي",
            grayscaleReadyDesc = "تتحول الشاشة للأبيض والأسود عند فتح إنستغرام ويوتيوب وX وريديت",
            grayscaleNeedsAdbDesc = "يتطلب إذن ADB لمرة واحدة (يقلل الجاذبية الإدمانية)",
            settingsGuardTitle = "حماية الإعدادات من العبث",
            settingsGuardDesc = "يمنع إيقاف إمكانية الوصول أو حذف التطبيق أثناء القفل",
            bannedChannelsTitleFmt = "القنوات والحسابات المحظورة (%d)",
            bannedChannelsDesc = "أضف أي قناة يوتيوب أو حساب إنستغرام أو مذيع تود حظره. يمكنك الإضافة دائماً حتى أثناء القفل، ولا يمكن الحذف أثناءه.",
            bannedChannelsHint = "اسم القناة، @الحساب أو الرابط",
            bannedChannelsEmpty = "لا توجد قنوات محظورة بعد. مثال: @channel أو kick.com/name",
            lockDeleteBlockedNote = "الحذف مقفل أثناء تفعيل القفل الصارم.",
            btnBan = "حظر",
            bannedAppsTitleFmt = "الألعاب والتطبيقات المحظورة (%d)",
            btnPickInstalled = "اختر من المثبّتة",
            bannedAppsDesc = "اكتب اسم لعبة حذفتها لمنع إعادة تحميلها، أو اختر تطبيقاً مثبتاً. الإضافة متاحة دائماً أثناء القفل.",
            bannedAppsHint = "اسم اللعبة أو التطبيق (مثل PUBG)",
            btnAdd = "إضافة",
            bannedDomainsTitleFmt = "المواقع المحظورة الخاصة (%d)",
            bannedDomainsDesc = "أضف أي موقع يضيع وقتك؛ يُحجب عبر VPN والمتصفح معاً.",
            bannedDomainsHint = "عنوان الموقع (مثل example.com)",
            pickerTitle = "اختر تطبيقاً أو لعبة مثبّتة",
            pickerSearchHint = "ابحث عن تطبيق أو لعبة",
            pickerBanned = "محظور",
            permissionsTitle = "الأذونات الأساسية",
            btnSecurityFeedback = "الأمان والآراء",
            permAccessibility = "إمكانية الوصول (الريلز والإعدادات)",
            permVpn = "درع VPN المحلي لمحتوى +18",
            permNotifications = "إشعار الدرع الدائم",
            permBattery = "استثناء تحسين البطارية",
            btnOpenSettings = "افتح الإعدادات",
            btnStart = "تشغيل",
            btnGrant = "منح الإذن",
            stateActive = "نشط",
            stateSetupNeeded = "يحتاج إعداداً",
            stateReady = "جاهز",
            privateDnsWarningFmt = "تنبيه DNS الخاص: %s",
            privateDnsAdvice = "هذا الإعداد قد يتجاوز فلتر +18. اجعل DNS الخاص 'إيقاف' من إعدادات الشبكة.",
            btnOpenNetworkSettings = "افتح إعدادات الشبكة / DNS",
            motivationTitleLocked = "عبارة التحفيز الشخصية (مقفلة)",
            motivationTitle = "عبارة التحفيز الشخصية",
            motivationDesc = "إذا تكرر قفل المتصفح ساعةً مرتين في يوم واحد، يصبح كتابة هذه العبارة 5 مرات يدوياً إلزامياً.",
            motivationLabel = "عهدك مع نفسك",
            btnSaveMotivation = "حفظ عبارة التحفيز",
            strictLockActiveTitle = "قفل الدرع الدائم: نشط",
            strictLockTitle = "قفل الدرع الدائم",
            permanentLockWarnNote = "لا يوجد رمز أو مؤقت للفتح! فعّل إمكانية الوصول وVPN والمشرف أولاً؛ بعد التفعيل لا يمكن إيقاف الدروع من التطبيق.",
            btnActivateLock = "تفعيل القفل الدائم",
            btnReleaseMaintenance = "وضع الصيانة: إزالة قفل الحذف",
            lockProtectedNote = "القفل الدائم نشط. الدروع والإعدادات محمية؛ يمكنك دائماً إضافة حظر جديد فقط.",
            confirmLockDialogTitle = "تفعيل القفل الدائم؟",
            confirmLockDialogDesc = "هذا القفل لا يحتوي على رمز فتح ولا مؤقت داخل التطبيق. تأكد من جاهزية الأذونات وعبارة التحفيز قبل التأكيد.",
            btnConfirmLockForever = "نعم، اقفل بشكل دائم",
            deviceOwnerTitle = "الحماية القصوى والظهور",
            hideLauncherTitle = "إخفاء الأيقونة من قائمة التطبيقات",
            hideLauncherDesc = "عند الإخفاء، افتحه عبر لوحة الإعدادات السريعة أو إشعار VPN أو 'مشاركة > حظر عبر HTBM'",
            deviceOwnerActiveDesc = "صلاحية مالك الجهاز (Device Owner) نشطة. الحذف وVPN مقفلان على مستوى النظام.",
            deviceOwnerInactiveDesc = "لتعطيل زر الحذف على مستوى النظام بالكامل، شغّل سكربت ADB لمرة واحدة من الكمبيوتر.",
            btnSyncPolicies = "مزامنة السياسات",
            btnEnableAdmin = "تفعيل مشرف الجهاز",
            penaltyMandatoryTitleFmt = "قفل التركيز الإلزامي (%d/5)",
            penaltyTimedTitleFmt = "عقوبة المتصفح نشطة (%s)",
            penaltyMandatoryDesc = "حدث قفل لمدة ساعة مرتين اليوم. اكتب عبارة التحفيز 5 مرات لفتح المتصفحات.",
            penaltyTimedDesc = "تم قفل المتصفحات لمدة ساعة بسبب 3 محاولات +18 خلال ساعة واحدة.",
            btnOpen5xChallenge = "افتح مهمة الكتابة 5×",
            btnOpenReminder = "افتح التذكير",
            interventionAdultBadge = "احفظ بصرك وقلبك وعفتك",
            interventionTimeBadge = "احفظ وقتك وشبابك",
            stoppedLabelFmt = "تم إيقاف: %s",
            sourceLabelFmt = "المصدر: %s",
            nextReminderBtnFmt = "الآية / الحديث التالي (%d/%d)",
            hopeAndHereafterTitle = "الأمل وثواب الآخرة",
            mandatoryTaskTitleFmt = "مهمة التركيز الإلزامية (%d / %d)",
            mandatoryTaskDesc = "تفعّل قفل الساعة مرتين اليوم. اكتب عبارة التحفيز 5 مرات يدوياً دون نسخ ولصق لإعادة فتح المتصفحات:",
            pasteDisabledMsg = "النسخ واللصق معطل. يرجى الكتابة بلوحة المفاتيح.",
            writeMotivationHint = "اكتب عبارة التحفيز هنا",
            confirmRepetitionBtnFmt = "تأكيد (%d/5)",
            browserLocked1hTitle = "المتصفح مقفل لمدة ساعة",
            browserLocked1hDescFmt = "تم رصد 3 محاولات +18 خلال ساعة. المتبقي: %s",
            recentAttemptsNoteFmt = "تنبيهات +18 خلال الساعة الأخيرة: %d / %d (عند 3 يُقفل المتصفح ساعة)",
            btnRepentedBack = "تبتُ إلى الله، رجوع",
            shareBanTitle = "حظر سريع عبر HTBM",
            shareBanDesc = "أضف المحتوى المشترك إلى قائمة الحظر بلمسة واحدة (متاح دائماً حتى أثناء القفل):",
            shareBanHint = "اسم قناة، تطبيق/لعبة أو موقع",
            btnBanAsApp = "حظر كلعبة / تطبيق",
            btnBanAsChannel = "حظر كقناة / حساب",
            btnBanAsDomain = "حظر كموقع إلكتروني",
            vpnChannelName = "خدمة درع HTBM +18",
            vpnNotifTitle = "درع HTBM نشط",
            vpnNotifBody = "اضغط لفتح لوحة التحكم.",
            overlayFocusTitle = "تم حفظ التركيز",
            overlayFocusBodyFmt = "تم إغلاق %s بلطف.\nوقتك أمانة بيدك.",
            overlayAdultTitle = "درع HTBM للمحتوى الحساس",
            overlayAdultBody = "تم حظر محتوى حساس / +18.\nثبّتك الله، لا تواصل.",
            overlayChannelTitle = "تم إيقاف قناة محظورة",
            overlayChannelBodyFmt = "القناة '%s' في قائمة حظرك. احفظ وقتك.",
            overlayPlayStoreTitle = "قفل التثبيت في المتجر",
            overlayPlayStoreBody = "تثبيت التطبيقات والألعاب الجديدة مقفل.",
            overlayBannedAppTitle = "لعبة / تطبيق محظور",
            overlayBannedAppStoreBodyFmt = "لا يمكن إعادة تحميل '%s'.",
            overlayBannedAppLaunchBodyFmt = "'%s' مقفل في قائمة ضبط النفس.",
            overlayAltBrowserTitle = "درع المتصفحات",
            overlayAltBrowserBody = "تم حظر المتصفح البديل لمنع تجاوز الفلتر.",
            overlayStreamingTitle = "درع مواقع البث",
            overlayStreamingBody = "تم حظر منصات البث مثل Kick وTwitch لحفظ وقتك.",
            overlayCustomSiteTitle = "تم إيقاف موقع محظور",
            overlayCustomSiteBodyFmt = "الموقع '%s' ضمن قائمتك المحظورة.",
            overlayPanicTitle = "استراحة الهدوء HTBM",
            overlayPanicBodyFmt = "مقفل حتى تمر موجة الرغبة. المتبقي: %s",
            overlayBedtimeTitle = "قفل النوم HTBM",
            overlayBedtimeBodyFmt = "قفل الليل نشط (%s). حان وقت الراحة."
        )
    }
}
