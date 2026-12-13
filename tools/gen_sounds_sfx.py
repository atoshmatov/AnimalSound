#!/usr/bin/env python3
"""Tovushi yo'q hayvonlar uchun ElevenLabs sound-effects bilan ~3s tovush yaratadi (idempotent).
Chiqish: files/animals/<id>.mp3. Kalit: ELEVENLABS_API_KEY (muhit). --only id1,id2 | --test"""
import argparse, os, re, sys, time, subprocess, tempfile, concurrent.futures as cf
from pathlib import Path
import requests
ROOT = Path(__file__).resolve().parent.parent
CAT = ROOT / "shared/src/commonMain/kotlin/uz/kidsbase/animalsound/feature/animals/data/AnimalCatalog.kt"
OUT = ROOT / "shared/src/commonMain/composeResources/files/animals"
FFMPEG = "/Users/macbookpro/.local/bin/ffmpeg"
src = CAT.read_text(encoding="utf-8")
rows = re.findall(r'Row\("([^"]+)",\s*"[^"]*",\s*"[^"]*",\s*"[^"]*",\s*"([^"]*)"', src)
def go(row, key):
    aid, en = row
    dest = OUT / f"{aid}.mp3"
    if dest.exists(): return aid, "bor"
    body = {"text": f"{en} animal making its characteristic sound, close-up, clean, no music, no background noise",
            "duration_seconds": 3, "prompt_influence": 0.6}
    for a in range(5):
        r = requests.post("https://api.elevenlabs.io/v1/sound-generation?output_format=mp3_44100_128",
                          headers={"xi-api-key": key}, json=body, timeout=90)
        if r.status_code == 200: break
        if r.status_code in (429, 500, 502, 503): time.sleep(2 ** a); continue
        return aid, f"HTTP {r.status_code}: {r.text[:120]}"
    else: return aid, "retry tugadi"
    with tempfile.NamedTemporaryFile(suffix=".mp3") as t:
        t.write(r.content); t.flush()
        subprocess.run([FFMPEG, "-y", "-loglevel", "error", "-i", t.name, "-ac", "1", "-b:a", "96k", str(dest)], check=True)
    return aid, "ok"
ap = argparse.ArgumentParser(); ap.add_argument("--only"); ap.add_argument("--test", action="store_true"); a = ap.parse_args()
key = os.environ["ELEVENLABS_API_KEY"]
have = {p.stem for p in OUT.glob("*.mp3")}
todo = [r for r in rows if r[0] not in have]
if a.only: todo = [r for r in rows if r[0] in a.only.split(",")]
if a.test: todo = todo[:2]
print(len(todo), "ta yaratiladi")
with cf.ThreadPoolExecutor(4) as ex:
    for aid, st in ex.map(lambda r: go(r, key), todo): print(aid, st, flush=True)
