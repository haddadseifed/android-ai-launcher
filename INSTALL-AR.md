# تثبيت NotDollar AI Launcher من الهاتف

## 1. رفع المشروع إلى GitHub

1. افتح [github.com](https://github.com) من متصفح الهاتف وسجّل الدخول.
2. اضغط **+ ثم New repository**، اكتب اسماً مثل `android-ai-launcher`، واختر **Public** أو **Private** ثم **Create repository**.
3. من صفحة المستودع اختر **Add file ثم Upload files**. ارفع ملفات المشروع ومجلداته، مع الحفاظ على المسارات مثل `app/src/main/...` و`app/build.gradle.kts`.
4. ارفع الملفات المخفية أيضاً إن أمكن. إذا لم يسمح المتصفح برفع `.github/workflows/build-apk.yml`، أنشئه من **Add file ثم Create new file** بالمسار الكامل `.github/workflows/build-apk.yml`، ثم الصق محتوى ملف workflow الموجود في هذا المشروع واحفظه بفرع `main`.
5. اضغط **Commit changes** إلى `main`. كل تحديث إلى `main` يبدأ البناء تلقائياً.

## 2. تشغيل البناء وتنزيل APK

1. في المستودع افتح تبويب **Actions**، واختر **Build debug APK**.
2. انتظر حتى تظهر علامة النجاح الخضراء. إذا لم يبدأ تلقائياً، افتح تشغيل workflow واضغط **Run workflow** على `main`.
3. افتح التشغيل الناجح، وانزل إلى **Artifacts**، واضغط `app-debug` لتنزيل ZIP إلى الهاتف.
4. افتح ZIP في تطبيق الملفات واستخرج `app-debug.apk`.

## 3. التثبيت والإعداد على Galaxy S22 Ultra

1. افتح APK. إذا طلب Android الإذن، افتح إعداد **Install unknown apps / تثبيت تطبيقات غير معروفة** للتطبيق الذي نزّلت منه الملف واسمح بالتثبيت، ثم ثبّت APK.
2. اضغط زر **Home** واختر **NotDollar AI Launcher** ثم **Always / دائماً**. ويمكن تغييره من **Settings > Apps > Choose default apps > Home app**.
3. اضغط الميكروفون واقرأ شرح الإذن ثم اسمح بالتسجيل. إذا رفضت الإذن يبقى اللانشر قابلاً للاستخدام، لكن الإدخال الصوتي لن يعمل.
4. لتفعيل المساعدة الاختيارية افتح **Settings > Accessibility > Installed apps > NotDollar home helper** وفعّلها يدوياً. ارجع إلى اللانشر وشغّل مفتاح **Return home when leaving ChatGPT** للموافقة على الرجوع إلى الشاشة الرئيسية عند مغادرة ChatGPT إلى تطبيق آخر. أوقف المفتاح لإلغاء ذلك.
5. ثبّت تطبيق ChatGPT من Google Play إذا أردت استخدام الزر. الزر يفتح ChatGPT ويحاول بدء الصوت عبر Intent إذا كان إصدار التطبيق يدعم ذلك؛ لا يضمّن صوت ChatGPT داخل هذا اللانشر.

## حدود معروفة

- Android لا يتيح للتطبيق معرفة نهاية جلسة صوت ChatGPT تحديداً. عند تفعيل المساعدة والمفتاح، الرجوع يحدث عندما يغادر ChatGPT الواجهة، وقد يشمل ترك التطبيق بعد استخدامه لأي غرض.
- التعرف على الكلام والنطق يعتمدان على خدمات Android المثبتة واتصال الشبكة وحزم اللغات؛ قد لا يتوفران على كل جهاز.
- لا يتضمن المشروع فيديو شخصية. عند غياب `character_loop.mp4` تظهر كرة متحركة بديلة.

## بديل باستخدام حاسوب

يمكن فتح المشروع في Android Studio مع JDK 17 وAndroid SDK 35، ثم تشغيل `assembleDebug` وبناء APK.
