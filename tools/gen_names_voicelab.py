#!/usr/bin/env python3
"""O'zbekcha hayvon nomlari ovozini VoiceLab (Lison) bilan yaratadi (idempotent).
Kalit: VOICELAB_API_KEY muhit o'zgaruvchisi yoki ~/.voicelab_key. Ovoz: VL_VOICE (nom bo'lagi, default 'Gulya')."""
import json, os, sys, time, uuid, urllib.request, urllib.error
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from gen_names import load_rows, norm_uz, post, OUT

KEY = os.environ.get("VOICELAB_API_KEY") or Path("~/.voicelab_key").expanduser().read_text().strip()

def call(path, body=None):
    for a in range(6):
        r = urllib.request.Request("https://api.voicelab.uz" + path,
            data=json.dumps(body).encode() if body else None,
            headers={"Authorization": "Bearer " + KEY, "Content-Type": "application/json", "Idempotency-Key": str(uuid.uuid4())})
        try:
            return urllib.request.urlopen(r, timeout=200).read()
        except urllib.error.HTTPError as e:
            if e.code in (429, 500, 502, 503): time.sleep(2 ** a); continue
            raise
    raise RuntimeError("retry tugadi")

voices = json.loads(call("/v1/voices?language=uz"))["data"]
voice = next(v for v in voices if os.environ.get("VL_VOICE", "Gulya") in v["name"])
rows = load_rows(); done = 0
for id_, uz, ru, en in rows:
    dest = OUT / "uz" / f"{id_}.mp3"
    if dest.exists(): continue
    wav = call("/v1/tts", {"text": norm_uz(uz), "language": "uz", "voice_id": voice["id"], "model_id": "lison", "speed": 0.9})
    post(wav, dest); done += 1
print(f"{voice['name']}: {done} yangi, jami {len(rows)}")
