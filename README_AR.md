# VERDAXIS GLOBAL — مشروع Android
هذه حزمة **كود مصدر** وليست ملف AAB موقعاً أو APK جاهزاً للتثبيت. تتضمن نسخة محلية من واجهة التطبيق، باللغتين العربية والإنجليزية، وحسابات كفاءة المباني وتحويل النفايات، وتصدير CSV والطباعة باستخدام خدمات Android. لا تطلب صلاحية الإنترنت ولا تتصل بمحرك ذكاء اصطناعي مباشر. التطبيق أداة تقييم إرشادية مستقلة ولا يمنح اعتماداً رسمياً.

## بناء الحزمة
1. نزّل Android Studio من https://developer.android.com/studio على كمبيوتر، وثبّت Android SDK Platform 36 وSDK Build Tools المناسبة.
2. فك ضغط الملف، وافتح المجلد AlarabGreenAI-Android في Android Studio. إعدادات المشروع تستهدف API 36، وتستخدم AGP 8.10.1 وGradle 8.11.1 وJava 17. ملف Gradle wrapper التنفيذي لم يُضمّن لعدم توفر Gradle في بيئة الإعداد؛ استخدم Gradle المثبّت 8.11.1 في إعدادات Android Studio أو شغّل `gradle wrapper --gradle-version 8.11.1` من مجلد المشروع بعد تثبيت Gradle الرسمي.
3. شغّل التطبيق على هاتف أو محاكي Android واختبر اللغة، المشروع الجديد، الحسابات والتحقق من المدخلات، حفظ البيانات، تصدير CSV، الطباعة، والخصوصية.
4. من Build > Generate Signed Bundle / APK اختر Android App Bundle وأنشئ مفتاح رفع خاصاً بك أو استخدم المفتاح المخصص لهذا التطبيق. احفظ المفتاح وكلمة المرور في مكان آمن ولا تشاركهما هنا.
5. ارفع ملف app-release.aab الناتج إلى https://play.google.com/console في حسابك، وأكمل بيانات المتجر ومتطلبات الاختبار والمراجعة.

## ما أُعد وما لم يُختبر
فُحصت بنية الملفات وصياغة JavaScript وXML. لم يُبنَ المشروع باستخدام Android Studio أو SDK ولم يُختبر على هاتف فعلي، لأن أدوات Android غير متوفرة في بيئة الإعداد. لا بد من اختبار النسخة المبنية قبل رفعها إلى Google Play.

## بيانات المتجر
يحتوي مجلد play-console على وصف عربي وإنجليزي، أيقونة مقترحة، ومسودة سياسة الخصوصية. راجع الاسم ورقم الحزمة وبيانات التواصل، وانشر سياسة الخصوصية النهائية في عنوان HTTPS عام. التقط صوراً حقيقية من التطبيق بعد بناء النسخة. لا تدّعي وجود اعتماد رسمي أو دعم من IFC أو GBCI.

## مصادر رسمية
- https://support.google.com/googleplay/android-developer/answer/11926878
- https://developer.android.com/studio/publish/app-signing
- https://support.google.com/googleplay/android-developer/answer/9859455
- https://support.google.com/googleplay/android-developer/answer/14151465

## تحديث العلامة التجارية والنشر
اعتمد اسم التطبيق الظاهر **VERDAXIS GLOBAL**، مع الإبقاء على applicationId الأصلي `com.alarabgreenai.sustainability` لتجنب تغيير هوية المشروع دون قرار صريح. 
- الموقع: https://verdaxis-global.rosyonyx34.chatgpt.site/
- سياسة الخصوصية الخاصة بالتطبيق: https://verdaxis-global.rosyonyx34.chatgpt.site/app-privacy.html
- بريد الدعم المعتمد: amjadadel734@gmail.com
- أُدرجت السياسة أيضاً داخل التطبيق. راجع مطابقتها للنسخة النهائية بعد البناء والاختبار.
- لم يُوقّع أو يُبنَ ملف AAB/APK في بيئة إعداد هذه الحزمة.

## بناء التطبيق من الهاتف باستخدام GitHub Actions

1. فك ضغط الحزمة الجديدة ثم ارفع محتوياتها (مع الحفاظ على المجلدات) إلى المستودع AMJAD734/verdaxis-global. يجب أن تظهر ملفات settings.gradle وbuild.gradle وgradle.properties ومجلد app في جذر المستودع. لا ترفع ملف ZIP وحده.
2. تأكد من وجود ملف .github/workflows/android-build.yml في المسار الصحيح. إذا أخفاه مدير الملفات، أنشئ الملف يدوياً بالمسار نفسه وانسخ محتوى ملف الـ YAML.
3. بعد Commit على main أو master، انتقل إلى Actions واختر Build VERDAXIS GLOBAL Android. يمكن إعادة التشغيل يدوياً عبر Run workflow.
4. بعد نجاح المهمة، من Artifacts نزّل verdaxis-global-test-apk لاختبار ملف app-debug.apk. نزّل أيضاً verdaxis-global-unsigned-aab، وهو App Bundle غير موقع؛ لا ترفعه إلى Google Play قبل توقيعه بمفتاح الرفع الخاص بالمشروع.
5. احتفظ بمفتاح التوقيع وكلمة مروره خارج المستودع العام. سنجهز خطوة توقيع آمنة بعد نجاح البناء الأولي.

إعداد البناء السحابي جاهز، لكن لم يتم تشغيله فعلياً في بيئة إعداد الحزمة. احتفظ باسم الحزمة com.alarabgreenai.sustainability دون تغيير.
