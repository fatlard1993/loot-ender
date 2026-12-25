#!/usr/bin/env python3
"""Generate this mod's chest clasps: vanilla's chest with a recoloured clasp.

The clasp is already the right shape for it. It is a small nub protruding from
the middle of the chest front, which is exactly what a villager's nose is, so
nothing needs remodelling: recolouring the metal to skin is the whole trick.
Vanilla's shading is preserved by mapping each grey it uses onto a skin tone of
matching lightness, which keeps the nub reading as a lit 3D shape rather than a
flat patch of colour.

Reads vanilla's chests, plain and wrapped for Christmas, out of the Minecraft jar
and Chest Utils' sixteen painted ones, plain and wrapped, from ../chest-utils, and
writes a copy of each with either clasp. Pure stdlib (zlib + struct), no Pillow, deterministic:
re-running produces identical bytes. Same house pattern as the suite's other
icon generators.

Usage: python3 generate_village_chest.py
"""

import os
import struct
import sys
import zlib
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
# Whichever client jar Loom cached most recently, rather than a snapshot written
# down here: this said snapshot-8 for as long as the suite had been on snapshot-9,
# and would have quietly generated from the wrong version's art.
import glob
_jars = sorted(glob.glob(os.path.expanduser(
    "~/.gradle/caches/fabric-loom/*/minecraft-client-only.jar")), key=os.path.getmtime)
if not _jars:
    sys.exit("no Loom client jar cached - run a build first")
JAR = _jars[-1]
OUT_DIR = os.path.join(HERE, "src/main/resources/assets/loot-ender/textures/entity/chest")

PAINTED = os.path.join(HERE, "../chest-utils/src/main/resources/assets/chest-utils/textures/entity/chest")

DYES = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]

# The clasp occupies a 6x5 corner at the texture origin: a 2x4x1 box unwrapped at
# UV (0,0), of which x=1..2, y=1..4 is the face you actually see.
CLASP = (0, 0, 6, 5)

# Every grey vanilla uses in the clasp, mapped per variant to a tone of matching
# lightness. Preserving the lightness order is what keeps the nub reading as a
# lit 3D shape instead of a flat patch of colour.
#
VARIANTS = {
    "looted": {
        (118, 118, 118): (38, 34, 30),
        (134, 134, 134): (46, 41, 36),
        (145, 145, 145): (54, 48, 42),
        (165, 165, 165): (66, 59, 51),
        (194, 194, 194): (84, 75, 65),
        (205, 205, 205): (92, 82, 71),
    },
    # sealed: a loot chest nobody has been into yet. Gold, and every tone of it is
    #         one vanilla already uses on a gold block, taken in the same order of
    #         lightness as the greys it replaces. It reads brighter than the iron
    #         it stands in for, which is the point: the dark clasp says spent, and
    #         this is the other end of the same sentence.
    "sealed": {
        (118, 118, 118): (204, 142, 39),
        (134, 134, 134): (211, 150, 50),
        (145, 145, 145): (249, 189, 35),
        (165, 165, 165): (245, 204, 39),
        (194, 194, 194): (255, 216, 62),
        (205, 205, 205): (255, 236, 79),
    },
}


def read_png(data):
    """Decode a PNG into (width, height, rows of RGBA tuples)."""
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("not a PNG")

    idat, palette, trns, width, height, depth, colour = b"", None, None, 0, 0, 0, 0
    pos = 8
    while pos < len(data):
        (length,) = struct.unpack(">I", data[pos:pos + 4])
        tag = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        if tag == b"IHDR":
            width, height, depth, colour = struct.unpack(">IIBB", body[:10])
        elif tag == b"PLTE":
            palette = body
        elif tag == b"tRNS":
            trns = body
        elif tag == b"IDAT":
            idat += body
        elif tag == b"IEND":
            break
        pos += 12 + length

    if depth != 8:
        raise ValueError("only 8-bit PNGs are handled; got %d" % depth)

    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[colour]
    stride = width * channels
    raw = zlib.decompress(idat)

    # Undo the per-scanline filters. This is the whole of the PNG spec that
    # matters here, and it is short enough to not be worth a dependency.
    out, prev = [], bytearray(stride)
    pos = 0
    for _ in range(height):
        filt = raw[pos]
        line = bytearray(raw[pos + 1:pos + 1 + stride])
        pos += 1 + stride
        for i in range(stride):
            a = line[i - channels] if i >= channels else 0
            b = prev[i]
            c = prev[i - channels] if i >= channels else 0
            if filt == 1:
                line[i] = (line[i] + a) & 0xFF
            elif filt == 2:
                line[i] = (line[i] + b) & 0xFF
            elif filt == 3:
                line[i] = (line[i] + (a + b) // 2) & 0xFF
            elif filt == 4:
                p = a + b - c
                pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
                pred = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pred) & 0xFF
        out.append(line)
        prev = line

    rows = []
    for line in out:
        row = []
        for x in range(width):
            if colour == 3:
                idx = line[x]
                r, g, b = palette[idx * 3:idx * 3 + 3]
                alpha = trns[idx] if trns and idx < len(trns) else 255
                row.append((r, g, b, alpha))
            elif colour == 6:
                row.append(tuple(line[x * 4:x * 4 + 4]))
            elif colour == 2:
                row.append(tuple(line[x * 3:x * 3 + 3]) + (255,))
            else:
                raise ValueError("unhandled colour type %d" % colour)
        rows.append(row)
    return width, height, rows


