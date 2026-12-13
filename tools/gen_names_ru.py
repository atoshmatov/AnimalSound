#!/usr/bin/env python3
"""Ruscha hayvon nomlari ovozi (ElevenLabs, Masha - Kind & Joyful, eleven_multilingual_v2, language_code=ru).

Kalit faqat ELEVENLABS_API_KEY muhit o'zgaruvchisidan o'qiladi.
  python3 tools/gen_names_ru.py --outdir <scratch>  --only "Собака,Корова"   # sinov
  python3 tools/gen_names_ru.py                                              # hammasi (mavjudini ustidan yozadi)
"""
import argparse, os, sys, time, concurrent.futures as cf
from pathlib import Path
import requests
sys.path.insert(0, str(Path(__file__).resolve().parent))

from gen_names import load_rows, post, OUT
os.environ.setdefault("EL_BITRATE", "96k")

VOICE = os.environ.get("EL_VOICE_RU", "UsetrKG4a5j80WVAykD8")  # Masha - Kind & Joyful
MODEL = os.environ.get("EL_MODEL_RU", "eleven_multilingual_v2")


def tts(text, key):
    url = f"https://api.elevenlabs.io/v1/text-to-speech/{VOICE}?output_format=mp3_44100_128"
    body = {"text": text, "model_id": MODEL, "language_code": "ru",
            "voice_settings": {"stability": 0.5, "similarity_boost": 0.75, "speed": 0.9}}
    for a in range(6):
        r = requests.post(url, headers={"xi-api-key": key, "content-type": "application/json"}, json=body, timeout=60)
        if r.status_code == 200:
            return r.content
        if r.status_code in (429, 500, 502, 503):
            time.sleep(2 ** a)
            continue
        raise RuntimeError(f"HTTP {r.status_code}: {r.text[:200]}")
    raise RuntimeError("retry tugadi")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--outdir", default=None)
    ap.add_argument("--only", default=None)
    ap.add_argument("--workers", type=int, default=3)
    a = ap.parse_args()
    key = os.environ["ELEVENLABS_API_KEY"]
    out = Path(a.outdir) if a.outdir else OUT / "ru"
    jobs = [(i, ru) for i, _uz, ru, _en in load_rows()]
    if a.only:
        s = set(a.only.split(","))
        jobs = [(i, ru) for i, ru in jobs if ru in s]
    def run(j):
        i, ru = j
        try:
            post(tts(ru, key), out / f"{i}.mp3")
            return None
        except Exception as e:  # noqa
            return f"{i}: {e}"
    with cf.ThreadPoolExecutor(max_workers=a.workers) as ex:
        errs = [e for e in ex.map(run, jobs) if e]
    print("tugadi", len(jobs), "xato", len(errs), *errs, file=sys.stderr)

if __name__ == "__main__":
    main()
