# UNS App (أُنْس) — Quran Recitations & Synchronized Verses

<p align="center">
  <b>A cross-platform Quranic application built with Kotlin Multiplatform and Compose Multiplatform for Android & iOS.</b>
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=dev.sayed.uns">
    <img src="https://img.shields.io/badge/Google_Play-Get_it_on_Google_Play-green?style=flat-square&logo=google-play" alt="Get it on Google Play">
  </a>
  <img src="https://img.shields.io/badge/Platform-Android%20%7C%20iOS-blue?style=flat-square" alt="Platforms">
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-purple?style=flat-square" alt="Kotlin Multiplatform">
  <img src="https://img.shields.io/badge/Compose-Multiplatform-brightgreen?style=flat-square" alt="Compose Multiplatform">
  <img src="https://img.shields.io/badge/Architecture-Clean%20Architecture%20%26%20MVI-orange?style=flat-square" alt="Architecture">
  <img src="https://img.shields.io/badge/DI-Koin-red?style=flat-square" alt="Koin DI">
  <img src="https://img.shields.io/badge/Database-Room%20KMP-yellow?style=flat-square" alt="Room">
  <img src="https://img.shields.io/badge/Network-Ktor%20%26%20Coil%203-blueviolet?style=flat-square" alt="Ktor & Coil">
</p>

---

## 🌐 Language / اللغة
- [Arabic Documentation (README.md)](README.md)

---

## 📚 Documentation Hub
Explore detailed technical documentation:
- 🏛 **[Architecture Guide](docs/architecture.md)**: Clean Architecture principles, KMP modules, MVI data flow, and C4 diagrams.
- 🚀 **[Features Guide](docs/features.md)**: Comprehensive overview of the audio player, verse synchronization, reciters, library, and search.
- 🤝 **[Contributing Guide](CONTRIBUTING.md)**: Development guidelines and contribution workflow.
- ⚖️ **[Copyright & Attributions](docs/attributions.md)**: King Fahd Complex Quran attributions and audio source attributions (`mp3quran.net`).

---

## 🌟 Overview
**UNS (أُنْس)** is a premier Islamic audio application crafted in **Kotlin** using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, targeting **Android** and **iOS** with a seamless, modern user experience adhering to Material 3 design guidelines. The name "UNS" is derived from the comfort and tranquility (*Wons and Sakeena*) felt by the listener when listening to the Holy Quran.

The project is currently in **Production** and available on the Google Play Store.

### Key Highlights:
- **Advanced Audio Player & MiniPlayer**: Persistent bottom mini player and full player screen supporting background playback via `Media3/ExoPlayer` and `AVPlayer`.
- **Real-time Verse Timing & Lyrics**: Synchronized Quranic text highlighting and navigation.
- **Reciters & Albums Browsing**: Explore reciters with different Riwayat (Hafs, Warsh, etc.) and custom recitations.
- **Library & Custom Playlists**: Favorite tracks management and custom playlist creation.
- **Smart Search & Local Storage**: Fast search powered by Room KMP and Paging 3.

---

## 📱 Screenshots
*(Placeholders for application screenshots)*
| Home Screen | Player Screen | Library Screen | Reciter Detail |
|:---:|:---:|:---:|:---:|
| `[Screenshot 1]` | `[Screenshot 2]` | `[Screenshot 3]` | `[Screenshot 4]` |

---

## 📱 Supported Platforms & Targets
- **Android**: API 24+ (Android 7.0+)
- **iOS**: iOS 15+

---

