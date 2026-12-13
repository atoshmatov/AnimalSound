#!/usr/bin/env python3
"""Ilovadagi barcha emoji'larni Google Noto Emoji (Apache 2.0) PNG 128px sifatida yuklaydi.

Manba: shared/src/commonMain/kotlin dagi barcha .kt fayllarning qo'shtirnoqli stringlari (hayvonlar,
toifalar, splash, paywall...). Natija: shared/src/commonMain/composeResources/files/emoji/<hex>.png
(<hex> = codepointlar kichik harfda, '_' bilan; FE0F tashlanadi). Mavjud fayl qayta yuklanmaydi.

HD (png/512, files/emoji_hd/) faqat hayvon emojilari uchun (feature/animals/data/ dagi stringlar): katta hayvon ekrani uchun.

Ishga tushirish:  python3 tools/fetch_emoji.py [--size 128|512|all] [--check]   (default: all)
"""
import re
import sys
import urllib.request
import urllib.error
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "shared/src/commonMain/kotlin"
RES = ROOT / "shared/src/commonMain/composeResources/files"
ANIMAL_SRC = SRC / "uz/kidsbase/animalsound/feature/animals/data"
# png/128 papkasi faqat eski teglarda bor (main'dan olib tashlangan).
NOTO_TAG = "v2.051"
BASE = "https://raw.githubusercontent.com/googlefonts/noto-emoji/" + NOTO_TAG + "/png/{size}/emoji_u{name}.png"

# Bayroqlar (1F1E6-1F1FF) chiqarib tashlangan: ular FlagIcon bilan chizilgan.
ELEM = r"(?:[\U0001F000-\U0001F1E5\U0001F200-\U0001FAFF][\U0001F3FB-\U0001F3FF]?\uFE0F?|[\u2190-\u2BFF]\uFE0F|\u2B1B)"
EMOJI = re.compile(ELEM + r"(?:\u200D" + ELEM + r")*")
STRING = re.compile(r'"((?:[^"\\\n]|\\.)*)"')


def find_emojis(root=SRC):
    found = set()
    for f in root.rglob("*.kt"):
        for lit in STRING.findall(f.read_text(encoding="utf-8")):
            for m in EMOJI.finditer(lit):
                found.add(m.group(0))
    return found


def file_name(emoji):
    return "_".join(f"{ord(c):x}" for c in emoji if ord(c) != 0xFE0F)


def sync(label, size, out, emojis, check):
    out.mkdir(parents=True, exist_ok=True)
    names = {file_name(e): e for e in sorted(emojis)}
    got, skipped, missing = 0, 0, []
    for name, e in sorted(names.items()):
        dest = out / f"{name}.png"
        if dest.exists():
            skipped += 1
            continue
        if check:
            missing.append((name, e))
            continue
        try:
            with urllib.request.urlopen(BASE.format(size=size, name=name), timeout=30) as r:
                dest.write_bytes(r.read())
            got += 1
        except (urllib.error.URLError, OSError):
            missing.append((name, e))
    print(f"[{label}] topildi: {len(names)} | yuklandi: {got} | mavjud: {skipped} | yo'q: {len(missing)}")
    for name, e in missing:
        print(f"  YO'Q: {e} ({name})")
    return bool(missing)


def main():
    check = "--check" in sys.argv
    size = sys.argv[sys.argv.index("--size") + 1] if "--size" in sys.argv else "all"
    failed = False
    if size in ("128", "all"):
        failed |= sync("128", 128, RES / "emoji", find_emojis(), check)
    if size in ("512", "all"):
        failed |= sync("512 HD", 512, RES / "emoji_hd", find_emojis(ANIMAL_SRC), check)
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
