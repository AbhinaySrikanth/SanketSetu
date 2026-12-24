"""Fills the public build with openly licensed clips and writes OpenClips.kt with a source and signer for each.

    pip install requests pillow
    python tools/fetch_open_clips.py --numbers path/to/isl_numbers.zip

INCLUDE is 56.8 GB of zip files. This script reads only the parts it needs over the network, so it downloads the
172 clips listed in open_signs.tsv and not the whole set. ffmpeg must be installed. It can be stopped and started
again: clips that are already there are kept.

The numbers zip is the download of https://data.mendeley.com/datasets/2tj6c7pzfk/1 (or its unpacked folder).
"""
import argparse
import csv
import io
import pathlib
import re
import subprocess
import tempfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
OPEN = ROOT / "app/src/open"
# The number photos go in main: the college build shows them too.
RAW, PIC = OPEN / "res/raw", ROOT / "app/src/main/res/drawable-nodpi"
KOTLIN = OPEN / "java/com/abhinay/ISLEnglishGujaratiApp/data/OpenClips.kt"
RECORD = "https://zenodo.org/api/records/4010759"
WORDS = ["zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine"]


class WebFile(io.RawIOBase):
    """A file on a web server that zipfile can read piece by piece."""

    CHUNK = 1 << 20

    def __init__(self, session, url, size):
        self.s, self.url, self.size, self.pos, self.cache = session, url, size, 0, {}

    def seekable(self):
        return True

    def readable(self):
        return True

    def tell(self):
        return self.pos

    def seek(self, off, whence=0):
        self.pos = off if whence == 0 else (self.pos if whence == 1 else self.size) + off
        return self.pos

    def _chunk(self, i):
        if i not in self.cache:
            a = i * self.CHUNK
            b = min(a + self.CHUNK, self.size) - 1
            r = self.s.get(self.url, headers={"Range": f"bytes={a}-{b}"}, timeout=120)
            r.raise_for_status()
            if r.status_code != 206 or len(r.content) != b - a + 1:
                raise IOError("The server did not send the part that was asked for.")
            if len(self.cache) > 64:
                self.cache.clear()
            self.cache[i] = r.content
        return self.cache[i]

    def readinto(self, buf):
        n = min(len(buf), self.size - self.pos)
        done = 0
        while done < n:
            i, off = divmod(self.pos, self.CHUNK)
            part = self._chunk(i)[off : off + n - done]
            buf[done : done + len(part)] = part
            done += len(part)
            self.pos += len(part)
        return done


def small_video(data, out):
    """Phone size, no sound. The whole frame is kept because signs use the space around the body."""
    with tempfile.TemporaryDirectory() as t:
        src = pathlib.Path(t) / "in.mov"
        src.write_bytes(data)
        tmp = out.with_name(out.stem + ".part.mp4")
        subprocess.run(
            ["ffmpeg", "-v", "error", "-y", "-i", str(src), "-an", "-vf", "scale=-2:480", "-c:v", "libx264", "-preset", "slow",
             "-crf", "26", "-g", "30", "-pix_fmt", "yuv420p", "-movflags", "+faststart", "-map_metadata", "-1", str(tmp)], check=True)
        tmp.replace(out)


def fetch_include(wanted):
    import requests
    from requests.adapters import HTTPAdapter
    from urllib3.util import Retry

    todo = {i: p for i, p in wanted.items() if not (RAW / f"inc_{i}.mp4").exists()}
    if not todo:
        return
    s = requests.Session()
    # Zenodo answers 429 when asked too often; wait as long as it says and go on.
    s.mount("https://", HTTPAdapter(max_retries=Retry(total=8, backoff_factor=2, status_forcelist=(429, 500, 502, 503, 504))))
    record = s.get(RECORD, timeout=60)
    record.raise_for_status()
    for f in sorted(record.json()["files"], key=lambda f: f["key"]):
        group = re.sub(r"_\dof\d\.zip$", "", f["key"])
        mine = {p: i for i, p in todo.items() if p.split("/")[0] == group}
        if not f["key"].endswith(".zip") or not mine:
            continue
        with zipfile.ZipFile(io.BufferedReader(WebFile(s, f["links"]["self"], f["size"]), 1 << 16)) as z:
            for name in z.namelist():
                key = next((p for p in mine if name == p or name.endswith("/" + p)), None)
                if key:
                    small_video(z.read(name), RAW / f"inc_{mine[key]}.mp4")
                    todo.pop(mine[key])
                    print("got", mine[key])
    if todo:
        raise SystemExit("Not found in INCLUDE: " + ", ".join(todo))


