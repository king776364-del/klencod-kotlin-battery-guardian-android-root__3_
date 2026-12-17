# فتح المشروع في KCode IDE

1. فك ضغط الملف `battery-guardian-android.zip`.
2. افتح مجلد `android` نفسه، وليس مجلدًا أعلى منه.
3. اختر **Open Existing Project** أو **Import Gradle Project**.
4. انتظر مزامنة Gradle، واسمح بتنزيل Android Gradle Plugin وKotlin وShizuku من Maven Central.
5. ثبّت Android SDK Platform 35 وBuild Tools إذا طلب IDE ذلك.
6. وصّل هاتفًا يعمل عليه Android 8 أو أحدث، ثم نفّذ Build/Run.
7. ثبّت تطبيق Shizuku على الهاتف وشغّله عبر Wireless Debugging أو Root.
8. افتح حارس البطارية واضغط **طلب إذن Shizuku**.

## إذا ظهر خطأ Gradle

- استخدم JDK 17.
- استخدم Gradle 8.9 أو النسخة التي يقترحها Android Studio/KCode IDE مع Android Gradle Plugin 8.7.3.
- لا تنشئ `local.properties` يدويًا داخل ZIP؛ سيقوم IDE بإنشائه حسب مسار Android SDK على جهازك.
- يحتاج الجهاز إلى اتصال إنترنت أول مرة لتنزيل الاعتماديات.

## ما الذي يعمل

قراءة البطارية حقيقية عبر `BatteryManager`. تكامل Shizuku يفحص الخدمة ويطلب الإذن ويميّز ADB من Root. لم تتم إضافة أوامر عشوائية لإيقاف الشحن عند 80% لأن هذه الوظيفة تختلف حسب طراز الهاتف.
