# Maxfiylik siyosatini joylashtirish

Fayl: `store/privacy/index.html` (bitta fayl, tashqi resurssiz, uz/ru/en til almashtirgichi).

## Avval to'ldiring
`index.html` ichida almashtiring (2 ta placeholder):
```bash
sed -i '' 's/a.toshmatov.dev@gmail.com/HAQIQIY_EMAIL/g; s/Alimardon Toshmatov/KidsStudio/g' store/privacy/index.html
```
Sana (2026-12-13) matn ichida; matn o'zgarsa yangilang. Ilovaga email qo'shilishidan oldin URL ishlashi shart.

## Variant A: GitHub Pages (eng oson, bepul)
```bash
mkdir -p /tmp/ks-privacy && cp store/privacy/index.html /tmp/ks-privacy/
cd /tmp/ks-privacy && git init -b main && git add . && git commit -m "privacy"
gh repo create kidsstudio-privacy --public --source=. --push
gh api -X POST repos/:owner/kidsstudio-privacy/pages -f "source[branch]=main" -f "source[path]=/"
```
URL: `https://<login>.github.io/kidsstudio-privacy/` (1–2 daqiqada ishga tushadi). Bir repoda bir nechta ilova uchun papka: `/animalsound/index.html`.

## Variant B: Google Sites
sites.google.com → Blank → "Embed" → "Embed code" tabida `index.html` ichidagi kodni qo'yish yoki matnni qo'lda nusxalash → Publish → URL. Play Console ochiq (public, login talab qilmaydigan) URL'ni qabul qiladi.

## Variant C: Firebase Hosting
```bash
npm i -g firebase-tools && firebase login
mkdir -p /tmp/ks-fb/public && cp store/privacy/index.html /tmp/ks-fb/public/
cd /tmp/ks-fb && firebase init hosting   # public dir: public, SPA: No
firebase deploy --only hosting
```
URL: `https://<project>.web.app/`. (Faqat hosting uchun; ilovaga Firebase SDK qo'shilmaydi.)

## Play Console'ga kiritish
Play Console → ilova → Policy and programs → **App content** → **Privacy policy** → URL kiriting → Save.
URL: HTTPS, ochiq, PDF emas, geo-cheklovsiz, ilova nomi/dasturchi nomi sahifada bo'lishi kerak (bor). Store listing'dagi "Privacy policy" maydoniga ham shu URL qo'yiladi.
