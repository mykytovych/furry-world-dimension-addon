"""Draws the portal and the dormant block. Every pixel is original.

Usage: python draw_portal.py <textures folder>
"""
import json
import math
import sys
from pathlib import Path

from PIL import Image

from draw_blocks import CLEAR, template
from draw_marshmallow import rgba

FRAMES = 24
PINK, PEACH, TEAL, LIGHT = (255, 105, 190), (255, 178, 120), (70, 215, 205), (255, 240, 250)

DORMANT = """
hhhhhhhhhhhhhhhd
hllllllllllllmmD
hlwlwmmmmmmmmmmD
hlwlmmmmmmmmmmmD
hllmmmmmmmmmmmmD
hlmmmmmmmmmmmmmD
hlmmmmmmmmmmmmmD
hlmKmmKmmKmmKmmD
hlmmKKmmmmKKmmmD
hlmmmmmmmmmmmmmD
hlmmmmmKKmmmmmmD
hlmmmmmmmmmmmmmD
hmmmmmmmmmmmmdmD
hmmmmmmmmmmmddmD
hmmmmmmmmmmmmmmD
dDDDDDDDDDDDDDDD
"""


def blend(first, second, amount):
    return tuple(round(a + (b - a) * amount) for a, b in zip(first, second))


def portal():
    """Waves of the three colors that run around a vortex. The last frame leads to the first one, and the edges fit together."""
    image = Image.new('RGBA', (16, 16 * FRAMES))
    for frame in range(FRAMES):
        time = frame / FRAMES * 2 * math.pi
        for y in range(16):
            for x in range(16):
                u, v = x / 16 * 2 * math.pi, y / 16 * 2 * math.pi
                wave = math.sin(u + math.sin(v + time) * 1.3) + math.sin(v - math.cos(u - time) * 1.3) + math.sin(u - v + time)
                value = (wave / 3 + 1) / 2
                color = blend(PINK, PEACH, value * 2) if value < 0.5 else blend(PEACH, TEAL, value * 2 - 1)
                if math.sin(2 * u + v - time * 2) * math.sin(2 * v - u + time) > 0.72:
                    color = LIGHT
                # A few steps instead of a smooth change, like in the other textures.
                color = tuple(channel // 12 * 12 + 3 for channel in color)
                image.putpixel((x, frame * 16 + y), color + (190,))
    return image


def main():
    root = Path(sys.argv[1]) / 'block'
    portal().save(root / 'furry_portal.png')
    (root / 'furry_portal.png.mcmeta').write_text(json.dumps({'animation': {'frametime': 3}}, indent=2) + '\n', encoding='utf-8', newline='\n')
    template(DORMANT, {'.': CLEAR, 'h': rgba('#c9a3b8'), 'l': rgba('#b98fa8'), 'm': rgba('#a67c96'), 'd': rgba('#8a627c'), 'D': rgba('#6e4a63'),
                       'w': rgba('#dcc0d0'), 'K': rgba('#3f2338')}).save(root / 'dormant_owonite_block.png')


if __name__ == '__main__':
    main()