## 🛠 Tech Stack
| Library / Technology | Version | Purpose |
| :--- | :--- | :--- |
| **Kotlin** | `2.4.10` | Core programming language |
| **Compose Multiplatform** | `1.11.1` | Declarative UI framework for Android & iOS |
| **Koin** | `4.1.1` | Dependency Injection (DI) |
| **Ktor Client** | `3.0.0` | Networking & REST API communication |
| **Room KMP & SQLite** | `2.8.4` | Local database, favorites, and history caching |
| **Media3 (ExoPlayer) / AVPlayer** | `1.5.1` | Cross-platform audio playback engine |
| **Coil 3** | `3.0.4` | Asynchronous image loading & network caching |
| **Jetpack Navigation 3** | `2.9.2` | Multiplatform navigation and screen routing |
| **Paging 3 KMP** | `3.5.1` | Infinite scrolling and efficient pagination |
| **Supabase SDK** | `3.8.0` | Backend-as-a-Service (Auth, Postgrest, Storage) |

---

## 🏛 Architecture
UNS App follows **Clean Architecture** principles combined with **Unidirectional Data Flow (UDF / MVI)**.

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
        Remote[Ktor Client / Supabase]
        Local[Room KMP (SQLite DB)]
        Audio[AudioPlayer Platform Impl (Media3 / AVPlayer)]
    end

    UI --> VM
    VM --> Domain
    Data -.->|implements| Domain
```

### Multi-Module Structure:
1. `[:shared]`: Central KMP module and dependency injection container (`Koin`).
2. `[:presentation]`: Compose Multiplatform UI screens, ViewModels, `UiState`, `UiEffect`, and navigation.
3. `[:domain]`: Pure Kotlin business logic, entities, and repository interfaces.
4. `[:data]`: Repositories implementation, Ktor, Supabase, Room KMP, and platform audio players.
5. `[:designSystem]`: Unified design system (Colors, Typography, Material 3 Theme, Common Components).
6. `[:androidApp]` & `[:iosApp]`: Platform-specific entry points (`MainActivity` & `MainViewController`).

---

## 📂 Project Structure
```text
E:/UNS-App/
├── androidApp/           # Android application entry point & platform specifics
├── iosApp/               # iOS application entry point (Swift / Xcode)
├── shared/               # Shared KMP module & DI container
├── presentation/         # Compose Multiplatform UI, ViewModels, Navigation
├── domain/               # Pure Kotlin business logic, entities, contracts
├── data/                 # Repositories, Ktor, Supabase, Room KMP, Audio Impl
├── designSystem/         # Design System (Theme, Typography, Components)
├── docs/                 # Detailed documentation (Architecture, Features)
├── gradle/               # Gradle wrapper and version catalog (libs.versions.toml)
├── .github/workflows/    # CI/CD pipelines (Android CI, PR Checks, Deploy)
├── build.gradle.kts      # Root build configuration
└── settings.gradle.kts   # Module declarations
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Narwhal / Jellyfish or newer).
- **Xcode** 15+ (required for iOS development).
- **JDK 17** or higher.
- **Kotlin & Compose Multiplatform** compatible environment.

### Clone & Setup
1. Clone the repository:
   ```bash
   git clone https://github.com/Elsayed-Magdy/UNS-App.git
   cd UNS-App
   ```
2. **Backend Configuration (Supabase)**:
   - Since Supabase keys are private for production, you can configure your own Supabase project using the provided database schema (`schema.md`), and update your local properties or data source endpoints accordingly.

### Build & Run Commands
- **Run Android App**:
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
- **Run Unit & Integration Tests**:
  ```bash
  ./gradlew test
  ```

---

## 🔄 CI / CD
The project includes automated GitHub Actions workflows under `.github/workflows/`:
- `android-ci.yml`: Automated Android builds and testing.
- `pr-checks.yml`: Pull request validation and checks.
- `deploy-pages.yml`: Documentation and website deployment.
- `ios-appetize.yml`: iOS preview automation.

---

## ⚖️ License & Copyright
> **Source-Available / View-Only**: 
> This repository is open for viewing, code review, and educational purposes. **Modification, redistribution, or commercial use under another person's name or identity is strictly prohibited** without explicit written permission from the author.

---

## ✍️ Author & Maintainer
- **Elsayed Magdy** *(Lead Developer & Project Owner)*
