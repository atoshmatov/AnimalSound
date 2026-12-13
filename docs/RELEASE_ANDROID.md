# Android reliz (Google Play) — texnik qadamlar

Ilova **to'liq bepul**: Play Billing, xarid va reklama yo'q. Reklama keyinroq qo'shilsa, bu hujjat va
Play Console'dagi "Ads" deklaratsiyasi yangilanadi. Store matnlari/kontent reytingi/Families:
`docs/PLAY_CONSOLE_CHECKLIST.md` va `store/`.

## 1. Konfiguratsiya (androidApp/build.gradle.kts)
| Parametr | Qiymat |
|---|---|
| applicationId | `uz.kidsbase.animalsound` (o'zgartirilmaydi — Play'dagi identifikator) |
| versionCode / versionName | `1` / `1.0.0` |
| minSdk / targetSdk / compileSdk | 24 / 37 / 37 (Play talabidan yuqori) |
| release | `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-rules.pro` |
| Ruxsatlar | Hech qanday `uses-permission` yo'q (INTERNET ham yo'q — ilova offline) |
| Native (.so) | Faqat `libandroidx.graphics.path.so` (Compose) — barcha ABI'larda LOAD align = 16 KB (tekshirilgan) |
| Ilova nomi | `values` (en) "Animal Sounds for Kids", `values-uz` "Hayvonlar tovushi", `values-ru` "Звуки животных" |

## 2. Imzo (upload key, Play App Signing)
- Play App Signing ishlatiladi: Google ilovani o'z **app signing key**i bilan imzolaydi; biz faqat **upload key** bilan yuklaymiz.
- Upload keystore: `~/.android-keystores/animalsound/animalsound-upload.jks` (RSA 4096, ~27 yil, alias `animalsound-upload`).
- Parollar: faqat `~/.android-keystores/animalsound/keystore.properties` (chmod 600). Repo'ga, chatga, CI loglariga yozilmaydi.
- Gradle `keystore.properties`ni shu tartibda qidiradi: `-PanimalsoundKeystoreProperties=<yo'l>` → `androidApp/keystore.properties` → `~/.android-keystores/animalsound/keystore.properties`.
  Topilmasa release **imzosiz** yig'iladi va build logida `WARNING: keystore.properties topilmadi` chiqadi.
- Namuna: `androidApp/keystore.properties.example`.
- **ZAXIRA:** `.jks` + `keystore.properties`ni parol menejeri / shifrlangan zaxiraga nusxalang. Upload key yo'qolsa,
  Play Console → Setup → App signing → "Request upload key reset" orqali tiklanadi (bir necha kun).

## 3. Yig'ish va tekshirish
```bash
./gradlew :shared:testAndroidHostTest :androidApp:bundleRelease
# AAB: androidApp/build/outputs/bundle/release/androidApp-release.aab
# R8 mapping: androidApp/build/outputs/mapping/release/mapping.txt (AAB ichida ham bor, Play avtomatik oladi)
```
Lokal smoke test (ixtiyoriy, bundletool kerak: `brew install bundletool`):
```bash
bundletool build-apks --bundle=androidApp/build/outputs/bundle/release/androidApp-release.aab \
  --output=/tmp/animalsound.apks --mode=universal \
  --ks=$HOME/.android-keystores/animalsound/animalsound-upload.jks --ks-key-alias=animalsound-upload
# parol so'raladi (keystore.properties dan oling, terminal tarixiga yozmang)
bundletool install-apks --apks=/tmp/animalsound.apks
```
Tekshiring: ishga tushadi, rasmlar/tovushlar/nomlar o'qiladi (Compose Resources R8 dan keyin), barcha toifalar ochiq, quiz ishlaydi.

## 4. Play Console'dagi qo'lda ishlar (birinchi reliz)
1. **Ilova yaratish:** Play Console → Create app → nomi, default til, App / Free.
2. **App signing:** birinchi AAB yuklanganda "Use Google-generated key" (Play App Signing) ni qabul qiling.
   Keyin Setup → App signing dan upload key sertifikati SHA-256 ni tekshiring
   (`keytool -list -v -keystore ~/.android-keystores/animalsound/animalsound-upload.jks`).
3. **Internal testing:** Testing → Internal testing → Create release → AAB yuklang → testerlar ro'yxati (email) → Rollout.
   Testerlar opt-in havolasi orqali Play'dan o'rnatadi.
4. **App content:** Privacy policy URL, Ads = **No**, App access, Content rating anketasi, Target audience
   (bolalar yoshi → Families policy talablari), Data safety (ma'lumot yig'ilmaydi/ulashilmaydi), Government apps = No.
5. **Store listing:** matnlar, ikonka 512×512, feature graphic 1024×500, skrinshotlar (`store/` papkasi).
6. **Production:** internal testdan keyin Closed testing (yangi shaxsiy akkauntlar uchun 12+ tester × 14 kun talabi bo'lishi mumkin) → Production.

## 5. Keyingi relizlar
- Har yuklashda `versionCode` ni **oshiring** (Play bir xil versionCode'ni qabul qilmaydi), `versionName` semver bo'yicha.
- Bir xil upload key bilan imzolang.
- targetSdk: Play har yili avgustda minimal talabni ko'taradi — yangilanishdan oldin tekshiring.

## 6. Reklama/xarid qo'shilsa (kelajak)
- `core/parental` (ParentalGate) saqlangan: bolalar ilovasida tashqi havola/xarid/reklama sozlamalari oldidan yoqiladi.
- Reklama SDK qo'shilsa: Families Self-Certified Ads SDK ro'yxatidan tanlash, `INTERNET`/`AD_ID` ruxsatlari,
  Data safety va "Contains ads" deklaratsiyasini yangilash.
