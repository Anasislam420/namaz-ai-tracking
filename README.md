# SalahTrack AI — Personal Islamic Worship Management System

SalahTrack AI is an offline-first, AI-powered Islamic prayer (Salah), Smart Qada, Daily Amal, Qibla, and Worship Analytics companion for Android, built with **Kotlin + Jetpack Compose + Material 3 + Room SQLite + Firebase AI Logic (Gemini)**.

## Architecture & Tech Stack Choice

- **Native Android (Kotlin + Jetpack Compose)**: Preferred over cross-platform wrappers so exact astronomical prayer calculation, `AlarmManager` notifications, home-screen `AppWidgetProvider`, live `SensorManager` Qibla magnetometer compass, `SpeechRecognizer` Bangla/English voice dictation, and `AndroidKeyStore` + `BiometricPrompt` security operate directly with zero bridge overhead.
- **Offline-First Local Database (`Room v2`)**: All writes save locally first in SQLite with automatic `MIGRATION_1_2` schema upgrades and transactional audit logging.
- **Optional Cloud Sync & Keyless Gemini AI**:
  - `CloudBackupRepository` + Google `CredentialManager` (optional cloud backup/restore with conflict resolution).
  - `GeminiAiRepository` via `Firebase.ai` + App Check (no client-side API key needed), supporting **Action Mode** (multi-tool structured confirmations), **Chat Mode**, **Balanced (`gemini-4-hydrogen`) / Fast (`gemini-3.5-flash-lite`)** model tiers, and Weekly Gentle AI Insights.
- **Bilingual i18n**: Complete Bengali (default, with `০-৯` numeral localization and `Hind Siliguri` font) and English (`Plus Jakarta Sans`) plus Arabic (`Amiri`) typography across Light, Dark, and Royal Emerald themes.

## Folder Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Navigation Compose (5 tabs + secondary screens), App Lock overlay, ON_RESUME reconciliation
├── data/
│   ├── local/
│   │   ├── SalahTrackDatabase.kt    # Room v2 + MIGRATION_1_2
│   │   ├── SalahTrackDao.kt         # Transactional upsertPrayerWithRakats + audit logs + Qada debt
│   │   └── DatabaseSeeder.kt        # Default templates, Amal targets, Qada & Tasbih presets
│   ├── model/
│   │   ├── Enums.kt                 # Waqt (with WITR), PrayerStatus, PrayerMode, ExcuseType, AiAgentMode, AiModelTier
│   │   ├── Entities.kt              # Room entities including QadaDebtItemEntity, PrayerAuditLogEntity, ExcusedPeriodEntity, TasbihStateEntity
│   │   └── VerifiedLibraryData.kt   # Duas, Wudu, Surah & Hadith library
│   └── remote/
│       ├── AladhanApiClient.kt      # Optional Aladhan API timetable fetch with offline astronomical fallback
│       ├── GeminiAiRepository.kt    # Dual-mode streaming Gemini AI + structured tool-plan parser
│       ├── CloudBackupRepository.kt # Optional Firestore backup & restore
│       └── GoogleAuthManager.kt     # Credential Manager Google Sign-In + App Check
├── domain/
│   ├── PrayerStatusStateMachine.kt  # Deterministic transitions, idempotency, Sunnah checklist & undo snapshots
│   ├── AutoQadaReconciler.kt        # Expired Waqt detection, Excused period guard, Puberty & Qada-Free calculators
│   ├── PrayerTimeEngine.kt          # Offline solar prayer times, Qibla bearing & DayPhase calculation
│   ├── AgentToolParser.kt           # Safe multi-tool JSON plan decoder/encoder
│   ├── AnalyticsCalculator.kt       # Fard vs Witr/Sunnah/Nafl aggregation, streaks & trends
│   └── HijriCalendarHelper.kt       # Hijri date formatting
├── security/AppLockManager.kt       # AndroidKeyStore AES/GCM + salted SHA-256 PIN + BiometricPrompt
├── export/ReportExporter.kt         # JSON backup/import + CSV import/export + PDF report generation
├── notifications/                   # Exact prayer alarms, quick-mark action & AutoQadaJobService
├── widget/PrayerWidgetProvider.kt   # Home screen prayer progress & countdown widget
└── ui/
    ├── MainViewModel.kt             # Reactive StateFlows & coroutine business actions
    ├── theme/                       # Material 3 Emerald/Navy/Gold light, dark & Royal Emerald palettes
    ├── components/UiComponents.kt   # SkyMosqueHeroCard, IslamicProgressRing, PrayerDetailBottomSheet
    └── screens/                     # Home, Calendar/Analytics, Qada, AI Assistant, Profile, Qibla & Tasbih, AppLock, Library, Diary, Backup
```

## 4-State Prayer State Machine

- `NOT_PRAYED` → `INDIVIDUAL` / `JAMAAT` (Prayed in window or updated)
- `NOT_PRAYED` → `QADA_AUTO` (Auto-flagged by `AutoQadaReconciler` when Waqt window expires unless covered by an active `ExcusedPeriodEntity`)
- `QADA_AUTO` / `NOT_PRAYED` → `QADA` (Made up later, settling itemized `QadaDebtItemEntity`)
- Any status → `NOT_APPLICABLE` (Travel / Illness / Private Excused period)
- Every mutation writes a JSON snapshot to `PrayerAuditLogEntity`, powering **1-tap Undo**.

## Testing & Debug APK

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.ExampleUnitTest" --tests "com.example.PrayerStateMachineTest"
./gradlew :app:assembleDebug
```

Built debug APK artifacts are placed at:
- `.build-outputs/app-debug.apk`
- `APK_DOWNLOAD/app-debug.apk`
