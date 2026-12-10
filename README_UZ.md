# OLDI-SOTTI Android WebView

Bu alohida Android qobiq ilovasi. Sayt kodi, SQLite bazasi, tokenlar yoki parollar bu loyihaga kiritilmagan.

## Muhim
Hozirgi sozlama faqat shu telefondagi Termux serveri uchun:
http://127.0.0.1:8002

APK sayt serverini o'zi ishga tushirmaydi. Termux'da FastAPI server ishlab turishi kerak. Bu APK boshqa foydalanuvchilarga internet orqali xizmat ko'rsatmaydi.

## Android ilova imkoniyatlari
- WebView yuklanishining haqiqiy 0–100% ko'rsatkichi bilan splash.
- Serverga ulanish muvaffaqiyatsiz bo'lsa, tushunarli xabar va qayta urinish tugmasi.
- Saytdagi rasm, audio va boshqa fayllarni Android fayl tanlagichi orqali tanlash.
- Sayt so'raganda joylashuv uchun Android ruxsatini so'rash.
- Tashqi HTTPS, telefon, SMS, email va geo havolalarni tegishli Android ilovasida ochish.
- Uchinchi tomon cookie'lari o'chirilgan; sayt ishlashi uchun JavaScript yoqilgan.

## GitHub orqali APK yig'ish
1. Actions bo'limini oching.
2. Build OLDI-SOTTI APK workflow'ini tanlab Run workflow bosing yoki apk/ bilan boshlanuvchi branchga push qiling.
3. Ish tugagach, run sahifasidagi OLDI-SOTTI-APK artifact'ini yuklab oling.

## Sayt yangilanishlari
Sayt Termux'da yangilansa, APK keyingi ochilish/yuklanishda yangi server sahifasini ko'rsatadi. APK ichida sayt backend kodi yo'q. Android ilovaning o'zi yoki server manzili o'zgarsa, APKni qayta yig'ish kerak.

## Xavfsizlik va chiqarish
Bu hozircha mahalliy sinov varianti. HTTP faqat mahalliy Termux serveri (127.0.0.1) bilan ishlatish uchun yoqilgan. Ommaviy internetga chiqarishda HTTPS va haqiqiy domen ishlating; maxfiy fayllarni hech qachon GitHub'ga yubormang.

GitHub Actions hozir debug APK yig'adi. Bu ichki sinov uchun; ommaviy tarqatishdan oldin himoyalangan release keystore bilan imzolangan release APK tayyorlash va haqiqiy qurilmada sinash kerak.
