# Graph Report - AnimalSound  (2026-12-13)

## Corpus Check
- 87 files · ~158,517 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 11, .properties 3, .ttf 3)

## Summary
- 998 nodes · 2505 edges · 57 communities (35 shown, 22 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 92 edges (avg confidence: 0.89)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- AppSettings
- SoundPlayer.android.kt
- Theme.kt
- QuizScreen.kt
- gen_names.py
- SettingsScreen.kt
- Components.kt
- ParentalGate.kt
- CoreLogicTest.kt
- AnimalCategory
- SoundPlayer.ios.kt
- Scenes.kt
- Test
- EmojiImage
- TopBar.kt
- AppNavHost.kt
- MviViewModel
- Clay.kt
- Controls.kt
- ContentView.swift
- KidsIcons.kt
- QuizKind
- BillingService
- AnimalViewModel
- SoundPlayer
- Animal
- ClaySurface
- Effects.kt
- SettingsViewModel
- KidsIcon
- Yetishmayotgan tovushlar
- Hayvon nomlari: o'qish ro'yxati (o'zbekcha)
- CatalogFilesTest.kt
- TtsEngine.ios.kt
- FlagIcon.kt
- ParentalGateDialog
- HomeScreen
- StarIcon.kt
- PaywallViewModel
- AnimalSound: arxitektura va yangi ilovaga nusxalash yo'riqnomasi
- QuizViewModel
- QuizScreen
- LocalAppLocale.ios.kt
- SceneFloaters
- Kontent litsenziyalari
- ChunkySlider
- Hayvon nomi ovozlari (yozib qo'yish uchun)
- AnimalRoute
- ANIMAL_IMAGES_TODO.md
- README.md

## God Nodes (most connected - your core abstractions)
1. `AppSettings` - 40 edges
2. `Animal` - 40 edges
3. `AppLanguage` - 37 edges
4. `ClaySurface()` - 37 edges
5. `AnimalCategory` - 36 edges
6. `NameSpeaker` - 30 edges
7. `KidsIcon` - 25 edges
8. `SoundPlayer` - 24 edges
9. `EmojiImage()` - 21 edges
10. `QuizViewModel` - 21 edges

## Surprising Connections (you probably didn't know these)
- `Qoidalar` --references--> `ParentalGateDialog()`  [INFERRED]
  docs/ARCHITECTURE.md → shared/src/commonMain/kotlin/uz/kidsbase/animalsound/core/parental/ParentalGate.kt
- `Emoji rasmlari` --references--> `EmojiCache`  [INFERRED]
  docs/ARCHITECTURE.md → shared/src/commonMain/kotlin/uz/kidsbase/animalsound/core/ui/EmojiImage.kt
- `Dizayn tizimi (core/ui, boshqa ilovalarga qayta ishlatiladi)` --references--> `ClaySurface()`  [INFERRED]
  docs/ARCHITECTURE.md → shared/src/commonMain/kotlin/uz/kidsbase/animalsound/core/ui/Clay.kt
- `Dizayn tizimi (core/ui, boshqa ilovalarga qayta ishlatiladi)` --references--> `ChunkySlider()`  [INFERRED]
  docs/ARCHITECTURE.md → shared/src/commonMain/kotlin/uz/kidsbase/animalsound/core/ui/Controls.kt
- `Dizayn tizimi (core/ui, boshqa ilovalarga qayta ishlatiladi)` --references--> `KidsDialog()`  [INFERRED]
  docs/ARCHITECTURE.md → shared/src/commonMain/kotlin/uz/kidsbase/animalsound/core/ui/Controls.kt

## Import Cycles
- None detected.

## Communities (57 total, 22 thin omitted)

### Community 0 - "AppSettings"
Cohesion: 0.05
Nodes (20): Toifalar, bepullik va ovoz (data/domain), AudioMode, NAME_AND_SOUND, NAME_ONLY, SOUND_ONLY, NameSpeaker, TtsFallback, createTtsEngine() (+12 more)

### Community 1 - "SoundPlayer.android.kt"
Cohesion: 0.06
Nodes (9): AndroidSoundPlayer, createSoundPlayer(), Sample, AndroidTtsEngine, createTtsEngine(), onDone(), onError(), onStop() (+1 more)

### Community 2 - "Theme.kt"
Cohesion: 0.05
Nodes (12): AnimalSoundApp, AppAndroidPreview(), MainActivity, App(), LocalAppLocale, KidsDimens, kidsFontFamily(), KidsTheme() (+4 more)

### Community 3 - "QuizScreen.kt"
Cohesion: 0.07
Nodes (4): KidsScenes, AnimalArt(), cardColor(), scene()

### Community 4 - "gen_names.py"
Cohesion: 0.11
Nodes (14): file_name(), find_emojis(), main(), sync(), cutout(), one(), load_rows(), main() (+6 more)

### Community 7 - "Components.kt"
Cohesion: 0.16
Nodes (12): Dizayn tizimi (core/ui, boshqa ilovalarga qayta ishlatiladi), AutoSizeStickerText(), BigButton(), BigRoundButton(), ChunkyButton(), LockBadge(), pressScale(), saturation() (+4 more)

### Community 8 - "ParentalGate.kt"
Cohesion: 0.09
Nodes (5): clayCircleSize(), darken(), KidsColors, KidsShapes, Friend

### Community 9 - "CoreLogicTest.kt"
Cohesion: 0.14
Nodes (3): AnimalRepositoryImpl, CoreLogicTest, FakePlayer

### Community 10 - "AnimalCategory"
Cohesion: 0.10
Nodes (20): AnimalCategory, BIRDS, FARM, FOREST, INSECTS, PETS, POLAR, REPTILES (+12 more)

### Community 12 - "Scenes.kt"
Cohesion: 0.16
Nodes (11): drawCloud(), drawHill(), drawScene(), KidsScene, miniScene(), rememberSceneClock(), SceneBackground(), SceneGround (+3 more)

### Community 13 - "Test"
Cohesion: 0.16
Nodes (3): GenerateQuizQuestion, CatalogTest, QuizUniqueImageTest

### Community 14 - "EmojiImage"
Cohesion: 0.15
Nodes (8): codePointAtCompat(), EmojiCache, EmojiImage(), EmojiResult, Loading, Missing, Ready, EmojiCacheTest

### Community 15 - "TopBar.kt"
Cohesion: 0.13
Nodes (3): GlassIconButton(), KidsTopBar(), topBarContentPadding()

### Community 21 - "ContentView.swift"
Cohesion: 0.14
Nodes (8): ComposeView, ContentView, .body, iOSApp, .body, Shared, SwiftUI, UIKit

### Community 22 - "KidsIcons.kt"
Cohesion: 0.20
Nodes (5): drawKidsIcon(), heartPath(), KidsIconView(), starPath(), drawFloaters()

### Community 23 - "QuizKind"
Cohesion: 0.15
Nodes (12): QuizKind, NAME, SOUND, QuizQuestion, NextRound, Pick, QuizEffect, QuizIntent (+4 more)

### Community 24 - "BillingService"
Cohesion: 0.17
Nodes (9): createBillingService(), BillingService, createBillingService(), PurchaseResult, Cancelled, NotAvailable, Success, StubBillingService (+1 more)

### Community 25 - "AnimalViewModel"
Cohesion: 0.18
Nodes (10): AnimalEffect, AnimalIntent, AnimalState, Next, PlayName, PlaySound, Prev, Stop (+2 more)

### Community 27 - "Animal"
Cohesion: 0.21
Nodes (4): Uz imlosi qoidasi (yangi lotin alifbosi), AnimalCatalog, Animal, AnimalRepository

### Community 28 - "ClaySurface"
Cohesion: 0.29
Nodes (9): ClaySurface(), Row, HeroFriendsRow(), PaywallScreen(), AudioModeTile(), LanguageTile(), Section(), SettingsScreen() (+1 more)

### Community 29 - "Effects.kt"
Cohesion: 0.29
Nodes (8): drawParticle(), ParticleBurst(), ParticleStyle, Burst, Rain, rnd(), SoundRings(), AnimalStage()

### Community 31 - "SettingsViewModel"
Cohesion: 0.19
Nodes (9): OpenFullVersion, OpenPaywall, SetAudioMode, SetLanguage, SettingsEffect, SettingsIntent, SettingsState, SetVolume (+1 more)

### Community 32 - "KidsIcon"
Cohesion: 0.15
Nodes (13): KidsIcon, Back, Backspace, Check, Close, Gear, Heart, Lock (+5 more)

### Community 33 - "Yetishmayotgan tovushlar"
Cohesion: 0.17
Nodes (11): BIRDS (2), FARM (6), FOREST (9), INSECTS (11), PETS (8), POLAR (2), REPTILES (3), SAVANNA (6) (+3 more)

### Community 34 - "Hayvon nomlari: o'qish ro'yxati (o'zbekcha)"
Cohesion: 0.17
Nodes (11): Ferma (15 ta), Hasharotlar (14 ta), Hayvon nomlari: o'qish ro'yxati (o'zbekcha), Oʻrmon (18 ta), Qushlar (8 ta), Qutb hayvonlari (3 ta), Savanna (10 ta), Sudralib yuruvchilar (5 ta) (+3 more)

### Community 37 - "FlagIcon.kt"
Cohesion: 0.29
Nodes (4): drawRussia(), drawUnitedKingdom(), drawUzbekistan(), FlagIcon()

### Community 38 - "ParentalGateDialog"
Cohesion: 0.29
Nodes (5): GateChallenge, NumberPad(), PadDigit(), PadKey(), ParentalGateDialog()

### Community 39 - "HomeScreen"
Cohesion: 0.29
Nodes (6): CategoryChip(), CategoryChipRow(), lerpWhite(), AnimalCard(), HomeScreen(), HomeTopBar()

### Community 40 - "StarIcon.kt"
Cohesion: 0.44
Nodes (3): drawFancyStar(), roundedStarPath(), StarIcon()

### Community 41 - "PaywallViewModel"
Cohesion: 0.31
Nodes (7): PaywallEffect, PaywallIntent, PaywallState, Purchase, Restore, Unlocked, PaywallViewModel

### Community 42 - "AnimalSound: arxitektura va yangi ilovaga nusxalash yo'riqnomasi"
Cohesion: 0.25
Nodes (7): AnimalSound: arxitektura va yangi ilovaga nusxalash yo'riqnomasi, Emoji rasmlari, Oqim, Qoidalar, Tekshiruv, Tuzilma, Yangi ilova uchun nusxalash (checklist)

### Community 44 - "QuizScreen"
Cohesion: 0.39
Nodes (5): KindToggle(), NextButton(), OptionCard(), QuizScreen(), SoundButton()

### Community 46 - "SceneFloaters"
Cohesion: 0.29
Nodes (7): SceneFloaters, Bubbles, Fireflies, Leaves, Petals, Snowflakes, Sparkles

### Community 47 - "Kontent litsenziyalari"
Cohesion: 0.33
Nodes (5): Kontent litsenziyalari, Rasmlar, Saqlab qo'yilgan tovushlar (ilovaga kiritilmagan, docs/parked_sounds/), Shriftlar, Tovushlar (shared/src/commonMain/composeResources/files/animals)

### Community 49 - "Hayvon nomi ovozlari (yozib qo'yish uchun)"
Cohesion: 0.50
Nodes (3): Format, Hayvon nomi ovozlari (yozib qo'yish uchun), Ro'yxat (ovoz qatoridagi matnni ayting)

## Knowledge Gaps
- **61 isolated node(s):** `UIKit`, `Shared`, `NAME_AND_SOUND`, `NAME_ONLY`, `SOUND_ONLY` (+56 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 316 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **22 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Animal` connect `Animal` to `AppSettings`, `QuizScreen.kt`, `CoreLogicTest.kt`, `AnimalCategory`, `QuizScreen`, `AnimalScreen.kt`, `MviViewModel`, `QuizKind`, `AnimalViewModel`, `Effects.kt`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `ClaySurface()` (e.g. with `Dizayn tizimi (core/ui, boshqa ilovalarga qayta ishlatiladi)` and `BigRoundButton()`) actually correct?**
  _`ClaySurface()` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `UIKit`, `Shared`, `NAME_AND_SOUND` to the rest of the system?**
  _61 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AppSettings` be split into smaller, more focused modules?**
  _Cohesion score 0.05185779203421545 - nodes in this community are weakly interconnected._
- **Why does `AppLanguage` connect `AppSettings` to `HomeScreen.kt`, `FlagIcon.kt`, `HomeScreen`, `SettingsScreen.kt`, `CoreLogicTest.kt`, `AnimalCategory`, `Test`, `AppNavHost.kt`, `QuizKind`, `AnimalViewModel`, `ClaySurface`, `SettingsViewModel`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `AnimalCategory` (e.g. with `Toifalar, bepullik va ovoz (data/domain)` and `Uz imlosi qoidasi (yangi lotin alifbosi)`) actually correct?**
  _`AnimalCategory` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `SoundPlayer.android.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06259426847662142 - nodes in this community are weakly interconnected._