def write_png(path, rows):
    height, width = len(rows), len(rows[0])
    raw = b"".join(b"\x00" + b"".join(bytes(p) for p in row) for row in rows)

    def chunk(tag, body):
        c = tag + body
        return struct.pack(">I", len(body)) + c + struct.pack(">I", zlib.crc32(c))

    png = (b"\x89PNG\r\n\x1a\n"
           + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
           + chunk(b"IDAT", zlib.compress(raw, 9))
           + chunk(b"IEND", b""))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    print("wrote %s (%dx%d)" % (path, width, height))


def recolour(rows, palette):
    x0, y0, x1, y1 = CLASP
    missed = set()
    for y in range(y0, y1):
        for x in range(x0, x1):
            r, g, b, a = rows[y][x]
            if a == 0:
                continue
            if (r, g, b) in palette:
                rows[y][x] = palette[(r, g, b)] + (a,)
            else:
                missed.add((r, g, b))
    if missed:
        # A grey nobody mapped means the vanilla clasp was retextured upstream and
        # this would silently ship a half-painted nose.
        raise SystemExit("unmapped clasp colours, update VARIANTS: %s" % sorted(missed))
    return rows


# Behind a gold clasp on wrapping, the dark iron vanilla rims its chests with. A
# wrapped single chest already has a gold clasp and ribbon, so without it a loot
# chest nobody has opened looks like any other present. Yellow paint hides gold too.
PLATE = (51, 48, 41)
# (x from, x to) on the front face, per shape. The front's image is upside down, so
# these rows are the lid's lowest and the base's highest.
PLATE_COLUMNS = {"": (47, 51), "_left": (56, 58), "_right": (43, 45)}
PLATE_ROWS = [14, 15, 16, 39, 40, 41, 42]


def wrapped(rows, clasp, shape, plate):
    """A wrapped chest with this clasp in place of the present's own."""
    x0, y0, x1, y1 = CLASP
    for y in range(y0, y1):
        rows[y][x0:x1] = clasp[y][x0:x1]
    return plated(rows, shape) if plate else rows


def plated(rows, shape):
    left, right = PLATE_COLUMNS[shape]
    for y in PLATE_ROWS:
        rows[y][left:right] = [PLATE + (255,)] * (right - left)
    return rows


def main():
    if not os.path.exists(JAR):
        raise SystemExit("client jar not found: %s" % JAR)

    if not os.path.isdir(PAINTED):
        raise SystemExit("chest-utils is not checked out beside this mod: %s" % PAINTED)

    with zipfile.ZipFile(JAR) as jar:
        for shape in ("", "_left", "_right"):
            def vanilla(name):
                return jar.read("assets/minecraft/textures/entity/chest/%s%s.png" % (name, shape))

            def painted(name):
                with open(os.path.join(PAINTED, name + shape + ".png"), "rb") as f:
                    return f.read()

            for variant, palette in VARIANTS.items():
                clasp = recolour(read_png(vanilla("normal"))[2], palette)

                def write(name, rows):
                    write_png(os.path.join(OUT_DIR, name + variant + shape + ".png"), rows)

                def wrap(data):
                    return wrapped(read_png(data)[2], clasp, shape, variant == "sealed")

                write("", clasp)
                write("christmas_", wrap(vanilla("christmas")))
                for dye in DYES:
                    rows = recolour(read_png(painted(dye))[2], palette)
                    if dye == "yellow" and variant == "sealed":
                        rows = plated(rows, shape)
                    write(dye + "_", rows)
                    write(dye + "_christmas_", wrap(painted(dye + "_christmas")))


if __name__ == "__main__":
    sys.exit(main())
