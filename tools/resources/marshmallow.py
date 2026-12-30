"""The fiery marshmallow, its block and its torch."""
from blocks import *


def box(start, end, faces, **extra):
    """A model element. Faces are given as name -> (texture, uv)."""
    return {'from': list(start), 'to': list(end), **extra,
            'faces': {face: {'uv': uv, 'texture': '#' + texture} for face, (texture, uv) in faces.items()}}


FACE, SIDE, TOP, BOTTOM = [0, 0, 8, 8], [8, 0, 14, 8], [0, 8, 8, 14], [8, 8, 16, 14]
STICK, STICK_END = [14, 0, 16, 5], [14, 0, 16, 2]


def around(texture, uv, *faces):
    return {face: (texture, uv) for face in faces}


SIDES = ('north', 'east', 'south', 'west')


def body(x, z, turned_east=False):
    """The marshmallow with raised arms. By default he looks north and has a second face on the back."""
    faces, plain = ('north', 'south'), ('east', 'west')
    if turned_east:
        faces, plain = plain, faces
    width, depth = (6, 8) if turned_east else (8, 6)
    elements = [box((x, 5, z), (x + width, 13, z + depth), {
        **around('torch', FACE, *faces), **around('torch', SIDE, *plain), 'up': ('torch', TOP), 'down': ('torch', BOTTOM)})]
    if turned_east:
        elements[0]['faces']['up']['rotation'] = elements[0]['faces']['down']['rotation'] = 90
    middle = (z + depth / 2 if turned_east else x + width / 2)
    across = (x + width / 2 if turned_east else z + depth / 2) - 0.5
    for near, bottom, top, tone in ((4, 8, 9, 1), (5, 8, 10, 0), (6, 10, 13, 0)):
        for start in (middle + near, middle - near - 1):
            uv = [tone, 14, tone + 1, 15]
            low, high = ((across, bottom, start), (across + 1, top, start + 1)) if turned_east else ((start, bottom, across), (start + 1, top, across + 1))
            elements.append(box(low, high, around('torch', uv, *SIDES, 'up', 'down')))
    cx, cz = x + width / 2, z + depth / 2
    flame = [4, 10, 12, 16]
    elements.append(box((cx - 4, 13, cz), (cx + 4, 19, cz), around('flame', flame, 'north', 'south'), shade=False))
    elements.append(box((cx, 13, cz - 4), (cx, 19, cz + 4), around('flame', flame, 'east', 'west'), shade=False))
    return elements


def generate():
    flat_item('fiery_marshmallow')
    model('block/fiery_marshmallow_block', 'block/cube_column', side='block/fiery_marshmallow_block_side', end='block/fiery_marshmallow_block_top')
    single_state('fiery_marshmallow_block')
    block_item('fiery_marshmallow_block')
    drop_self('fiery_marshmallow_block')
    tag('block', 'minecraft:mineable/pickaxe', 'fiery_marshmallow_block')

    textures = {'torch': rl('block/marshmallow_torch'), 'flame': rl('block/marshmallow_torch_flame'), 'particle': rl('block/marshmallow_torch')}
    stick = {**around('torch', STICK, *SIDES), 'down': ('torch', STICK_END)}
    asset('models/block/marshmallow_torch', {
        'parent': 'minecraft:block/block', 'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': textures,
        'elements': [box((7, 0, 7), (9, 5, 9), stick), *body(4, 5)]})
    # On a wall he looks away from it and sits on a peg.
    asset('models/block/marshmallow_wall_torch', {
        'parent': 'minecraft:block/block', 'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': textures,
        'elements': [box((3, 0, 7), (5, 5, 9), stick), box((0, 1, 7), (3, 3, 9), around('torch', [14, 0, 16, 3], *SIDES, 'up', 'down')), *body(1, 4, True)]})
    variants('marshmallow_torch', {f'facing={facing}': turned('marshmallow_torch', 0, y) for facing, y in FACING_Y.items()})
    variants('marshmallow_wall_torch', {f'facing={facing}': turned('marshmallow_wall_torch', 0, y - 90) for facing, y in FACING_Y.items()})
    flat_item('marshmallow_torch')
    drop_self('marshmallow_torch')
    tag('block', 'minecraft:wall_post_override', 'marshmallow_torch')

    marshmallow = 'fiery_marshmallow'
    shaped('marshmallow_torch', ['X', '#'], 'marshmallow_torch', 4, 'misc', X=marshmallow, **{'#': 'minecraft:stick'})
    shaped('soul_torch', ['X', '#', 'S'], 'minecraft:soul_torch', 4, 'misc', X=marshmallow, **{'#': 'minecraft:stick', 'S': '#minecraft:soul_fire_base_blocks'})
    shapeless('fire_charge', ['minecraft:gunpowder', 'minecraft:blaze_powder', marshmallow], 'minecraft:fire_charge', 3, 'misc')
    shaped('fiery_marshmallow_block', ['###', '###', '###'], 'fiery_marshmallow_block', **{'#': marshmallow})
    shapeless('fiery_marshmallow_from_block', ['fiery_marshmallow_block'], marshmallow, 9, 'misc')
    smelting(marshmallow, '#marshmallow_ores', marshmallow, 0.1, blasting=True)
    # Campfires and everything else that takes any coal.
    tag('item', 'minecraft:coals', marshmallow)
    both_tags('c:storage_blocks/fiery_marshmallow', 'fiery_marshmallow_block')
    both_tags('c:storage_blocks', '#c:storage_blocks/fiery_marshmallow')

    name(f'item.{MOD}.fiery_marshmallow', 'Fiery Marshmallow', 'Горючий маршмеллоу')
    name(f'block.{MOD}.fiery_marshmallow_block', 'Block of Fiery Marshmallow', 'Блок горючого маршмеллоу')
    name(f'block.{MOD}.marshmallow_torch', 'Marshmallow Torch', 'Маршмеллоу-факел')
    name(f'block.{MOD}.marshmallow_wall_torch', 'Marshmallow Wall Torch', 'Настінний маршмеллоу-факел')
