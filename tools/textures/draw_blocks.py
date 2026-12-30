"""Draws the textures of the stone and wood families. Every pixel is original.

Usage: python draw_blocks.py <textures folder>
"""
import random
import sys
from pathlib import Path

from PIL import Image

from draw_marshmallow import STONES, rgba

CLEAR = (0, 0, 0, 0)

PAW = [".#.#.", "#.#.#", ".###.", "#####", ".#.#."]
HEART = [".#.#.", "#####", "#####", ".###.", "..#.."]
TEAR = ["..#..", ".###.", "#####", "#####", ".###."]


class Wood:
    """Tones go from the darkest to the lightest."""

    def __init__(self, seed, motif, bark, planks, leaves):
        self.seed = seed
        self.motif = motif
        self.bark = [rgba(color) for color in bark]
        self.planks = [rgba(color) for color in planks]
        self.leaves = [rgba(color) for color in leaves]


WOODS = {
    'owo': Wood(101, PAW, ['#4a2540', '#653457', '#7d446c', '#955782'],
                ['#a84f7f', '#cf7ba6', '#e397bd', '#f0b0d0', '#fbcbe2'],
                ['#c23f86', '#e05fa3', '#f283bd', '#fdabd6']),
    'uwu': Wood(202, HEART, ['#5a2b1f', '#763d2a', '#905037', '#aa6748'],
                ['#b8683f', '#dd935f', '#eeac79', '#f8c294', '#ffdab6'],
                ['#d25c42', '#ee8059', '#fba474', '#ffc99a']),
    'tot': Wood(303, TEAR, ['#16343d', '#214952', '#2f5f67', '#41777d'],
                ['#2a7a78', '#48a19a', '#62b8ad', '#7fccbf', '#a5e2d4'],
                ['#127a78', '#1f9f95', '#38c2ae', '#76e2cc']),
}


def new(width=16, height=16, color=CLEAR):
    return Image.new('RGBA', (width, height), color)


def stamp(image, mask, x, y, color):
    for dy, row in enumerate(mask):
        for dx, pixel in enumerate(row):
            if pixel == '#':
                image.putpixel((x + dx, y + dy), color)


def template(rows, colors):
    """Turns rows of characters into an image."""
    rows = rows.strip().split('\n')
    image = new(len(rows[0]), len(rows))
    for y, row in enumerate(rows):
        assert len(row) == len(rows[0]), (y, row)
        for x, pixel in enumerate(row):
            image.putpixel((x, y), colors[pixel])
    return image


# ---------------------------------------------------------------- stone

def cobblestone(tones, seed):
    """Round stones between dark gaps. The pattern continues over the edges."""
    base, dark, light, darkest = map(rgba, tones)
    rng = random.Random(seed)
    centers = []
    for gy in range(4):
        for gx in range(4):
            centers.append((gx * 4 + 2 * (gy % 2) + rng.uniform(-0.7, 0.7), gy * 4 + 1.5 + rng.uniform(-0.7, 0.7), rng.random()))
    image = new()
    for y in range(16):
        for x in range(16):
            distances = []
            for cx, cy, tone in centers:
                dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
                distances.append(((dx * dx + dy * dy) ** 0.5, tone, dx, dy))
            distances.sort()
            nearest, second = distances[0], distances[1]
            if second[0] - nearest[0] < 0.75:
                color = darkest
            elif nearest[2] + nearest[3] < -1.2:
                color = light
            elif nearest[2] + nearest[3] > 1.6:
                color = dark
            else:
                color = base if nearest[1] < 0.75 else light
            image.putpixel((x, y), color)
    return image


def bricks(tones, seed):
    base, dark, light, darkest = map(rgba, tones)
    rng = random.Random(seed)
    image = new(color=base)
    for y in range(16):
        shift = 0 if y < 8 else 8
        for x in range(16):
            row, column = y % 8, (x + shift) % 16
            if row == 7 or column == 15:
                color = darkest
            elif row == 0 or column == 0:
                color = light
            elif row == 6 or column == 14:
                color = dark
            else:
                color = rng.choices([base, dark, light], [10, 1.4, 1.4])[0]
            image.putpixel((x, y), color)
    return image


