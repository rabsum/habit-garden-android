# Habit Garden

**Habit Garden** is a local-first native Android habit tracker built with Kotlin, Jetpack Compose, and Material 3. Every daily habit grows its own illustrated botanical plant as your streak builds—and visually wilts if you miss days, ready to perk back up the moment you check in.

## Features

- **Illustrated Plant Growth & Wilting**: Choose from 7 botanical species (*Monstera*, *Sunflower*, *Lavender*, *Desert Cactus*, *Boston Fern*, *Pine Bonsai*, and *Sakura*) and 4 pot finishes. Plants evolve through 6 growth stages (`Planted Seed` -> `Tiny Sprout` -> `Young Sapling` -> `Leafy Plant` -> `Budding Foliage` -> `Full Bloom`) with smooth spring and water-splash animations, and transition to thirsty or wilted states after missed days.
- **Daily Habits & Streaks**: Create, edit, and delete habits with optional daily intentions, current/best streak tracking, and an illustrated empty state.
- **Local Notification Reminders**: Schedule per-habit daily reminder notifications via `AlarmManager` and `NotificationCompat` (including a *Water Now* notification action and boot-time rescheduling).
- **Completion Calendar Heat-Map**:
  - **Garden Heat-Map**: A 16-week rolling intensity grid with interactive day inspection showing which habits were watered on any date.
  - **Habit Monthly Calendar**: Per-habit month-by-month calendar view supporting backfill/undo taps on past days and today.
- **Local-Only Persistence**: Stored completely on-device using **Room** (SQLite) and **DataStore Preferences**—no account, no network calls, and no servers.
- **Material 3 & Dynamic Color**: Supports Android 12+ Dynamic Color alongside curated botanical Light and Dark themes.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose, Material 3 (`dynamicLightColorScheme` / `dynamicDarkColorScheme`), custom `Canvas` botanical illustrations
- **Architecture**: MVVM (`HabitGardenViewModel`, `HabitRepository`, pure domain calculator)
- **Persistence**: Room (`HabitEntity`, `HabitCompletionEntity`) + DataStore Preferences (`ThemePreferencesRepository`)
- **Notifications**: `AlarmManager`, `BroadcastReceiver`, `NotificationCompat`
- **Testing**: JUnit 4 + Robolectric (`HabitGardenCalculatorTest`, `HabitGardenRobolectricTest`)

## Running the Project

### Prerequisites

- Android Studio (Ladybug or newer) or Gradle CLI
- Android SDK with API 37 platform installed (minSdk 24, targetSdk 37)

### Build & Install

```bash
./gradlew assembleDebug
```

### Run Unit & Robolectric Tests

```bash
./gradlew :app:testDebugUnitTest
```
