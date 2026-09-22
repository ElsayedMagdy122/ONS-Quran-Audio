# أُنْس (UNS App) — Quran & Audio Recitations App

---

## اللقطات الشاشية (Screenshots)

| الشاشة | أندرويد (Android) | آيفون (iOS) |
|--------|------------------|------------|
| الرئيسية (Home) | `docs/screenshots/android-home.png` | `docs/screenshots/ios-home.png` |
| مشغل الصوت (Player & Waveform) | `docs/screenshots/android-player.png` | `docs/screenshots/ios-player.png` |
| تصفح القراء والألبومات (Reciter & Album Detail) | `docs/screenshots/android-reciter.png` | `docs/screenshots/ios-reciter.png` |
| تزامن الآيات (Lyrics & Verse Timing) | `docs/screenshots/android-lyrics.png` | `docs/screenshots/ios-lyrics.png` |

---

## الميزات الرئيسية (Features)

### 1. الاستماع والتلاوات (Audio Playback)
- **مشغل صوتيات متكامل (Audio Player Engine)**: تشغيل التلاوات القرآنية مع أدوات تحكم كاملة (تشغيل، إيقاف، تقديم، تأخير، وتكرار).
- **المشغل المصغر (Mini Player)**: شريط تشغيل مصغر متاح في أسفل جميع الشاشات مع التبديل إلى شاشة المشغل الكاملة.
- **عرض الرسم الموجي للصوت (Waveform Progress)**: مؤشر تقدم تفاعلي يعرض الرسم الموجي للتلاوة الحالية.
- **دعم التشغيل الخلفي والمنصي**: مشغل صوتي أصلي مبني باستخدام ExoPlayer/Media3 على أندرويد و AVPlayer على iOS.

### 2. التصفح والقراء (Reciters & Albums)
- **قائمة القراء والروايات**: عرض القراء مع دعم الروايات المختلفة (حفص، ورش، قالون... إلخ).
- **ألبومات التلاوات (Recitation Albums)**: تصفح ألبومات التلاوة لكل قارئ مع استعراض معلومات الألبوم والسور.
- **قوائم التشغيل (Playlists)**: قوائم مخصصة "لك أنت" وقوائم مقترحة للتلاوات.

### 3. تزامن النص القرآني (Lyrics & Verse Timing)
- **مزامنة الآيات والكلمات**: عرض النص القرآني متزامناً لحظياً مع التلاوة الصوتية مع إبراز الآية الحالية (`VerseTiming`).

### 4. البحث والتكشيف (Search & History)
- **بحث سريع وشامل**: البحث عن القراء، السور، الألبومات والتلاوات.
- **سجل البحث المحلي (Search History)**: حفظ عمليات البحث الأخيرة محلياً باستخدام قاعدة بيانات Room.

### 5. المكتبة والمفضلة (Library & Favorites)
- **التلاوات المفضلة (Favorite Tracks)**: إمكانية إضافية وحفظ السور والتلاوات المفضلة للوصول السريع.
- **آخر التلاوات المستمع إليها (Last Played)**: تسجيل تلقائي لآخر التلاوات التي تم تشغيلها لسهولة المتابعة.

---

## هيكل المشروع (Project Structure)

يعتمد تطبيق **أُنْس** على معمارية متعددة المنصات نموذجية (Modular Kotlin Multiplatform Architecture):

