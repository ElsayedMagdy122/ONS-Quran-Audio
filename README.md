# SaloAleh (UNS)

---

## Screenshots

<!-- Replace each placeholder with the actual screenshot once captured.
     Recommended tool: Android Studio (Android) / Xcode simulator (iOS).
     Save files to docs/screenshots/ at the paths shown below. -->

| Screen | Android | iOS |
|--------|---------|-----|
| Main counter | <!-- Replace --> `docs/screenshots/android-main.png` | <!-- Replace --> `docs/screenshots/ios-main.png` |
| Leaderboard sheet | <!-- Replace --> `docs/screenshots/android-leaderboard.png` | <!-- Replace --> `docs/screenshots/ios-leaderboard.png` |
| Achievements | <!-- Replace --> `docs/screenshots/android-achievements.png` | <!-- Replace --> `docs/screenshots/ios-achievements.png` |

---

## Features

### Core

- **Weekly salawat counter** — tap to send salawat, count accumulates for the active competition round
- **Friday bonus** — 2× score multiplier on Fridays (Cairo timezone, `Africa/Cairo`)
- **Competition rounds** — weekly cycles; round resets every Friday at midnight Cairo time; round key format `YYYY-WW`

### Leaderboard

- Top 10 players globally, ranked by score for the current round
- Anonymous display tag: `{COUNTRY} • {last-6-of-hashed-id}` (e.g. `EG • A3F9C2`)
- Country code detected per platform (network SIM → locale fallback on Android; `NSLocale` on iOS)
- Refreshes every 30 minutes (note shown in leaderboard sheet)
- Real-time sync via Firebase Realtime Database

### Achievements

- **Streak badges** — 7-day streak (`STREAK_7`), 30-day streak (`STREAK_30`)
- **Rank badges** — earned for finishing 1st–10th place in a completed round (10 distinct badge assets)
- Achievement celebration dialog shown on first unlock
- Achievements history screen shows all earned badges with earned date

### Engagement

- Daily open streak tracking (increments once per calendar day)
- Notification opt-in with rationale dialog (no forced permission request)

---

## Project Structure

This project follows a modular Kotlin Multiplatform architecture:

