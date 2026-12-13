# 🐮 AnimalSound — Hayvonlar tovushi

Bolalar (1–3 yosh) uchun hayvon tovushlari ilovasi. Bola hayvon rasmiga bosadi, tovushini va nomini eshitadi, "Tovushni top" viktorinasida yulduzchalar yutadi.
Kotlin Multiplatform + Compose Multiplatform: **Android** va **iOS**, bitta umumiy kod.

[![Platform](https://img.shields.io/badge/platform-Android%20%7C%20iOS-blue)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF)](#)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4)](#)

## Imkoniyatlar

- **108 hayvon**, 10 toifa: Ferma, Uy hayvonlari, O'rmon, Savanna, Qushlar, Suv hayvonlari, Hasharotlar, Sudralib yuruvchilar, Sovuq o'lkalar, Tropik
- Har hayvon uchun plastilin uslubidagi rasm, tovush va ovozda aytilgan nom
- "Tovushni top" viktorinasi va yulduzchalar
- 3 til: o'zbekcha, ruscha, inglizcha (ilova ichida almashtiriladi)
- 100% bepul, reklamasiz, internetsiz ishlaydi, shaxsiy ma'lumot yig'ilmaydi

## Texnologiyalar

| Qatlam | Tanlov |
|---|---|
| UI | Compose Multiplatform 1.13.0 (Compose Resources) |
| Arxitektura | MVI (State / Intent / Effect), `ViewModel` |
| Navigatsiya | Navigation Compose 2.10.0, type-safe (`@Serializable` route'lar) |
| DI | Koin 4.2.2 |
| Saqlash | multiplatform-settings |
| Audio | Android: SoundPool + TTS; iOS: AVAudioPlayer + AVSpeechSynthesizer |
| Build | Gradle (AGP 9.3.1), Kotlin 2.5.0 |

## Loyiha tuzilishi

```
androidApp/   Android kirish nuqtasi (manifest, ikonka, reliz imzosi)
iosApp/       iOS kirish nuqtasi (SwiftUI wrapper, Xcode loyihasi)
shared/       Umumiy kod: commonMain, androidMain, iosMain, composeResources
  └ feature/  home, animals, detail, quiz, settings, splash
  └ core/     audio, ui (Clay dizayn tizimi), storage, i18n
store/        Google Play materiallari: listing matnlari, ikonka, skrinshotlar, maxfiylik siyosati
docs/         Arxitektura, reliz qo'llanmasi, Play Console ro'yxati, litsenziyalar
tools/        Kontent yaratish skriptlari (rasm, tovush, nom ovozi)
```

Batafsil: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Ishga tushirish

Talablar: JDK 17+ (Android Studio JBR), Android Studio (yoki IntelliJ), iOS uchun Xcode va macOS.

**Android**
```bash
./gradlew :androidApp:installDebug
```

**iOS**
```bash
open iosApp/iosApp.xcodeproj   # Xcode'da qurilma yoki simulyatorni tanlab Run
```
Haqiqiy qurilmada Xcode'da o'zingizning Team ID'ingizni tanlang.

**Testlar**
```bash
./gradlew :shared:testAndroidHostTest
```

## Reliz (Android)

Imzo ma'lumotlari repoda saqlanmaydi. `~/.gradle/gradle.properties` ga qo'shing:

```properties
ANIMALSOUND_RELEASE_STORE_FILE=/yo'l/animalsound-upload.jks
ANIMALSOUND_RELEASE_STORE_PASSWORD=...
ANIMALSOUND_RELEASE_KEY_ALIAS=...
ANIMALSOUND_RELEASE_KEY_PASSWORD=...
```

Keyin:
```bash
./gradlew :androidApp:bundleRelease
# natija: androidApp/build/outputs/bundle/release/androidApp-release.aab
```
Har yangi yuklashdan oldin `androidApp/build.gradle.kts` da `versionCode` ni oshiring.
To'liq qadamlar: [docs/RELEASE_ANDROID.md](docs/RELEASE_ANDROID.md), [docs/PLAY_CONSOLE_CHECKLIST.md](docs/PLAY_CONSOLE_CHECKLIST.md).

## Maxfiylik

Ilova hech qanday shaxsiy ma'lumot yig'maydi. [Maxfiylik siyosati](https://atoshmatov.github.io/AnimalSound/).

## Kontent va litsenziyalar

Rasmlar va tovushlar sun'iy intellekt yordamida yaratilgan. Manbalar va litsenziyalar: [docs/CONTENT_LICENSES.md](docs/CONTENT_LICENSES.md).

## Muallif

Alimardon Toshmatov
