package com.example.i18n

import androidx.compose.runtime.Immutable
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerStatus
import com.example.data.model.Waqt

private val BN_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun localizeDigits(input: String, isBn: Boolean): String {
    if (!isBn) return input
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') {
            sb.append(BN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.localized(isBn: Boolean): String = localizeDigits(this.toString(), isBn)

/**
 * Interface-based localization contract avoids the JVM/DEX 255-parameter limit
 * on constructors and Kotlin data-class copy$default methods.
 */
@Immutable
interface AppStrings {
    val appName: String
    val navHome: String
    val navPrayer: String
    val navCalendar: String
    val navAi: String
    val navProfile: String
    val greetingSalam: String
    val nextPrayer: String
    val remainingTime: String
    val todaysProgress: String
    val fardPrayersCountLabel: String
    val fardRakatCompleted: String
    val totalFardRakat: String
    val jamaatCount: String
    val individualCount: String
    val sunnahNaflRakat: String
    val dailyCompletionRate: String
    val todaysPrayers: String
    val confirmPrayer: String
    val updatePrayer: String
    val prayedInJamaat: String
    val prayedIndividually: String
    val details: String
    val dailyAmalSummary: String
    val weeklyProgress: String
    val aiInsight: String
    val quickActions: String
    val qadaManager: String
    val islamicLibrary: String
    val diaryAndRamadan: String
    val backupAndExport: String
    val streakDays: String
    val personalBest: String
    val fajr: String
    val dhuhr: String
    val asr: String
    val maghrib: String
    val isha: String
    val sunrise: String
    val sehriEnd: String
    val iftar: String
    val statusCompleted: String
    val statusJamaat: String
    val statusIndividual: String
    val statusQada: String
    val statusNotPrayed: String
    val statusNotApplicable: String
    val fard: String
    val sunnahBefore: String
    val sunnahAfter: String
    val nafl: String
    val witr: String
    val save: String
    val cancel: String
    val delete: String
    val edit: String
    val addManualEntry: String
    val manualNoteHint: String
    val locationDetect: String
    val selectCity: String
    val calculationMethod: String
    val asrMethod: String
    val hanafi: String
    val shafi: String
    val notificationsTitle: String
    val aiAssistantTitle: String
    val aiDisclaimer: String
    val aiPlaceholder: String
    val aiSend: String
    val aiClearHistory: String
    val aiShareStatsToggle: String
    val confirmActionTitle: String
    val confirmActionYes: String
    val googleSignIn: String
    val googleSignOut: String
    val backupNow: String
    val restoreNow: String
    val exportPdf: String
    val exportCsv: String
    val ramadanMode: String
    val personalDiary: String
    val qiblaDirection: String
    val settings: String
    val languageLabel: String
    val themeLabel: String
    val fontSizeLabel: String
    val dailyAmalNav: String
    val historyTab: String
    val calendarTab: String
    val analyticsTab: String
    val dayDetailTitle: String
    val viewFullDayDetail: String
    val rakatBreakdown: String
    val prayedVsTarget: String
    val notesLabel: String
    val masnunAmalLabel: String
    val qadaLogsLabel: String
    val diarySectionLabel: String
    val statusSectionLabel: String
    val copyAction: String
    val shareAction: String
    val copiedToast: String
    val dismissAction: String
    val retryAction: String
    val emptyHistoryTitle: String
    val emptyHistorySubtitle: String
    val emptyLibraryTitle: String
    val emptyLibrarySubtitle: String
    val emptyBackupTitle: String
    val emptyBackupSubtitle: String
    val emptyQadaLogs: String
    val emptyDiaryHistory: String
    val lastBackupLabel: String
    val noBackupYet: String
    val livePreviewLabel: String
    val stepNext: String
    val stepBack: String
    val stepLabel: String
    val tapToMarkDone: String
    val targetLabel: String
    val remainingLabel: String
    val completedLabel: String
    val daysUnit: String
    val rakatUnit: String
    val minutesShort: String
    val allLabel: String
    val addLabel: String
    val todayLabel: String
    val inspireMoreLabel: String
    val motivationFallback: String
    val deleteRecordQuestion: String
    val customLocationTitle: String
    val coordinatesLabel: String
    val highLatitudeLabel: String
    val manualAdjustmentLabel: String
    val globalLabel: String
    val todayTimetableTitle: String
    val lastUpdatedLabel: String
    val allowPermissionLabel: String
    val atStartTimeLabel: String
    val silentNotifLabel: String
    val preReminderLabel: String
    val postReminderLabel: String
    val dailyAmalTitle: String
    val dailyAmalSubtitle: String
    val addCustomAmalTitle: String
    val amalNameLabel: String
    val dailyTargetLabel: String
    val amalUnitLabel: String
    val manualEntryDesc: String
    val rakatTemplatesTitle: String
    val sunnahTrackingOn: String
    val sunnahTrackingOff: String
    val recentPrayerHistory: String
    val allFivePrayed: String
    val partialPrayed: String
    val noRecordLabel: String
    val totalFardPrayersLabel: String
    val totalFardRakatLabel: String
    val totalSunnahRakatLabel: String
    val totalNaflRakatLabel: String
    val qadaCompletedLabel: String
    val dailyAverageLabel: String
    val worshipInsightsTitle: String
    val mostConsistentWaqt: String
    val mostMissedWaqt: String
    val monthOverMonth: String
    val bestWeekday: String
    val weeklyChartTitle: String
    val monthlyTrendTitle: String
    val waqtComparisonTitle: String
    val jamaatVsAloneTitle: String
    val rakatStatsTitle: String
    val yearlyChartTitle: String
    val emptyAnalyticsTitle: String
    val emptyAnalyticsSubtitle: String
    val tapChartHint: String
    val qadaSubtitle: String
    val remainingQadaInput: String
    val dailyTargetInput: String
    val logOneCompleted: String
    val fastedTodayLabel: String
    val taraweehRakatLabel: String
    val quranJuzLabel: String
    val goodDeedLabel: String
    val tomorrowGoalLabel: String
    val lessonLearnedLabel: String
    val fastedBadge: String
    val librarySearchHint: String
    val aiWelcomeTitle: String
    val aiWelcomeSubtitle: String
    val aiThinking: String
    val aiSavedAction: String
    val aiErrorDefault: String
    val personalProfileTitle: String
    val displayNameInput: String
    val connectedAccountLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val themeRoyalEmerald: String
    val ramadanModeSubtitle: String
    val backupNavSubtitle: String
    val qadaNavSubtitle: String
    val libraryNavSubtitle: String
    val diaryNavSubtitle: String
    val clearLocalTitle: String
    val clearLocalSubtitle: String
    val clearLocalConfirmTitle: String
    val clearLocalConfirmBody: String
    val livePreviewSampleText: String
    val cloudSyncTitle: String
    val signInBenefitText: String
    val signedInSuccess: String
    val signedOutSuccess: String
    val autoBackupLabel: String
    val restoreConflictTitle: String
    val conflictLatestWins: String
    val conflictOverwriteLocal: String
    val conflictKeepLocal: String
    val deleteCloudLabel: String
    val deleteCloudConfirmTitle: String
    val deleteCloudConfirmBody: String
    val offlineExportTitle: String
    val backupHistoryTitle: String
    val recordsUnit: String
    val onboardingTagline: String
    val onboardingNameHint: String
    val onboardingDefaultName: String
    val onboardingCityDesc: String
    val onboardingCalcDesc: String
    val onboardingNotifDesc: String
    val getStartedLabel: String
    val cityInputLabel: String
    val latInputLabel: String
    val lngInputLabel: String
    val tzInputLabel: String
    val navHistory: String
    val navQada: String
    val navSettings: String
    val statusQadaAuto: String
    val prayerModeLabel: String
    val prayerTimingLabel: String
    val timingOnTime: String
    val timingLate: String
    val howPrayedHint: String
    val sunnahChecklistLabel: String
    val undoAction: String
    val undoDoneToast: String
    val recentChangeUndoLabel: String
    val qadaPlannerTitle: String
    val qadaFreeDateLabel: String
    val qadaFreeAlready: String
    val qadaItemizedTitle: String
    val qadaCompleteBtn: String
    val qadaOriginalDateLabel: String
    val qadaBulkAddTitle: String
    val qadaPubertyCalcTitle: String
    val pubertyYearsLabel: String
    val pubertyMonthsLabel: String
    val pubertyAlreadyPctLabel: String
    val pubertyCalculateBtn: String
    val pubertyApplyBtn: String
    val excusedPeriodsTitle: String
    val excuseTravel: String
    val excuseIllness: String
    val excuseMenstrualPrivate: String
    val excuseStartDate: String
    val excuseEndDate: String
    val excuseAddBtn: String
    val aiModeAction: String
    val aiModeChat: String
    val aiModelBalanced: String
    val aiModelFast: String
    val aiVoiceMicHint: String
    val aiVoiceListening: String
    val aiVoicePermissionRequired: String
    val aiWeeklyInsightTitle: String
    val aiGenerateInsightBtn: String
    val aiBatchConfirmTitle: String
    val aiConfirmAllBtn: String
    val tasbihTitle: String
    val tasbihReset: String
    val tasbihTapHint: String
    val tasbihLifetimeLabel: String
    val qiblaLiveTitle: String
    val qiblaCalibrateHint: String
    val qiblaAlignedLabel: String
    val qiblaDegreesAway: String
    val qiblaTasbihTitle: String
    val aladhanSyncTitle: String
    val aladhanSyncToggle: String
    val aladhanSyncNow: String
    val aladhanCachedBadge: String
    val exportJson: String
    val importBackupBtn: String
    val appLockTitle: String
    val appLockPinPrompt: String
    val appLockSetPin: String
    val appLockEnterPin: String
    val appLockDisable: String
    val appLockBiometricToggle: String
    val appLockWrongPin: String
    val appLockUnlockWithBiometric: String
    val badgesTitle: String
    val jamaatRateLabel: String
    val excusedBadgeLabel: String
    val auditLogTitle: String
    val startupErrorTitle: String
    val startupErrorSubtitle: String
    val startupResetLocalBtn: String
    val startupErrorDetailsLabel: String
    val startupPreviousCrashBanner: String
    val appTagline: String
    val greetingDuaSubtitle: String
    val viewScheduleAction: String
    val currentStreakLabel: String
    val keepGoingLabel: String
    val totalPrayersLabel: String
    val alhamdulillahLabel: String
    val todaysPrayerScheduleTitle: String
    val doneShortLabel: String
    val islamicToolsTitle: String
    val tasbihCounterLabel: String
    val duaCollectionLabel: String

    fun waqtName(waqt: Waqt): String = when (waqt) {
        Waqt.FAJR -> fajr
        Waqt.DHUHR -> dhuhr
        Waqt.ASR -> asr
        Waqt.MAGHRIB -> maghrib
        Waqt.ISHA -> isha
        Waqt.WITR -> witr
    }

    fun statusName(status: PrayerStatus): String = when (status) {
        PrayerStatus.COMPLETED -> statusCompleted
        PrayerStatus.JAMAAT -> statusJamaat
        PrayerStatus.INDIVIDUAL -> statusIndividual
        PrayerStatus.QADA_AUTO -> statusQadaAuto
        PrayerStatus.QADA -> statusQada
        PrayerStatus.NOT_PRAYED -> statusNotPrayed
        PrayerStatus.NOT_APPLICABLE -> statusNotApplicable
    }
}

object BengaliStrings : AppStrings {
    override val appName = "NAMAZ AI TRACKING"
    override val navHome = "হোম"
    override val navPrayer = "নামাজ"
    override val navCalendar = "ক্যালেন্ডার"
    override val navAi = "সহকারী"
    override val navProfile = "প্রোফাইল"
    override val greetingSalam = "আসসালামু আলাইকুম"
    override val nextPrayer = "পরবর্তী নামাজ"
    override val remainingTime = "বাকি সময়"
    override val todaysProgress = "আজকের নামাজের অগ্রগতি"
    override val fardPrayersCountLabel = "আজকের ফরজ নামাজ"
    override val fardRakatCompleted = "আদায়কৃত ফরজ রাকাত"
    override val totalFardRakat = "মোট ফরজ রাকাত"
    override val jamaatCount = "জামাতে"
    override val individualCount = "একাকী"
    override val sunnahNaflRakat = "সুন্নত ও নফল রাকাত"
    override val dailyCompletionRate = "দৈনিক সম্পূর্ণতার হার"
    override val todaysPrayers = "আজকের পাঁচ ওয়াক্ত নামাজ"
    override val confirmPrayer = "আদায়"
    override val updatePrayer = "আপডেট"
    override val prayedInJamaat = "জামাতে আদায়"
    override val prayedIndividually = "একাকী আদায়"
    override val details = "বিস্তারিত"
    override val dailyAmalSummary = "দৈনিক আমল সারসংক্ষেপ"
    override val weeklyProgress = "সাপ্তাহিক অগ্রগতি"
    override val aiInsight = "দৈনিক প্রেরণা"
    override val quickActions = "দ্রুত সেবা"
    override val qadaManager = "কাজা নামাজ"
    override val islamicLibrary = "ইসলামিক লাইব্রেরি"
    override val diaryAndRamadan = "ডায়েরি ও রমজান"
    override val backupAndExport = "ব্যাকআপ ও এক্সপোর্ট"
    override val streakDays = "ধারাবাহিক দিন"
    override val personalBest = "সেরা রেকর্ড"
    override val fajr = "ফজর"
    override val dhuhr = "যোহর"
    override val asr = "আসর"
    override val maghrib = "মাগরিব"
    override val isha = "এশা"
    override val sunrise = "সূর্যোদয়"
    override val sehriEnd = "সাহরির শেষ"
    override val iftar = "ইফতার"
    override val statusCompleted = "আদায় হয়েছে"
    override val statusJamaat = "জামাতে আদায়"
    override val statusIndividual = "একাকী আদায়"
    override val statusQada = "কাজা আদায়"
    override val statusNotPrayed = "অপেক্ষমাণ"
    override val statusNotApplicable = "প্রযোজ্য নয়"
    override val fard = "ফরজ"
    override val sunnahBefore = "সুন্নত (আগে)"
    override val sunnahAfter = "সুন্নত (পরে)"
    override val nafl = "নফল"
    override val witr = "বিতর"
    override val save = "সংরক্ষণ করুন"
    override val cancel = "বাতিল"
    override val delete = "মুছে ফেলুন"
    override val edit = "সম্পাদনা"
    override val addManualEntry = "ম্যানুয়াল রেকর্ড যোগ করুন"
    override val manualNoteHint = "ব্যক্তিগত নোট বা অনুভূতি লিখুন..."
    override val locationDetect = "GPS লোকেশন"
    override val selectCity = "শহর নির্বাচন করুন"
    override val calculationMethod = "হিসাবের পদ্ধতি"
    override val asrMethod = "আসর মাজহাব"
    override val hanafi = "হানাফি"
    override val shafi = "শাফেয়ী / জমহুর"
    override val notificationsTitle = "নামাজ নোটিফিকেশন"
    override val aiAssistantTitle = "Salah AI সহকারী"
    override val aiDisclaimer = "কুরআন ও সহিহ হাদিসের আলোকে তথ্য প্রদান করা হয়; জটিল মাসআলার জন্য যোগ্য আলেমের পরামর্শ নিন।"
    override val aiPlaceholder = "নামাজ, মাসআলা বা আপনার অগ্রগতি নিয়ে লিখুন..."
    override val aiSend = "পাঠান"
    override val aiClearHistory = "চ্যাট মুছুন"
    override val aiShareStatsToggle = "আমার নামাজ ও আমলের তথ্য AI-এর সাথে শেয়ার করুন"
    override val confirmActionTitle = "নামাজ রেকর্ড নিশ্চিত করুন"
    override val confirmActionYes = "নিশ্চিত ও সংরক্ষণ"
    override val googleSignIn = "Google দিয়ে সাইন ইন"
    override val googleSignOut = "সাইন আউট"
    override val backupNow = "এখনই ব্যাকআপ"
    override val restoreNow = "ক্লাউড রিস্টোর"
    override val exportPdf = "PDF রিপোর্ট"
    override val exportCsv = "CSV ডেটা"
    override val ramadanMode = "রমজান মোড"
    override val personalDiary = "ব্যক্তিগত ইসলামিক ডায়েরি"
    override val qiblaDirection = "কিবলা"
    override val settings = "প্রোফাইল ও সেটিংস"
    override val languageLabel = "ভাষা"
    override val themeLabel = "অ্যাপ থিম"
    override val fontSizeLabel = "লেখার আকার"
    override val dailyAmalNav = "দৈনিক আমল"
    override val historyTab = "ইতিহাস"
    override val calendarTab = "ক্যালেন্ডার"
    override val analyticsTab = "বিশ্লেষণ"
    override val dayDetailTitle = "দিনের সম্পূর্ণ বিবরণ"
    override val viewFullDayDetail = "সম্পূর্ণ বিবরণ দেখুন"
    override val rakatBreakdown = "রাকাত বিবরণ"
    override val prayedVsTarget = "আদায়কৃত / নির্ধারিত"
    override val notesLabel = "ব্যক্তিগত নোট"
    override val masnunAmalLabel = "মাসনুন ও দৈনিক আমল"
    override val qadaLogsLabel = "কাজা লগ"
    override val diarySectionLabel = "ডায়েরি ও রমজান"
    override val statusSectionLabel = "নামাজের অবস্থা"
    override val copyAction = "কপি"
    override val shareAction = "শেয়ার"
    override val copiedToast = "ক্লিপবোর্ডে কপি করা হয়েছে"
    override val dismissAction = "বাতিল করুন"
    override val retryAction = "আবার চেষ্টা"
    override val emptyHistoryTitle = "এখনো কোনো রেকর্ড নেই"
    override val emptyHistorySubtitle = "হোম বা ক্যালেন্ডার থেকে আজকের বা পূর্বের নামাজ যোগ করুন।"
    override val emptyLibraryTitle = "কোনো বিষয় খুঁজে পাওয়া যায়নি"
    override val emptyLibrarySubtitle = "অন্য কোনো শব্দ বা ক্যাটাগরি নির্বাচন করে দেখুন।"
    override val emptyBackupTitle = "কোনো ব্যাকআপ ইতিহাস নেই"
    override val emptyBackupSubtitle = "Google দিয়ে সাইন ইন করে আপনার ইবাদতের ডেটা সুরক্ষিত রাখুন।"
    override val emptyQadaLogs = "এখনো কোনো কাজা আদায় লগ করা হয়নি"
    override val emptyDiaryHistory = "পূর্বের কোনো ডায়েরি নোট সংরক্ষিত নেই"
    override val lastBackupLabel = "সর্বশেষ ব্যাকআপ"
    override val noBackupYet = "এখনো ব্যাকআপ নেওয়া হয়নি"
    override val livePreviewLabel = "লাইভ প্রিভিউ"
    override val stepNext = "পরবর্তী"
    override val stepBack = "পিছনে"
    override val stepLabel = "ধাপ"
    override val tapToMarkDone = "ট্যাপ করে আদায় চিহ্নিত করুন"
    override val targetLabel = "লক্ষ্য"
    override val remainingLabel = "বাকি"
    override val completedLabel = "সম্পন্ন"
    override val daysUnit = "দিন"
    override val rakatUnit = "রাকাত"
    override val minutesShort = "মি."
    override val allLabel = "সবগুলো"
    override val addLabel = "নতুন"
    override val todayLabel = "আজ"
    override val inspireMoreLabel = "নতুন বার্তা"
    override val motivationFallback = "নিয়মিত পাঁচ ওয়াক্ত নামাজ মুমিনের আত্মিক প্রশান্তির উৎস। বাকি ওয়াক্তগুলো সময়মতো আদায়ের চেষ্টা করুন।"
    override val deleteRecordQuestion = "এই রেকর্ডটি মুছে ফেলতে চান?"
    override val customLocationTitle = "কাস্টম অবস্থান"
    override val coordinatesLabel = "অক্ষাংশ / দ্রাঘিমাংশ"
    override val highLatitudeLabel = "উচ্চ অক্ষাংশ সমন্বয়"
    override val manualAdjustmentLabel = "ম্যানুয়াল সময় সংশোধন (মিনিট)"
    override val globalLabel = "সামগ্রিক"
    override val todayTimetableTitle = "আজকের নামাজের সময়সূচি"
    override val lastUpdatedLabel = "সর্বশেষ আপডেট"
    override val allowPermissionLabel = "অনুমতি দিন"
    override val atStartTimeLabel = "ওয়াক্ত শুরুতে নোটিফিকেশন"
    override val silentNotifLabel = "সাইলেন্ট নোটিফিকেশন"
    override val preReminderLabel = "আগে রিমাইন্ডার"
    override val postReminderLabel = "নামাজের পর ট্র্যাক রিমাইন্ডার"
    override val dailyAmalTitle = "দৈনিক ইসলামিক আমল ট্র্যাকার"
    override val dailyAmalSubtitle = "কুরআন, যিকির, নফল ও নিজের আধ্যাত্মিক লক্ষ্য ট্র্যাক করুন"
    override val addCustomAmalTitle = "নতুন আমল যোগ করুন"
    override val amalNameLabel = "আমলের নাম"
    override val dailyTargetLabel = "দৈনিক লক্ষ্য"
    override val amalUnitLabel = "একক (যেমন: বার, পৃষ্ঠা)"
    override val manualEntryDesc = "তারিখ নির্বাচন করে যেকোনো ওয়াক্তের রেকর্ড যুক্ত বা সম্পাদনা করুন"
    override val rakatTemplatesTitle = "রাকাত টেমপ্লেট (মাজহাব অনুযায়ী)"
    override val sunnahTrackingOn = "সুন্নত চালু"
    override val sunnahTrackingOff = "সুন্নত বন্ধ"
    override val recentPrayerHistory = "সাম্প্রতিক নামাজের ইতিহাস"
    override val allFivePrayed = "সব আদায় (৫/৫)"
    override val partialPrayed = "আংশিক আদায়"
    override val noRecordLabel = "রেকর্ড নেই"
    override val totalFardPrayersLabel = "মোট ফরজ নামাজ আদায়"
    override val totalFardRakatLabel = "মোট ফরজ রাকাত"
    override val totalSunnahRakatLabel = "মোট সুন্নত রাকাত"
    override val totalNaflRakatLabel = "মোট নফল রাকাত"
    override val qadaCompletedLabel = "কাজা আদায়"
    override val dailyAverageLabel = "দৈনিক গড় সম্পূর্ণতা"
    override val worshipInsightsTitle = "পারফরম্যান্স ইনসাইট"
    override val mostConsistentWaqt = "সবচেয়ে নিয়মিত ওয়াক্ত"
    override val mostMissedWaqt = "সবচেয়ে বেশি বাদ পড়া ওয়াক্ত"
    override val monthOverMonth = "গত মাসের তুলনায় অগ্রগতি"
    override val bestWeekday = "সপ্তাহের সবচেয়ে নিয়মিত দিন"
    override val weeklyChartTitle = "সাপ্তাহিক নামাজ সম্পূর্ণতা"
    override val monthlyTrendTitle = "৩০ দিনের ধারাবাহিকতা ট্রেন্ড"
    override val waqtComparisonTitle = "পাঁচ ওয়াক্ত তুলনা (৩০ দিন)"
    override val jamaatVsAloneTitle = "জামাত বনাম একাকী নামাজ"
    override val rakatStatsTitle = "মাসিক রাকাত ও আমল অগ্রগতি"
    override val yearlyChartTitle = "বার্ষিক মাসভিত্তিক অগ্রগতি"
    override val emptyAnalyticsTitle = "বিশ্লেষণের জন্য পর্যাপ্ত ডেটা নেই"
    override val emptyAnalyticsSubtitle = "হোম স্ক্রিন থেকে নামাজ ট্র্যাক শুরু করলে এখানে আপনার চার্ট ও পরিসংখ্যান দেখা যাবে।"
    override val tapChartHint = "বিস্তারিত দেখতে যেকোনো বারে ট্যাপ করুন"
    override val qadaSubtitle = "আপনার জানা বাকি ও আদায়কৃত কাজা নামাজের সংখ্যা নিজে লিখুন ও পরিকল্পনা অনুসরণ করুন।"
    override val remainingQadaInput = "বাকি কাজা সংখ্যা"
    override val dailyTargetInput = "দৈনিক আদায়ের লক্ষ্য"
    override val logOneCompleted = "+১ আদায়"
    override val fastedTodayLabel = "আজকের রোজা আদায় করেছি"
    override val taraweehRakatLabel = "তারাবিহ রাকাত"
    override val quranJuzLabel = "কুরআন খতম (পারা)"
    override val goodDeedLabel = "আজকের ভালো কাজ / সাদাকাহ"
    override val tomorrowGoalLabel = "আগামীকালের উন্নতির লক্ষ্য"
    override val lessonLearnedLabel = "আজকের শেখা শিক্ষা / আত্মসমালোচনা"
    override val fastedBadge = "রোজা ✓"
    override val librarySearchHint = "দোয়া, সূরা, হাদিস খুঁজুন..."
    override val aiWelcomeTitle = "আসসালামু আলাইকুম! আমি Salah AI সহকারী"
    override val aiWelcomeSubtitle = "আপনি নামাজের অগ্রগতি বিশ্লেষণ, কুরআন-হাদিস ভিত্তিক মাসআলা, অথবা সহজ ভাষায় নামাজ লগ করার জন্য আমাকে প্রশ্ন করতে পারেন।"
    override val aiThinking = "চিন্তা করছি..."
    override val aiSavedAction = "নামাজ রেকর্ডে সংরক্ষিত হয়েছে"
    override val aiErrorDefault = "উত্তর তৈরি করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
    override val personalProfileTitle = "ব্যক্তিগত তথ্য"
    override val displayNameInput = "আপনার নাম"
    override val connectedAccountLabel = "সংযুক্ত Google অ্যাকাউন্ট"
    override val themeSystem = "সিস্টেম"
    override val themeLight = "লাইট"
    override val themeDark = "ডার্ক"
    override val themeRoyalEmerald = "রয়্যাল এমারেল্ড"
    override val ramadanModeSubtitle = "সাহরি, ইফতার, রোজা ও তারাবিহ ট্র্যাকিং"
    override val backupNavSubtitle = "Google ব্যাকআপ, Restore, PDF ও CSV"
    override val qadaNavSubtitle = "বাকি ও আদায়কৃত কাজা নামাজের হিসাব"
    override val libraryNavSubtitle = "দোয়া, ওযু, গোসল, সূরা ও সহিহ হাদিস"
    override val diaryNavSubtitle = "ইসলামিক ডায়েরি, সাহরি, ইফতার ও তারাবিহ"
    override val clearLocalTitle = "লোকাল ডেটা রিসেট"
    override val clearLocalSubtitle = "সংরক্ষিত নামাজ, আমল ও ডায়েরির ডেটা মুছুন"
    override val clearLocalConfirmTitle = "সব লোকাল ডেটা মুছবেন?"
    override val clearLocalConfirmBody = "এটি এই ডিভাইসের নামাজ, আমল, কাজা, ডায়েরি ও AI চ্যাট ইতিহাস মুছে ফেলবে। আপনার ক্লাউড ব্যাকআপ থাকলে তা অক্ষত থাকবে।"
    override val livePreviewSampleText = "নিশ্চয়ই নামাজ মুমিনদের ওপর নির্দিষ্ট সময়ে ফরজ করা হয়েছে।"
    override val cloudSyncTitle = "Google অ্যাকাউন্ট ক্লাউড সিঙ্ক"
    override val signInBenefitText = "আপনার নামাজ, আমল, কাজা ও ডায়েরির ডেটা নিরাপদে সংরক্ষণ ও রিস্টোর করতে Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
    override val signedInSuccess = "Google সাইন ইন সফল হয়েছে"
    override val signedOutSuccess = "সাইন আউট সম্পন্ন"
    override val autoBackupLabel = "স্বয়ংক্রিয় ব্যাকআপ"
    override val restoreConflictTitle = "ডেটা রিস্টোর ও কনফ্লিক্ট সমাধান"
    override val conflictLatestWins = "সর্বশেষ আপডেট রাখুন"
    override val conflictOverwriteLocal = "ক্লাউড দিয়ে প্রতিস্থাপন"
    override val conflictKeepLocal = "লোকাল প্রাধান্য দিন"
    override val deleteCloudLabel = "ক্লাউড মুছুন"
    override val deleteCloudConfirmTitle = "ক্লাউড ব্যাকআপ মুছবেন?"
    override val deleteCloudConfirmBody = "এটি আপনার Google অ্যাকাউন্টের Firestore ক্লাউড ব্যাকআপ স্থায়ীভাবে মুছে ফেলবে। ডিভাইসের লোকাল ডেটা অক্ষত থাকবে।"
    override val offlineExportTitle = "অফলাইন রিপোর্ট এক্সপোর্ট"
    override val backupHistoryTitle = "সাম্প্রতিক ব্যাকআপ ও রিস্টোর ইতিহাস"
    override val recordsUnit = "টি রেকর্ড"
    override val onboardingTagline = "আপনার ব্যক্তিগত নামাজ, আমল ও ইবাদত ব্যবস্থাপনা"
    override val onboardingNameHint = "যেমন: আবদুল্লাহ"
    override val onboardingDefaultName = "মুসলিম বান্দা"
    override val onboardingCityDesc = "আপনার অবস্থানের ওপর ভিত্তি করে সঠিক নামাজের সময়সূচি নির্ধারিত হবে"
    override val onboardingCalcDesc = "সুবহে সাদিক ও আসরের ওয়াক্তের সঠিক হিসাব পদ্ধতি বেছে নিন"
    override val onboardingNotifDesc = "৫ ওয়াক্ত নামাজের সময় শান্ত রিমাইন্ডার পান"
    override val getStartedLabel = "শুরু করুন"
    override val cityInputLabel = "শহরের নাম"
    override val latInputLabel = "অক্ষাংশ (-৯০ থেকে ৯০)"
    override val lngInputLabel = "দ্রাঘিমাংশ (-১৮০ থেকে ১৮০)"
    override val tzInputLabel = "টাইমজোন (যেমন: Asia/Dhaka)"
    override val navHistory = "হিস্ট্রি"
    override val navQada = "কাজা"
    override val navSettings = "সেটিংস"
    override val statusQadaAuto = "কাজা (স্বয়ংক্রিয়)"
    override val prayerModeLabel = "নামাজের ধরন"
    override val prayerTimingLabel = "আদায়ের সময়"
    override val timingOnTime = "ওয়াক্তের মধ্যে"
    override val timingLate = "দেরিতে"
    override val howPrayedHint = "সংক্ষিপ্ত মন্তব্য বা কীভাবে আদায় করেছেন..."
    override val sunnahChecklistLabel = "সুন্নত ও নফল চেকলিস্ট"
    override val undoAction = "আনডু"
    override val undoDoneToast = "সর্বশেষ পরিবর্তন পূর্বাবস্থায় ফিরিয়ে আনা হয়েছে"
    override val recentChangeUndoLabel = "সর্বশেষ পরিবর্তন ফিরিয়ে আনুন"
    override val qadaPlannerTitle = "স্মার্ট কাজা প্ল্যানার"
    override val qadaFreeDateLabel = "কাজা-মুক্ত আনুমানিক তারিখ"
    override val qadaFreeAlready = "আলহামদুলিল্লাহ! কোনো পেন্ডিং কাজা নেই"
    override val qadaItemizedTitle = "তারিখভিত্তিক বাকি কাজা তালিকা"
    override val qadaCompleteBtn = "আদায় সম্পন্ন"
    override val qadaOriginalDateLabel = "মূল তারিখ"
    override val qadaBulkAddTitle = "একসাথে কাজা যোগ করুন"
    override val qadaPubertyCalcTitle = "বালেগ হওয়ার পর থেকে হিসাব"
    override val pubertyYearsLabel = "আনুমানিক বাদ পড়া বছর"
    override val pubertyMonthsLabel = "অতিরিক্ত মাস"
    override val pubertyAlreadyPctLabel = "এর মধ্যে কত শতাংশ পড়েছেন (%)"
    override val pubertyCalculateBtn = "হিসাব দেখুন"
    override val pubertyApplyBtn = "কাজা তালিকায় যোগ করুন"
    override val excusedPeriodsTitle = "সফর / অসুস্থতা / প্রাইভেট মোড"
    override val excuseTravel = "সফর"
    override val excuseIllness = "অসুস্থতা"
    override val excuseMenstrualPrivate = "প্রাইভেট ওযর মোড"
    override val excuseStartDate = "শুরুর তারিখ (YYYY-MM-DD)"
    override val excuseEndDate = "শেষের তারিখ (YYYY-MM-DD)"
    override val excuseAddBtn = "সময়কাল যোগ করুন"
    override val aiModeAction = "অ্যাকশন মোড"
    override val aiModeChat = "চ্যাট মোড"
    override val aiModelBalanced = "ব্যালান্সড"
    override val aiModelFast = "ফাস্ট"
    override val aiVoiceMicHint = "বাংলায় ভয়েস বলুন"
    override val aiVoiceListening = "শুনছি... কথা বলুন"
    override val aiVoicePermissionRequired = "ভয়েস ইনপুটের জন্য মাইক্রোফোন অনুমতি প্রয়োজন"
    override val aiWeeklyInsightTitle = "সাপ্তাহিক AI পর্যালোচনা"
    override val aiGenerateInsightBtn = "সাপ্তাহিক বিশ্লেষণ দেখুন"
    override val aiBatchConfirmTitle = "প্রস্তাবিত কাজগুলো নিশ্চিত করুন"
    override val aiConfirmAllBtn = "সবগুলো নিশ্চিত ও সংরক্ষণ"
    override val tasbihTitle = "ডিজিটাল তসবিহ"
    override val tasbihReset = "রিসেট"
    override val tasbihTapHint = "ট্যাপ করে যিকির গণনা করুন"
    override val tasbihLifetimeLabel = "সর্বমোট"
    override val qiblaLiveTitle = "লাইভ কিবলা কম্পাস"
    override val qiblaCalibrateHint = "সঠিক দিক পেতে ফোনটি ৮-আকারে ঘোরান ও সমতল রাখুন"
    override val qiblaAlignedLabel = "কিবলা বরাবর (কাবা অভিমুখী)"
    override val qiblaDegreesAway = "কিবলা কোণ"
    override val qiblaTasbihTitle = "কিবলা ও তসবিহ"
    override val aladhanSyncTitle = "Aladhan অনলাইন সিঙ্ক"
    override val aladhanSyncToggle = "স্বয়ংক্রিয় Aladhan সময় সিঙ্ক"
    override val aladhanSyncNow = "এখনই সিঙ্ক করুন"
    override val aladhanCachedBadge = "ক্যাশ/অফলাইন প্রস্তুত"
    override val exportJson = "JSON ব্যাকআপ"
    override val importBackupBtn = "JSON/CSV ইমপোর্ট"
    override val appLockTitle = "অ্যাপ লক (PIN ও বায়োমেট্রিক)"
    override val appLockPinPrompt = "৪ সংখ্যার PIN দিন"
    override val appLockSetPin = "PIN সেট ও চালু করুন"
    override val appLockEnterPin = "অ্যাপ আনলক করতে PIN দিন"
    override val appLockDisable = "অ্যাপ লক বন্ধ করুন"
    override val appLockBiometricToggle = "বায়োমেট্রিক / ফিঙ্গারপ্রিন্ট আনলক"
    override val appLockWrongPin = "ভুল PIN দিয়েছেন, আবার চেষ্টা করুন"
    override val appLockUnlockWithBiometric = "বায়োমেট্রিক দিয়ে আনলক"
    override val badgesTitle = "ইবাদতের মাইলফলক"
    override val jamaatRateLabel = "জামাতের হার"
    override val excusedBadgeLabel = "ওযরকৃত দিন"
    override val auditLogTitle = "সাম্প্রতিক পরিবর্তনের লগ"
    override val startupErrorTitle = "অ্যাপ চালু করতে সমস্যা হয়েছে"
    override val startupErrorSubtitle = "স্থানীয় ডেটা বা সেটিংস লোড করার সময় ত্রুটি ঘটেছে। আবার চেষ্টা করুন অথবা ক্ষতিগ্রস্ত লোকাল ডেটা রিসেট করুন।"
    override val startupResetLocalBtn = "ক্ষতিগ্রস্ত ডেটা রিসেট করুন"
    override val startupErrorDetailsLabel = "ত্রুটির বিবরণ"
    override val startupPreviousCrashBanner = "আগের বার অ্যাপ অপ্রত্যাশিতভাবে বন্ধ হয়েছিল — সেফ মোডে চালু হয়েছে"
    override val appTagline = "নামাজ • হিসাব • সুন্দর জীবন"
    override val greetingDuaSubtitle = "আল্লাহ আপনার নামাজ কবুল করুন এবং সর্বদা সঠিক পথ দেখান।"
    override val viewScheduleAction = "সময়সূচি"
    override val currentStreakLabel = "বর্তমান ধারাবাহিকতা"
    override val keepGoingLabel = "এগিয়ে চলুন!"
    override val totalPrayersLabel = "মোট নামাজ"
    override val alhamdulillahLabel = "আলহামদুলিল্লাহ!"
    override val todaysPrayerScheduleTitle = "আজকের নামাজের সময়সূচি"
    override val doneShortLabel = "আদায়"
    override val islamicToolsTitle = "ইসলামিক টুলস"
    override val tasbihCounterLabel = "তাসবিহ"
    override val duaCollectionLabel = "দোয়া ও লাইব্রেরি"
}

object EnglishStrings : AppStrings {
    override val appName = "NAMAZ AI TRACKING"
    override val navHome = "Home"
    override val navPrayer = "Prayers"
    override val navCalendar = "Insights"
    override val navAi = "Salah AI"
    override val navProfile = "Profile"
    override val greetingSalam = "Assalamu Alaikum"
    override val nextPrayer = "Next Prayer"
    override val remainingTime = "Remaining"
    override val todaysProgress = "Today's Worship"
    override val fardPrayersCountLabel = "Today's Fard Prayers"
    override val fardRakatCompleted = "Fard Rakat Prayed"
    override val totalFardRakat = "Total Fard Rakat"
    override val jamaatCount = "Jamaat"
    override val individualCount = "Alone"
    override val sunnahNaflRakat = "Sunnah & Nafl"
    override val dailyCompletionRate = "Daily Completion"
    override val todaysPrayers = "Five Daily Prayers"
    override val confirmPrayer = "Mark Done"
    override val updatePrayer = "Update"
    override val prayedInJamaat = "Prayed in Jamaat"
    override val prayedIndividually = "Prayed Individually"
    override val details = "Details"
    override val dailyAmalSummary = "Daily Amal"
    override val weeklyProgress = "Weekly Progress"
    override val aiInsight = "Daily Reflection"
    override val quickActions = "Quick Access"
    override val qadaManager = "Qada Prayers"
    override val islamicLibrary = "Islamic Library"
    override val diaryAndRamadan = "Diary & Ramadan"
    override val backupAndExport = "Backup & Export"
    override val streakDays = "Day Streak"
    override val personalBest = "Best Streak"
    override val fajr = "Fajr"
    override val dhuhr = "Dhuhr"
    override val asr = "Asr"
    override val maghrib = "Maghrib"
    override val isha = "Isha"
    override val sunrise = "Sunrise"
    override val sehriEnd = "Sehri Ends"
    override val iftar = "Iftar"
    override val statusCompleted = "Completed"
    override val statusJamaat = "Jamaat"
    override val statusIndividual = "Individual"
    override val statusQada = "Qada"
    override val statusNotPrayed = "Pending"
    override val statusNotApplicable = "N/A"
    override val fard = "Fard"
    override val sunnahBefore = "Sunnah (Before)"
    override val sunnahAfter = "Sunnah (After)"
    override val nafl = "Nafl"
    override val witr = "Witr"
    override val save = "Save"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override val edit = "Edit"
    override val addManualEntry = "Add Manual Record"
    override val manualNoteHint = "Write a personal reflection or note..."
    override val locationDetect = "Detect GPS"
    override val selectCity = "Select City"
    override val calculationMethod = "Calculation Method"
    override val asrMethod = "Asr Juristic Method"
    override val hanafi = "Hanafi"
    override val shafi = "Shafi'i / Standard"
    override val notificationsTitle = "Prayer Alerts"
    override val aiAssistantTitle = "Salah AI Companion"
    override val aiDisclaimer = "Responses cite Quran & authentic Hadith where known. Consult a qualified scholar for complex rulings."
    override val aiPlaceholder = "Ask about Salah, Islamic guidance, or your progress..."
    override val aiSend = "Send"
    override val aiClearHistory = "Clear Chat"
    override val aiShareStatsToggle = "Share prayer & amal statistics with AI"
    override val confirmActionTitle = "Confirm Prayer Entry"
    override val confirmActionYes = "Apply & Save"
    override val googleSignIn = "Sign in with Google"
    override val googleSignOut = "Sign Out"
    override val backupNow = "Backup Now"
    override val restoreNow = "Restore Cloud"
    override val exportPdf = "Export PDF"
    override val exportCsv = "Export CSV"
    override val ramadanMode = "Ramadan Mode"
    override val personalDiary = "Personal Islamic Diary"
    override val qiblaDirection = "Qibla"
    override val settings = "Profile & Settings"
    override val languageLabel = "Language"
    override val themeLabel = "Appearance"
    override val fontSizeLabel = "Text Size"
    override val dailyAmalNav = "Daily Amal"
    override val historyTab = "History"
    override val calendarTab = "Calendar"
    override val analyticsTab = "Analytics"
    override val dayDetailTitle = "Day Summary"
    override val viewFullDayDetail = "Open Full Day Detail"
    override val rakatBreakdown = "Rakat Breakdown"
    override val prayedVsTarget = "Prayed / Target"
    override val notesLabel = "Notes"
    override val masnunAmalLabel = "Masnun & Daily Amal"
    override val qadaLogsLabel = "Qada Logs"
    override val diarySectionLabel = "Diary & Ramadan"
    override val statusSectionLabel = "Prayer Status"
    override val copyAction = "Copy"
    override val shareAction = "Share"
    override val copiedToast = "Copied to clipboard"
    override val dismissAction = "Dismiss"
    override val retryAction = "Retry"
    override val emptyHistoryTitle = "No prayer records yet"
    override val emptyHistorySubtitle = "Tap any prayer on Home or Calendar to log today's or past prayers."
    override val emptyLibraryTitle = "No matching entries"
    override val emptyLibrarySubtitle = "Try a different keyword or select another category."
    override val emptyBackupTitle = "No backup activity yet"
    override val emptyBackupSubtitle = "Sign in with Google to safely back up and sync your worship records."
    override val emptyQadaLogs = "No Qada completions logged yet"
    override val emptyDiaryHistory = "No previous diary reflections saved yet"
    override val lastBackupLabel = "Last Backup"
    override val noBackupYet = "No backup created yet"
    override val livePreviewLabel = "Live Preview"
    override val stepNext = "Continue"
    override val stepBack = "Back"
    override val stepLabel = "Step"
    override val tapToMarkDone = "Tap a prayer to mark done"
    override val targetLabel = "Target"
    override val remainingLabel = "Remaining"
    override val completedLabel = "Completed"
    override val daysUnit = "days"
    override val rakatUnit = "Rakat"
    override val minutesShort = "min"
    override val allLabel = "All"
    override val addLabel = "Add"
    override val todayLabel = "Today"
    override val inspireMoreLabel = "Inspire"
    override val motivationFallback = "Consistent five daily prayers bring serenity and barakah to your day. Keep nurturing your connection with Allah."
    override val deleteRecordQuestion = "Remove this prayer record?"
    override val customLocationTitle = "Custom Coordinates"
    override val coordinatesLabel = "Coordinates"
    override val highLatitudeLabel = "High Latitude Adjustment"
    override val manualAdjustmentLabel = "Manual Time Adjustments (min)"
    override val globalLabel = "Global"
    override val todayTimetableTitle = "Today's Prayer Timetable"
    override val lastUpdatedLabel = "Last updated"
    override val allowPermissionLabel = "Allow"
    override val atStartTimeLabel = "At prayer start time"
    override val silentNotifLabel = "Silent Notification"
    override val preReminderLabel = "Pre-reminder"
    override val postReminderLabel = "Post-prayer reminder"
    override val dailyAmalTitle = "Daily Islamic Habit Tracker"
    override val dailyAmalSubtitle = "Track Quran, Dhikr, Nafl & custom spiritual goals"
    override val addCustomAmalTitle = "Add Custom Amal"
    override val amalNameLabel = "Habit Name"
    override val dailyTargetLabel = "Daily Target"
    override val amalUnitLabel = "Unit (e.g. times, pages)"
    override val manualEntryDesc = "Select a date and tap any Waqt to log or update past records"
    override val rakatTemplatesTitle = "Rakat Templates (Customizable)"
    override val sunnahTrackingOn = "Sunnah ON"
    override val sunnahTrackingOff = "Sunnah OFF"
    override val recentPrayerHistory = "Recent Prayer History"
    override val allFivePrayed = "All 5 Prayed"
    override val partialPrayed = "Partial"
    override val noRecordLabel = "No Record"
    override val totalFardPrayersLabel = "Total Fard Prayers"
    override val totalFardRakatLabel = "Total Fard Rakat"
    override val totalSunnahRakatLabel = "Total Sunnah Rakat"
    override val totalNaflRakatLabel = "Total Nafl Rakat"
    override val qadaCompletedLabel = "Qada Completed"
    override val dailyAverageLabel = "Daily Average Rate"
    override val worshipInsightsTitle = "Worship Insights"
    override val mostConsistentWaqt = "Most Consistent Waqt"
    override val mostMissedWaqt = "Most Missed Waqt"
    override val monthOverMonth = "Month-over-Month Change"
    override val bestWeekday = "Most Consistent Weekday"
    override val weeklyChartTitle = "Weekly Prayer Completion"
    override val monthlyTrendTitle = "30-Day Consistency Trend"
    override val waqtComparisonTitle = "Five Waqt Comparison (30 Days)"
    override val jamaatVsAloneTitle = "Jamaat vs Individual Prayer"
    override val rakatStatsTitle = "Rakat Stats & Daily Amal Progress"
    override val yearlyChartTitle = "Yearly Monthly Consistency"
    override val emptyAnalyticsTitle = "Not enough records yet"
    override val emptyAnalyticsSubtitle = "Track prayers from Home or Calendar to unlock rich analytics and trends."
    override val tapChartHint = "Tap any bar or point to inspect values"
    override val qadaSubtitle = "Enter and track the Qada counts you personally know and plan to make up."
    override val remainingQadaInput = "Remaining Qada Count"
    override val dailyTargetInput = "Daily Target Plan"
    override val logOneCompleted = "+1 Done"
    override val fastedTodayLabel = "Fasted Today"
    override val taraweehRakatLabel = "Taraweeh Rakat"
    override val quranJuzLabel = "Quran Juz Completed"
    override val goodDeedLabel = "Good deed / Sadaqah today"
    override val tomorrowGoalLabel = "Tomorrow's spiritual goal"
    override val lessonLearnedLabel = "Reflection / lesson learned"
    override val fastedBadge = "Fasted ✓"
    override val librarySearchHint = "Search Duas, Surahs, Hadith..."
    override val aiWelcomeTitle = "Assalamu Alaikum! I am Salah AI Companion"
    override val aiWelcomeSubtitle = "Ask me to analyze your Salah progress, answer Quran & Hadith questions, or prepare a prayer confirmation card."
    override val aiThinking = "Thinking..."
    override val aiSavedAction = "Saved to Prayer Record"
    override val aiErrorDefault = "Unable to generate a response right now. Please try again."
    override val personalProfileTitle = "Personal Profile"
    override val displayNameInput = "Display Name"
    override val connectedAccountLabel = "Signed in"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val themeRoyalEmerald = "Royal Emerald"
    override val ramadanModeSubtitle = "Sehri, Iftar, fasting & Taraweeh tracking"
    override val backupNavSubtitle = "Google backup, restore, PDF & CSV"
    override val qadaNavSubtitle = "Manage & track Qada prayers"
    override val libraryNavSubtitle = "Duas, Wudu, Surahs & verified Hadith"
    override val diaryNavSubtitle = "Islamic diary, Sehri, Iftar & Taraweeh"
    override val clearLocalTitle = "Clear Local Tracking Data"
    override val clearLocalSubtitle = "Remove local prayer, amal, and diary records"
    override val clearLocalConfirmTitle = "Clear all local data?"
    override val clearLocalConfirmBody = "This will remove local prayer, amal, qada, diary, and AI chat history on this device. Cloud backups remain untouched unless deleted separately."
    override val livePreviewSampleText = "Indeed, prayer has been decreed upon the believers at specified times."
    override val cloudSyncTitle = "Google Account Cloud Backup"
    override val signInBenefitText = "Sign in with Google to securely back up and restore your prayers, habits, Qada, and diary across devices."
    override val signedInSuccess = "Signed in with Google"
    override val signedOutSuccess = "Signed out"
    override val autoBackupLabel = "Automatic Cloud Backup"
    override val restoreConflictTitle = "Cloud Restore & Conflict Resolution"
    override val conflictLatestWins = "Latest Wins"
    override val conflictOverwriteLocal = "Overwrite Local"
    override val conflictKeepLocal = "Keep Local"
    override val deleteCloudLabel = "Delete Cloud"
    override val deleteCloudConfirmTitle = "Delete Cloud Backup?"
    override val deleteCloudConfirmBody = "This permanently deletes your Firestore cloud backup under your Google account. Local data on this device remains safe."
    override val offlineExportTitle = "Offline Report Export"
    override val backupHistoryTitle = "Recent Backup & Restore History"
    override val recordsUnit = "records"
    override val onboardingTagline = "Personal Salah, Daily Amal & Worship Companion"
    override val onboardingNameHint = "e.g., Abdullah"
    override val onboardingDefaultName = "Servant of Allah"
    override val onboardingCityDesc = "Prayer timings adjust accurately to your city and coordinates"
    override val onboardingCalcDesc = "Select the calculation convention & juristic Asr method you follow"
    override val onboardingNotifDesc = "Receive calm, timely reminders for all five daily prayers"
    override val getStartedLabel = "Get Started"
    override val cityInputLabel = "City"
    override val latInputLabel = "Latitude (-90..90)"
    override val lngInputLabel = "Longitude (-180..180)"
    override val tzInputLabel = "TimeZone (e.g., Asia/Dhaka)"
    override val navHistory = "History"
    override val navQada = "Qada"
    override val navSettings = "Settings"
    override val statusQadaAuto = "Qada (Auto)"
    override val prayerModeLabel = "Prayer Mode"
    override val prayerTimingLabel = "Prayer Timing"
    override val timingOnTime = "On Time"
    override val timingLate = "Late"
    override val howPrayedHint = "Short note on how you prayed..."
    override val sunnahChecklistLabel = "Sunnah & Nafl Checklist"
    override val undoAction = "Undo"
    override val undoDoneToast = "Last prayer change reverted"
    override val recentChangeUndoLabel = "Undo last prayer change"
    override val qadaPlannerTitle = "Smart Qada Planner"
    override val qadaFreeDateLabel = "Estimated Qada-Free Date"
    override val qadaFreeAlready = "Alhamdulillah! Zero pending Qada"
    override val qadaItemizedTitle = "Pending Missed Prayers by Date"
    override val qadaCompleteBtn = "Mark Made Up"
    override val qadaOriginalDateLabel = "Original Date"
    override val qadaBulkAddTitle = "Bulk Add Qada Prayers"
    override val qadaPubertyCalcTitle = "Since Puberty Estimator"
    override val pubertyYearsLabel = "Estimated Missed Years"
    override val pubertyMonthsLabel = "Extra Months"
    override val pubertyAlreadyPctLabel = "Already Prayed (%)"
    override val pubertyCalculateBtn = "Calculate"
    override val pubertyApplyBtn = "Apply to Qada Plan"
    override val excusedPeriodsTitle = "Travel / Illness / Private Mode"
    override val excuseTravel = "Travel"
    override val excuseIllness = "Illness"
    override val excuseMenstrualPrivate = "Private Excused Mode"
    override val excuseStartDate = "Start Date (YYYY-MM-DD)"
    override val excuseEndDate = "End Date (YYYY-MM-DD)"
    override val excuseAddBtn = "Save Excused Period"
    override val aiModeAction = "Action Mode"
    override val aiModeChat = "Chat Mode"
    override val aiModelBalanced = "Balanced"
    override val aiModelFast = "Fast"
    override val aiVoiceMicHint = "Speak in Bangla or English"
    override val aiVoiceListening = "Listening... speak now"
    override val aiVoicePermissionRequired = "Microphone permission is required for voice input"
    override val aiWeeklyInsightTitle = "Gentle Weekly AI Insight"
    override val aiGenerateInsightBtn = "Generate Weekly Insight"
    override val aiBatchConfirmTitle = "Review & Confirm Actions"
    override val aiConfirmAllBtn = "Confirm & Apply All"
    override val tasbihTitle = "Digital Tasbih"
    override val tasbihReset = "Reset"
    override val tasbihTapHint = "Tap ring to count Dhikr"
    override val tasbihLifetimeLabel = "Lifetime"
    override val qiblaLiveTitle = "Live Qibla Compass"
    override val qiblaCalibrateHint = "Hold device flat and move in a figure-8 to calibrate"
    override val qiblaAlignedLabel = "Facing Qibla (Kaaba)"
    override val qiblaDegreesAway = "Qibla Bearing"
    override val qiblaTasbihTitle = "Qibla & Tasbih"
    override val aladhanSyncTitle = "Aladhan Online Sync"
    override val aladhanSyncToggle = "Sync prayer timings with Aladhan"
    override val aladhanSyncNow = "Sync Now"
    override val aladhanCachedBadge = "Cached / Offline Ready"
    override val exportJson = "JSON Backup"
    override val importBackupBtn = "Import JSON/CSV"
    override val appLockTitle = "App Lock (PIN & Biometric)"
    override val appLockPinPrompt = "Enter 4-digit PIN"
    override val appLockSetPin = "Enable App Lock"
    override val appLockEnterPin = "Enter PIN to unlock"
    override val appLockDisable = "Disable App Lock"
    override val appLockBiometricToggle = "Biometric / Fingerprint Unlock"
    override val appLockWrongPin = "Incorrect PIN, please try again"
    override val appLockUnlockWithBiometric = "Unlock with Biometrics"
    override val badgesTitle = "Worship Milestones"
    override val jamaatRateLabel = "Jamaat Rate"
    override val excusedBadgeLabel = "Excused Days"
    override val auditLogTitle = "Recent Prayer Audit Log"
    override val startupErrorTitle = "Unable to Start SalahTrack"
    override val startupErrorSubtitle = "An unexpected startup error occurred while loading local data. Retry or reset corrupted local storage."
    override val startupResetLocalBtn = "Reset Corrupted Data"
    override val startupErrorDetailsLabel = "Error Details"
    override val startupPreviousCrashBanner = "Recovered from a previous unexpected crash"
    override val appTagline = "Pray • Track • Live Better"
    override val greetingDuaSubtitle = "May Allah accept your prayers and guide you always."
    override val viewScheduleAction = "View Time"
    override val currentStreakLabel = "Current Streak"
    override val keepGoingLabel = "Keep going!"
    override val totalPrayersLabel = "Total Prayers"
    override val alhamdulillahLabel = "Alhamdulillah!"
    override val todaysPrayerScheduleTitle = "Today's Prayer Schedule"
    override val doneShortLabel = "Done"
    override val islamicToolsTitle = "Islamic Tools"
    override val tasbihCounterLabel = "Tasbih Counter"
    override val duaCollectionLabel = "Dua & Library"
}

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.BN) BengaliStrings else EnglishStrings
