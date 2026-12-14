#!/usr/bin/env python3
"""Compose stylized Google Play phone screenshots (1080x1920, English).

Usage: python3 tools/make_store_shots.py <raw_dir> [out_dir]
  raw_dir  folder with raw 1080x1920 emulator captures:
           home, savanna, lion, quiz_q, quiz_ok, penguin, settings (.png)
  out_dir  default: store/android/phone_styled/en
No API keys / network. Needs Pillow.
"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "shared/src/commonMain/composeResources"
BG = RES / "files/bg"
ART = RES / "files/animal_art"
FONT = RES / "font/nunito_black.ttf"
FONT_B = RES / "font/nunito_extrabold.ttf"

W, H = 1080, 1920
PH_W = 760                       # phone body width
BEZEL = 18
SCR_W = PH_W - 2 * BEZEL
SCR_H = round(SCR_W * 16 / 9)
PH_H = SCR_H + 2 * BEZEL
PH_X = (W - PH_W) // 2
PH_Y = 540

# name, title, bg, accent(plate), accent_dark, (left animal, right animal)
SLIDES = [
    ("home", "Tap an animal,\nhear its sound", "screen_meadow", (124, 92, 224), (84, 56, 170), ("pig", "goat")),
    ("savanna", "108 animals\nin 10 groups", "stage_savanna", (34, 150, 190), (16, 100, 140), ("elephant", "giraffe")),
    ("lion", "Names spoken aloud", "stage_tropical", (38, 170, 120), (20, 120, 80), ("monkey", "panda")),
    ("quiz_q", "Guess the sound!", "screen_night", (236, 90, 150), (170, 50, 100), ("cat", "dog")),
    ("quiz_ok", "Earn stars for\nright answers", "screen_party", (250, 170, 20), (196, 118, 0), ("cow", "duck")),
    ("penguin", "Free. No ads.\nWorks offline.", "stage_polar", (56, 140, 236), (30, 96, 184), ("polarbear", "seal")),
    ("settings", "Choose your language", "screen_calm", (30, 176, 176), (14, 122, 130), ("koala", "parrot")),
]


def font(size, path=FONT):
    return ImageFont.truetype(str(path), size)


def cover(img, w, h):
    s = max(w / img.width, h / img.height)
    img = img.resize((round(img.width * s), round(img.height * s)), Image.LANCZOS)
    x, y = (img.width - w) // 2, (img.height - h) // 2
    return img.crop((x, y, x + w, y + h))


def make_bg(name, accent):
    bg = Image.open(BG / f"{name}.webp").convert("RGB")
    bg = cover(bg, W, H).filter(ImageFilter.GaussianBlur(2.2))
    # saturate a little + tint toward accent at the top for title contrast
    from PIL import ImageEnhance
    bg = ImageEnhance.Color(bg).enhance(1.25)
    tint = Image.new("RGB", (W, H), accent)
    mask = Image.linear_gradient("L").resize((W, H)).transpose(Image.FLIP_TOP_BOTTOM)
    mask = mask.point(lambda v: int(v * 0.55) if v > 90 else int(v * 0.55))
    bg = Image.composite(tint, bg, mask.point(lambda v: min(150, v)))
    # vignette
    vig = Image.radial_gradient("L").resize((W, H))
    dark = Image.new("RGB", (W, H), (20, 10, 40))
    bg = Image.composite(dark, bg, vig.point(lambda v: int(max(0, v - 150) * 0.9)))
    return bg


def fix_status_bar(shot, dark):
    """Remove stray notification glyph; redraw a clean white status bar on dark screens."""
    shot = shot.convert("RGB")
    if not dark:
        try:  # inpaint the shield glyph
            import cv2
            import numpy as np
            arr = np.array(shot)
            mask = np.zeros(arr.shape[:2], np.uint8)
            mask[50:90, 108:144] = 255
            arr = cv2.inpaint(arr, mask, 5, cv2.INPAINT_TELEA)
            return Image.fromarray(arr)
        except ImportError:
            patch = shot.crop((150, 44, 190, 92))
            shot.paste(patch, (106, 44))
        return shot
    strip = shot.crop((0, 100, W, 150)).resize((W, 1), Image.BOX)
    strip = strip.resize((W, 98), Image.NEAREST).filter(ImageFilter.GaussianBlur(30))
    shot.paste(strip, (0, 0))
    d = ImageDraw.Draw(shot)
    f = font(34, FONT_B)
    d.text((44, 68), "9:41", font=f, fill="white", anchor="lm")
    # wifi
    cx, cy = 926, 78
    for r in (30, 20, 10):
        d.pieslice((cx - r, cy - r, cx + r, cy + r), 225, 315, fill="white")
        d.pieslice((cx - r + 6, cy - r + 6, cx + r - 6, cy + r - 6), 225, 315, fill=tuple(strip.getpixel((cx, 40))))
    # battery
    d.rounded_rectangle((956, 54, 1004, 80), 9, fill="white")
    return shot


def phone(shot):
    body = Image.new("RGBA", (PH_W, PH_H), (0, 0, 0, 0))
    d = ImageDraw.Draw(body)
    d.rounded_rectangle((0, 0, PH_W - 1, PH_H - 1), 96, fill=(22, 22, 28, 255))
    d.rounded_rectangle((2, 2, PH_W - 3, PH_H - 3), 94, outline=(92, 92, 108, 255), width=3)
    scr = shot.resize((SCR_W, SCR_H), Image.LANCZOS).convert("RGBA")
    m = Image.new("L", (SCR_W, SCR_H), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, SCR_W - 1, SCR_H - 1), 80, fill=255)
    body.paste(scr, (BEZEL, BEZEL), m)
    d = ImageDraw.Draw(body)
    d.ellipse((PH_W // 2 - 11, BEZEL + 22, PH_W // 2 + 11, BEZEL + 44), fill=(12, 12, 16, 255))
    # side buttons
    d.rounded_rectangle((PH_W - 4, 300, PH_W + 2, 420), 3, fill=(70, 70, 84, 255))
    d.rounded_rectangle((PH_W - 4, 460, PH_W + 2, 560), 3, fill=(70, 70, 84, 255))
    return body


def shadowed(img, offset=(0, 26), blur=34, alpha=130):
    pad = blur * 3
    out = Image.new("RGBA", (img.width + 2 * pad, img.height + 2 * pad), (0, 0, 0, 0))
    sh = Image.new("RGBA", img.size, (0, 0, 0, alpha))
    sh.putalpha(ImageChops.multiply(img.getchannel("A"), Image.new("L", img.size, alpha)))
    sh_full = Image.new("RGBA", out.size, (0, 0, 0, 0))
    sh_full.paste((20, 8, 40, 255), (pad + offset[0], pad + offset[1]), sh.getchannel("A"))
    sh_full = sh_full.filter(ImageFilter.GaussianBlur(blur))
    out = Image.alpha_composite(out, sh_full)
    out.alpha_composite(img, (pad, pad))
    return out, pad


def animal(name, size):
    a = Image.open(ART / f"{name}.png").convert("RGBA")
    a = a.crop(a.getchannel("A").getbbox())
    s = size / max(a.size)
    return a.resize((round(a.width * s), round(a.height * s)), Image.LANCZOS)


def title_plate(canvas, text, accent, dark):
    lines = text.split("\n")
    size = 104 if len(lines) == 2 else 104
    f = font(size)
    while max(f.getlength(l) for l in lines) > 780:
        size -= 4
        f = font(size)
    lh = int(size * 1.08)
    tw = max(f.getlength(l) for l in lines)
    pw, ph = int(tw + 110), int(lh * len(lines) + 70)
    px, py = (W - pw) // 2, 60 + (270 - ph) // 2 + 20
    plate = Image.new("RGBA", (pw, ph + 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(plate)
    r = 64
    d.rounded_rectangle((0, 16, pw, ph + 16), r, fill=dark)            # clay edge
    d.rounded_rectangle((0, 0, pw, ph), r, fill=accent)               # face
    hl = Image.new("RGBA", (pw, ph), (0, 0, 0, 0))
    ImageDraw.Draw(hl).rounded_rectangle((18, 12, pw - 18, ph // 2), r - 14, fill=(255, 255, 255, 30))
    plate.alpha_composite(hl)
    d = ImageDraw.Draw(plate)
    d.rounded_rectangle((3, 3, pw - 3, ph - 3), r - 3, outline=(255, 255, 255, 90), width=4)
    plated, pad = shadowed(plate, (0, 14), 18, 120)
    canvas.alpha_composite(plated, (px - pad, py - pad))
    # text with soft shadow
    ty = py + 35 + lh // 2 - 4
    for i, l in enumerate(lines):
        cy = ty + i * lh
        sh = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        ImageDraw.Draw(sh).text((W // 2, cy + 7), l, font=f, fill=(0, 0, 0, 90), anchor="mm")
        canvas.alpha_composite(sh.filter(ImageFilter.GaussianBlur(5)))
        ImageDraw.Draw(canvas).text((W // 2, cy), l, font=f, fill="white", anchor="mm")


def build(raw, key, title, bgname, accent, dark, animals, out):
    canvas = make_bg(bgname, accent).convert("RGBA")
    title_plate(canvas, title, accent, dark)

    # animals peeking over the top edge of the phone
    left, right = animals
    asz = 300
    hide = 135
    for nm, cx in ((left, PH_X + 200), (right, PH_X + PH_W - 200)):
        a = animal(nm, asz)
        sa, pad = shadowed(a, (0, 14), 14, 100)
        canvas.alpha_composite(sa, (cx - a.width // 2 - pad, PH_Y + hide - a.height - pad))

    shot = fix_status_bar(Image.open(raw / f"{key}.png"), key.startswith("quiz"))
    ph, pad = shadowed(phone(shot), (0, 30), 36, 150)
    canvas.alpha_composite(ph, (PH_X - pad, PH_Y - pad))
    canvas.convert("RGB").save(out, optimize=True)


def main():
    raw = Path(sys.argv[1])
    out_dir = Path(sys.argv[2]) if len(sys.argv) > 2 else ROOT / "store/android/phone_styled/en"
    out_dir.mkdir(parents=True, exist_ok=True)
    for i, (key, title, bg, acc, dark, an) in enumerate(SLIDES, 1):
        build(raw, key, title, bg, acc, dark, an, out_dir / f"{i:02d}.png")
        print("wrote", out_dir / f"{i:02d}.png")


if __name__ == "__main__":
    main()
