# AnimalSound: arxitektura va yangi ilovaga nusxalash yo'riqnomasi

## Tuzilma
`:androidApp` faqat qobiq (Application + MainActivity, Koin start). `:shared` butun UI va mantiq. `iosApp` Xcode qobig'i.

`shared/src/commonMain/kotlin/uz/kidsbase/animalsound/`:
- `core/mvi` MviViewModel (State/Intent/Effect), `core/ui` tema va katta tugmalar, `core/audio` SoundPlayer (expect/actual),
  `core/billing` BillingService (STUB), `core/parental` matematik gate, `core/storage` AppSettings (multiplatform-settings), `core/i18n` til va LocalAppLocale.
- `feature/animals` (domain/data/ui) kontent; `feature/home|detail|quiz|settings|paywall|splash` ekranlar.
- `navigation` type-safe routelar (@Serializable) va NavHost; `di` Koin modullari.
- Qatlam qoidasi: `core/*` hech qachon `feature/*` ga bog'lanmaydi. Yangi ilovada faqat `feature/animals` va ekranlar almashadi.

## Dizayn tizimi (core/ui, boshqa ilovalarga qayta ishlatiladi)
- `Theme.kt` tokenlar: `KidsColors`, `KidsDimens`, `KidsShapes`, Nunito (OFL) tipografika. `Clay.kt`: `Modifier.clay`, `ClaySurface` (3D bosiladigan sirt).
- `Components.kt`: `BigRoundButton`, `ChunkyButton`, `StarBadge`, `LockBadge`, `StickerText`/`AutoSizeStickerText`, `Modifier.saturation`.
- `TopBar.kt`: yagona floating `KidsTopBar` + `GlassIconButton`; kontent `topBarContentPadding()` dan boshlanadi.
- `Scenes.kt`: `KidsScene` presetlari + animatsiyali `SceneBackground` / statik `Modifier.miniScene`. Hayvon -> sahna: `feature/animals/ui/AnimalArt.kt` (`Animal.scene()`).
- `Effects.kt` (`ParticleBurst`, `SoundRings`), `StarIcon.kt`, `FlagIcon.kt`, `KidsIcons.kt` (Canvas ikonkalar), `Controls.kt` (`ChunkySlider`, `KidsDialog`).
- Ilova faqat portret (manifest + iOS Info.plist/pbxproj).

## Oqim
Splash -> Home (grid) -> Animal (tap: tovush + spring sakrash/silkinish) | Quiz ("Kim bu?", yulduzcha) | Settings (gate orqasida) | Paywall (gate orqasida, qulflangan kartochka bosilganda).
Premium: `AppSettings.premium` (lokal flag). Bepul: `AnimalCatalog.FREE_COUNT`.

## Yangi ilova uchun nusxalash (checklist)
1. Papkani nusxalab nomini o'zgartiring; `settings.gradle.kts` dagi `rootProject.name`.
2. Paket nomi: `uz.kidsbase.animalsound` -> yangisi (shared, androidApp papkalari + barcha `package`/`import`, `shared/build.gradle.kts` `namespace`).
   Compose resources paketi `animalsound.shared.generated.resources` rootProject.name'ga bog'liq: nom o'zgarsa importlarni yangilang.
