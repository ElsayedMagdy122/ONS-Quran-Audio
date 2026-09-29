# معمارية تطبيق أُنْس (Architecture Guide)

يوضح هذا المستند بالتفصيل البنية المعمارية لتطبيق **أُنْس (UNS App)** القائم على تقنية **Kotlin Multiplatform (KMP)** و **Compose Multiplatform**.

---

## 🏛 1. المعمارية النظيفة (Clean Architecture)
يتبع التطبيق مبادئ **Clean Architecture** مع فصل واضح للطبقات (Separation of Concerns)، مما يضمن قابلية الاختبار وسهولة الصيانة وتوسيع الميزات:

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

## 📦 2. تفصيل الوحدات (Multi-Module Structure)

المشروع مقسم إلى عدة وحدات برمجية (Modules):

1. **`[:shared]`**:
   - النواة المركزية المشتركة بين المنصات.
   - تهيئة حاوية الحقن **Koin DI** (`koinCoreModule`, `databaseModule`, `networkModule`, `repositoryModule`, `audioModule`).

2. **`[:presentation]`**:
   - تحتوي على واجهات المستخدم المشتركة (`Compose Multiplatform`).
   - الـ `ViewModels` وحالات واجهة المستخدم (`UiState` و `UiEffect`).
   - التنقل (`AppNavigation` و `Route`).
   - أدوات التحميل المصفح (`UnsPagingSource` و `PagingExtensions`).

3. **`[:domain]`**:
   - طبقة منطق العمل الخالصة (Pure Kotlin) خالية تماماً من تبعيات الأندرويد أو iOS.
   - الكيانات (`Entities`): `Reciter`, `RecitationAlbum`, `SurahTrack`, `VerseTiming`.
   - عقود مصادر البيانات (`Repository Interfaces`) وتجريد مشغل الصوتيات (`AudioPlayer`).

4. **`[:data]`**:
   - تطبيق واجهات الـ Repositories القادمة من الـ Domain.
   - **Ktor Client**: لإدارة طلبات الشبكة واسترجاع بيانات القراء والتلاوات.
   - **Room KMP (SQLite)**: للتخزين المحلي، إدارة المفضلة، وسجل البحث.
   - تطبيق مشغل الصوت المنصي (`AndroidAudioPlayer` باستخدام Media3/ExoPlayer و `IosAudioPlayer` باستخدام AVPlayer).

5. **`[:designSystem]`**:
   - نظام التصميم الموحد (Colors, Typography, Theming, Common Components).

6. **`[:androidApp]` & `[:iosApp]`**:
   - نقاط الدخول الخاصة بكل منصة (`MainActivity` لأندرويد و `MainViewController` لـ iOS).

---

## 🔄 3. تدفق البيانات أحادي الاتجاه (UDF / MVI)
تعتمد شاشات التطبيق على نمط **Unidirectional Data Flow**:
- ترسل الواجهة `UI Event` أو `Interaction` إلى الـ `ViewModel`.
- يقوم الـ `ViewModel` بمعالجة الطلب واستدعاء الـ Repositories.
- تُصدر الـ Repositories البيانات عبر `Kotlin Flows`.
- يحدّث الـ `ViewModel` الـ `UiState` الذي تراقبه الشاشة وتعيد رسم نفسها تلقائياً.

---

## 📐 4. نماذج C4 المعمارية

### سياق النظام (C1 - System Context)
```mermaid
graph LR
    User["👤 المستخدم\n(Android / iOS)"]
    App["تطبيق أُنْس (UNS App)\nKMP App"]
    Server[("سيرفر التلاوات والمصادر\n(REST API / Audio Streams)")]
    Local[("قاعدة البيانات المحلية\n(Room SQLite)")]

    User -->|"استماع للتلاوات، البحث، وإدارة المفضلة"| App
    App -->|"جلب القراء والألبومات"| Server
    App -->|"حفظ التفضيلات وسجل البحث"| Local
```

### الحاويات (C2 - Containers)
```mermaid
graph TD
    subgraph Clients["تطبيقات المنصات"]
        Android["Android App\nMainActivity"]
        iOS["iOS App\nMainViewController"]
    end

    subgraph KMP["وحدات KMP المشتركة"]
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

## ⚖️ 5. قرارات المعمارية (Architecture Decision Records - ADRs)

- **ADR-001:** استخدام **Kotlin Multiplatform & Compose Multiplatform** لتوحيد منطق العمل والواجهات بنسبة >90%.
- **ADR-002:** استخدام **Koin** لحقن التبعيات لكونه خفيف الوزن ومدعوماً بالكامل في بيئة KMP.
- **ADR-003:** استخدام **Ktor Client** للشبكات و **Room KMP** للتخزين المحلي.
- **ADR-004:** استخدام نمط **Expect/Actual** مع واجهة `AudioPlayer` لدعم مشغل الوسائط الخلفي لكل من Android (Media3) و iOS (AVPlayer).
