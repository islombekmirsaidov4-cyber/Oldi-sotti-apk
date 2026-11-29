# OLDI-SOTTI Android WebView

Bu alohida Android qobiq ilovasi. Sayt kodi, SQLite bazasi, tokenlar yoki parollar bu loyihaga kiritilmagan.

## Muhim
Hozirgi sozlama faqat shu telefondagi Termux serveri uchun:
`http://127.0.0.1:8002`

APK sayt serverini o'zi ishga tushirmaydi. Termux'da FastAPI server ishlab turishi kerak. Bu APK boshqa foydalanuvchilarga internet orqali xizmat ko'rsatmaydi.

## GitHub orqali APK yig'ish
1. Ushbu ZIP ichidagi fayllarni GitHub'dagi `oldi-sotti-apk` repository rootiga yuklang.
2. `Actions` bo'limini oching.
3. `Build OLDI-SOTTI APK` workflow'ini tanlab `Run workflow` bosing.
4. Ish tugagach, run sahifasidagi `OLDI-SOTTI-APK` artifact'ini yuklab oling.

## Sayt yangilanishlari
Sayt Termux'da yangilansa, APK keyingi ochilish/yuklanishda yangi server sahifasini ko'rsatadi. APK ichida saytning 0.27 kodi yo'q. Android ilovaning o'zi yoki server manzili o'zgarsa, APKni qayta yig'ish kerak bo'lishi mumkin.

## Xavfsizlik eslatmasi
Bu hozircha mahalliy sinov varianti. `usesCleartextTraffic` faqat `127.0.0.1` uchun oddiy HTTP ishlatish sabab yoqilgan. Ommaviy internetga chiqarishda HTTPS va haqiqiy domen ishlating; maxfiy fayllarni hech qachon GitHub'ga yubormang.
