طريقة بناء الـ APK:
1) افتح Android Studio ثم File > Open واختار مجلد HasibaCalculator.
2) استنى لين يخلص Gradle Sync (أول مرة بينزّل ملفات، لازم إنترنت).
3) من القائمة: Build > Build Bundle(s) / APK(s) > Build APK(s).
4) لما يخلص اضغط Locate، الملف في:
   app/build/outputs/apk/debug/app-debug.apk
5) انقله للموبايل وثبّته (فعّل "التثبيت من مصادر غير معروفة" لو طلب).

ملاحظات:
- لو Android Studio عرض "Update" لإصدار Gradle أو الـ plugin، اضغط Update.
- الصفحة داخل التطبيق: assets/index.html (الحاسبة تشتغل بدون إنترنت).
- الأيقونة: res/drawable/ic_launcher_foreground.xml واللون الخلفي في res/values/colors.xml (icon_bg).
