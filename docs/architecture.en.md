# UNS App Architecture Guide

This document provides an in-depth explanation of the architecture of **UNS App**, built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**.

---

## 🏛 1. Clean Architecture
The project follows **Clean Architecture** principles with strict separation of concerns, ensuring testability, maintainability, and scalability:

```mermaid
graph TD
    subgraph Presentation[":presentation (UI & ViewModels)"]
        UI[Compose Screens]
        VM[ViewModels & MVI States]
    end

    subgraph Domain[":domain (Pure Kotlin Business Logic)"]
        Entities[Entities & Models]
        UseCases[Use Cases / Repositories Contracts]
    end

    subgraph Data[":data (Data Sources & Impl)"]
        RepoImpl[Repository Implementations]
        Remote[Ktor Client (REST APIs)]
        Local[Room KMP (SQLite DB)]
        Audio[AudioPlayer Platform Impl (Media3 / AVPlayer)]
    end

    UI --> VM
    VM --> Domain
    Data -.->|implements| Domain
```

---

## 📦 2. Multi-Module Structure

1. **`[:shared]`**:
   - Central KMP core module and **Koin DI** container setup.

2. **`[:presentation]`**:
   - Shared Compose Multiplatform UI screens, ViewModels, `UiState`, navigation routes, and `UnsPagingSource`.

3. **`[:domain]`**:
   - Pure Kotlin business logic layer (independent of Android/iOS frameworks).
   - Entities: `Reciter`, `RecitationAlbum`, `SurahTrack`, `VerseTiming`.
   - Repository interfaces and `AudioPlayer` abstraction.

4. **`[:data]`**:
   - Repository implementations.
   - **Ktor Client** for REST APIs.
   - **Room KMP (SQLite)** for local caching, favorites, and search history.
   - Platform audio player implementations (`AndroidAudioPlayer` with Media3 and `IosAudioPlayer` with AVPlayer).

5. **`[:designSystem]`**:
   - Unified design system (Colors, Typography, Theming, Common Components).

6. **`[:androidApp]` & `[:iosApp]`**:
   - Platform-specific application entry points.

---

## 🔄 3. Unidirectional Data Flow (UDF / MVI)
Screens communicate via UDF:
- UI sends an event/interaction to the `ViewModel`.
- `ViewModel` invokes domain use cases or repositories.
- Repositories emit data via `Kotlin Flows`.
- `ViewModel` updates `UiState`, and Compose recomposes the UI automatically.

---

## 📐 4. C4 Models

### System Context (C1)
```mermaid
graph LR
    User["👤 User\n(Android / iOS)"]
    App["UNS App\nKMP App"]
    Server[("Quran API & Audio Server\n(REST API / Audio Streams)")]
    Local[("Local Database\n(Room SQLite)")]

    User -->|"Listen, Search, Manage Playlists"| App
    App -->|"Fetch Reciters & Albums"| Server
    App -->|"Save Favorites & History"| Local
```

### Containers (C2)
```mermaid
graph TD
    subgraph Clients["Platform Clients"]
        Android["Android App\nMainActivity"]
        iOS["iOS App\nMainViewController"]
    end

    subgraph KMPModules["Shared KMP Modules"]
        Shared[":shared"]
        Presentation[":presentation"]
        DesignSystem[":designSystem"]
        Domain[":domain"]
        Data[":data"]
    end

    Android --> Shared
    iOS --> Shared
    Shared --> Presentation
    Presentation --> DesignSystem
    Presentation --> Domain
    Data --> Domain
```

---

## ⚖️ 5. Architecture Decision Records (ADRs)
- **ADR-001:** Kotlin Multiplatform & Compose Multiplatform for >90% code sharing.
- **ADR-002:** Koin DI for lightweight, framework-agnostic dependency injection.
- **ADR-003:** Ktor Client for networking and Room KMP for robust local persistence.
- **ADR-004:** Expect/Actual pattern with `AudioPlayer` interface to abstract platform audio engines (Media3 vs AVPlayer).
