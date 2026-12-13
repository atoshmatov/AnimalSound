# Rasm (illustratsiya) kutayotgan hayvonlar

Katalogda har hayvonning o'z NOYOB emojisi bo'lishi shart (bola boshqa hayvonni bir xil rasmda ko'rib noto'g'ri o'rganmasin).
Quyidagi hayvonlar emojisi boshqa hayvon bilan takrorlangani uchun vaqtincha katalogdan olingan. Haqiqiy illustratsiya (`composeResources/drawable/animal_<id>`) kelgach
`feature/animals/data/AnimalCatalog.kt` (`raw` ro'yxati) ga qaytariladi; tovush fayli bo'lsa `docs/parked_sounds/<id>.mp3` ni `files/animals/` ga ko'chirib `idsWithSound` ga qo'shing.

Emoji boshqa hayvon bilan to'qnashgani uchun: `id`, emoji (to'qnashgan), uz / ru / en, toifa, saqlangan tovush.

| id | emoji | uz | ru | en | toifa | tovush |
|---|---|---|---|---|---|---|
| `guineapig` | 🐹 | Dengiz choʻchqasi | Морская свинка | Guinea pig | PETS | docs/parked_sounds/guineapig.mp3 |
| `budgie` | 🦜 | Kichik toʻti | Волнистый попугайчик | Budgie | PETS | docs/parked_sounds/budgie.mp3 |
| `canary` | 🐤 | Kanareyka | Канарейка | Canary | PETS | - |
| `elk` | 🦌 | Bugʻu | Лось | Elk | FOREST | docs/parked_sounds/elk.mp3 |
| `cheetah` | 🐆 | Gepard | Гепард | Cheetah | SAVANNA | - |
| `hawk` | 🦅 | Qarchigʻa | Ястреб | Hawk | BIRDS | docs/parked_sounds/hawk.mp3 |
| `nightingale` | 🐦 | Bulbul | Соловей | Nightingale | BIRDS | docs/parked_sounds/nightingale.mp3 |
| `woodpecker` | 🐦 | Duradgor qush | Дятел | Woodpecker | BIRDS | docs/parked_sounds/woodpecker.mp3 |
| `seagull` | 🐦 | Chayka | Чайка | Seagull | BIRDS | docs/parked_sounds/seagull.mp3 |
| `raven` | 🐦 | Qargʻa | Ворона | Raven | BIRDS | docs/parked_sounds/raven.mp3 |
| `cockatoo` | 🦜 | Kakadu | Какаду | Cockatoo | BIRDS | parrot.mp3 sifatida ishlatilgan |
| `kookaburra` | 🐦 | Kukabarra | Кукабарра | Kookaburra | BIRDS | docs/parked_sounds/kookaburra.mp3 |
| `robin` | 🐦 | Robin | Малиновка | Robin | BIRDS | docs/parked_sounds/robin.mp3 |
| `heron` | 🐦 | Qoqigʻ | Цапля | Heron | BIRDS | docs/parked_sounds/heron.mp3 |
| `pelican` | 🐦 | Pelikan | Пеликан | Pelican | BIRDS | docs/parked_sounds/pelican.mp3 |
| `crane` | 🐦 | Turna | Журавль | Crane | BIRDS | docs/parked_sounds/crane.mp3 |
| `pheasant` | 🐦 | Qirgʻovul | Фазан | Pheasant | BIRDS | docs/parked_sounds/pheasant.mp3 |
| `cuckoo` | 🐦 | Kakku | Кукушка | Cuckoo | BIRDS | - |
| `stork` | 🐦 | Laylak | Аист | Stork | BIRDS | - |
| `tropicalfish` | 🐠 | Tropik baliq | Тропическая рыба | Tropical fish | WATER | - |
| `toad` | 🐸 | Jaba | Жаба | Toad | WATER | docs/parked_sounds/toad.mp3 |
| `grasshopper` | 🦗 | Chigirtka | Кузнечик | Grasshopper | INSECTS | docs/parked_sounds/grasshopper.mp3 |
| `cicada` | 🦗 | Zarillama | Цикада | Cicada | INSECTS | docs/parked_sounds/cicada.mp3 |
| `alligator` | 🐊 | Alligator | Аллигатор | Alligator | REPTILES | docs/parked_sounds/alligator.mp3 |
| `cobra` | 🐍 | Kobra | Кобра | Cobra | REPTILES | - |
| `tortoise` | 🐢 | Quruqlik toshbaqasi | Сухопутная черепаха | Tortoise | REPTILES | - |
| `gecko` | 🦎 | Gekkon | Геккон | Gecko | REPTILES | lizard.mp3 sifatida ishlatilgan |
| `chameleon` | 🦎 | Xameleon | Хамелеон | Chameleon | REPTILES | - |
| `iguana` | 🦎 | Iguana | Игуана | Iguana | REPTILES | - |
| `walrus` | 🦭 | Morj | Морж | Walrus | POLAR | docs/parked_sounds/walrus.mp3 |
| `reindeer` | 🦌 | Shimol bugʻusi | Северный олень | Reindeer | POLAR | - |
| `arcticfox` | 🦊 | Qutb tulkisi | Песец | Arctic fox | POLAR | - |
| `husky` | 🐕 | Xaski | Хаски | Husky | POLAR | - |
| `snowyowl` | 🦉 | Oq boyqush | Белая сова | Snowy owl | POLAR | - |
| `beluga` | 🐋 | Belukha | Белуха | Beluga | POLAR | docs/parked_sounds/beluga.mp3 |
| `puffin` | 🐧 | Puffin | Тупик | Puffin | POLAR | - |
| `jaguar` | 🐆 | Yaguar | Ягуар | Jaguar | TROPICAL | - |
| `macaw` | 🦜 | Ara toʻtisi | Ара | Macaw | TROPICAL | - |
| `lemur` | 🐒 | Lemur | Лемур | Lemur | TROPICAL | - |

Jami olingan: 39.