IRON_OVERLAY = """
................
...KKK......KK..
..KaabK....KabK.
..KabcK....KbcK.
...KKK......KK..
.......KK.......
.KK...KabK......
KabK..KbbcK.....
KbcK...KKK......
.KK........KKK..
..........KaabK.
....KK....KabcK.
...KabK....KbK..
...KbbcK....K...
....KKK.........
................
"""

REDSTONE_OVERLAY = """
................
..KK......K.....
.KbaK....KcK....
.KcbK...KbabK...
..KK.....KcK....
.....K....K.....
....KcK.......K.
...KbabK.....KbK
....KcbK....KabK
.....KK......KK.
..K.............
.KbK....KK......
KcabK..KabK..K..
.KcK...KbcK.KbK.
..K.....KK...K..
................
"""

LAPIS_OVERLAY = """
................
....KKKK........
...KabbcK...KK..
...KbcabK..KabK.
....KKKK...KbcK.
............KK..
.KK.............
KabK....KKK.....
KbacK..KbabK....
.KKK...KcbacK...
........KKKK....
...KK.........K.
..KbaK......KKaK
..KcbbK....KabcK
...KKK......KKK.
................
"""

EMERALD_OVERLAY = """
................
................
....K...........
...KaK..........
..KabbK.....K...
..KabcK....KaK..
..KbbcK....KbK..
...KcK.....KcK..
....K.......K...
................
.........K......
...K....KaK.....
..KaK..KabbK....
..KcK..KbbcK....
...K....KcK.....
.........K......
"""


# ---------------------------------------------------------------- wood

def log_side(wood):
    dark, low, mid, light = wood.bark
    rng = random.Random(wood.seed)
    image = new(color=low)
    for x in range(16):
        y = rng.randrange(6)
        while y < 16:
            length = rng.randint(3, 8)
            tone = rng.choices([dark, low, mid, light], [3, 3, 4, 1.5])[0]
            for step in range(length):
                image.putpixel((x, (y + step) % 16), tone)
            y += length
    # A knot in the shape of the biome's mineral.
    for y in range(4, 11):
        for x in range(5, 12):
            image.putpixel((x, y), dark if x in (5, 11) or y in (4, 10) else low)
    for x, y in ((5, 4), (11, 4), (5, 10), (11, 10)):
        image.putpixel((x, y), mid)
    stamp(image, wood.motif, 6, 5, light)
    return image


def rings(wood, border):
    """The cut of a trunk."""
    edge, low, mid, light, high = wood.planks
    image = new(color=mid)
    for y in range(16):
        for x in range(16):
            depth = min(x, y, 15 - x, 15 - y)
            if depth == 0:
                color = border[(x * 7 + y * 3) % 2]
            else:
                color = {1: light, 2: mid, 3: low, 4: light, 5: mid}.get(depth, light)
            image.putpixel((x, y), color)
    stamp(image, wood.motif, 5, 5, edge)
    return image


def stripped_side(wood):
    edge, low, mid, light, high = wood.planks
    rng = random.Random(wood.seed + 1)
    image = new(color=mid)
    for x in range(16):
        y = rng.randrange(8)
        while y < 16:
            length = rng.randint(4, 11)
            tone = rng.choices([low, mid, light], [2, 4, 2.5])[0]
            for step in range(length):
                image.putpixel((x, (y + step) % 16), tone)
            y += length
    return image


