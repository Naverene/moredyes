#!/usr/bin/env python3
"""Builds the grey textures that dyed boats are tinted from, for one version folder.

Like the dyed blocks, a dyed boat is one grey texture multiplied by its dye color in code. The grey is made from the
vanilla oak boat: each pixel keeps its brightness and loses its color, and the texture is shifted up to the same
average brightness as the other tinted textures (see make_tinted_textures.py), so dark dyes still show.

On a chest boat only the boat takes the dye. The chest (the pixels that are the same on every wood's chest boat, or
that differ from that wood's plain boat in the item) is written to a separate texture that is drawn over the tinted
one in its own colors.

Usage (needs Pillow): python3 tools/make_boat_textures.py <client.jar> <version folder>
The jar is that version's vanilla client jar, such as ~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client.jar.
"""
import io
import os
import sys
import zipfile

from PIL import Image

BRIGHTNESS = 200
WOODS = ['oak', 'spruce', 'birch', 'acacia', 'jungle', 'dark_oak']


def grey(p):
    r, g, b, a = p
    lum = min(255, round(0.299 * r + 0.587 * g + 0.114 * b))
    return (lum, lum, lum, a)


def brighten(pixels):
    """Shifts grey pixels so their average is BRIGHTNESS, compressing the highlights (as make_tinted_textures.py)."""
    lums = [p[0] for p in pixels if p[3] > 0]
    mean, top = sum(lums) / len(lums), max(lums)
    if mean >= BRIGHTNESS:
        return pixels
    squeeze = min(1.0, (250 - BRIGHTNESS) / max(1.0, top - mean))
    out = []
    for r, g, b, a in pixels:
        d = r - mean
        lum = max(0, min(255, round(BRIGHTNESS + (d * squeeze if d > 0 else d))))
        out.append((lum, lum, lum, a))
    return out


def main():
    jar = zipfile.ZipFile(sys.argv[1])
    root = os.path.join(sys.argv[2], 'src/main/resources/assets/moredyes/textures')
    names = set(jar.namelist())

    def has(path):
        return 'assets/minecraft/textures/' + path in names

    def load(path):
        return Image.open(io.BytesIO(jar.read('assets/minecraft/textures/' + path))).convert('RGBA')

    def save(path, size, pixels):
        image = Image.new('RGBA', size)
        image.putdata(pixels)
        os.makedirs(os.path.dirname(os.path.join(root, path)), exist_ok=True)
        image.save(os.path.join(root, path))
        print('wrote', os.path.relpath(os.path.join(root, path), sys.argv[2]))

    def tinted(image):
        return brighten([grey(p) for p in image.getdata()])

    # Where this version keeps the oak boat: 1.13+ entity/boat/oak, 1.9-1.12 entity/boat/boat_oak, 1.7 entity/boat.
    # 1.4.7 keeps it at the jar's root (item/boat.png) and is handled by its own folder's textures.
    if has('entity/boat/oak.png'):
        save('entity/boat/dyed.png', load('entity/boat/oak.png').size, tinted(load('entity/boat/oak.png')))
        save('item/dyed_boat.png', (16, 16), tinted(load('item/oak_boat.png')))
    elif has('entity/boat/boat_oak.png'):
        save('entity/boat/dyed.png', load('entity/boat/boat_oak.png').size, tinted(load('entity/boat/boat_oak.png')))
        save('items/dyed_boat.png', (16, 16), tinted(load('items/oak_boat.png')))
    elif has('entity/boat.png'):
        save('entity/boat/dyed.png', load('entity/boat.png').size, tinted(load('entity/boat.png')))
        save('items/dyed_boat.png', (16, 16), tinted(load('items/boat.png')))
    else:
        sys.exit('no boat textures in ' + sys.argv[1])

    if has('entity/chest_boat/oak.png'):
        boats = [load('entity/chest_boat/%s.png' % w) for w in WOODS]
        split('entity/chest_boat/dyed', boats, [None] * len(WOODS), save)
        items = [load('item/%s_chest_boat.png' % w) for w in WOODS]
        plain = [load('item/%s_boat.png' % w) for w in WOODS]
        split('item/dyed_chest_boat', items, plain, save)


def split(out, chest_boats, plain_boats, save):
    """Writes out.png, the oak chest boat's boat pixels in grey, and out_chest.png, its chest pixels as they are."""
    oak = list(chest_boats[0].getdata())
    others = [list(i.getdata()) for i in chest_boats]
    plains = [list(i.getdata()) if i else None for i in plain_boats]
    chest = []
    for n, p in enumerate(oak):
        same = p[3] > 0 and all(o[n] == p for o in others)
        added = any(pl is not None and o[n] != pl[n] for o, pl in zip(others, plains))
        chest.append(same or added)
    boat = brighten([(0, 0, 0, 0) if c else grey(p) for p, c in zip(oak, chest)])
    save(out + '.png', chest_boats[0].size, boat)
    save(out + '_chest.png', chest_boats[0].size, [p if c else (0, 0, 0, 0) for p, c in zip(oak, chest)])


if __name__ == '__main__':
    main()
