"""Dresses the black wolf of Furry World (MIT) as the chieftain: a crown, a cape and a scar. Also draws the items of the dungeons.

Usage: python draw_chieftain.py <assets folder of the mod>
"""
import io
import json
import random
import sys
from pathlib import Path

from PIL import Image

from draw_blocks import CLEAR, template
from draw_marshmallow import rgba

sys.path.append(str(Path(__file__).resolve().parents[1]))
from core_jar import find_core_jar  # noqa: E402

CROWN_UV, CROWN = (0, 64), (10, 4, 8)
CAPE_UV, CAPE = (40, 64), (12, 14, 1)

HORN = """
................
.............KK.
............KwWK
...........KwWwK
..........KwWwwK
.........KwWwwK.
........KwWwwdK.
.......KgGgGgK..
......KwWwwdK...
..KKKKwWwwdK....
.KwWWWwwwdK.....
KgGgGwwwdK......
KGgGgwddK.......
.KwwwddK........
..KKKKK.........
................
"""

TEAR_ITEM = """
.......KK.......
......KhlK......
......KhlK......
.....KhllmK.....
.....KhllmK.....
....KhllllmK....
...KhhlllllmK...
...KhlllllmmK...
..KhlKlllKlmdK..
..KhlKlllKlmdK..
..KllllllllmdK..
..KlpllKllpmdK..
..KmllKlKlmmdK..
...KmmmmmmddK...
....KKddddKK....
......KKKK......
"""

EGG = """
................
.....g.gg.g.....
.....gggggg.....
.....GgGGgG.....
....KbbbbbbK....
...KblbbbbbdK...
...KlbbrrbbdK...
..KblbbrrbbddK..
..KbbbbbbbbbdK..
..KbrbbbbbrbdK..
..KbrrbbbbrrdK..
..KbbbbrbbbddK..
...KbbbrrbddK...
...KbbbbbdddK...
....KKddddKK....
......KKKK......
"""


def put(image, x, y, color):
    image.putpixel((x, y), rgba(color) if isinstance(color, str) else color)


def draw_wolf(base):
    image = base.copy()
    rng = random.Random(7)
    # The crown: a ring of Owonite with teeth. Everything between the teeth stays empty.
    width, height, depth = CROWN
    u, v = CROWN_UV
    around = 2 * (width + depth)
    for x in range(around):
        for y in range(height):
            tooth = x % 3 != 2
            if y == 0 and x % 3 != 1 or y == 1 and not tooth:
                continue
            color = {0: '#ffe08a', 1: '#f2b632', 2: '#d9921e', 3: '#a8650f'}[y]
            put(image, u + x, v + depth + y, color)
        if x % 6 == 1:
            put(image, u + x, v + depth + 2, '#ff6fb8')
    # The cape: torn red cloth with the print of a paw.
    width, height, depth = CAPE
    u, v = CAPE_UV
    paw = ['.#..#.', '#.##.#', '.####.', '######', '##..##']
    for side in (0, 1):
        left = u + depth + side * (width + depth)
        for x in range(width):
            end = height - rng.choice([0, 0, 1, 2])
            for y in range(end):
                color = rng.choice(['#a8241f', '#b92c25', '#9a1f1c'])
                if x in (0, width - 1):
                    color = '#7d1715'
                put(image, left + x, v + depth + y, color)
        for y, row in enumerate(paw):
            for x, pixel in enumerate(row):
                if pixel == '#':
                    put(image, left + 3 + x, v + depth + 4 + y, '#2b1512')
    for y in range(height):
        put(image, u, v + depth + y, '#7d1715')
        put(image, u + depth + width, v + depth + y, '#7d1715')
    for x in range(width):
        put(image, u + depth + x, v, '#d9921e')
    # A scar over the left eye. The front of the head starts at 39, 7.
    for x, y in ((44, 7), (45, 8), (46, 9), (46, 10), (47, 11)):
        put(image, x, y, '#d98a86')
    return image


def dress(geometry):
    model = geometry['minecraft:geometry'][0]
    model['description']['identifier'] = 'geometry.barbarian_chieftain'
    bones = {bone['name']: bone for bone in model['bones']}
    bones['head']['cubes'].append({'origin': [-5, 28.2, -5], 'size': list(CROWN), 'uv': list(CROWN_UV)})
    model['bones'].append({'name': 'cape', 'parent': 'body', 'pivot': [0, 22, 3.6], 'rotation': [-8, 0, 0],
                           'cubes': [{'origin': [-6, 8, 3.6], 'size': list(CAPE), 'uv': list(CAPE_UV)}]})
    return geometry


def main():
    jar, assets = find_core_jar(), Path(sys.argv[1])
    core = 'assets/furry_world/'
    base = Image.open(io.BytesIO(jar.read(core + 'textures/entity/wolf/black.png'))).convert('RGBA')
    images = {
        'textures/item/barbarian_chieftain_spawn_egg': template(EGG, {
            '.': CLEAR, 'K': rgba('#1b1a22'), 'b': rgba('#3a3945'), 'd': rgba('#2b2a33'), 'l': rgba('#565463'), 'r': rgba('#c0392b'), 'g': rgba('#ffd35c'),
            'G': rgba('#d9921e')}),
        'textures/entity/barbarian_chieftain': draw_wolf(base),
        'textures/item/chieftain_horn': template(HORN, {
            '.': CLEAR, 'K': rgba('#33201a'), 'w': rgba('#d8c3a0'), 'W': rgba('#f3e6c8'), 'd': rgba('#a3835c'), 'g': rgba('#d9921e'), 'G': rgba('#ffd35c')}),
        'textures/item/comforting_tear': template(TEAR_ITEM, {
            '.': CLEAR, 'K': rgba('#0c2f3f'), 'h': rgba('#d8fbf5'), 'l': rgba('#7fe3d8'), 'm': rgba('#3dbdb5'), 'd': rgba('#1f8a90'), 'p': rgba('#f7a8c0')}),
    }
    for path, image in images.items():
        file = assets / f'{path}.png'
        file.parent.mkdir(parents=True, exist_ok=True)
        image.save(file)
    geometry = assets / 'geckolib/models/entity/barbarian_chieftain.geo.json'
    geometry.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(dress(json.loads(jar.read(core + 'geckolib/models/entity/wolf.geo.json'))), indent=1)
    geometry.write_text(text + '\n', encoding='utf-8', newline='\n')


if __name__ == '__main__':
    main()
