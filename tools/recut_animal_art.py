#!/usr/bin/env python3
"""Oq fonli xom rasmdan yaxshilangan cutout: chetdan flood-fill (gradient to'siqlari bilan),
keyin hayvon ichidagi hamma narsani saqlash (teshiklarsiz), yumshoq alpha, 384px, 256 rangli palitra.
Ishlatish: python3 tools/recut_animal_art.py RAW_DIR [--only id1,id2] [--out DIR]"""
import argparse, sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage as ndi

OUT = Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources/files/animal_art"
SIZE = 384

def _flood_bg(cand, safe):
    core = ndi.binary_erosion(cand, iterations=safe, border_value=1) if safe else cand
    lab, n = ndi.label(core)
    border = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    bg = np.isin(lab, list(border))
    return ndi.binary_dilation(bg, iterations=safe + 1) & cand if safe else bg

def mask_from_white(a, thr=248, grad_thr=6):
    # 1) fon: deyarli sof neytral oq (mo'yna iliq tusli yoki to'qroq), chetdan flood-fill
    ai = a.astype(int)
    mn = ai.min(axis=2); chroma = ai.max(axis=2) - mn
    pure = ndi.binary_opening((mn >= thr) & (chroma <= 3), iterations=1)
    bg = _flood_bg(pure, 0)
    # 2) yer soyasi: faqat hayvon pastki qismida, och/silliq/past kontrastli, fonga tutashgan
    fg0 = ~bg
    ys = np.where(fg0.any(axis=1))[0]
    top, bot = ys.min(), ys.max()
    band = np.zeros_like(bg); band[int(bot - 0.2 * (bot - top)):] = True
    g = ndi.gaussian_filter(ai.mean(axis=2), 1.5)
    gm = np.hypot(ndi.sobel(g, 0), ndi.sobel(g, 1)) / 8
    sh = band & (mn >= 200) & (chroma <= 14) & (gm < 2.0)
    sh = ndi.binary_opening(sh, iterations=1)
    lab, n = ndi.label(sh | bg)
    touch = set(np.unique(lab[bg])) - {0}
    soya = np.isin(lab, list(touch)) & sh
    bg = bg | soya
    fg = ~bg
    lab2, n2 = ndi.label(fg)
    if n2 > 1:
        sizes = ndi.sum(fg, lab2, range(1, n2 + 1))
        fg = np.isin(lab2, [i + 1 for i, s in enumerate(sizes) if s > fg.sum() * 0.002])
    return ndi.binary_fill_holes(fg)

def cutout(src, dest, thr=248, grad_thr=6):
    im = Image.open(src).convert("RGB"); a = np.asarray(im)
    fg = mask_from_white(a, thr, grad_thr)
    # kichik silliqlash: 1px erosion yo'q; yumshoq chet
    alpha = Image.fromarray((fg * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.2))
    alpha = np.asarray(alpha).astype(float)
    alpha = np.clip((alpha - 60) / 140 * 255, 0, 255)
    rgba = np.dstack([a, alpha.astype(np.uint8)]).astype(np.uint8)
    out = Image.fromarray(rgba)
    bbox = out.getchannel("A").point(lambda v: 255 if v > 8 else 0).getbbox()
    out = out.crop(bbox)
    s = (SIZE - 4) / max(out.size)
    pm = out.copy(); arr = np.asarray(pm).astype(float); arr[..., :3] *= arr[..., 3:] / 255
    pm = Image.fromarray(arr.astype(np.uint8))
    nw, nh = max(1, round(out.width * s)), max(1, round(out.height * s))
    pm = pm.resize((nw, nh), Image.LANCZOS)
    arr = np.asarray(pm).astype(float); al = arr[..., 3:]
    arr[..., :3] = np.where(al > 0, arr[..., :3] * 255 / np.maximum(al, 1), 0)
    out = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8))
    canvas = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0)); canvas.paste(out, ((SIZE-nw)//2, (SIZE-nh)//2))
    return canvas

def save_pal(img, dest):
    img.quantize(256, method=Image.FASTOCTREE, dither=Image.NONE).save(dest, optimize=True)

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("raw"); ap.add_argument("--only", default="")
    ap.add_argument("--out", default=str(OUT)); ap.add_argument("--thr", type=int, default=248)
    a = ap.parse_args()
    for f in sorted(Path(a.raw).glob("*.png")):
        if a.only and f.stem not in a.only.split(","): continue
        save_pal(cutout(f, None, a.thr), Path(a.out) / f.name); print("ok", f.stem, flush=True)

# --- Chroma-key (tekis rangli fonda yaratilgan rasmlar uchun) ---
def chroma_cutout(src, key=None, lo=18.0, hi=60.0):
    """Fon rangidan masofa bo'yicha yumshoq alpha + chetdagi rang sizishini (despill) tozalash."""
    a = np.asarray(Image.open(src).convert("RGB")).astype(float)
    if key is None:
        e = np.concatenate([a[:8].reshape(-1, 3), a[-8:].reshape(-1, 3), a[:, :8].reshape(-1, 3), a[:, -8:].reshape(-1, 3)])
        key = np.median(e, axis=0)
    # fon ranglari (tekis teal + model qo'shgan yengil yer/soya) hayvondan "teal-lik" bilan ajratiladi:
    # min(G,B) - R fonda katta (~50-70), neytral/iliq mo'ynada nol yoki manfiy
    teal = np.minimum(a[..., 1], a[..., 2]) - a[..., 0]
    ref = float(np.median(np.minimum(key[1], key[2]) - key[0]))
    alpha = np.clip(1 - (teal - 0.25 * ref) / (0.35 * ref), 0, 1)
    # hayvondan ajralgan fon "orollari" (oyoq orasi) ham shaffof, ichki teshiklar esa to'ldiriladi
    fg = alpha > 0.5
    lab, n = ndi.label(fg)
    if n > 1:
        sizes = ndi.sum(fg, lab, range(1, n + 1)); fg = np.isin(lab, [i + 1 for i, s in enumerate(sizes) if s > fg.sum() * 0.002])
    alpha = alpha * ndi.binary_dilation(fg, iterations=3)
    # despill: chet piksellardan fon rangi hissasini ayirish
    al = np.maximum(alpha, 1e-3)[..., None]
    rgb = np.where(alpha[..., None] < 1, (a - (1 - al) * key) / al, a)
    rgb = np.clip(rgb, 0, 255)
    out = Image.fromarray(np.dstack([rgb, alpha * 255]).astype(np.uint8))
    bbox = out.getchannel("A").point(lambda v: 255 if v > 8 else 0).getbbox()
    out = out.crop(bbox)
    s = (SIZE - 4) / max(out.size)
    arr = np.asarray(out).astype(float); arr[..., :3] *= arr[..., 3:] / 255
    pm = Image.fromarray(arr.astype(np.uint8)).resize((max(1, round(out.width * s)), max(1, round(out.height * s))), Image.LANCZOS)
    arr = np.asarray(pm).astype(float); al = arr[..., 3:]
    arr[..., :3] = np.where(al > 0, arr[..., :3] * 255 / np.maximum(al, 1), 0)
    out = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8))
    canvas = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0)); canvas.paste(out, ((SIZE - out.width) // 2, (SIZE - out.height) // 2))
    return canvas
