# أُنْس (ONS App) — تطبيق التلاوات القرآنية والآيات المتزامنة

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
  <br>
  <img src="https://img.shields.io/badge/Architecture-Clean%20Architecture%20%26%20MVI-orange?style=flat-square" alt="Architecture">
  <img src="https://img.shields.io/badge/DI-Koin-red?style=flat-square" alt="Koin DI">
  <img src="https://img.shields.io/badge/Database-Room%20KMP-yellow?style=flat-square" alt="Room">
  <img src="https://img.shields.io/badge/Network-Ktor%20%26%20Coil%203-blueviolet?style=flat-square" alt="Ktor & Coil">
</p>

---

## 🌐 اللغة / Language
- [English Documentation (README.en.md)](README.en.md)

---

## 🌟 نبذة عن التطبيق
تطبيق **أُنْس (ONS App)** هو تطبيق إسلامي صوتي مبرمج بلغة **Kotlin** باستخدام تقنيات **Kotlin Multiplatform (KMP)** و **Compose Multiplatform**، يوفر تجربة استماع خاشعة وسلسة للقرآن الكريم بتصميم عصري وفق معايير Material 3.

### ⚡ المميزات الرئيسية:
- 🎧 **مشغل صوتي متقدم**: دعم التشغيل في الخلفية ومزود بمؤقت نوم وسرعات متعددة.
- 📜 **مزامنة الآيات والكلمات**: متابعة الآية الكريمة تلقائياً أثناء الاستماع.
- 📚 **مكتبة وسور وقراء**: تصفح أشهر القراء بروايات متعددة مع حفظ المفضلة والتحميل للأوفلاين.
- 💳 **اشتراك ONS Premium وتبرعات**: اشتراك شهري متجدد وإمكانية التبرع الاختياري عبر Google Play Billing.

---

## 🛠 التقنيات المستخدمة (Tech Stack)
- **اللغة والإطار**: Kotlin 2.4 / Compose Multiplatform 1.11
- **المعمارية**: Clean Architecture + MVI Flow
- **الشبكات والسيرفر**: Ktor Client / Supabase SDK
- **قاعدة البيانات والتخزين**: Room KMP / DataStore Preferences
- **الصوت**: Media3 (ExoPlayer) لـ Android و AVPlayer لـ iOS

---

## 🚀 التشغيل والإعداد السريع
```bash
# استنساخ المشروع
git clone https://github.com/Elsayed-Magdy/UNS-App.git
cd UNS-App

# بناء تطبيق أندرويد
./gradlew :androidApp:assembleDebug
```

---

## ⚖️ الحقوق والترخيص
**View-Only**: هذا المستودع متاح للاطلاع والتعليم فقط. يُمنع إعادة نشر التطبيق أو استخدامه تجارياً دون إذن كتابي من المطور.

- **المطور الرئيسي**: السيد مجدي (Elsayed Magdy)
