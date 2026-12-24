"""Puts the 2025 pictures and videos into the college build. They are not licensed, so git ignores them.

    python tools/college_media.py "D:/MAJOR PROJECT/Gestures"

Only the files the college build uses are copied. Photos wider than 1080 pixels are made smaller.
"""
import pathlib
import re
import shutil
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
COLLEGE = ROOT / "app/src/college"
RENAMED = {"diaeases_2": "disease_2"}  # spelling differs in the original folder


def main(folder):
    code = next(COLLEGE.rglob("SignMedia.kt")).read_text(encoding="utf-8")
    wanted = {(k, n) for k, n in re.findall(r"R\.(drawable|raw)\.(\w+)", code)}
    found = {}
    for p in pathlib.Path(folder).rglob("*"):
        if p.suffix.lower() in (".mp4", ".png", ".jpg"):
            name = RENAMED.get(p.stem.lower(), p.stem.lower())
            found[("raw" if p.suffix.lower() == ".mp4" else "drawable", name)] = p
    missing = sorted(f"{k}/{n}" for k, n in wanted - set(found))
    if missing:
        sys.exit("Not found in that folder: " + ", ".join(missing))
    for kind, name in sorted(wanted):
        src = found[(kind, name)]
        out = COLLEGE / "res" / ("raw" if kind == "raw" else "drawable-nodpi") / (name + src.suffix.lower())
        out.parent.mkdir(parents=True, exist_ok=True)
        if src.suffix.lower() == ".jpg":
            from PIL import Image, ImageOps

            im = ImageOps.exif_transpose(Image.open(src)).convert("RGB")
            if im.width > 1080:
                im = im.resize((1080, round(im.height * 1080 / im.width)), Image.LANCZOS)
            im.save(out, quality=85)
        else:
            shutil.copyfile(src, out)
    print(f"{len(wanted)} files are in the college build.")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
