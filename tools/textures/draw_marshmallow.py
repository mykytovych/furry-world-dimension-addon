"""Draws the fiery marshmallow textures and first drafts of the three biome stones. Every pixel is original.

Usage: python draw_marshmallow.py <textures folder>
"""
import json
import random
import sys
from pathlib import Path

from PIL import Image

PALETTE = {
    '.': None,
    'K': '#33160f',  # outline and face
    'F': '#c4261c', 'R': '#f0501f', 'O': '#ff9a1f', 'Y': '#ffd93b', 'W': '#fff6b0',  # flame
    'B': '#5c2d1b', 'b': '#8c4b26', 't': '#c5803f', 'c': '#f0c480',  # toasted top
    'w': '#fff3df', 's': '#e3c9b0', 'h': '#ffffff', 'p': '#f79c84',  # soft bottom
    'm': '#8e2a26',  # open mouth
    'D': '#5b3a22', 'd': '#8a5c34', 'l': '#a97845',  # stick
}

ITEM = """
........R.......
.......RR.......
.....R.ROR......
....RR.ROOR.....
....ROROYOR.R...
....ROOYYYORR...
...KKOYWWYOKK...
..KBhbYWWYbBBK..
..KBbbbbbbbbBK..
..KbtKttttKtbK..
..KtchKccKhctK..
..KcwKKwwKKwcK..
..KwpwwwwwwpsK..
..KwwKwKKwKwsK..
..KsswKwwKwssK..
...KKKKKKKKKK...
"""

TORCH_ITEM = """
......RR.R......
......ROOR......
.....ROYYOR.....
KK..KKOWWOKK..KK
Kw.KBhbYYbbBK.wK
Kw.KcKcttcKcK.wK
.KwKKhKccKhKKwK.
.KwwwKwwwwKwwwK.
..KKpwwKKwwpKK..
...KwwKmmKwwK...
...KwwKmmKwsK...
...KsswKKwssK...
....KKKKKKKK....
......KdDK......
......KlDK......
......KKKK......
"""

# The parts of the model: face (8x8), side without a face (6x8) and stick (2x5), then top and bottom (8x6), then the arm.
TORCH = """
BbbBbbbBBbbbbBdD
cKcttcKcbbtbbblD
KhKccKhKttbtttdD
wKwwwwKwcctccclD
pwwKKwwpwwwwwwdD
wwKmmKwwwwwwww..
wwKmmKwswwwwws..
sswKKwssssssss..
BbbbbbbBssssssss
bbbttbbbswwwwwws
bbtYYtbbswwwwwws
bbtYYtbbswwwwwws
bbbttbbbswwwwwws
BbbbbbbBssssssss
wsb.............
................
"""

FLAME = ["""
...R....
..RR.R..
..ROOR..
.ROYYOR.
.ROWWOR.
..OWWO..
""", """
....R...
..R.RR..
.RROOR..
.ROYYOR.
.ROWWOR.
..OWWO..
""", """
.....R..
...RRR..
..ROOR.R
.ROYYORR
.ROWWOR.
..OWWO..
""", """
..R.....
..RR....
R.ROOR..
RROYYOR.
.ROWWOR.
..OWWO..
"""]

ORE_OVERLAY = """
....R...........
...ROR.....R....
..KbBBK...KBK...
..btttbK..tctK..
..cKcKcK..wwsK..
..wwKwsK...KK...
...KKKK.........
.........R......
.R.......OR.....
KBK....KbBBBK...
tctK...bttttbK..
wwsK...cKccKcK..
.KK..R.wwKKwsK..
....KBK.sswssK..
....cwK.KKKKK...
.....K..........
"""

