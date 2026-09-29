# أُنْس (UNS App) — تطبيق التلاوات القرآنية والآيات المتزامنة
<p align="center">
  <b>تطبيق متعدد المنصات (Kotlin Multiplatform & Compose Multiplatform) للاستماع للقرآن الكريم والتلاوات الخاشعة مع مزامنة الآيات والكلمات لحظياً.</b>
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
- [English Documentation (README.en.md)](README.en.md)

---

## 📚 مركز الوثائق التفصيلية (Documentation Hub)
استكشف الوثائق التقنية والتفصيلية للمشروع:
- 🏛 **[دليل المعمارية (Architecture Guide)](docs/architecture.md)**: تفاصيل Clean Architecture، وحدات KMP، تدفق MVI، ونماذج C4.
- 🚀 **[دليل الميزات (Features Guide)](docs/features.md)**: استعراض شامل لمشغل الصوت، المزامنة، القراء، المكتبة، والبحث.
- 🤝 **[إرشادات المساهمة (Contributing Guide)](CONTRIBUTING.md)**: كيف تساهم في تطوير التطبيق وقواعد كتابة الكود.
- ⚖️ **[حقوق الملكية والتنويهات (Copyright & Attributions)](docs/attributions.md)**: تنويهات مصحف مجمع الملك فهد ومصادر التلاوات الصوتية (`mp3quran.net`).

---

## 🌟 نظرة عامة (Overview)
تطبيق **أُنْس (UNS)** هو تطبيق إسلامي صوتي مبرمج بلغة **Kotlin** باستخدام تقنية **Kotlin Multiplatform (KMP)** و **Compose Multiplatform**، ليستهدف منصتي **Android** و **iOS** بتجربة مستخدم سلسة وعصرية مطابقة لمعايير Material 3.

### الميزات البارزة:
- **مشغل صوتي متقدم ومصغر (`MiniPlayer & PlayerScreen`)** مع دعم التشغيل الخلفي عبر `Media3/ExoPlayer` و `AVPlayer`.
- **مزامنة الآيات لحظياً (`Verse Timing & Lyrics`)**.
- **تصفح القراء، الألبومات، والسور** مع قوائم تشغيل مخصصة والمفضلة.
- **بحث ذكي وتخزين محلي عبر Room KMP و Paging 3**.

---

## 🛠 التقنيات والمكتبات (Tech Stack)
- **Language:** Kotlin & Coroutines
- **UI Framework:** Compose Multiplatform & Material 3
- **Dependency Injection:** Koin (`4.1.1`)
- **Networking:** Ktor Client (`3.0.0`)
- **Local Database:** Room KMP & SQLite (`2.8.4`)
- **Audio Engine:** Media3 (ExoPlayer) / AVPlayer
- **Image Loading:** Coil 3 (`3.0.4`)

---

## ⚙️ طريقة التشغيل والبناء (Building & Running)

1. **متطلبات النظام:**
   - Android Studio (Narwhal / Jellyfish أو أحدث).
   - JDK 17 أو أحدث.
   - Xcode (للتشغيل على آيفون).

2. **تشغيل أندرويد:**
   ```bash
   ./gradlew :androidApp:assembleDebug
   ```

---
<p align="center">
  <b>تم تطوير تطبيق أُنْس (UNS App) بعناية فائقة لتوفير تجربة استماع قرآنية فريدة وراقية.</b>
</p>