def fetch_numbers(path):
    """One photo for each digit. The digit is the name of the folder the photo is in; masks and pose files are skipped."""
    from PIL import Image, ImageOps

    path = pathlib.Path(path)
    if path.is_dir():
        files = {p.relative_to(path).as_posix(): p.read_bytes for p in path.rglob("*") if p.is_file()}
    else:
        z = zipfile.ZipFile(path)
        files = {n: (lambda n=n: z.read(n)) for n in z.namelist()}
    used = {}
    for d, word in enumerate(WORDS):
        hits = sorted(n for n in files if n.lower().endswith((".jpg", ".jpeg", ".png")) and n.split("/")[-2:-1] == [str(d)]
                      and not re.search(r"pose|mask|skeleton|segment|skin", n, re.I))
        if not hits:
            raise SystemExit(f"No photo of {d} in {path}")
        im = ImageOps.exif_transpose(Image.open(io.BytesIO(files[hits[0]]()))).convert("RGB")
        im.thumbnail((1080, 1080))
        im.save(PIC / f"isl_{word}.jpg", quality=85)
        used[word] = hits[0]
    return used


def write_kotlin(include, numbers):
    q = lambda t: t.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")
    lines = [f'        "{i}" to Clip(null, R.raw.inc_{i}, STUDENT, SignMedia.include, "{q(p)}"),' for i, p in include.items()
             if (RAW / f"inc_{i}.mp4").exists()]
    lines += [f'        "{w}" to Clip(R.drawable.isl_{w}, null, VOLUNTEER, SignMedia.numbers, "{q(p)}"),' for w, p in numbers.items()]
    imports = "\nimport com.abhinay.ISLEnglishGujaratiApp.R\n" if lines else ""
    KOTLIN.write_text(
        "package com.abhinay.ISLEnglishGujaratiApp.data\n" + imports + "\n"
        "private const val STUDENT = \"A student of St. Louis School for the Deaf, Chennai\"\n"
        "private const val VOLUNTEER = \"One of four volunteers\"\n\n"
        "/** Written by tools/fetch_open_clips.py. Do not edit by hand. */\n"
        "internal object OpenClips {\n    val all: Map<String, Clip> = mapOf(\n" + "".join(l + "\n" for l in lines) + "    )\n}\n",
        encoding="utf-8")
    print(f"{len(lines)} signs are in the public build.")


def main():
    a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    a.add_argument("--numbers", help="zip or folder of the ISL number photos")
    a.add_argument("--list-only", action="store_true", help="only write OpenClips.kt from the clips that are already here")
    args = a.parse_args()
    RAW.mkdir(parents=True, exist_ok=True)
    PIC.mkdir(parents=True, exist_ok=True)
    with open(ROOT / "tools/open_signs.tsv", encoding="utf-8") as f:
        wanted = {r["id"]: r["include_clip"] for r in csv.DictReader(f, delimiter="\t")}
    names = ROOT / "tools/open_numbers.tsv"
    numbers = dict(l.split("\t") for l in names.read_text(encoding="utf-8").splitlines()) if names.exists() else {}
    if not args.list_only:
        if args.numbers:
            numbers = fetch_numbers(args.numbers)
            names.write_text("".join(f"{w}\t{p}\n" for w, p in numbers.items()), encoding="utf-8")
        fetch_include(wanted)
    write_kotlin(wanted, numbers)


if __name__ == "__main__":
    main()