def planks(wood, width=16, height=16):
    edge, low, mid, light, high = wood.planks
    rng = random.Random(wood.seed + 2)
    image = new(width, height, mid)
    for board in range((height + 3) // 4):
        joint = (5 + board * 7) % 16
        for row in range(4):
            y = board * 4 + row
            if y >= height:
                break
            x = 0
            while x < width:
                length = rng.randint(2, 6)
                tone = rng.choices([low, mid, light], [2, 5, 2])[0]
                for step in range(min(length, width - x)):
                    image.putpixel((x + step, y), high if row == 0 and tone == light else edge if row == 3 else tone)
                x += length
            for column in range(joint, width, 16):
                image.putpixel((column, y), edge)
    return image


def cut(image, mask, x, y, rim):
    """Cuts a window and puts a rim around it."""
    points = {(x + dx, y + dy) for dy, row in enumerate(mask) for dx, pixel in enumerate(row) if pixel == '#'}
    for px, py in points:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (px + dx, py + dy) not in points and 0 <= px + dx < image.width and 0 <= py + dy < image.height:
                image.putpixel((px + dx, py + dy), rim)
    for point in points:
        image.putpixel(point, CLEAR)


BIG_MOTIF = {
    'owo': ["#......#", "##....##", "########", "########", "########", "########", ".######.", "..####.."],
    'uwu': [".##..##.", "########", "########", "########", ".######.", "..####..", "...##..."],
    'tot': ["...##...", "...##...", "..####..", ".######.", "########", "########", ".######.", "..####.."],
}


def door(wood, name):
    edge, low, mid, light, high = wood.planks
    image = planks(wood, 16, 32)
    for y in range(32):
        for x in range(16):
            if x in (0, 15) or y in (0, 31):
                image.putpixel((x, y), edge)
            elif x in (1, 14) or y in (1, 30):
                image.putpixel((x, y), light if x == 1 or y == 1 else low)
    for y in (15, 16):
        for x in range(1, 15):
            image.putpixel((x, y), light if y == 15 else edge)
    cut(image, BIG_MOTIF[name], 4, 4, edge)
    for x, y in ((12, 18), (12, 19), (13, 18)):
        image.putpixel((x, y), wood.bark[0])
    image.putpixel((13, 19), wood.leaves[2])
    # A lower panel.
    for x in range(4, 12):
        image.putpixel((x, 21), edge)
        image.putpixel((x, 28), high)
    for y in range(21, 29):
        image.putpixel((3, y), edge)
        image.putpixel((12, y), high)
    return image


def door_item(wood, name):
    """The door made smaller, with an outline."""
    edge, low, mid, light, high = wood.planks
    dark = wood.bark[0]
    rows = """
....KKKKKKKK....
....KhllllmK....
....KlKKKKmK....
....KlK..KmK....
....KlK..KmK....
....KlKKKKmK....
....KllllmmK....
....KeeeeeeK....
....KhllllmK....
....KlmmmKKK....
....KlmmmKfK....
....KlemmmmK....
....KlemmmmK....
....KleeemmK....
....KmmmmmeK....
....KKKKKKKK....
"""
    return template(rows, {'.': CLEAR, 'K': dark, 'h': high, 'l': light, 'm': mid, 'e': edge, 'f': wood.leaves[2]})


def trapdoor(wood, name):
    edge, low, mid, light, high = wood.planks
    image = planks(wood)
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            image.putpixel((x, y), edge)
        if 0 < i < 15:
            for x, y, tone in ((i, 1, light), (1, i, light), (i, 14, low), (14, i, low)):
                image.putpixel((x, y), tone)
    cut(image, BIG_MOTIF[name], 4, 4, edge)
    return image


def leaves(wood):
    dark, low, mid, light = wood.leaves
    rng = random.Random(wood.seed + 3)
    image = new(color=low)
    for _ in range(26):
        x, y = rng.randrange(16), rng.randrange(16)
        tone = rng.choice([dark, mid, mid, light])
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if rng.random() < 0.85:
                image.putpixel(((x + dx) % 16, (y + dy) % 16), tone)
    small = {'owo': ["#.#", ".#.", "###"], 'uwu': ["#.#", "###", ".#."], 'tot': [".#.", "###", "###"]}
    name = next(key for key, value in WOODS.items() if value is wood)
    for x, y in ((2, 2), (10, 5), (5, 10)):
        stamp(image, small[name], x, y, light)
    for _ in range(30):
        x, y = rng.randrange(16), rng.randrange(16)
        if image.getpixel((x, y)) != light:
            image.putpixel((x, y), CLEAR)
    return image


SAPLINGS = {
    'owo': """
................
...Kk....kK.....
...KmK..KmK.....
...KmlKKlmK.....
..KmlmmmmmmK....
..KmmKmmKmmK....
..KmmmmmmmmK....
..KkmmKKmmkK....
...KkmmmmkK.....
....KKkkKK......
......tT........
......tT........
.....ktT........
......tTk.......
......tT........
......tT........
""",
    'uwu': """
................
...KKK..KKK.....
..KmllKKlmmK....
.KmllmmmmmmkK...
.KmlmmmmmmmkK...
.KmmmmmmmmmkK...
..KmmmmmmmkK....
...KmmmmmkK.....
....KmmmkK......
.....KkkK.......
......tT........
......tT........
.....ktT........
......tTk.......
......tT........
......tT........
""",
    'tot': """
.....KKKK.......
...KKmllmKK.....
..KmllmmmmkK....
.KmlmmmmmmmkK...
.KmmkmmmmkmkK...
.KmKkmkkmkKkK...
.KmKkKmKkmKkK...
.KkK.KmKTkK.K...
..K..KktTK..K...
......KtT.......
.....l.tT..l....
......tT........
.....l.tT.......
......tT........
......tT........
......tT........
""",
}


def sapling(wood, name):
    dark, low, mid, light = wood.leaves
    return template(SAPLINGS[name], {'.': CLEAR, 'K': dark, 'k': low, 'm': mid, 'l': light, 't': wood.bark[2], 'T': wood.bark[0]})


def outline_rect(image, box, colors):
    """A shaded rectangle: light above and on the left, dark below and on the right."""
    x0, y0, x1, y1 = box
    high, low = colors
    for x in range(x0, x1):
        image.putpixel((x, y0), high)
        image.putpixel((x, y1 - 1), low)
    for y in range(y0, y1):
        image.putpixel((x0, y), high)
        image.putpixel((x1 - 1, y), low)


def sign_block(wood):
    """The board 24x12 with its edges on the left and the stick on the right, in pixels of half the usual size."""
    edge, low, mid, light, high = wood.planks
    image = new(32, 32)
    image.paste(planks(wood, 26, 30), (0, 0))
    for box in ((0, 0, 24, 2), (0, 2, 24, 14), (0, 16, 24, 28), (0, 28, 24, 30), (24, 2, 26, 14), (24, 16, 26, 28)):
        outline_rect(image, box, (light, edge))
    for y in range(32):
        for x in range(28, 32):
            image.putpixel((x, y), wood.bark[(x + y // 3) % 2 + 1])
    return image


def hanging_sign_block(wood):
    """The beam at the top left, the chains on the right and the board 14x10 below."""
    edge, low, mid, light, high = wood.planks
    image = new(32, 32)
    for y in range(13):
        for x in range(20):
            image.putpixel((x, y), wood.bark[1 + (x // 3 + y) % 3])
    chain, dark = rgba('#5a5f73'), rgba('#353846')
    # Links seen from the side of a chain and from its edge.
    for left, top, height in ((22, 7, 6), (28, 8, 5)):
        for y in range(height):
            for x in range(3):
                if (x + y // 2) % 3 != 1:
                    image.putpixel((left + x, top + y), chain if y % 2 else dark)
    # The two chains of a sign that hangs on a narrow block meet at the top.
    for y in range(6):
        for x in (y, 11 - y):
            image.putpixel((20 + x, y), chain if y % 2 else dark)
    image.paste(planks(wood, 32, 14), (0, 14))
    for box in ((2, 14, 16, 16), (0, 16, 2, 26), (2, 16, 16, 26), (16, 16, 18, 26), (18, 16, 32, 26), (2, 26, 16, 28)):
        outline_rect(image, box, (light, edge))
    return image


def sign_gui(wood):
    """The background of the text editor: the board and the stick below it."""
    image = new(24, 26)
    for y in range(12, 26):
        for x in range(11, 13):
            image.putpixel((x, y), wood.bark[(x + y // 3) % 2 + 1])
    image.paste(planks(wood, 24, 12), (0, 0))
    outline_rect(image, (0, 0, 24, 12), (wood.planks[3], wood.planks[0]))
    return image


def hanging_sign_gui(wood):
    """The background of the text editor: two chains and the board."""
    edge, low, mid, light, high = wood.planks
    image = new()
    board = planks(wood, 14, 10)
    image.paste(board, (1, 5))
    outline_rect(image, (1, 5, 15, 15), (light, edge))
    for y in range(0, 5):
        for x in (3, 12):
            image.putpixel((x, y), rgba('#5a5f73') if y % 2 else rgba('#353846'))
    return image


SIGN_ITEM = """
................
.KKKKKKKKKKKKKK.
.KhlllllllllllK.
.KlmddmdddmdmmK.
.KlmmmmmmmmmmmK.
.KeeeeeeeeeeeeK.
.KlmdddmdmddmmK.
.KlmmmmmmmmmmmK.
.KmmmmmmmmmmmeK.
.KKKKKKKKKKKKKK.
......KtTK......
......KtTK......
......KtTK......
......KtTK......
......KKKK......
................
"""

HANGING_SIGN_ITEM = """
.KKKKKKKKKKKKKK.
.KtTtTtTtTtTtTK.
.KKKKKKKKKKKKKK.
...c........c...
...C........C...
...c........c...
.KKKKKKKKKKKKKK.
.KhlllllllllllK.
.KlmddmdddmdmmK.
.KlmmmmmmmmmmmK.
.KeeeeeeeeeeeeK.
.KlmdddmdmddmmK.
.KmmmmmmmmmmmeK.
.KKKKKKKKKKKKKK.
................
................
"""

BOAT_ITEM = """
................
................
................
............KK..
K..........KtTK.
KK........KtTK..
KhKK.....KtTKKK.
KlhhKKKKKtTKllK.
KmllhhhhtThhlmK.
.KmmllltTlllmeK.
.KemmmtTmmmmeK..
..KeetTmmmeeK...
..KKtTeeeeKK....
.KtTKKKKKK......
.KKK............
................
"""

CHEST_BOAT_ITEM = """
................
....KKKKKKK.....
....KbbbbbbK....
....KbBBBBbKKK..
K...KKKyKKKKtTK.
KK..KbByBBbtTK..
KhKKKbBBBBtTKKK.
KlhhKKKKKtTKllK.
KmllhhhhtThhlmK.
.KmmllltTlllmeK.
.KemmmtTmmmmeK..
..KeetTmmmeeK...
..KKtTeeeeKK....
.KtTKKKKKK......
.KKK............
................
"""


def item(rows, wood):
    edge, low, mid, light, high = wood.planks
    return template(rows, {'.': CLEAR, 'K': wood.bark[0], 'h': high, 'l': light, 'm': mid, 'e': edge, 'd': wood.bark[1],
                           't': wood.bark[3], 'T': wood.bark[1], 'c': rgba('#5a5f73'), 'C': rgba('#353846'),
                           'b': rgba('#8c5a2e'), 'B': rgba('#b07a42'), 'y': rgba('#e8d9b5')})


def boat_entity(wood, chest):
    """Boards everywhere the model looks for the hull, and round sticks with blades for the paddles."""
    edge, low, mid, light, high = wood.planks
    image = new(128, 128 if chest else 64)
    image.paste(planks(wood, 62, 57), (0, 0))
    for box in ((0, 19, 40, 27), (0, 27, 36, 35), (0, 35, 60, 43), (0, 43, 60, 51)):
        outline_rect(image, box, (light, edge))
    # A line along the hull in the color of the leaves.
    for top, width in ((19, 40), (27, 36), (35, 60), (43, 60)):
        for x in range(width):
            image.putpixel((x, top + 3), wood.leaves[1 + x % 2])
    for top in (0, 20):
        paddle = new(44, 20)
        for y in range(20):
            for x in range(40):
                paddle.putpixel((x, y), wood.bark[1 + (x // 2 + y) % 3])
        image.paste(paddle, (62, top))
    if chest:
        lid, body = rgba('#8c5a2e'), rgba('#b07a42')
        for y in range(59, 96):
            for x in range(48):
                image.putpixel((x, y), rgba('#5f3a1c') if y in (71, 75, 76, 95) or x % 12 == 0 else lid if (y // 3) % 2 else body)
        for y in range(59, 65):
            for x in range(6):
                image.putpixel((x, y), rgba('#e8d9b5'))
    return image


def main():
    root = Path(sys.argv[1])
    images = {}
    for name, (tones, seed) in STONES.items():
        kind = name.split('_')[0]
        images[f'block/{kind}_cobblestone'] = cobblestone(tones, seed)
        images[f'block/{kind}_stone_bricks'] = bricks(tones, seed)
    images['block/iron_ore_overlay'] = template(IRON_OVERLAY, {
        '.': CLEAR, 'K': rgba('#4d3a35'), 'a': rgba('#f4d9c4'), 'b': rgba('#d8af93'), 'c': rgba('#a97c64')})
    images['block/redstone_ore_overlay'] = template(REDSTONE_OVERLAY, {
        '.': CLEAR, 'K': rgba('#5a1420'), 'a': rgba('#ff9a8c'), 'b': rgba('#f0322e'), 'c': rgba('#b01522')})
    images['block/lapis_ore_overlay'] = template(LAPIS_OVERLAY, {
        '.': CLEAR, 'K': rgba('#1c2560'), 'a': rgba('#8fb0ff'), 'b': rgba('#3f63dc'), 'c': rgba('#2a43a8')})
    images['block/emerald_ore_overlay'] = template(EMERALD_OVERLAY, {
        '.': CLEAR, 'K': rgba('#0d4a2c'), 'a': rgba('#c9ffe0'), 'b': rgba('#2fdc7c'), 'c': rgba('#14985a')})
    for name, wood in WOODS.items():
        both = door(wood, name)
        images.update({
            f'block/{name}_log': log_side(wood),
            f'block/{name}_log_top': rings(wood, wood.bark[:2]),
            f'block/stripped_{name}_log': stripped_side(wood),
            f'block/stripped_{name}_log_top': rings(wood, wood.planks[1:3]),
            f'block/{name}_planks': planks(wood),
            f'block/{name}_door_top': both.crop((0, 0, 16, 16)),
            f'block/{name}_door_bottom': both.crop((0, 16, 16, 32)),
            f'block/{name}_trapdoor': trapdoor(wood, name),
            f'block/{name}_leaves': leaves(wood),
            f'block/{name}_sapling': sapling(wood, name),
            f'item/{name}_door': door_item(wood, name),
            f'item/{name}_sign': item(SIGN_ITEM, wood),
            f'item/{name}_hanging_sign': item(HANGING_SIGN_ITEM, wood),
            f'item/{name}_boat': item(BOAT_ITEM, wood),
            f'item/{name}_chest_boat': item(CHEST_BOAT_ITEM, wood),
            f'block/{name}_sign': sign_block(wood),
            f'block/{name}_hanging_sign': hanging_sign_block(wood),
            f'gui/signs/{name}': sign_gui(wood),
            f'gui/hanging_signs/{name}': hanging_sign_gui(wood),
            f'entity/boat/{name}': boat_entity(wood, False),
            f'entity/chest_boat/{name}': boat_entity(wood, True),
        })
    for name, image in images.items():
        path = root / f'{name}.png'
        path.parent.mkdir(parents=True, exist_ok=True)
        image.save(path)


if __name__ == '__main__':
    main()
