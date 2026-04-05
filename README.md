# 🕉️ Brahmacharya — Self-Discipline & Mindfulness Tracker

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-brightgreen)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-blue)](https://developer.android.com/about/versions)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> **Brahmacharya** is a privacy-first, fully offline Android application designed to support individuals on their journey of self-discipline, mindfulness, and inner growth. It provides streak tracking, journaling, goal setting, progress analytics, and daily inspiration — all secured locally on the device.

---

## Table of Contents

- [Overview](#overview)
- [Feature Set](#feature-set)
  - [Onboarding](#1-onboarding)
  - [Dashboard](#2-dashboard)
  - [Streak Tracker](#3-streak-tracker)
  - [Journal](#4-journal)
  - [Goals](#5-goals)
  - [Analytics](#6-analytics)
  - [Resources](#7-resources)
  - [Settings](#8-settings)
  - [User Profile](#9-user-profile)
  - [Daily Quotes](#10-daily-quotes)
  - [Home Screen Widget](#11-home-screen-widget)
  - [Background Workers](#12-background-workers)
  - [Security](#13-security)
- [Architecture](#architecture)
  - [Module Graph](#module-graph)
  - [Layer Responsibilities](#layer-responsibilities)
  - [Data Flow](#data-flow)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Build Variants](#build-variants)
- [Testing](#testing)
- [Security Design](#security-design)
- [Contributing](#contributing)

---

## Overview

Brahmacharya is a deeply personal tracker built around the ancient practice of self-mastery. The app is intentionally **offline-first** and **privacy-centric** — no accounts, no cloud sync, no analytics trackers. All data lives on the user's device, optionally encrypted with SQLCipher.

Key design principles:
- **Offline-first**: Every feature works completely without a network connection.
- **Privacy by default**: No data leaves the device. Sensitive preferences are stored in encrypted SharedPreferences.
- **Extensible domain model**: Clean separation between domain rules, data persistence, and UI allows each layer to evolve independently.
- **Declarative UI**: 100% Jetpack Compose with a single-activity architecture and type-safe navigation.

---

## Feature Set

### 1. Onboarding

A 5-page horizontal pager that introduces the app on first launch.

| Page | Title | Description |
|------|-------|-------------|
| 1 | Welcome to Brahmacharya | Sets tone and purpose |
| 2 | Track Your Streak | Explains daily check-in and calendar |
| 3 | Reflect & Journal | Introduces private, encrypted journaling |
| 4 | Set Meaningful Goals | Explains goal creation and templates |
| 5 | See Your Progress | Previews charts and milestones |

- Skip / Next navigation with animated page dots.
- "Get Started" marks onboarding as completed and is stored persistently via DataStore; the user will never see it again.
- ViewModel (`OnboardingViewModel`) saves the `onboardingCompleted` flag asynchronously.

---

### 2. Dashboard

The home screen aggregates the most important state at a glance:

- **Current streak counter** with daily check-in status.
- **Quick-access cards** to Tracker, Journal, Goals, and Resources.
- **Daily motivational quote** drawn from a curated collection of 80+ quotes (rotated daily by day-of-year).
- **Navigation shortcut** to Settings.

---

### 3. Streak Tracker

The core feature. Users mark each day as successful to build and maintain their streak.

#### Daily Check-in
- One check-in per calendar day (guard is enforced at the domain layer).
- **Mood selection** — choose from five mood levels:
  | Value | Emoji | Label |
  |-------|-------|-------|
  | 1 | 😢 | Very Bad |
  | 2 | 😕 | Bad |
  | 3 | 😐 | Neutral |
  | 4 | 🙂 | Good |
  | 5 | 😊 | Very Good |
- Optional free-text **notes** field (up to ~500 chars in practice).
- Once checked in, the UI replaces the form with a confirmation card.

#### Interactive Calendar
- Month-by-month calendar showing:
  - Filled primary-color circle: successful check-in day.
  - Outlined circle: today (current day, not yet checked in).
  - Empty cell: missed or future day.
- Previous/Next month navigation; data for each month is loaded lazily.

#### Streak Statistics (inline)
| Stat | Description |
|------|-------------|
| Current Streak | Consecutive successful days |
| Best Streak | All-time longest streak |
| Success Rate | `successfulDays / totalDays × 100` |

---

### 4. Journal

A private journaling system with rich metadata.

#### Journal Entry Fields
| Field | Type | Notes |
|-------|------|-------|
| Title | String | Max 200 characters |
| Content | String | Max 5,000 characters |
| Date | Long (epoch ms) | Defaults to today |
| Mood | Enum (Mood) | Optional |
| Tags | List\<String\> | Searchable, free-form |
| Favourite | Boolean | Pinnable entries |

#### Computed Properties
- **Word count** — live character/word counter in the editor.
- **Reading time** — estimated at 200 words/minute (minimum 1 min).

#### Journal Screens
1. **Journal List** — paginated list of all entries, sorted by date descending. Supports search by title/content/tag.
2. **Journal Detail** — full read-only view with edit navigation.
3. **Create / Edit Journal** — shared screen driven by `journalId = null` (create) or an ID (edit).

#### Use Cases
| Use Case | Behaviour |
|----------|-----------|
| `CreateJournalUseCase` | Inserts a new entry; returns the generated ID |
| `UpdateJournalUseCase` | Updates all mutable fields |
| `DeleteJournalUseCase` | Hard-deletes by ID |
| `GetJournalsUseCase` | Returns `Flow<List<Journal>>` sorted by date |
| `SearchJournalsUseCase` | SQLite `LIKE` query across title + content |

---

### 5. Goals

Structured goal tracking with categories, progress, and due dates.

#### Goal Fields
| Field | Type | Notes |
|-------|------|-------|
| Title | String | Max 200 chars |
| Description | String? | Max 500 chars |
| Target Days | Int | Total days to achieve the goal |
| Current Progress | Int | Days completed |
| Start Date | Long | Epoch ms |
| Target Date | Long? | Optional deadline |
| Category | GoalCategory | See below |
| Reminder Enabled | Boolean | Flags future notification |
| Completed | Boolean | Marks goal as done |

#### Goal Categories
| Category | Emoji | Display Name |
|----------|-------|--------------|
| `PERSONAL` | 🌱 | Personal Growth |
| `SPIRITUAL` | 🕉️ | Spiritual |
| `HEALTH` | 💪 | Health & Fitness |
| `MENTAL` | 🧠 | Mental Clarity |
| `DISCIPLINE` | ⚡ | Discipline |
| `CUSTOM` | 🎯 | Custom |

#### Computed Properties
- **`progressPercentage`** — `(currentProgress / targetDays) × 100`, clamped 0–100%.
- **`remainingDays`** — `targetDays - currentProgress`, minimum 0.
- **`isOverdue`** — `targetDate < now && !completed`.

#### Goal Templates
Ten pre-built templates to help users get started quickly:

| Template | Target Days | Category |
|----------|------------|----------|
| 7-Day Brahmacharya Challenge | 7 | Discipline |
| 21-Day Habit Formation | 21 | Personal |
| 30-Day Mental Clarity | 30 | Mental |
| 90-Day Transformation | 90 | Spiritual |
| Daily Morning Meditation | 30 | Spiritual |
| Physical Fitness Month | 30 | Health |
| 100-Day Warrior | 100 | Discipline |
| 365-Day Annual Journey | 365 | Spiritual |
| Cold Shower Challenge | 30 | Health |
| Digital Detox Week | 7 | Mental |

#### Use Cases
| Use Case | Behaviour |
|----------|-----------|
| `CreateGoalUseCase` | Validates and persists a new goal |
| `UpdateGoalProgressUseCase` | Increments or sets `currentProgress` |
| `CompleteGoalUseCase` | Sets `completed = true` and records `completedDate` |
| `GetActiveGoalsUseCase` | Returns `Flow<List<Goal>>` where `completed = false` |

---

### 6. Analytics

A dedicated dashboard for visualising progress over time.

#### Statistics Card
| Metric | Description |
|--------|-------------|
| Current Streak | Live consecutive-day count |
| Longest Streak | All-time personal record |
| Total Successful Days | Count of all check-in days marked successful |
| Total Check-ins | All recorded days, successful or not |
| Success Rate | Percentage rounded to the nearest integer |
| Average Mood | Float average across all moods (1.0–5.0) |
| Next Milestone | Next milestone target and days remaining |

#### Streak Activity Bar Chart
- A custom Compose `Canvas` chart showing the last **30 days** of activity.
- Full-height green bars: successful days.
- 15% height grey bars: missed days.
- No third-party chart dependency — hand-rolled with the Canvas API.

#### Mood Distribution Bar Chart
- Horizontal percentage bars, one per mood level (Very Bad → Very Good).
- Shows count and proportional fill for each mood.

#### Achievements / Milestones
- Milestones are auto-generated when a streak reaches a tracked value.
- Each milestone has a title, optional description, and date earned.
- A 🎉 button on each row deep-links to the **Milestone Celebration Screen**.

#### Milestone Celebration Screen
- Full-screen animated celebration triggered automatically when a new milestone is reached during a session, or manually from the Achievements list.
- Milestone levels tracked: **7, 14, 21, 30, 45, 60, 75, 90, 108, 150, 200, 250, 300, 365** days.

---

### 7. Resources

A curated in-app knowledge base for reading material and guides.

- **Resource list screen** — filterable by category.
- **Resource detail screen** — full content view with a back-navigation control.
- Resources are seeded locally; no network required.
- `GetResourcesUseCase` and `GetResourceByCategoryUseCase` provide typed access.

---

### 8. Settings

The settings screen provides full control over app behaviour.

#### Theme
| Option | Values |
|--------|--------|
| Theme Mode | Light / Dark / Follow System |
| Dynamic Colors | Enabled / Disabled (Material You, Android 12+) |

#### Notifications
| Option | Default | Notes |
|--------|---------|-------|
| Notifications Enabled | `true` | Master toggle |
| Reminder Time | 20:00 (8 PM) | Time-picker backed by DataStore |

#### Security
| Option | Default | Notes |
|--------|---------|-------|
| App Lock | `false` | PIN-based lock on app open |
| Biometric Unlock | `false` | Fingerprint / face unlock |
| Auto-Lock Timeout | 5 min | Options: Immediate, 1, 5, 15, 30, 60 min |

#### Data
- Last backup timestamp display.
- All preferences stored via **Jetpack DataStore** (proto/preferences) — no raw SharedPreferences outside the security module.

---

### 9. User Profile

Accessible from Settings → Profile.

| Field | Description |
|-------|-------------|
| Name | Display name shown on dashboard |
| Motivation Statement | Personal "why" — shown as daily reminder |
| Journey Notes | Private freeform notes about the journey |

Profile data is stored in DataStore alongside other `UserPreferences`.

---

### 10. Daily Quotes

A collection of **80+ curated quotes** from philosophers, spiritual teachers, and leaders — including Marcus Aurelius, Swami Vivekananda, Mahatma Gandhi, Buddha, the Bhagavad Gita, and Stoic philosophers.

- Quotes rotate deterministically by **day-of-year** so every user sees the same quote on the same day.
- `DailyQuotes.getDailyQuote()` is a pure function — no database hit required.
- Each `Quote` carries `text` and `author`.

---

### 11. Home Screen Widget

A resizable Android App Widget that displays the user's current streak directly on the home screen.

- **Widget layout**: Large streak count number + "days streak" / "day streak" label (grammatically correct singular/plural).
- Tapping the widget launches the app directly into `MainActivity`.
- Data is fetched from `StreakRepository.getStatistics()` in a background coroutine on each widget update cycle.
- Implemented as `StreakWidgetProvider` (extends `AppWidgetProvider`), injected with Hilt via `@AndroidEntryPoint`.

---

### 12. Background Workers

Two WorkManager workers run scheduled tasks silently in the background.

#### `DailyReminderWorker`
- Fires at the user-configured reminder time (default: 20:00).
- Publishes a notification on the `daily_reminders` channel if the user has not yet checked in that day.
- Cancels itself gracefully if notifications are disabled in settings.

#### `StreakCheckWorker`
- Runs once daily to check if a milestone has been crossed.
- Publishes celebratory notifications on the `milestones` channel for key milestones:
  - 🎉 First Week Complete! (7 days)
  - 💪 Two Weeks Strong! (14 days)
  - 🌟 Three Weeks of Dedication! (21 days)
  - 🏆 One Month Milestone! (30 days)
  - 🔥 N Day Milestone Reached! (all others)
- Retries with exponential backoff on failure.

#### Notification Channels
| Channel ID | Name | Purpose |
|------------|------|---------|
| `daily_reminders` | Daily Reminders | Check-in nudge |
| `milestones` | Milestones | Streak milestone celebrations |
| `motivation` | Motivation | Reserved for motivational pushes |

---

### 13. Security

Security is a first-class concern. Multiple independent layers protect user data.

| Layer | Implementation |
|-------|---------------|
| **Database encryption** | SQLCipher 4.14.1 — AES-256 encryption of the entire Room database |
| **Passphrase management** | `DatabasePassphraseProvider` generates and stores the database key in Android Keystore-backed EncryptedSharedPreferences |
| **Preference encryption** | `EncryptedPreferencesManager` uses `androidx.security.crypto` (AES256-GCM + AES256-SIV) for sensitive settings |
| **Biometric authentication** | `BiometricAuthManager` — wraps `BiometricPrompt` with `BIOMETRIC_STRONG` constraint |
| **App lock** | `AppLockManager` — PIN-based lock triggered on app open or after the configured auto-lock timeout |
| **Screen security** | `ScreenSecurityManager` — prevents screenshots and screen recording when enabled |

Biometric availability is gracefully detected and surfaced:

```
AVAILABLE → Biometric auth usable
NO_HARDWARE → Hardware not present
HARDWARE_UNAVAILABLE → Temporarily unavailable
NONE_ENROLLED → No biometrics enrolled; prompt user to enroll
UNKNOWN → Unrecognised state
```

---

## Architecture

The project follows **Clean Architecture** with **MVVM** in the presentation layer. This enforces unidirectional data flow and strict separation of concerns.

### Module Graph

```
┌────────────────────────────────────────────────────────────────────┐
│                          :app                                       │
│  (MainActivity, Workers, Widget, Application, DI entry point)       │
└────────────┬───────────────────────────────────────────────────────┘
             │
      ┌──────▼──────┐          ┌──────────────────────┐
      │ :presentation│◄────────│         :di           │
      │ (Screens,    │         │ (RepositoryModule,    │
      │  ViewModels, │         │  DispatcherModule,    │
      │  Navigation) │         │  WorkManagerModule)   │
      └──────┬───────┘         └──────────┬───────────┘
             │                            │
      ┌──────▼──────────────────────────▼─┐
      │              :domain               │
      │  (Models, Repositories (interfaces)│
      │   UseCases)                        │
      └──────────────┬────────────────────┘
                     │
      ┌──────────────▼────────────────────┐
      │              :data                 │
      │  (RepositoryImpl, Mappers)         │
      └──────────────┬────────────────────┘
                     │
      ┌──────────────▼──────────────────────────────┐
      │                  :core                        │
      │  ┌───────────┐ ┌──────────┐ ┌────────────┐  │
      │  │ :database  │ │:datastore│ │  :security │  │
      │  │ (Room,     │ │(DataStore│ │ (Biometric,│  │
      │  │  SQLCipher)│ │ Prefs)   │ │  AppLock,  │  │
      │  └───────────┘ └──────────┘ │  Encrypt)  │  │
      │  ┌───────────┐ ┌────────────┘            │  │
      │  │  :common  │ │ :designsystem            │  │
      │  │(Constants,│ │ (Theme, Colors,          │  │
      │  │ Result,   │ │  Typography, Spacing)    │  │
      │  │ UiState)  │ └────────────────────────────┘│
      │  └───────────┘                               │
      └──────────────────────────────────────────────┘
```

### Layer Responsibilities

| Layer | Module | Responsibility |
|-------|--------|---------------|
| **App** | `:app` | Application wiring, WorkManager scheduling, home-screen widget |
| **Presentation** | `:presentation` | Compose screens, ViewModels, navigation graph |
| **Domain** | `:domain` | Business rules, use cases, repository interfaces, domain models |
| **Data** | `:data` | Repository implementations, entity↔model mappers |
| **DI** | `:di` | Hilt modules binding domain interfaces to data implementations |
| **Database** | `:core:database` | Room database, DAOs, entities, SQLCipher integration |
| **DataStore** | `:core:datastore` | Jetpack DataStore for user preferences |
| **Security** | `:core:security` | Biometric, AppLock, EncryptedPreferences, ScreenSecurity |
| **Common** | `:core:common` | `Result<T>`, `UiState<T>`, `Constants`, `DispatcherProvider` |
| **Design System** | `:core:designsystem` | Material 3 theme, custom colors, typography, spacing, shapes |

### Data Flow

```
User Action
    │
    ▼
Compose Screen  ──event──►  ViewModel
                              │
                              ▼ suspend / Flow
                           UseCase
                              │
                              ▼
                         Repository (interface)
                              │
                              ▼
                    RepositoryImpl  ───►  DAO (Room/SQLCipher)
                              │
                              ◄──── Flow<Entity> / suspend Entity
                              │
                           Mapper (Entity → Domain Model)
                              │
                    ◄──── Flow<Model> / Result<Model>
                              │
                         ViewModel  ──StateFlow──►  Compose Screen
```

All use-case suspend functions return `Result<T>` (either `Success(data)` or `Error(exception)`). Reactive queries return `Flow<T>` directly from the DAO layer and are mapped to domain models in the repository implementation.

---

## Technology Stack

| Category | Library | Version |
|----------|---------|---------|
| Language | Kotlin | 2.1.20 |
| UI Toolkit | Jetpack Compose BOM | 2024.12.01 |
| Navigation | Compose Navigation | 2.8.5 |
| DI | Dagger Hilt | 2.53.1 |
| DI (Compose) | Hilt Navigation Compose | 1.2.0 |
| Database | Room | 2.7.0 |
| DB Encryption | SQLCipher | 4.14.1 |
| SQLite Binding | androidx.sqlite | 2.6.2 |
| Preferences | Jetpack DataStore | 1.1.1 |
| Encrypted Prefs | Security Crypto | 1.1.0-alpha06 |
| Biometric | AndroidX Biometric | 1.2.0-alpha05 |
| Background Work | WorkManager | 2.10.0 |
| Coroutines | Kotlin Coroutines | 1.9.0 |
| Image Loading | Coil | 2.7.0 |
| Animations | Lottie | 6.6.0 |
| Logging | Timber | 5.0.1 |
| Build System | Gradle AGP | 8.10.0 |
| Symbol Processing | KSP | 2.1.20-1.0.31 |

**Minimum SDK**: API 24 (Android 7.0 Nougat)  
**Target / Compile SDK**: API 36

---

## Project Structure

```
Brabhmacharya/
├── app/                            # Application module
│   └── src/main/java/com/brabhmacharya/
│       ├── BrabhmacharyaApplication.kt   # Hilt application
│       ├── MainActivity.kt               # Single Activity
│       ├── di/AppModule.kt               # App-level Hilt bindings
│       ├── navigation/                   # Legacy navigation (deprecated)
│       ├── widget/StreakWidgetProvider.kt # Home screen widget
│       └── worker/
│           ├── DailyReminderWorker.kt
│           └── StreakCheckWorker.kt
│
├── presentation/                   # UI module
│   └── src/main/java/com/presentation/
│       ├── navigation/
│       │   ├── AppNavHost.kt             # NavHost + BottomBar
│       │   ├── BottomNavItem.kt
│       │   └── Screen.kt                 # Route constants
│       ├── screen/
│       │   ├── analytics/AnalyticsScreen.kt
│       │   ├── dashboard/DashboardScreen.kt
│       │   ├── goals/GoalsScreen.kt
│       │   ├── journal/
│       │   │   ├── JournalListScreen.kt
│       │   │   ├── JournalDetailScreen.kt
│       │   │   └── CreateEditJournalScreen.kt
│       │   ├── milestone/MilestoneCelebrationScreen.kt
│       │   ├── onboarding/OnboardingScreen.kt
│       │   ├── profile/ProfileScreen.kt
│       │   ├── resources/
│       │   │   ├── ResourcesScreen.kt
│       │   │   └── ResourceDetailScreen.kt
│       │   ├── settings/SettingsScreen.kt
│       │   └── tracker/TrackerScreen.kt
│       └── viewmodel/                    # All ViewModels
│
├── domain/                         # Business logic module
│   └── src/main/java/com/domain/
│       ├── model/                        # Pure Kotlin domain models
│       │   ├── Goal.kt, GoalTemplate.kt
│       │   ├── Journal.kt
│       │   ├── Milestone.kt
│       │   ├── Quote.kt                  # + DailyQuotes object
│       │   ├── Resource.kt
│       │   ├── Streak.kt                 # + Mood enum
│       │   └── StreakStatistics.kt
│       ├── repository/                   # Interfaces only
│       └── usecase/                      # One class per use case
│
├── data/                           # Data module
│   └── src/main/java/com/data/
│       ├── mapper/                       # Entity ↔ Domain model mappers
│       └── repository/                   # Repository implementations
│
├── di/                             # Dependency Injection module
│   └── src/main/java/com/di/
│       ├── RepositoryModule.kt
│       ├── DispatcherModule.kt
│       └── WorkManagerModule.kt
│
└── core/
    ├── common/                     # Shared utilities
    │   └── Constants.kt, Result.kt, UiState.kt, DispatcherProvider.kt
    ├── database/                   # Room + SQLCipher
    │   ├── AppDatabase.kt
    │   ├── dao/                    # GoalDao, JournalDao, MilestoneDao, StreakDao
    │   └── entity/                 # GoalEntity, JournalEntity, etc.
    ├── datastore/                  # Jetpack DataStore
    │   ├── PreferencesDataSource.kt
    │   └── model/UserPreferences.kt
    ├── security/                   # Security utilities
    │   ├── biometric/BiometricAuthManager.kt
    │   ├── applock/AppLockManager.kt
    │   ├── encryption/
    │   │   ├── DatabasePassphraseProvider.kt
    │   │   └── EncryptedPreferencesManager.kt
    │   └── screen/ScreenSecurityManager.kt
    └── designsystem/               # Material 3 theme
        └── theme/                  # Colors, Typography, Spacing, Shapes
```

---

## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2) or newer
- JDK 17+
- Android SDK with API 36 and Build Tools 35+

### Clone & Open

```bash
git clone https://github.com/SureendraPaatel/Brabhmacharya.git
cd Brabhmacharya
```

Open the project root in Android Studio. Gradle sync will download all dependencies automatically.

### Run

Select the `app` module run configuration and choose a connected device or emulator running **Android 7.0 (API 24) or higher**. Click **Run ▶**.

---

## Build Variants

| Variant | Description |
|---------|-------------|
| `debug` | Logging enabled (Timber tree planted), no obfuscation |
| `release` | ProGuard/R8 minification + obfuscation; Timber no-op |

Build the release APK:

```bash
./gradlew :app:assembleRelease
```

---

## Testing

The project includes unit test scaffolding in each module. Run all tests with:

```bash
./gradlew test                   # Unit tests (all modules)
./gradlew connectedAndroidTest   # Instrumented tests (requires device/emulator)
```

### Test Libraries
| Library | Purpose |
|---------|---------|
| JUnit 4 | Unit test runner |
| MockK 1.13.13 | Kotlin-first mocking |
| Turbine 1.2.0 | Flow / StateFlow testing |
| Google Truth 1.4.4 | Fluent assertions |
| Kotlinx Coroutines Test | `TestCoroutineDispatcher` |
| AndroidX Arch Core | `InstantTaskExecutorRule` |
| Hilt Testing | `HiltTestRunner`, `@HiltAndroidTest` |

---

## Security Design

### Threat Model

| Threat | Mitigation |
|--------|-----------|
| Physical device theft | SQLCipher full-database encryption; app lock with PIN or biometrics |
| Screenshot / screen recording leaks | `ScreenSecurityManager` sets `FLAG_SECURE` |
| Backup extraction (adb backup) | `android:allowBackup` can be controlled per-build; data extraction rules defined in `res/xml/data_extraction_rules.xml` |
| Key extraction | Database passphrase stored in Android Keystore-backed EncryptedSharedPreferences |
| Preference snooping | Sensitive preferences stored via `EncryptedPreferencesManager` (AES256) |

### Encryption Details

- **Database**: SQLCipher 4.14.1 with AES-256 CBC. The passphrase is randomly generated on first launch and stored exclusively in Android Keystore-backed storage.
- **Preferences**: `androidx.security.crypto.EncryptedSharedPreferences` using `AES256_SIV` key encryption and `AES256_GCM` value encryption.

---

## Contributing

1. Fork the repository and create a feature branch from `main`.
2. Follow the existing module boundaries: domain models and use cases belong in `:domain`, persistence in `:data`/`:core:database`, UI in `:presentation`.
3. New use cases should return `Result<T>` for suspend operations or `Flow<T>` for reactive queries.
4. Add unit tests for all new use cases and ViewModels.
5. Run `./gradlew test` before submitting a PR and ensure all tests pass.
6. Keep commits atomic and descriptive.

---

> *"Conquer yourself and the whole universe is yours."* — Swami Vivekananda
