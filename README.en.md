# UNS App — Quran & Audio Recitations App

<p align="center">
  <b>A Cross-Platform App (Kotlin Multiplatform & Compose Multiplatform) for listening to the Holy Quran and recitations with real-time verse timing synchronization.</b>
</p>

<p align="center">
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
- [النسخة العربية (Arabic README)](README.md)

---

## 📚 Documentation Hub
Explore the detailed technical documentation:
- 🏛 **[Architecture Guide](docs/architecture.en.md)**: Clean Architecture, KMP modules, MVI data flow, and C4 models.
- 🚀 **[Features Guide](docs/features.en.md)**: Overview of the audio player, verse synchronization, reciters, library, and search.
- 🤝 **[Contributing Guide](CONTRIBUTING.en.md)**: How to contribute, Git workflow, and PR guidelines.
- ⚖️ **[Copyright & Attributions](docs/attributions.en.md)**: King Fahd Complex Quran text attributions and audio sources (`mp3quran.net`).

---

## 🌟 Overview
**UNS** is a modern Islamic audio application built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, targeting **Android** and **iOS** with a sleek Material 3 UI.

### Key Highlights:
- **Advanced Audio Player & MiniPlayer** with background audio support via `Media3/ExoPlayer` and `AVPlayer`.
- **Real-time Verse Timing & Lyrics Synchronization (`LyricsScreen`)**.
- **Reciters & Albums Browsing** with custom playlists and favorites.
- **Smart Search & Local Storage** powered by Room KMP and Paging 3.

---

## 🛠 Tech Stack
- **Language:** Kotlin & Coroutines
- **UI Framework:** Compose Multiplatform & Material 3
- **Dependency Injection:** Koin (`4.1.1`)
- **Networking:** Ktor Client (`3.0.0`)
- **Local Database:** Room KMP & SQLite (`2.8.4`)
- **Audio Engine:** Media3 (ExoPlayer) / AVPlayer
- **Image Loading:** Coil 3 (`3.0.4`)

---

## ⚙️ Building & Running
1. **Prerequisites:**
   - Android Studio (Narwhal / Jellyfish or newer) with KMP support.
   - JDK 17 or newer.
   - Xcode (for iOS development).

2. **Run Android App:**
   ```bash
   ./gradlew :androidApp:assembleDebug
   ```

---
<p align="center">
  <b>Developed with excellence to provide a unique and serene Quran listening experience.</b>
</p>