- **[:androidApp](file:///E:/UNS-App/androidApp)**: Android-specific application code and configuration.
- **[iosApp](file:///E:/UNS-App/iosApp)**: Native iOS application (Xcode project) that consumes the shared modules.
- **[:shared](file:///E:/UNS-App/shared)**: The core KMP module that stitches together the feature layers.
- **[:data](file:///E:/UNS-App/data)**: Implementation of data sources (Firebase, Local Settings, Time Providers).
- **[:domain](file:///E:/UNS-App/domain)**: Pure business logic, repository interfaces, and entity models.
- **[:presentation](file:///E:/UNS-App/presentation)**: ViewModels and UI state logic using Compose Multiplatform.
- **[:designSystem](file:///E:/UNS-App/designSystem)**: Shared UI components, themes, and branding assets.

---

## Architecture

SaloAleh uses a strict unidirectional layer dependency: `UI → Presentation → Domain → Data`. Platform-specific behaviour is injected via interfaces (`NetworkTimeProvider`, `CountryCodeProvider`) using Koin DI.

```mermaid
graph TD
    subgraph UI["UI Layer — Compose Multiplatform"]
        MLS["MohamedLoversScreen"]
        AS["AchievementsScreen"]
        Dialogs["AchievementCelebrationDialog\nNotificationRationaleDialog"]
    end
    subgraph Presentation["Presentation Layer"]
        MLVM["MohamedLoversViewModel"]
        AVM["AchievementsViewModel"]
    end
    subgraph Domain["Domain Layer"]
        Repo["MohamedLoversRepository"]
        Models["MohamedLoversModels\nEngagementModels"]
    end
    subgraph Data["Data Layer"]
        FBC["MohamedLoversFirebaseClient"]
        SS["MohamedLoversSessionStore"]
        ES["EngagementStore"]
        NTP["NetworkTimeProvider ⟨interface⟩"]
        CC["CountryCodeProvider ⟨interface⟩"]
        SHA["Sha256"]
        CWU["CompetitionWindowUtils"]
    end

    MLS --> MLVM
    AS --> AVM
    MLVM --> Repo
    AVM --> ES
    Repo --> FBC
    Repo --> SS
    Repo --> NTP
    Repo --> CC
    FBC --> SHA
```

---

## C4 Models

### C1 — System Context

```mermaid
graph LR
    User["👤 User\n(Android or iOS)"]
    App["SaloAleh\n(KMP App)"]
    Firebase[("Firebase RTDB\n(Leaderboard)")]
    NTP["NTP Server\n(Android: Kronos)"]

    User -->|"taps, views leaderboard"| App
    App -->|"read/write leaderboard entries"| Firebase
    App -->|"sync competition window time"| NTP
```

### C2 — Container

```mermaid
graph TD
    subgraph Clients["Client Devices"]
        Android["Android App\nMainActivity\nKoin: androidModule"]
        iOS["iOS App\nMainViewController\nKoin: iosModule"]
    end

    subgraph KMP["KMP Shared Module — app/src/commonMain"]
        UIL["UI\nCompose Multiplatform screens"]
        PL["Presentation\nViewModels + UiState"]
        DL["Domain\nRepository + Models"]
        DAL["Data\nFirebase · Session · Time · Country · Crypto"]
    end

    Storage[("Device Storage\nmultiplatform-settings\nSharedPrefs / NSUserDefaults")]
    RTDB[("Firebase RTDB\nLeaderboard data")]

    Android -->|"embeds KMP as AAR"| KMP
    iOS -->|"embeds KMP as XCFramework"| KMP
    DAL --> Storage
    DAL --> RTDB
```

### C3 — Component (KMP Shared Module)

```mermaid
graph TD
    MLS["MohamedLoversScreen"] --> MLVM["MohamedLoversViewModel"]
    AS["AchievementsScreen"] --> AVM["AchievementsViewModel"]
    MLVM --> Repo["MohamedLoversRepository"]
    AVM --> ES["EngagementStore"]
    Repo --> FBC["MohamedLoversFirebaseClient"]
    Repo --> SS["MohamedLoversSessionStore"]
    Repo --> NTP["NetworkTimeProvider\n⟨platform impl⟩"]
    Repo --> CC["CountryCodeProvider\n⟨platform impl⟩"]
    FBC --> SHA["Sha256\ndevice identity hashing"]
    SS --> Settings["multiplatform-settings"]
    ES --> Settings
    AppModule["AppModule\nKoin wiring"] -.->|"provides"| Repo
    AppModule -.->|"provides"| FBC
    AppModule -.->|"provides"| SS
    AppModule -.->|"provides"| ES
```

---

## Architecture Decision Records

Summary of key technical decisions. Each ADR is a permanent record — superseded decisions are marked.

---

### ADR-0001 — Kotlin Multiplatform over separate Android and iOS codebases

**Status:** Accepted

**Context:** App targets both Android and iOS. Maintaining two separate codebases doubles logic bugs and diverges UX over time.

**Decision:** Use Kotlin Multiplatform (KMP) with Compose Multiplatform for shared UI. One `app/` module compiles to Android AAR and iOS XCFramework. Platform-specific code limited to `androidMain` / `iosMain` source sets.

**Consequences:** Single source of truth for business logic, UI, and data flow. Trade-off: iOS build requires Xcode + CocoaPods; KMP ecosystem is younger than native iOS tooling.

---

### ADR-0002 — Koin over Hilt for dependency injection

**Status:** Accepted

**Context:** Hilt is Android-only (`javax.inject` annotations, Gradle plugin). KMP shared module cannot depend on Hilt.

**Decision:** Use Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`). DI configured in `commonMain/di/AppModule.kt`; platform modules (`androidModule`, `iosModule`) provide platform-specific bindings.

**Consequences:** DI works identically on both platforms. Trade-off: Koin uses runtime resolution (no compile-time verification like Hilt/Dagger).

---

### ADR-0003 — SHA-256 hashed UUID over Firebase Anonymous Authentication

**Status:** Accepted

**Context:** Firebase Anonymous Auth incurs per-user cost at scale and requires network calls at app launch. App needs only a stable anonymous identity for leaderboard entries.

**Decision:** Generate a random UUID on first launch, persist it via `multiplatform-settings`, and SHA-256 hash it (`data/crypto/Sha256.kt`) before sending to Firebase. No Firebase Auth used.

**Consequences:** Zero auth cost. Identity is device-local — uninstall loses it. Leaderboard tag is last-6-chars of hash, so collisions are negligible at current scale.

---

### ADR-0004 — No UseCase layer — Repository as orchestrator

**Status:** Accepted

**Context:** Standard clean architecture adds a UseCase layer between ViewModel and Repository. For this app, the Repository already orchestrates non-trivially: `bootstrap()` merges 4 data sources; `flushPendingSession()` has retry/guard logic.

**Decision:** ViewModel calls Repository directly. Repository is the orchestrator. No UseCase classes.

**Consequences:** Fewer files and less indirection. Trade-off: if use cases multiply, Repository may become a god object — revisit if it exceeds ~300 lines of substantive logic.
