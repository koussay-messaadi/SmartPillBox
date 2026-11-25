# SmartPillBox

**A native Android medication manager that maps reminders to a physical pill box, checks interactions, and reads instructions aloud.**

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=flat-square&logo=android&logoColor=black)](https://developer.android.com/)
[![Jetpack](https://img.shields.io/badge/Android%20Jetpack-4285F4?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/jetpack)
[![Room](https://img.shields.io/badge/Room-5%20entities-4285F4?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![MVVM](https://img.shields.io/badge/Architecture-MVVM-6C3FC1?style=flat-square)](https://developer.android.com/topic/architecture)

## Overview

Managing several treatments is an error-prone routine: which pill, which compartment, which hour, and does it interact with the other one? SmartPillBox models the **physical box** (compartments), the **prescription** (medications + schedules), and the **behaviour** (intake logs + adherence report) in one offline-first app.

The UI is built with fragments + ViewModels (MVVM), persists everything in Room, schedules exact alarms that survive reboot, and speaks the reminder through Android's text-to-speech engine.

## Architecture

```mermaid
flowchart TB
    subgraph UI["UI layer (Fragments + ViewModels)"]
        HOME[HomeFragment]
        ADD[AddMedicationFragment]
        PILL[PillBoxFragment]
        SCAN[ScanFragment]
        REPORT[ReportFragment]
        SETTINGS[SettingsFragment]
    end

    subgraph DOMAIN["Domain layer"]
        REPO[MedicationRepository / ScheduleRepository]
        ALARM[AlarmScheduler + AlarmReceiver]
        TTS[TtsManager + NotificationHelper]
    end

    subgraph DATA["Data layer"]
        ROOM[(Room database<br/>5 entities + 5 DAOs)]
        SEED[MedicationSeedData]
    end

    UI --> REPO --> ROOM
    SEED --> ROOM
    ALARM --> TTS
    ALARM --> REPO
    REPO --> REPORT
```

## Data model

```mermaid
erDiagram
    MEDICATION ||--o{ SCHEDULE : "has"
    MEDICATION ||--o{ INTAKE_LOG : "logged in"
    MEDICATION ||--o{ DRUG_INTERACTION : "interacts with"
    MEDICATION ||--o{ COMPARTMENT : "occupies"
    MEDICATION {
        long id PK
        string name
        string dosage
        string form
        string instructions
    }
    SCHEDULE {
        long id PK
        long medicationId FK
        int hour
        int minute
        string daysOfWeek
        boolean enabled
    }
    INTAKE_LOG {
        long id PK
        long medicationId FK
        string scheduledAt
        string takenAt
        string status
    }
    DRUG_INTERACTION {
        long id PK
        long medicationAId FK
        long medicationBId FK
        string severity
        string description
    }
    COMPARTMENT {
        long id PK
        int number
        long medicationId FK
        string position
    }
```

## Features

- **Medication CRUD** with dosage, form, instructions and colour coding.
- **Schedules** by day of week with exact alarms (`SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`).
- **Compartment map** linking each medication to a slot in the physical pill box.
- **Intake logging** with *taken / skipped / snoozed* outcomes and one-tap actions from the notification.
- **Adherence report** (MPAndroidChart) over the logged intake history.
- **Interaction checker** backed by a seeded drug-interaction table with severity levels.
- **Scan screen** — the UI guides the user through a simulated barcode read and pre-fills the add-medication form from the seeded catalogue. Real CameraX + ML Kit barcode decoding is on the roadmap (the current release intentionally keeps the flow deterministic for demo purposes).
- **Voice reminders** via Android `TextToSpeech` (`TtsManager`).

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin, JDK 17 |
| UI | Material Components, fragments, Navigation Component, ViewBinding |
| Architecture | MVVM (ViewModel + LiveData), repositories |
| Persistence | Room 5 entities / 5 DAOs, KSP code generation |
| Scheduling | `AlarmManager`, `BroadcastReceiver`, notifications |
| Charts | MPAndroidChart |
| Build | Gradle Kotlin DSL, version catalog (`gradle/libs.versions.toml`) |

## Build & run

Requirements: Android Studio (Hedgehog or newer), Android SDK 34, JDK 17.

```bash
git clone https://github.com/koussay-messaadi/SmartPillBox.git
cd SmartPillBox
./gradlew assembleDebug
```

Or open the folder in Android Studio and run on a device/emulator with API 26+. Grant **Notifications** and **Exact alarm** permissions on first launch.

## Project structure

```
SmartPillBox/
├── app/src/main/java/com/pillbox/smart/
│   ├── alarm/            AlarmScheduler, AlarmReceiver
│   ├── data/db/          PillBoxDatabase, 5 entities, 5 DAOs, Converters
│   ├── data/preload/     MedicationSeedData
│   ├── data/repository/  MedicationRepository, ScheduleRepository
│   ├── ui/               MainActivity + home/medication/pillbox/report/scan/settings
│   └── util/             DateTimeUtil, NotificationHelper, TtsManager
├── app/src/main/res/     layouts, navigation graph, drawables, values
└── gradle/libs.versions.toml
```

## Roadmap

- [ ] Real CameraX + ML Kit barcode scanner in `ScanFragment`
- [ ] Cloud sync with conflict resolution for multi-caregiver setups
- [ ] PDF medication summary to share with a doctor
- [ ] Widget for today's next dose

## Contact

[Mohamed Koussay Ben Messadi](https://github.com/koussay-messaadi) · mohamedkoussay.benmessadi@esprit.tn
