#!/usr/bin/env python3
"""Hayvon rasmlarini agy (Antigravity) bilan yaratadi: yumshoq 3D plastilin uslubi (idempotent).
Xom: /tmp-like src papka (--src), tayyor: shared/.../composeResources/files/animal_art/<id>.png (512px, shaffof fon).
Ishlatish: python3 tools/gen_animal_art.py [--workers 4] [--only id1,id2]"""
import argparse, subprocess, sys, time, concurrent.futures as cf
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from gen_names import load_rows, ROOT
from PIL import Image
import numpy as np
from collections import deque

OUT = ROOT / "shared/src/commonMain/composeResources/files/animal_art"
STYLE = ("a cute friendly {en} for a children's app, soft 3D clay (plasticine) style, big glossy eyes, "
         "rosy cheeks, full body, centered, plain pure white background, no text, no shadow on the ground, square 1024x1024")

def cutout(src, dest):
    im = Image.open(src).convert("RGB"); a = np.asarray(im).astype(int)
    h, w, _ = a.shape
    bg = (a.min(axis=2) > 235)  # near-white
    seen = np.zeros((h, w), bool); q = deque()
    for x in range(w):
        for y in (0, h - 1):
            if bg[y, x]: seen[y, x] = True; q.append((y, x))
    for y in range(h):
        for x in (0, w - 1):
            if bg[y, x] and not seen[y, x]: seen[y, x] = True; q.append((y, x))
    while q:
        y, x = q.popleft()
        for dy, dx in ((1,0),(-1,0),(0,1),(0,-1)):
            ny, nx = y+dy, x+dx
            if 0 <= ny < h and 0 <= nx < w and bg[ny, nx] and not seen[ny, nx]:
                seen[ny, nx] = True; q.append((ny, nx))
    alpha = np.where(seen, 0, 255).astype(np.uint8)
    out = Image.fromarray(np.dstack([a.astype(np.uint8), alpha]), "RGBA")
    bbox = out.getchannel("A").point(lambda v: 255 if v > 8 else 0).getbbox()
    if bbox: out = out.crop(bbox)
    s = 480 / max(out.size); out = out.resize((max(1, round(out.width*s)), max(1, round(out.height*s))), Image.LANCZOS)
    canvas = Image.new("RGBA", (512, 512), (0, 0, 0, 0)); canvas.paste(out, ((512-out.width)//2, (512-out.height)//2), out)
    dest.parent.mkdir(parents=True, exist_ok=True); canvas.save(dest, optimize=True)

def one(src_dir, id_, en):
    dest = OUT / f"{id_}.png"
    if dest.exists(): return id_, "bor"
    raw = src_dir / f"{id_}.png"
    for t in range(10):
        if t: time.sleep(min(60 * t, 300))
        if not raw.exists():
            p = f"Generate an image with your image generation tool: {STYLE.format(en=en)}. Save as PNG at {raw} and reply with the path only."
            subprocess.run(["agy", "-p", p, "--add-dir", str(src_dir)], capture_output=True, timeout=600)
        if raw.exists(): cutout(raw, dest); return id_, "ok"
    return id_, "XATO"

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("--workers", type=int, default=4)
    ap.add_argument("--only", default=""); ap.add_argument("--src", default="/tmp/animal_art_src")
    a = ap.parse_args(); src = Path(a.src); src.mkdir(parents=True, exist_ok=True)
    rows = [(i, en) for i, uz, ru, en in load_rows() if not a.only or i in a.only.split(",")]
    with cf.ThreadPoolExecutor(a.workers) as ex:
        for f in cf.as_completed([ex.submit(one, src, i, en) for i, en in rows]):
            print(*f.result(), flush=True)