- **[:androidApp](file:///E:/UNS-App/androidApp)**: التطبيق الخاص بآندرويد، يحتوي على `MainActivity` وإعدادات المنصة الأصيلة.
- **[iosApp](file:///E:/UNS-App/iosApp)**: مشروع Xcode الأصلي لمنصة iOS الذي يستهلك المكتبات المشتركة.
- **[:shared](file:///E:/UNS-App/shared)**: النواة المشتركة لـ KMP التي تجمع طبقات التطبيق وتوفر مدخل `App.kt` وتهيئة Koin DI.
- **[:presentation](file:///E:/UNS-App/presentation)**: طبقة العرض وتتضمن الـ ViewModels، واجهات المستخدم المبنية بـ Compose Multiplatform، وأدوات التصفح والتصفح المصفح (`UnsPagingSource` و `createPagingFlow`).
- **[:domain](file:///E:/UNS-App/domain)**: طبقة منطق العمل المستقلة (Pure Kotlin)، تحتوي على الكيانات (Entities)، واجهات الـ Repositories، وتجريدات مشغل الصوت (`AudioPlayer`).
- **[:data](file:///E:/UNS-App/data)**: طبقة البيانات وتتضمن الربط بـ REST APIs عبر Ktor Client، قاعدة البيانات المحلية عبر Room SQLite، وتطبيقات المشغل الصوتي لمنصتي Android و iOS.
- **[:designSystem](file:///E:/UNS-App/designSystem)**: نظام التصميم المشترك ويحتوي على الألوان، الخطوط، الثيمات، والمكونات البصرية الموحدة.

---

## البنية المعمارية (Architecture)

يتبع تطبيق **أُنْس** بنية المعمارية النظيفة (Clean Architecture) مع تدفق البيانات أحادي الاتجاه (Unidirectional Data Flow / MVI):

`UI (Compose) → Presentation (ViewModels & UiState) → Domain (Entities & Contracts) → Data (Ktor & Room)`

```mermaid
graph TD
    subgraph UI["طبقة واجهة المستخدم — Compose Multiplatform"]
        HS["HomeScreen"]
        RDS["ReciterDetailScreen"]
        ADS["AlbumDetailScreen"]
        PS["PlayerScreen / MiniPlayer"]
        SS["SearchScreen"]
        LS["LyricsScreen"]
    end

    subgraph Presentation["طبقة العرض (Presentation Layer)"]
        HVM["HomeViewModel"]
        RDVM["ReciterDetailViewModel"]
        ADVM["AlbumDetailViewModel"]
        PVM["PlayerViewModel"]
        SVM["SearchViewModel"]
        LVM["LyricsViewModel"]
        Paging["UnsPagingSource & createPagingFlow"]
    end

    subgraph Domain["طبقة المجال (Domain Layer)"]
        Repos["المصادر البرمجية (Repository Interfaces)\nReciterRepository · AlbumRepository\nTrackRepository · PlaybackRepository"]
        Entities["الكيانات (Entities)\nReciter · RecitationAlbum\nSurahTrack · VerseTiming"]
        AudioEngine["مشغل الصوتيات المجرد (AudioPlayer)"]
    end

    subgraph Data["طبقة البيانات (Data Layer)"]
        RepoImpl["تطبيق المصادر (Repository Implementations)"]
        Remote["المصادر الخارجية (Remote Data Sources)\nReciterRemoteDataSource (Ktor)"]
        Local["قاعدة البيانات المحلية (Room DB)\nUnsDatabase · FavoriteTrackDao"]
        AudioImpl["تطبيق المشغل المنصي\nAndroidAudioPlayer (Media3/ExoPlayer)\nIosAudioPlayer (AVPlayer)"]
    end

    HS --> HVM
    RDS --> RDVM
    ADS --> ADVM
    PS --> PVM
    SS --> SVM
    LS --> LVM

    HVM --> Repos
    RDVM --> Repos
    ADVM --> Repos
    PVM --> AudioEngine
    PVM --> Repos
    SVM --> Repos
    LVM --> Repos

    RepoImpl --> Remote
    RepoImpl --> Local
    AudioImpl -.->|"implements"| AudioEngine
    Repos -.->|"implemented by"| RepoImpl
```

---

## نماذج C4 (C4 Models)

### C1 — سياق النظام (System Context)

```mermaid
graph LR
    User["👤 المستخدم\n(Android / iOS)"]
    App["أُنْس (UNS App)\nتطبيق KMP"]
    AudioServer[("سيرفر API والتلاوات\n(REST API / Audio Streams)")]
    LocalStorage[("قاعدة البيانات المحلية\n(Room SQLite)")]

    User -->|"استماع للتلاوات، البحث، وإنشاء قوائم التشغيل"| App
    App -->|"جلب القراء، الألبومات، والتلاوات"| AudioServer
    App -->|"حفظ المفضلة، آخر المشغلات، وسجل البحث"| LocalStorage
```

### C2 — الحاويات (Container)

```mermaid
graph TD
    subgraph Clients["تطبيقات المنصات (Client Applications)"]
        Android["تطبيق أندرويد (Android App)\nMainActivity\nKoin: androidModule"]
        iOS["تطبيق آيفون (iOS App)\nMainViewController\nKoin: iosModule"]
    end

    subgraph KMP["وحدات KMP المشتركة (Shared KMP Modules)"]
        Shared[":shared — مدخل التطبيق وتكوين Koin"]
        Presentation[":presentation — ViewModels وواجهات Compose"]
        DesignSystem[":designSystem — التصميم، الألوان والأشكال"]
        Domain[":domain — كيانات العمل وواجهات Repository"]
        Data[":data — Ktor Client، Room DB وتطبيق المشغل"]
    end

    Storage[("التخزين المحلي\nRoom UnsDatabase\nSQLite")]
    REST[("سيرفر التلاوات الخارجي\nKtor REST Client")]

    Android --> Shared
    iOS --> Shared
    Shared --> Presentation
    Presentation --> DesignSystem
    Presentation --> Domain
    Data --> Domain
    Data --> Storage
    Data --> REST
```

### C3 — المكونات (Component - KMP Shared Modules)

```mermaid
graph TD
    subgraph Presentation[":presentation Module"]
        HVM["HomeViewModel"]
        PVM["PlayerViewModel"]
        SVM["SearchViewModel"]
        PagingUtils["UnsPagingSource"]
    end

    subgraph Domain[":domain Module"]
        ReciterRepo["ReciterRepository ⟨interface⟩"]
        AlbumRepo["AlbumRepository ⟨interface⟩"]
        PlaybackRepo["PlaybackRepository ⟨interface⟩"]
        AudioPlayerInterface["AudioPlayer ⟨interface⟩"]
    end

    subgraph Data[":data Module"]
        ReciterRepoImpl["ReciterRepositoryImpl"]
        AlbumRepoImpl["AlbumRepositoryImpl"]
        RemoteDS["ReciterRemoteDataSource (Ktor)"]
        RoomDB["UnsDatabase (Room)"]
        AndroidAudio["AndroidAudioPlayer (ExoPlayer)"]
        IosAudio["IosAudioPlayer (AVPlayer)"]
    end

    HVM --> ReciterRepo
    PVM --> AudioPlayerInterface
    PVM --> PlaybackRepo
    SVM --> ReciterRepo

    ReciterRepoImpl -.-> ReciterRepo
    AlbumRepoImpl -.-> AlbumRepo
    ReciterRepoImpl --> RemoteDS
    ReciterRepoImpl --> RoomDB
    AndroidAudio -.-> AudioPlayerInterface
    IosAudio -.-> AudioPlayerInterface
```

---

## سجلات قرارات المعمارية (Architecture Decision Records - ADRs)

---

### ADR-0001 — استخدام Kotlin Multiplatform (KMP) و Compose Multiplatform

**الحالة:** مقترن ومقبول (Accepted)

**السياق:** يستهدف التطبيق منصتي Android و iOS. كتابة كود مستقل لكل منصة يتسبب في تكرار منطق مشغل الصوتيات، قواعد البيانات، والشبكات.

**القرار:** استخدام Kotlin Multiplatform مع Compose Multiplatform لكتابة واجهات المستخدم ومنطق العمل بشكل مشترك بنسبة تزيد عن 90%، مع إبقاء الكود الخاص بكل منصة محصوراً في مجلدات `androidMain` و `iosMain`.

**النتائج:** توحيد منطق التشغيل، البيانات، والواجهات. تقليل الأخطاء وسرعة تطوير الميزات لكلتا المنصتين بآن واحد.

---

### ADR-0002 — اعتماد Koin لـ Dependency Injection

**الحالة:** مقترن ومقبول (Accepted)

**السياق:** مكتبات DI التقليدية مثل Hilt مخصصة لأندرويد فقط ولا يمكن استخدامها في الكود المشترك لـ KMP.

**القرار:** استخدام Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`) لتزويد التبعيات عبر الوحدات المشتركة (`databaseModule`, `networkModule`, `repositoryModule`, `audioModule`, `presentationModule`).

**النتائج:** محرك DI موحد ويعمل بسلاسة على Android و iOS دون الحاجة لمكتبات معقدة في أوقات التجميع.

---

### ADR-0003 — استخدام Room KMP و Ktor Client

**الحالة:** مقترن ومقبول (Accepted)

**السياق:** التطبيق يحتاج للتواصل مع REST APIs واسترجاع التلاوات عبر الشبكة، مع التخزين المحلي للمفضلة وسجل البحث وآخر المستمعات.

**القرار:** استخدام **Ktor Client** لإدارة طلبات الشبكة في الكود المشترك، و **Room KMP (SQLite)** كقاعدة بيانات محلية تدعم التجميع والتحديث عبر الكود المشترك بالكامل.

**النتائج:** أداء ممتاز للتخزين المحلي والشبكات مع أمان عالي للبيانات وإدارة متكاملة للـ Caching.

---

### ADR-0004 — تجريد مشغل الصوتيات (Platform Audio Engine with Expect/Actual)

**الحالة:** مقترن ومقبول (Accepted)

**السياق:** تشغيل الصوتيات والخلفية يختلف جذرياً في أندرويد (ExoPlayer/Media3) عنه في آيفون (AVPlayer/AVFoundation).

**القرار:** إنشاء واجهة مجردة `AudioPlayer` في طبقة الـ Domain، وتطبيقها منصياً باستخدام `AndroidAudioPlayer` في `androidMain` و `IosAudioPlayer` في `iosMain`.

**النتائج:** واجهات المستخدم والـ ViewModels تتعامل مع `AudioPlayer` موحد عبر Flow و Data States دون معرفة التفاصيل الداخلية للمنصة.

---

### ADR-0005 — التصفح المصفح المخصص `UnsPagingSource` و `createPagingFlow`

**الحالة:** مقترن ومقبول (Accepted)

**السياق:** إدارة القوائم الطويلة للتلاوات والسور محتاجة إلى Paging سلس وتخزين مؤقت بدون تعقيد الكود في طبقة العرض.

**القرار:** بناء `UnsPagingSource` ودالة تمديد `createPagingFlow` المخصصة لتغليف `Jetpack Paging KMP` وتوفير أداء سلس وموحد أثناء تحميل التلاوات في القوائم.

**النتائج:** تجربة تصفح سريعة وخفيفة على الذاكرة في كافة القوائم الكبيرة.
