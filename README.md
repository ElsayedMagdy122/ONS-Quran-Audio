# أُنْس (UNS App) — تطبيق التلاوات القرآنية والآيات المتزامنة

<p align="center">
  <b>تطبيق متعدد المنصات (Kotlin Multiplatform & Compose Multiplatform) للاستماع للقرآن الكريم والتلاوات الخاشعة مع مزامنة الآيات والكلمات لحظياً على أندرويد و آي أو إس.</b>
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
تطبيق **أُنْس (UNS)** هو تطبيق إسلامي صوتي مبرمج بلغة **Kotlin** باستخدام تقنية **Kotlin Multiplatform (KMP)** و **Compose Multiplatform**، ليستهدف منصتي **Android** و **iOS** بتجربة مستخدم سلسة وعصرية مطابقة لمعايير Material 3. اسم التطبيق مستوحى من الونس والسكينة التي يشعر بها المستمع عند الاستماع للقرآن الكريم.

التطبيق متوفر حالياً في مرحلة **Production** على متجر جوجل بلاي (Google Play Store).

### الميزات البارزة:
- **مشغل صوتي متقدم ومصغر (`MiniPlayer & PlayerScreen`)** مع دعم التشغيل الخلفي عبر `Media3/ExoPlayer` و `AVPlayer`.
- **مزامنة الآيات لحظياً (`Verse Timing & Lyrics`)**.
- **تصفح القراء، الألبومات، والسور** مع روايات مختلفة (حفص، ورش، إلخ).
- **مكتبة وقوائم تشغيل مخصصة (`Library & Custom Playlists`)**.
- **بحث ذكي وتخزين محلي عبر Room KMP و Paging 3**.

---

## 📱 لقطات الشاشة (Screenshots)
*(مكان مخصص لصور الشاشة)*
| الشاشة الرئيسية | شاشة المشغل | شاشة المكتبة | تفاصيل القارئ |
|:---:|:---:|:---:|:---:|
| `[Screenshot 1]` | `[Screenshot 2]` | `[Screenshot 3]` | `[Screenshot 4]` |

---

## 📱 المنصات المدعومة (Supported Platforms)
- **Android**: API 24+ (أندرويد 7.0 أو أحدث)
- **iOS**: iOS 15+

---

## 🛠 التقنيات والمكتبات (Tech Stack)
| المكتبة / التقنية | الإصدار | الغرض |
| :--- | :--- | :--- |
| **Kotlin** | `2.4.10` | لغة البرمجة الأساسية |
| **Compose Multiplatform** | `1.11.1` | إطار عمل واجهات المستخدم لأندرويد و آي أو إس |
| **Koin** | `4.1.1` | حقن التبعيات (Dependency Injection) |
| **Ktor Client** | `3.0.0` | إدارة الشبكات واتصال REST APIs |
| **Room KMP & SQLite** | `2.8.4` | قاعدة البيانات المحلية، المفضلة، والسجل |
| **Media3 (ExoPlayer) / AVPlayer** | `1.5.1` | محرك تشغيل الصوتيات عبر المنصات |
| **Coil 3** | `3.0.4` | تحميل الصور وتخزينها مؤقتاً |
| **Jetpack Navigation 3** | `2.9.2` | التنقل متعدد المنصات بين الشاشات |
| **Paging 3 KMP** | `3.5.1` | التصفح المصفح والتحميل اللانهائي بكفاءة |
| **Supabase SDK** | `3.8.0` | خدمات الـ Backend (Auth, Postgrest, Storage) |

---

## 🏛 المعمارية (Architecture)
يتبع تطبيق أُنْس مبادئ **Clean Architecture** مع نمط **Unidirectional Data Flow (UDF / MVI)**.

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

### هيكل الوحدات (Multi-Module Structure):
1. `[:shared]`: النواة المركزية وحاوية حقن التبعيات `Koin`.
2. `[:presentation]`: واجهات المستخدم، الـ ViewModels، حالات الـ UI، والتنقل.
3. `[:domain]`: منطق العمل النقي (Pure Kotlin)، الكيانات، وعقود الـ Repositories.
4. `[:data]`: تطبيق الـ Repositories، Ktor، Supabase، Room KMP، ومشغلات الصوت.
5. `[:designSystem]`: نظام التصميم الموحد (Colors, Typography, Material 3 Theme).
6. `[:androidApp]` & `[:iosApp]`: نقاط الدخول لكل منصة (`MainActivity` & `MainViewController`).

---

## 📂 هيكل المشروع (Project Structure)
```text
E:/UNS-App/
├── androidApp/           # نقطة دخول أندرويد وتفاصيل المنصة
├── iosApp/               # نقطة دخول آي أو إس (Swift / Xcode)
├── shared/               # وحدة KMP المشتركة وحاوية الـ DI
├── presentation/         # واجهات Compose Multiplatform، الـ ViewModels، والتنقل
├── domain/               # منطق العمل النقي والعقود
├── data/                 # تطبيق الـ Repositories، Ktor، Supabase، Room KMP، ومشغل الصوت
├── designSystem/         # نظام التصميم (الثيم، الخطوط، المكونات)
├── docs/                 # الوثائق التفصيلية (المعمارية والميزات)
├── gradle/               # مدير التبعيات (libs.versions.toml)
├── .github/workflows/    # مسارات العمل والتكامل المستمر (CI/CD)
├── build.gradle.kts      # إعدادات البناء الجذرية
└── settings.gradle.kts   # تعريف الوحدات
```

---

## 🚀 طريقة التشغيل والبناء (Getting Started)

### متطلبات النظام (Prerequisites)
- **Android Studio** (Narwhal / Jellyfish أو أحدث).
- **Xcode** 15+ (لتطوير وتشغيل آي أو إس).
- **JDK 17** أو أحدث.

### الاستنساخ والإعداد (Clone & Setup)
1. استنسخ المستودع:
   ```bash
   git clone https://github.com/Elsayed-Magdy/UNS-App.git
   cd UNS-App
   ```
2. **إعداد الـ Backend (Supabase)**:
   - نظراً لخصوصية مفاتيح Supabase للبرودكشن، يمكنك إنشاء مشروع Supabase الخاص بك باستخدام مخطط قاعدة البيانات (`schema.md`) المرفق في المشروع وتحديث إعدادات الاتصال.

### أوامر البناء والتشغيل (Build & Run)
- **تشغيل تطبيق أندرويد**:
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
- **تشغيل الاختبارات**:
  ```bash
  ./gradlew test
  ```

---

## 🔄 التكامل المستمر (CI / CD)
يحتوي المشروع على مسارات عمل أوتوماتيكية عبر GitHub Actions في `.github/workflows/`:
- `android-ci.yml`: بناء واختبار أندرويد تلقائياً.
- `pr-checks.yml`: فحص طلبات السحب (Pull Requests).
- `deploy-pages.yml`: نشر التوثيق والموقع.
- `ios-appetize.yml`: أتمتة معاينة iOS.

---

## ⚖️ الترخيص وحقوق الملكية (License & Copyright)
> **للعرض فقط (Source-Available / View-Only)**:
> هذا المستودع متاح للاطلاع، مراجعة الكود، والأغراض التعليمية. **يُمنع منعاً باتاً تعديل الكود، إعادة نشره، أو استخدامه باسم أو هُوية شخص آخر** بدون إذن كتابي صريح من المؤلف الأصلي.

---

## ✍️ المؤلف والمطور الرئيسي (Author & Maintainer)
- **السيد مجدي (Elsayed Magdy)** *(المطور الرئيسي وصاحب المشروع)*
