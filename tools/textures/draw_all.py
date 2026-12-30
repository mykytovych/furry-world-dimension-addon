"""Draws all textures of the mod and the logo.

Usage: python tools/textures/draw_all.py
"""
import io
import subprocess
import sys
from pathlib import Path

from PIL import Image

sys.path.append(str(Path(__file__).resolve().parents[1]))
from core_jar import find_core_jar  # noqa: E402

FOLDER = Path(__file__).resolve().parent
RESOURCES = FOLDER.parents[1] / 'src/main/resources'
ASSETS = RESOURCES / 'assets/furry_dimension'
TEXTURES = ASSETS / 'textures'


def draw_logo(jar):
    """The portal in its frame, with a tree of each biome behind it."""
    def texture(name):
        return Image.open(TEXTURES / f'{name}.png').convert('RGBA').crop((0, 0, 16, 16))

    frame = Image.open(io.BytesIO(jar.read('assets/furry_world/textures/block/owonite_block_side.png'))).convert('RGBA')
    logo = Image.new('RGBA', (16 * 8, 16 * 6), '#ffc4e4')
    for y in range(96):
        for x in range(128):
            shade = (x + y) / 224
            logo.putpixel((x, y), (int(255 - 60 * shade), int(196 + 20 * shade), int(228 - 10 * shade), 255))
    for x in range(8):
        logo.paste(texture('block/owo_stone' if x < 3 else 'block/uwu_stone' if x < 5 else 'block/tot_stone'), (x * 16, 80))
    portal = texture('block/furry_portal')
    for x in range(2, 6):
        for y in range(5):
            inside = x in (3, 4) and 0 < y < 4
            logo.paste(portal if inside else frame, (x * 16, y * 16))
    for name, x, y in (('block/owo_sapling', 0, 64), ('block/uwu_sapling', 16, 64), ('block/tot_sapling', 96, 64), ('item/marshmallow_torch', 112, 64)):
        image = texture(name)
        logo.alpha_composite(image, (x, y))
    logo.resize((logo.width * 4, logo.height * 4), Image.NEAREST).convert('RGB').save(RESOURCES / 'furry_dimension_logo.png')


def draw_icon():
    """A square picture for the list of mods."""
    icon = Image.new('RGBA', (18, 18), '#ffb8dc')
    icon.alpha_composite(Image.open(TEXTURES / 'item/marshmallow_torch.png').convert('RGBA'), (1, 1))
    icon.resize((180, 180), Image.NEAREST).convert('RGB').save(RESOURCES / 'furry_dimension_icon.png')


def main():
    for script, arguments in (('draw_marshmallow', [TEXTURES]), ('draw_blocks', [TEXTURES]), ('draw_portal', [TEXTURES]), ('draw_temple', [TEXTURES]),
                              ('draw_chieftain', [ASSETS])):
        subprocess.run([sys.executable, FOLDER / f'{script}.py', *map(str, arguments)], check=True)
    draw_logo(find_core_jar())
    draw_icon()


if __name__ == '__main__':
    main()
