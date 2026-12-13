# Google Play Console — chiqarish checklisti (Hayvonlar tovushi)

Ilova: `uz.kidsbase.animalsound` · KMP · UI uz/ru/en · 100% BEPUL · reklama yo'q · tracking yo'q · ilova ichida xaridlar (IAP) yo'q · internet shart emas.
Tekshiruv sanasi: 2026-12-13. Manbalar (siyosatlar o'zgarishi mumkin, topshirishdan oldin qayta qarang):
- Test talabi: https://support.google.com/googleplay/android-developer/answer/14151465
- Families Policy: https://support.google.com/googleplay/android-developer/answer/9893335
- Yangilangan siyosatlar: https://support.google.com/googleplay/android-developer/answer/17134731

## 0. Kod holati bo'yicha BLOKERLAR (relizdan oldin)
- [ ] Ilova to'liq bepul: barcha 10 toifa ochiq bo'lishi kerak. Koddagi `isFree`/premium/paywall/`BillingService` (stub) qoldiqlari UI'da ko'rinmasligi kerak (qulf belgisi, "To'liq versiya" tugmasi, xarid oynasi, parental gate xarid uchun). Billing kutubxonasi qo'shilmasin: manifestga `com.android.vending.BILLING` tushmasin.
- [ ] `androidApp/build.gradle.kts`: `versionCode = 1`, `versionName = "1.0"` (listingdagi v1.0.0 bilan mos: `1.0.0` qilish mumkin). Har yuklashda `versionCode` oshiring.
- [ ] Manifestda hozir `INTERNET` yo'q (ilova oflayn ishlaydi, kerak ham emas). Reklama/analitika/billing SDK qo'shmang (hozircha).
- [ ] Release imzo: upload keystore, `minify`/R8 yoqilgan release build, AAB (`./gradlew :androidApp:bundleRelease`).
- [ ] Play Console deklaratsiyalari ilova xatti-harakatiga mos bo'lishi shart (quyida). Ilova o'zgarsa (SDK qo'shilsa) formalarni yangilang.

## 1. Developer akkaunt
1. https://play.google.com/console/signup → Google akkaunt bilan kiring.
2. Turni tanlang: **Personal** yoki **Organization**. Organization uchun D-U-N-S raqami kerak (olish bir necha kungacha, ba'zan 30 kungacha), lekin test talabidan ozod bo'lishi haqida ma'lumotlar bor (Google hujjatida bu aniq tasdiqlanmagan, qidiruv bo'yicha uchinchi tomon manbalari aytadi).
3. Bir martalik ro'yxat to'lovi **USD 25**, shaxsni tasdiqlash (hujjat + telefon), Android qurilma orqali Play Console ilovasida tasdiqlash.
4. Developer name: "Alimardon Toshmatov". Aloqa email: a.toshmatov.dev@gmail.com (ochiq ko'rinadi), telefon, manzil (shaxsiy akkauntda ham manzil ko'rsatilishi mumkin).
5. **Yangi shaxsiy akkaunt qoidasi** (akkaunt 2023-11-13 dan keyin ochilgan bo'lsa): production'ga chiqishdan oldin **closed test, kamida 12 tester, ketma-ket 14 kun** opt-in bo'lib turishi shart; keyin Console'da "Apply for production access" so'rovi. 2026 holatida ham Google hujjatida shu raqamlar. Testerlar sonini 12 dan pastga tushirmang (taymer to'xtashi mumkin, tavsiya: 15–20 kishi).

## 2. Ilova yaratish
Create app: App name `Hayvonlar tovushi` (yoki listing sarlavhasi) · Default language `Uzbek (uz)` · App (Game emas, **App**: ta'limiy/bolalar; o'yin deb ham olinishi mumkin, lekin tavsiya: App → Education yoki Parenting; toifa **Education**) · **Free** · deklaratsiyalar (Developer Program Policies, US export laws) belgilanadi.
Qo'shimcha tillar: Russian (ru-RU), English (en-US).

## 3. App content (Policy → App content)
| Bo'lim | Javob |
|---|---|
| Privacy policy | `store/privacy/index.html` joylangan URL (qarang: `store/privacy/README.md`) |
| Ads | **No, my app does not contain ads** |
| App access | Barcha funksiyalar login'siz ochiq; maxsus kirish ma'lumoti kerak emas ("all functionality is available without special access") |
| Target audience | Yosh guruhlari: **Ages 5 and under** va **6–8**. (Ilovaning haqiqiy auditoriyasi 1–3 yosh; Play'da eng kichik guruh "5 and under". 6–8 ni qo'shish katta aka-opalar uchun; faqat "5 and under" ham mumkin. Boshqa guruhlarni (9+, 13+, 18+) belgilamang.) |
| Appeals to children | **Yes** (rasm, ranglar, personajlar bolalarga qaratilgan) |
| Families | "Designed for Families" dasturiga qo'shilish uchun savollarga javob; kontent yosh uchun mos; reklama yo'q; ilova bolalardan ma'lumot yig'maydi |
| Data safety | 4-bo'limga qarang |
| Government apps | No |
| Financial features | No |
| Health apps / Health Connect | No (salomatlik funksiyasi yo'q) |
| News apps | No |
| COVID-19 | No / "not a COVID app" |
| Advertising ID | **No** (reklama ID ishlatilmaydi; target API 33+ da Advertising ID ruxsati manifestda yo'q) |
| Content rating | 5-bo'limga qarang |

### Nega Target audience = ≤5 va 6–8
Ilova 1–3 yoshga mo'ljallangan, Play'ning eng kichik guruhi "5 and under" — shu belgilanadi. Bolalarga qaratilgan ilova Families Policy'ga bo'ysunadi (belgilash bo'yicha Google tekshiradi va rasm/matnga qarab o'zi ham baholaydi — noto'g'ri deklaratsiya ilovani olib tashlashga olib kelishi mumkin). Policy talablari ilova bilan mosligi:
- Reklama yo'q → Families self-certified ad SDK talabi qo'llanmaydi.
- Tracking/analitika yo'q, Advertising ID yo'q, joylashuv yo'q, qurilma identifikatorlari yuborilmaydi.
- Ilova ichida xarid yo'q: bola tasodifan hech narsa sotib ola olmaydi.
- Tashqi havola, ijtimoiy funksiya, chat yo'q.
- Kontent yoshga mos.
- Play Console javoblari aniq va dolzarb bo'lishi shart.
Biz yig'ayotgan "ma'lumot"ning o'zi yo'q, shu uchun COPPA/GDPR-K nuqtai nazaridan ham toza.

## 4. Data safety formasi (aniq javoblar)
| Savol | Javob |
|---|---|
| Does your app collect or share any of the required user data types? | **No** (ilova hech qanday foydalanuvchi ma'lumotini serverga yubormaydi). Til, ovoz va yulduzchalar faqat qurilmada saqlanadi: "collected" hisoblanmaydi, chunki qurilmadan chiqmaydi. |
| Is all of the user data collected by your app encrypted in transit? | Savol chiqmaydi (ma'lumot yo'q) |
| Do you provide a way for users to request that their data be deleted? | Savol chiqmaydi; chiqsa: "No data collected" |
| Data types (location, personal info, financial info, health, messages, photos, audio, files, calendar, contacts, app activity, web browsing, app info/performance, device or other IDs) | Hammasi **not collected / not shared** |
| Financial info / purchase history | **Belgilamang**: xarid yo'q, to'lov ma'lumoti yo'q |
| Security practices | Ma'lumot yig'ilmagani uchun qo'llanmaydi. "Committed to follow the Play Families Policy": **Yes** |
| Privacy policy URL | Yuqoridagi URL |
Eslatma: Families Policy'ga mos ilovalarga Data safety bo'limida badge ko'rsatilishi mumkin. Agar kelajakda crash/analitika SDK qo'shilsa, forma darhol yangilanadi.

## 5. Content rating (IARC anketa)
Kategoriya: **Reference, News, or Educational** (yoki "All other app types" — ilova bola uchun ta'limiy). Javoblar:
| Savol | Javob |
|---|---|
| Violence (realistic/cartoon/fantasy) | No |
| Blood / gore | No |
| Sexuality / nudity | No |
| Language (profanity) | No |
| Controlled substances (drug, alcohol, tobacco) | No |
| Gambling / simulated gambling | No |
| Fear / horror | No (hayvonlar tovushlari kulgili/tinch; qo'rqinchli ovozlar bo'lsa tekshiring: sher/bo'ri/ilon bolalarni cho'chitmasligi kerak) |
| User-generated content / user interaction / chat | No |
| Shares user location | No |
| In-app purchases / digital goods purchases | **No** (xarid yo'q) |
| Unrestricted web access | No |
| Ads | No |
Kutilgan natija: IARC 3+, ESRB Everyone, PEGI 3, USK 0. Rating email'ga keladi.

## 6. Store listing
Main store listing (uz default), keyin Translations (ru, en) qo'shing.
| Maydon | Manba |
|---|---|
| App name (≤30), Short (≤80), Full (≤4000) | `store/listing/uz.md`, `ru.md`, `en.md` |
| What's new | shu fayllarning "What's new" bo'limi |
| App icon | 512×512 PNG, 32-bit, ≤1 MB (alohida: ikonka agenti tayyorlaydi; yo'li hali yo'q — to'ldiring: `____`) |
| Feature graphic | 1024×500 PNG/JPG (**tayyorlanishi kerak**) |
| Phone screenshots | kamida 2, tavsiya 4–8 ta, 9:16 (min 320 px, max 3840 px). Har til uchun alohida ekranlar tavsiya (uz/ru/en UI) |
| Tablet 7"/10" screenshots | ixtiyoriy, lekin tavsiya |
| Promo video | ixtiyoriy (YouTube); bolalar uchun reklama bo'lmasin |
| Category | Education (yoki Parenting) |
| Tags | Education, Kids, Animals (3–5 tag) |
| Contact email | a.toshmatov.dev@gmail.com (majburiy); website va telefon ixtiyoriy |
| Privacy policy | URL |
Screenshots/matnda "No.1", "best", narx, reklama so'zlari, boshqa brend nomlari ishlatmang. Ilova nomida emoji yo'q.

## 7. Pricing & distribution
- App type: **Free** (Pricing = Free). Bepul ilovani keyin pullikka o'zgartirib bo'lmaydi: bu qaror shu bilan mos.
- **In-app products: yo'q**. Monetize bo'limida mahsulot yaratilmaydi; "Contains in-app purchases" belgilanmaydi (store sahifasida "Contains ads"/"In-app purchases" yorlig'i chiqmaydi).
- Mamlakatlar: boshlanishiga **Uzbekistan** + **Russia, Kazakhstan, Kyrgyzstan, Tajikistan, Turkmenistan, Azerbaijan, Armenia, Georgia, Belarus, Ukraine, Moldova, Turkey** + English bozorlar (**US, UK, Canada, Australia, Germany**...). Ilova 3 tilda; Mamlakat ro'yxati Console'dagi "Countries/regions" bo'limida). Ilova bepul bo'lgani uchun to'lov cheklovlari ahamiyatsiz.
- Contains ads: **No**.
- Primarily child-directed, Designed for Families: tegishli savollarga **Yes**.
- US export laws / Content guidelines: tasdiqlang.
- Device catalog: telefonlar + planshetlar; ilova `screenOrientation=portrait`.

## 8. In-app product: YO'Q
Ilova 100% bepul. `full_version` mahsuloti yaratilmaydi, obuna yo'q, license testing xarid sinash uchun kerak emas. Agar kelajakda pullik funksiya qo'shilsa: Data safety, Content rating (purchases = Yes), Target audience/Families (parental gate), maxfiylik siyosati yangilanadi.

## 9. Testing: license testers → Internal → Closed → Production
1. (License testers kerak emas: xarid yo'q.)
2. **Internal testing** (≤100 tester): Testing → Internal → Create release → AAB yuklash → tester email ro'yxati → opt-in havola. Tezkor (daqiqalar), o'zingiz o'rnatib tekshirish uchun.
3. **Closed testing** (shaxsiy akkaunt uchun majburiy): Testing → Closed → Track yarating → AAB → kamida **12 tester** Google akkauntlari (Google Group yoki email ro'yxati) → ularning har biri opt-in havolani ochib qo'shilishi va Play'dan o'rnatishi → **14 kun ketma-ket**. Keyin Dashboard → "Apply for production access": test jarayoni, fikr-mulohaza, o'zgarishlar haqida savollarga javob bering. Review odatda ~7 kun (ba'zan uzoqroq).
4. **Production**: Production → Create release → AAB → Release notes (til bo'yicha, `store/listing/*.md`) → Review → Roll out (tavsiya: 20% → 100%). Birinchi review bolalar ilovasi uchun bir necha kundan 1–2 haftagacha.

## 10. AAB yuklash va imzo
- Format: **AAB** (APK emas). `./gradlew :androidApp:bundleRelease` → `androidApp/build/outputs/bundle/release/*.aab`.
- **Play App Signing** (tavsiya, yangi ilovalar uchun majburiy): birinchi yuklashda yoqing; Google app signing key'ni saqlaydi, siz **upload key** bilan imzolaysiz. Upload keystore'ni yarating: `keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`. Keystore va parolni repoga qo'ymang; 2 ta joyda zaxira saqlang. Yo'qolsa, Play orqali upload key reset so'raladi.
- `versionCode` har yuklashda oshiradi (1, 2, 3...). `versionName` — `1.0.0`.
- targetSdk Google talabiga mos bo'lishi shart (hozir 37; Play har yili minimum targetSdk'ni oshiradi — yuklashda xatosiz o'tadi).
- 64-bit: Kotlin/Compose APK'da native kutubxonalar 64-bit bor-yo'qligini tekshiring.
- Pre-launch report (Console avtomatik) natijasini ko'ring; crash bo'lsa tuzating.

## 11. Yakuniy tekshiruv
- [ ] Barcha 10 toifa/108 hayvon ochiq; paywall/qulf/xarid UI qoldig'i yo'q
- [ ] Privacy URL ochiq, email/studio placeholderlari almashtirilgan
- [ ] Data safety = ma'lumot yo'q; Ads = No; In-app purchases = yo'q; Pricing = Free; Target audience to'g'ri
- [ ] Ikonka 512, feature graphic 1024×500, screenshotlar yuklangan (3 til)
- [ ] Tarjimalar (uz/ru/en) va "What's new"
- [ ] 12 tester × 14 kun (shaxsiy akkaunt) bajarilgan va production so'rovi yuborilgan

## 12. Kelajakda: reklama qo'shilsa (hozir YO'Q)
Reklama foydalanuvchilar to'plangandan keyin qo'shilishi mumkin. Shunda **barchasi qayta bajariladi**, aks holda ilova olib tashlanishi mumkin:
- Faqat **Google Play Families Self-Certified Ads SDK** reklama tarmoqlari (Google AdMob Families sertifikatli versiyasi va h.k.); boshqa tarmoq/SDK ishlatilmaydi.
- Child-directed treatment yoqilgan: `tagForChildDirectedTreatment = true`, `tagForUnderAgeOfConsent = true`, max ad content rating `G`. **Personalizatsiyasiz** (non-personalized) reklama, reklama ID (AAID) ishlatilmaydi, interest-based/remarketing yo'q.
- Reklama bolalar uchun mos va ota-ona nazoratisiz tashqi sahifaga/do'konga olib chiqmaydi (parental gate bilan), o'yin oqimini buzmaydi, aldamchi tugma yo'q.
- Play Console: **Ads = Yes**; Data safety (qurilma/ID, app interactions, diagnostics va h.k. SDK ma'lumotlari bo'yicha, "Families" talabiga mos), Target audience, Content rating (Ads = Yes) yangilanadi.
- `store/privacy/index.html` yangilanadi (reklama SDK, qaysi ma'lumot, ota-ona huquqlari), sana o'zgartiriladi va yangi versiya bilan e'lon qilinadi. Listing matnidagi "reklamasiz" va "100% bepul, reklamasiz" jumlalari olib tashlanadi.
- Manifestga `INTERNET`/`ACCESS_NETWORK_STATE` kerak bo'ladi (hozir yo'q). "Internet shart emas" iborasi listingdan olib tashlanadi yoki aniqlashtiriladi.
- Yangi versiya: `versionCode` oshiriladi, closed/internal testdan o'tkaziladi.
