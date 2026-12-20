# ONS App (أُنْس) — Quran Recitations & Synchronized Verses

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
  <br>
  <img src="https://img.shields.io/badge/Architecture-Clean%20Architecture%20%26%20MVI-orange?style=flat-square" alt="Architecture">
  <img src="https://img.shields.io/badge/DI-Koin-red?style=flat-square" alt="Koin DI">
  <img src="https://img.shields.io/badge/Database-Room%20KMP-yellow?style=flat-square" alt="Room">
  <img src="https://img.shields.io/badge/Network-Ktor%20%26%20Coil%203-blueviolet?style=flat-square" alt="Ktor & Coil">
</p>

---

## 🌐 Language / اللغة
- [Arabic Documentation (README.md)](README.md)

---

## 🌟 Overview
**ONS App (أُنْس)** is a premier Islamic audio application crafted in **Kotlin** using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, targeting **Android** and **iOS** with a seamless, modern user experience adhering to Material 3 design guidelines.

### ⚡ Key Highlights:
- 🎧 **Advanced Audio Player & MiniPlayer**: Persistent player with background playback via Media3/ExoPlayer & AVPlayer, sleep timer, and speed controls.
- 📜 **Real-time Verse Timing & Lyrics**: Synchronized Quranic text highlighting.
- 📚 **Reciters & Custom Playlists**: Favorites management, reciter browsing with multiple Riwayat, and offline downloads.
- 💳 **ONS Premium Subscription & Support**: Monthly auto-renewing subscription and optional support donations via Google Play Billing.

---

## 🛠 Tech Stack
- **Languages & UI**: Kotlin 2.4 / Compose Multiplatform 1.11
- **Architecture**: Clean Architecture + MVI Flow
- **Networking & Backend**: Ktor Client / Supabase SDK
- **Database & Storage**: Room KMP / DataStore Preferences
- **Audio Engines**: Media3 (ExoPlayer) on Android / AVPlayer on iOS

---

## 🚀 Quick Start
```bash
# Clone the repository
git clone https://github.com/Elsayed-Magdy/UNS-App.git
cd UNS-App

# Build Android App
./gradlew :androidApp:assembleDebug
```

---

## ⚖️ License & Copyright
**Source-Available / View-Only**: This repository is open for viewing, code review, and educational purposes. Modification or redistribution under another person's name is strictly prohibited without permission.

- **Lead Developer**: Elsayed Magdy