3. `androidApp/build.gradle.kts`: `namespace`, `applicationId`; manifest `android:name` (Application sinfi nomi).
4. iOS: `iosApp/Configuration/Config.xcconfig` (APP_NAME, BUNDLE_ID, TEAM_ID), `Info.plist` nomi.
5. Ilova nomi: `androidApp/src/main/res/values*/strings.xml` va `shared/.../composeResources/values*/strings.xml` (`app_name`).
6. Kontent: `feature/animals/data/AnimalCatalog.kt` (ro'yxat, `FREE_COUNT`, `idsWithSound`), `composeResources/files/...` tovushlar, `docs/CONTENT_LICENSES.md`.
   Rasm manbasi: faqat `feature/animals/ui/AnimalArt.kt` (hozir emoji).
7. UI matnlari: uchala `values*/strings.xml` ni birga yangilang (uz asosiy = `values`).
8. Billing: `core/billing` actual'lariga Play Billing / StoreKit ulang (hozir stub har doim Success qaytaradi: RELIZDAN OLDIN ALMASHTIRING).
9. Ikonka: `androidApp/src/main/res/mipmap*`, `iosApp/iosApp/Assets.xcassets`.

## Qoidalar
INTERNET ruxsati, reklama va analitika SDK qo'shilmaydi (bolalar siyosati). Tashqi havola/xarid/sozlama oldidan `ParentalGateDialog`.
Til almashtirish: `LocalAppLocale` (App.kt) + `key(language)` har ekran ichida (AppNavHost.kt; NavHost key ostida emas). Tovush formati: mp3/m4a (iOS .ogg ni o'qimaydi).

## Toifalar, bepullik va ovoz (data/domain)
- `AnimalCategory` (domain): id, uz/ru/en nomi, emoji, `colorToken` (semantik nom) + `colorArgb`, `isFree`. Faqat FARM va PETS bepul; `Animal.isFree` toifadan olinadi.
- `AnimalRepository`: `all()`, `categories()`, `byCategory(cat|null)`, `countByCategory()`, `available(premium)`.
- Katalog: `AnimalCatalog` (toifa tartibida, ichida tovushi borlar oldin). `hasSound=false` hayvonlar ham katalogda (nom-only).
- Quiz: `GenerateQuizQuestion(repo)(premium, category|null, previousTargetId, random, kind=SOUND|NAME)`; `QuizIntent.SelectCategory/SelectKind`.
- Ovoz: `NameSpeaker` (`speakName`, `playNameThenSound`, `promptByVoice`, `stop`), manba ustuvorligi `files/names/<til>/<id>.mp3` -> `TtsEngine` (Android TextToSpeech, iOS AVSpeechSynthesizer) -> jim. Rejim: `AudioMode` (`AppSettings.audioMode`, standart NAME_ONLY). TTS tillari: uz-UZ, tr-TR, en-US, ru-RU (`TtsFallback`).
- Yozilishi kerak nom fayllari: `docs/NAME_AUDIO_TODO.md`.

## Uz imlosi qoidasi (yangi lotin alifbosi)
- `oʻ` va `gʻ` da apostrof o'rniga U+02BB (ʻ) ishlatiladi: Qoʻy, Oʻrdak, Toʻliq, Notoʻgʻri, Gʻoz, Oʻrmon. Oddiy `'` (U+0027) va `\'` ishlatilmaydi.
- Tutuq belgisi (a'zo, sa'y, ma'no, ta'lim) uchun U+02BC (ʼ).
- Amal qiladigan joylar: `values/strings.xml` (uz), `AnimalCatalog`/`AnimalCategory` uz nomlari, `androidApp` ilova nomi, testlar.
- Tanlangan shrift ʻ (U+02BB) va ʼ (U+02BC) glyphlarini chiqarishi shart; yangi shrift qo'shilganda tekshiring (yo'q bo'lsa tizim shriftiga tushadi).

## Emoji rasmlari
Emoji tizim shriftida emas, ilovaga qo'shilgan Noto Emoji PNG (128px) bilan chiziladi (`core/ui/EmojiImage.kt`, `EmojiCache`): Android va iOS'da bir xil. Fayllar: `shared/src/commonMain/composeResources/files/emoji/<hex>.png`.
- Yangi hayvon/emoji qo'shilganda `python3 tools/fetch_emoji.py` ni qayta ishga tushiring (kodda topilgan emoji'larni topib, yo'qlarini yuklaydi; `--check` faqat tekshiradi). Topilmagan emoji ro'yxatlanadi, UI'da tizim emojisiga tushadi.
- Litsenziya: `docs/CONTENT_LICENSES.md`.

## Tekshiruv
`./gradlew :shared:assemble :androidApp:assembleDebug :shared:testAndroidHostTest :shared:linkDebugFrameworkIosSimulatorArm64`

## Parental gate (vaqtincha o'chirilgan)

Home yulduzchasi, qulflangan toifa va Settings'dagi "To'liq versiya" endi paywall'ni to'g'ridan-to'g'ri ochadi:
`ParentalGateDialog` (`core/parental/ParentalGate.kt`, "Kattalar uchun" + matematik savol) chaqiruvlari
`HomeScreen` va `SettingsScreen`'dan olib tashlangan. Kod va `gate_*` satrlari (uz/ru/en) saqlangan, chunki
gate kodi ularga bog'liq.

**Reliz oldin xarid uchun qayta yoqish shart:** Google Families / Apple Kids siyosati xarid oldidan ota-ona
tasdig'ini talab qiladi. Qayta yoqish: `HomeScreen` (`RequestUnlock` va `onOpenPremium`) hamda `SettingsScreen`
(`SettingsEffect.OpenPaywall`) da `onOpenPaywall()` ni `ParentalGateDialog(onPassed = ...)` ichiga o'rang.
Kodda `TODO(reliz)` izohi bor.
