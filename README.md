# Aqlli Ekran — bolalar uchun ota-ona nazorati (Android)

Belgilangan vaqtda (masalan 18:00 dan keyin va dam olish kunlari) tanlangan ilovalar
(YouTube, Instagram, Facebook, TikTok, o'yinlar…) ko'rilgan vaqtni sanaydi. Bepul vaqt
(standart 10 daqiqa) tugasa, ilova yopilib, 1-sinf darajasidagi 20 ta savol chiqadi
(matematika, mantiq, rus tili). Kamida 90% to'g'ri javob berilsa, yana 15 daqiqa beriladi.
Hammasi sozlamalarda o'zgartiriladi. Savollar har safar yangidan yaratiladi.

## APK ni qurish (1-usul: GitHub, kompyuterga hech narsa o'rnatmasdan)
1. github.com da bepul akkaunt oching, **New repository** → nom: `AqlliEkran` → Create.
2. «uploading an existing file» ni bosing va shu papkadagi **hamma narsani** (jumladan
   `.github` papkasini) sudrab tashlang → **Commit changes**.
   - Agar `.github` papkasi ko'rinmasa: repoda **Actions → set up a workflow yourself**
     ni bosing, `.github/workflows/build.yml` faylidagi matnni joylang va saqlang.
3. **Actions** bo'limida «APK qurish» ishi yashil ✅ bo'lguncha kuting (3–5 daqiqa).
4. Ishni oching → pastda **Artifacts → AqlliEkran-apk** ni yuklab oling, zip ichida `app-debug.apk`.

## APK ni qurish (2-usul: Android Studio)
Android Studio → **Open** → shu papka → **Build → Build APK(s)**.

## Telefonga o'rnatish va sozlash
1. APK ni bolalar ishlatadigan telefonga o'tkazib o'rnating («Noma'lum manbalar»ga ruxsat bering).
2. «Aqlli Ekran» ni oching → ota-ona PIN kodini o'rnating.
3. **1-qadam:** «Maxsus imkoniyatlar» → «Aqlli Ekran nazorati» → Yoqish.
   Android 13+ da tugma kulrang bo'lsa: Ilova ma'lumotlari → ⋮ → «Cheklangan sozlamalarga ruxsat berish».
4. «Boshqa ilovalar ustidan ochilish» va «Batareya tejashdan chiqarish» ruxsatlarini bering.
   Xiaomi/Redmi: «Avtoishga tushirish» va «Fonda qalqib chiquvchi oynalar» ruxsatini ham yoqing.
5. Ilovalarni tanlang, vaqtni va qoidalarni sozlang.
6. «Sinab ko'rish: hozir qulflash» tugmasi bilan tekshirib ko'ring.
