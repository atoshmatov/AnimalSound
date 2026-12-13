# Hayvon nomi ovozlari (yozib qo'yish uchun)

Ilova hayvon nomini shu tartibda eshittiradi:
1. `shared/src/commonMain/composeResources/files/names/<til>/<id>.mp3` (bo'lsa, shuni chaladi);
2. yo'q bo'lsa qurilma TTS (Android TextToSpeech / iOS AVSpeechSynthesizer, tezlik 0.8x). Qurilmada til yo'q bo'lsa jim.

Foydalanuvchi o'zi yozsa, fayl nomi aynan `<id>.mp3`, papka til kodi: `uz`, `ru`, `en`. Kod o'zgartirish shart emas
(fayl topilsa avtomatik ishlatiladi). Ayniqsa `uz` tilida ko'p qurilmalarda TTS yo'q, shuning uchun uz yozuvlari birinchi galda kerak.

## Format
- mono mp3, ~48 kbps, 32-44.1 kHz
- uzunligi 1-2 soniya, boshida va oxirida jimlik yo'q (kesib tashlang)
- bolalar uchun ravshan, sekin, iliq ohangda; bir xil ovoz va balandlik (loudnorm: `ffmpeg -i in.wav -ac 1 -af loudnorm=I=-18:TP=-2 -b:a 48k out.mp3`)

## Ro'yxat (ovoz qatoridagi matnni ayting)
Fayl: `files/names/uz/<id>.mp3`, `files/names/ru/<id>.mp3`, `files/names/en/<id>.mp3`. Tovushi borligi: [x] = hayvon tovushi bor.

| id | uz | ru | en | tovush |
|---|---|---|---|---|
| `cow` | Sigir | Корова | Cow | [ ] |
| `horse` | Ot | Лошадь | Horse | [x] |
| `sheep` | Qoʻy | Овца | Sheep | [x] |
| `pig` | Choʻchqa | Свинья | Pig | [x] |
| `goat` | Echki | Коза | Goat | [x] |
| `rooster` | Xoʻroz | Петух | Rooster | [x] |
| `chicken` | Tovuq | Курица | Hen | [x] |
| `duck` | Oʻrdak | Утка | Duck | [x] |
| `turkey` | Kurka | Индейка | Turkey | [ ] |
| `ox` | Buqa | Бык | Bull | [ ] |
| `llama` | Lama | Лама | Llama | [ ] |
| `chick` | Jujacha | Цыплёнок | Chick | [ ] |
| `cat` | Mushuk | Кошка | Cat | [x] |
| `dog` | It | Собака | Dog | [x] |
| `puppy` | Kuchuk | Щенок | Puppy | [ ] |
| `kitten` | Mushukcha | Котёнок | Kitten | [ ] |
| `rabbit` | Quyon | Кролик | Rabbit | [x] |
| `hamster` | Xomyak | Хомяк | Hamster | [ ] |
| `mouse` | Sichqon | Мышь | Mouse | [ ] |
| `rat` | Kalamush | Крыса | Rat | [ ] |
| `parrot` | Toʻti | Попугай | Parrot | [x] |
| `goldfish` | Oltin baliq | Золотая рыбка | Goldfish | [ ] |
| `turtle` | Toshbaqa | Черепаха | Turtle | [ ] |
| `poodle` | Pudel | Пудель | Poodle | [ ] |
| `bear` | Ayiq | Медведь | Bear | [x] |
| `wolf` | Boʻri | Волк | Wolf | [x] |
| `fox` | Tulki | Лиса | Fox | [ ] |
| `deer` | Kiyik | Олень | Deer | [x] |
| `hedgehog` | Tipratikan | Ёж | Hedgehog | [x] |
| `squirrel` | Olmaxon | Белка | Squirrel | [ ] |
| `raccoon` | Yenot | Енот | Raccoon | [ ] |
| `boar` | Yovvoyi choʻchqa | Кабан | Wild boar | [ ] |
| `badger` | Bursiq | Барсук | Badger | [ ] |
| `owl` | Boyqush | Сова | Owl | [x] |
| `bat` | Koʻrshapalak | Летучая мышь | Bat | [x] |
| `beaver` | Qunduz | Бобр | Beaver | [ ] |
| `otter` | Suvsar | Выдра | Otter | [ ] |
| `skunk` | Skuns | Скунс | Skunk | [ ] |
| `hare` | Quyon (yovvoyi) | Заяц | Hare | [ ] |
| `bison` | Bizon | Бизон | Bison | [x] |
| `panda` | Panda | Панда | Panda | [x] |
| `lion` | Sher | Лев | Lion | [x] |
| `elephant` | Fil | Слон | Elephant | [x] |
| `giraffe` | Jirafa | Жираф | Giraffe | [ ] |
| `zebra` | Zebra | Зебра | Zebra | [ ] |
| `hippo` | Begemot | Бегемот | Hippo | [x] |
| `rhino` | Karkidon | Носорог | Rhino | [x] |
| `leopard` | Qoplon | Леопард | Leopard | [ ] |
| `buffalo` | Bufalo | Буйвол | Buffalo | [ ] |
| `camel` | Tuya | Верблюд | Camel | [ ] |
| `dromedary` | Dromedar | Дромедар | Dromedary | [ ] |
| `sparrow` | Chumchuq | Воробей | Sparrow | [x] |
| `eagle` | Burgut | Орёл | Eagle | [x] |
| `swan` | Oqqush | Лебедь | Swan | [x] |
| `peacock` | Tovus | Павлин | Peacock | [x] |
| `flamingo` | Flamingo | Фламинго | Flamingo | [ ] |
| `dove` | Kaptar | Голубь | Dove | [x] |
| `dolphin` | Delfin | Дельфин | Dolphin | [x] |
| `whale` | Kit | Кит | Whale | [x] |
| `orca` | Kosatka | Косатка | Orca | [x] |
| `shark` | Akula | Акула | Shark | [ ] |
| `octopus` | Sakkizoyoq | Осьминог | Octopus | [ ] |
| `crab` | Qisqichbaqa | Краб | Crab | [ ] |
| `lobster` | Omar | Омар | Lobster | [ ] |
| `shrimp` | Krevetka | Креветка | Shrimp | [ ] |
| `squid` | Kalmar | Кальмар | Squid | [ ] |
| `fish` | Baliq | Рыба | Fish | [ ] |
| `pufferfish` | Shar baliq | Рыба-шар | Pufferfish | [ ] |
| `seal` | Tyulen | Тюлень | Seal | [ ] |
| `frog` | Qurbaqa | Лягушка | Frog | [x] |
| `bee` | Asalari | Пчела | Bee | [x] |
| `mosquito` | Chivin | Комар | Mosquito | [x] |
| `cricket` | Chirildoq | Сверчок | Cricket | [x] |
| `fly` | Pashsha | Муха | Fly | [ ] |
| `butterfly` | Kapalak | Бабочка | Butterfly | [ ] |
| `ladybug` | Xonqizi | Божья коровка | Ladybug | [ ] |
| `ant` | Chumoli | Муравей | Ant | [ ] |
| `beetle` | Qoʻngʻiz | Жук | Beetle | [ ] |
| `cockroach` | Tarakan | Таракан | Cockroach | [ ] |
| `spider` | Oʻrgimchak | Паук | Spider | [ ] |
| `caterpillar` | Qurt | Гусеница | Caterpillar | [ ] |
| `snail` | Shilliqqurt | Улитка | Snail | [ ] |
| `scorpion` | Chayon | Скорпион | Scorpion | [ ] |
| `crocodile` | Timsoh | Крокодил | Crocodile | [ ] |
| `snake` | Ilon | Змея | Snake | [x] |
| `lizard` | Kaltakesak | Ящерица | Lizard | [x] |
| `penguin` | Pingvin | Пингвин | Penguin | [x] |
| `polarbear` | Oq ayiq | Белый медведь | Polar bear | [ ] |
| `monkey` | Maymun | Обезьяна | Monkey | [x] |
| `gorilla` | Gorilla | Горилла | Gorilla | [x] |
| `chimpanzee` | Shimpanze | Шимпанзе | Chimpanzee | [ ] |
| `orangutan` | Orangutan | Орангутан | Orangutan | [ ] |
| `sloth` | Dangasa hayvon | Ленивец | Sloth | [ ] |
| `tiger` | Yoʻlbars | Тигр | Tiger | [x] |
| `koala` | Koala | Коала | Koala | [ ] |
| `kangaroo` | Kenguru | Кенгуру | Kangaroo | [ ] |
| `ram` | Qoʻchqor | Баран | Ram | [ ] |
| `mammoth` | Mamont | Мамонт | Mammoth | [ ] |
| `worm` | Chuvalchang | Червь | Worm | [ ] |
| `trex` | Tiranozavr | Тираннозавр | T-Rex | [ ] |
| `sauropod` | Zavropod | Завропод | Sauropod | [ ] |
| `dodo` | Dodo | Додо | Dodo | [ ] |
| `donkey` | Eshak | Осёл | Donkey | [x] |
| `goose` | Gʻoz | Гусь | Goose | [x] |
| `moose` | Los | Лось | Moose | [x] |
| `raven` | Qargʻa | Ворон | Raven | [x] |
| `jellyfish` | Meduza | Медуза | Jellyfish | [ ] |
| `coral` | Marjon | Коралл | Coral | [ ] |

Jami: 108 hayvon x 3 til = 324 fayl.
