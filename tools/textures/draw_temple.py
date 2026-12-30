"""Draws the blocks of the temple of tears. Every pixel is original.

Usage: python draw_temple.py <textures folder>
"""
import random
import sys
from pathlib import Path

from draw_blocks import new
from draw_marshmallow import STONES, rgba

BASE, DARK, LIGHT, DARKEST = STONES['tot_stone'][0]
DEEP = '#2c4d55'

# Ten by eight pixels: the front of a statue's head and the picture on a mural.
FACES = {
    'owo': """
..........
.KKK..KKK.
.KhK..KhK.
.KKK..KKK.
..........
p.K.KK.K.p
...K..K...
..........
""",
    'uwu': """
..........
..........
.K.K..K.K.
.K.K..K.K.
..K....K..
p........p
..K.KK.K..
...K..K...
""",
    'tot': """
..........
KKKK..KKKK
.tK....Kt.
.t......t.
.t..KK..t.
.t......t.
.t......t.
..........
""",
}
COLORS = {'owo': ('#ff6fb8', '#ffd9ee'), 'uwu': ('#ff9a5c', '#ffe3c9'), 'tot': ('#8ff5ea', '#d8fbf5')}


def face(mood, background, line):
    image = new(10, 8, rgba(background))
    glow, light = COLORS[mood]
    colors = {'K': rgba(line or glow), 'h': rgba(light), 'p': rgba('#f79cb4'), 't': rgba('#8ff5ea')}
    for y, row in enumerate(FACES[mood].strip('\n').split('\n')):
        for x, pixel in enumerate(row):
            if pixel != '.':
                image.putpixel((x, y), colors[pixel])
    return image


def stone(seed, tone=BASE):
    rng = random.Random(seed)
    image = new(color=rgba(tone))
    for _ in range(26):
        x, y = rng.randrange(16), rng.randrange(16)
        color = rgba(rng.choice([DARK, LIGHT]))
        for step in range(rng.randint(1, 3)):
            image.putpixel(((x + step) % 16, y), color)
    return image


def framed(image, light=LIGHT, dark=DARKEST):
    for i in range(16):
        image.putpixel((i, 0), rgba(light))
        image.putpixel((0, i), rgba(light))
    for i in range(16):
        image.putpixel((i, 15), rgba(dark))
        image.putpixel((15, i), rgba(dark))
    return image


def mural(mood):
    image = framed(stone(5))
    for y in range(3, 13):
        for x in range(2, 14):
            image.putpixel((x, y), rgba(DEEP))
    image.paste(face(mood, DEEP, None), (3, 4))
    return image


TEAR = ['...##...', '...##...', '..####..', '..####..', '.######.', '########', '########', '########', '.######.', '..####..']


def tiles(cracked):
    image = framed(stone(9, LIGHT if not cracked else BASE), '#a8cfca', DARKEST)
    for y, row in enumerate(TEAR):
        for x, pixel in enumerate(row):
            if pixel == '#':
                image.putpixel((4 + x, 3 + y), rgba('#4fb9b4' if not cracked else DARK))
    if cracked:
        for x, y in ((3, 1), (4, 2), (4, 3), (5, 4), (6, 5), (6, 6), (7, 7), (8, 8), (8, 9), (9, 10), (10, 11), (10, 12), (11, 13), (7, 5), (8, 4), (9, 4),
                     (10, 3), (11, 2), (5, 9), (4, 10), (3, 11), (6, 8)):
            image.putpixel((x, y), rgba(DEEP))
    else:
        for x, y in ((6, 8), (6, 9), (7, 6)):
            image.putpixel((x, y), rgba('#d8fbf5'))
    return image


def seal():
    rng = random.Random(3)
    image = new(color=rgba('#1f8f98'))
    for x in range(16):
        y = rng.randrange(5)
        while y < 16:
            length = rng.randint(2, 6)
            color = rgba(rng.choice(['#27a5aa', '#3dc0bd', '#187680', '#6fe0d6']))
            for step in range(length):
                image.putpixel((x, (y + step) % 16), color)
            y += length + rng.randint(0, 2)
    image.paste(face('tot', '#14565f', None), (3, 4))
    return framed(image, '#8ff5ea', '#0f4a54')


def main():
    root = Path(sys.argv[1]) / 'block'
    images = {'tear_tiles': tiles(False), 'cracked_tear_tiles': tiles(True), 'tear_seal': seal(), 'mood_statue': framed(stone(12), LIGHT, DARK)}
    for mood in FACES:
        images[f'mood_mural_{mood}'] = mural(mood)
        head = stone(12)
        head.paste(face(mood, LIGHT, '#183a44'), (0, 0))
        images[f'mood_statue_{mood}'] = head
    for name, image in images.items():
        image.save(root / f'{name}.png')


if __name__ == '__main__':
    main()
