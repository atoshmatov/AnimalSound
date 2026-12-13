#!/usr/bin/env python3
"""Hayvon nomlari ovozini ElevenLabs bilan yaratadi.

Chiqish: shared/src/commonMain/composeResources/files/names/<til>/<id>.mp3
Kalit faqat ELEVENLABS_API_KEY muhit o'zgaruvchisidan o'qiladi.

Misol:
  python3 tools/gen_names.py --test                 # 4 ta uz nom, scratch'ga
  python3 tools/gen_names.py --langs uz,ru,en       # hammasi (idempotent)
"""
import argparse, os, re, subprocess, sys, time, tempfile, concurrent.futures as cf
from pathlib import Path
import requests

ROOT = Path(__file__).resolve().parent.parent
CATALOG = ROOT / "shared/src/commonMain/kotlin/uz/kidsbase/animalsound/feature/animals/data/AnimalCatalog.kt"
OUT = ROOT / "shared/src/commonMain/composeResources/files/names"
FFMPEG = "/Users/macbookpro/.local/bin/ffmpeg"

MODEL = os.environ.get("EL_MODEL", "eleven_v3")
VOICES = {  # til -> voice_id (hisobda ishlaydigan ovozlar)
    "uz": os.environ.get("EL_VOICE_UZ", "EXAVITQu4vr4xnSDxMaL"),
    "ru": os.environ.get("EL_VOICE_RU", "EXAVITQu4vr4xnSDxMaL"),
    "en": os.environ.get("EL_VOICE_EN", "EXAVITQu4vr4xnSDxMaL"),
}
LANG_CODE = {"uz": "uz", "ru": "ru", "en": "en"}

ROW = re.compile(r'Row\("([^"]+)",\s*"[^"]*",\s*"([^"]*)",\s*"([^"]*)",\s*"([^"]*)"')


def load_rows():
    return [m.groups() for m in ROW.finditer(CATALOG.read_text(encoding="utf-8"))]


def norm_uz(s, mode="ascii"):
    if mode == "raw":
        return s
    return s.replace("ʻ", "'").replace("ʼ", "'").replace("‘", "'").replace("’", "'")


def tts(text, lang, voice, model=MODEL, key=None, speed=0.9):
    url = f"https://api.elevenlabs.io/v1/text-to-speech/{voice}?output_format=mp3_44100_128"
    body = {"text": text, "model_id": model,
            "voice_settings": {"stability": 0.5, "similarity_boost": 0.75, "speed": speed}}
    if model != "eleven_v3":
        body["language_code"] = LANG_CODE[lang]
    for attempt in range(6):
        r = requests.post(url, headers={"xi-api-key": key, "content-type": "application/json"},
                          json=body, timeout=60)
        if r.status_code == 200:
            return r.content
        if r.status_code in (429, 500, 502, 503):
            time.sleep(2 ** attempt)
            continue
        raise RuntimeError(f"HTTP {r.status_code}: {r.text[:200]}")
    raise RuntimeError("retry tugadi")


def post(raw, dest):
    dest.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix=".mp3", delete=False) as f:
        f.write(raw)
        tmp = f.name
    try:
        af = ("silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.05,"
              "areverse,silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.05,areverse,"
              "loudnorm=I=-18:TP=-2:LRA=7,apad=pad_dur=0.05")
        subprocess.run([FFMPEG, "-y", "-loglevel", "error", "-i", tmp, "-af", af, "-ac", "1",
                        "-ar", "44100", "-b:a", os.environ.get("EL_BITRATE", "64k"), str(dest)], check=True)
    finally:
        os.unlink(tmp)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--test", action="store_true")
    ap.add_argument("--langs", default="uz,ru,en")
    ap.add_argument("--uzmode", default="ascii", choices=["ascii", "raw"])
    ap.add_argument("--outdir", default=None)
    ap.add_argument("--workers", type=int, default=2)
    a = ap.parse_args()
    key = os.environ["ELEVENLABS_API_KEY"]
    rows = load_rows()
    print(f"{len(rows)} hayvon", file=sys.stderr)
    jobs = []
    if a.test:
        out = Path(a.outdir or "/private/tmp/claude-501/s/255193060783/scratchpad/test")
        for i, t in enumerate(["Oʻrdak", "Boʻri", "Qargʻa", "Dengiz choʻchqasi"]):
            jobs.append(("uz", f"t{i}_{a.uzmode}", norm_uz(t, a.uzmode), out / f"{i}_{a.uzmode}.mp3"))
    else:
        out = Path(a.outdir) if a.outdir else OUT
        for lang in a.langs.split(","):
            for id_, uz, ru, en in rows:
                text = {"uz": norm_uz(uz, a.uzmode), "ru": ru, "en": en}[lang]
                jobs.append((lang, id_, text, out / lang / f"{id_}.mp3"))

    def run(j):
        lang, id_, text, dest = j
        if dest.exists() and dest.stat().st_size > 0:
            return "skip"
        post(tts(text, lang, VOICES[lang], key=key), dest)
        return "ok"

    done = 0
    with cf.ThreadPoolExecutor(max_workers=min(a.workers, 3)) as ex:
        for j, res in zip(jobs, ex.map(lambda j: _safe(run, j), jobs)):
            done += 1
            if res not in ("ok", "skip"):
                print("XATO", j[0], j[1], res, file=sys.stderr)
    print("tugadi", done, file=sys.stderr)


def _safe(f, j):
    try:
        return f(j)
    except Exception as e:  # noqa
        return str(e)


if __name__ == "__main__":
    main()