BLOCK_SIDE = """
KBBBBBBBBBBBBBBK
BbhhbbbbbbbbbbBB
BbhbbbtbbbbtbbbB
bbbtbbttbbttbbbB
bttttttttttttttb
ttKKttttttttKKtb
tcKKKccccccKKKct
ccKhKKccccKKhKct
cwKKKKwwwwKKKKwc
cwwKKwwwwwwKKwwc
wppwwKwKKwKwwpps
wwwwwwKwwKwwwwws
wwwwwwwwwwwwwwws
wwwwwwwwwwwwwsws
wswwwwwwwwwwwsss
ssssssssssssssss
"""

BLOCK_TOP = """
KBBBBBBBBBBBBBBK
BbbbbbbbbbbbbbbB
BbhhbbbRbbbbbbbB
BbhbbbbRRbbbbtbB
BbbbbbRRRbRbbbbB
BbbtbRROORRbbbbB
BbbbbROOOORRbbbB
BbbbRROYYOORbbbB
BbbbROOYYYORbbbB
BbbbROYYWYORbtbB
BbbbROYWWYORbbbB
BbtbRROWWORRbbbB
BbbbbRRRRRRbbbbB
BbbbbbbbbbbbbBbB
BbbbbbbbbbbbBBbB
KBBBBBBBBBBBBBBK
"""

# Base, dark, light and darkest tone. Muted, so that ores stand out.
STONES = {
    'owo_stone': (['#ab869d', '#9c778f', '#ba98ad', '#8a667e'], 11),
    'uwu_stone': (['#c9a188', '#ba9077', '#d8b299', '#a67c65'], 22),
    'tot_stone': (['#709c9b', '#638e8e', '#81adaa', '#517d7e'], 33),
}


def rgba(color):
    return (0, 0, 0, 0) if color is None else tuple(int(color[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def draw(*frames, width=16):
    rows = [row for frame in frames for row in frame.strip().split('\n')]
    for number, row in enumerate(rows):
        assert len(row) == width, f'row {number} has {len(row)} pixels: {row}'
    image = Image.new('RGBA', (width, len(rows)))
    image.putdata([rgba(PALETTE[pixel]) for row in rows for pixel in row])
    return image


def draw_stone(tones, seed):
    """Small uneven patches that wrap around the edges."""
    rng = random.Random(seed)
    base, dark, light, darkest = map(rgba, tones)
    image = Image.new('RGBA', (16, 16), base)
    for tone, count, longest in ((dark, 16, 4), (light, 12, 4), (darkest, 6, 2)):
        for _ in range(count):
            x, y = rng.randrange(16), rng.randrange(16)
            for step in range(rng.randint(2, longest)):
                image.putpixel(((x + step) % 16, y), tone)
                if tone != darkest and rng.random() < 0.4:
                    image.putpixel(((x + step) % 16, (y + 1) % 16), tone)
    return image


def pad_flame(frame):
    """Puts a flame in the bottom middle of a square frame, because animated textures need square ones."""
    rows = frame.strip().split('\n')
    return '\n'.join(['.' * 16] * (16 - len(rows)) + ['....' + row + '....' for row in rows])


def main():
    root = Path(sys.argv[1])
    images = {
        'item/fiery_marshmallow': draw(ITEM),
        'item/marshmallow_torch': draw(TORCH_ITEM),
        'block/marshmallow_torch': draw(TORCH),
        'block/marshmallow_torch_flame': draw(*map(pad_flame, FLAME)),
        'block/fiery_marshmallow_ore_overlay': draw(ORE_OVERLAY),
        'block/fiery_marshmallow_block_side': draw(BLOCK_SIDE),
        'block/fiery_marshmallow_block_top': draw(BLOCK_TOP),
    }
    for name, (tones, seed) in STONES.items():
        images['block/' + name] = draw_stone(tones, seed)
    for name, image in images.items():
        path = root / f'{name}.png'
        path.parent.mkdir(parents=True, exist_ok=True)
        image.save(path)
    meta = root / 'block/marshmallow_torch_flame.png.mcmeta'
    meta.write_text(json.dumps({'animation': {'frametime': 3}}, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    main()
