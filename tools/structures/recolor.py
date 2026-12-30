"""Rebuilds the settlements of Furry World (MIT) from the blocks of the three biomes.

Usage: python tools/structures/recolor.py
"""
import copy
import sys
from pathlib import Path

from nbt import load, save, tag

sys.path.append(str(Path(__file__).resolve().parents[1]))
from core_jar import find_core_jar  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / 'src/main/resources/data/furry_dimension/structure/settlement'
SOURCE = 'data/furry_world/structure/settlement/'
KINDS = {'owo': 'owonite', 'uwu': 'uwunite', 'tot': 'totonite'}

# The first rule that fits is used, for the block itself and everything whose name continues it.
RULES = [
    ('stripped_spruce_log', 'stripped_{}_log'), ('stripped_dark_oak_log', 'stripped_{}_wood'), ('spruce_log', '{}_log'), ('dark_oak_log', '{}_wood'),
    ('oak_log', '{}_log'), ('dark_oak_planks', '{}_cobblestone'), ('dark_oak_stairs', '{}_cobblestone_stairs'), ('dark_oak_slab', '{}_cobblestone_slab'),
    ('spruce', '{}'), ('birch', '{}'), ('potted_spruce_sapling', 'potted_{}_sapling'),
    # Roofs are made of the local bricks.
    ('warped_planks', '{}_stone_bricks'), ('warped', '{}_stone_brick'), ('mangrove', '{}_stone_brick'), ('white_terracotta', 'stripped_{}_wood'),
    ('oak_leaves', '{}_leaves'), ('flowering_azalea_leaves', '{}_leaves'),
    ('mossy_cobblestone', '{}_cobblestone'), ('cobblestone', '{}_cobblestone'), ('chiseled_stone_bricks', '{}_stone_bricks'),
    ('mossy_stone_bricks', '{}_stone_bricks'), ('stone_brick', '{}_stone_brick'), ('polished_andesite', '{}_stone'), ('andesite', '{}_stone'),
    ('stone', '{}_stone'), ('bricks', '{}_stone_bricks'),
    ('coal_ore', '{}_marshmallow_ore'), ('copper_ore', '{}_iron_ore'), ('iron_ore', '{}_iron_ore'), ('coal_block', 'fiery_marshmallow_block'),
]
KEEP = {'stonecutter'}


def restyle(name, kind):
    namespace, path = name.split(':')
    if name == 'furry_world:owonite_ore':
        return f'furry_dimension:{kind}_{KINDS[kind]}_ore'
    if namespace != 'minecraft' or path in KEEP:
        return name
    for source, target in RULES:
        if path == source or path.startswith(source + '_') or path == source + 's':
            return 'furry_dimension:' + target.format(kind) + path[len(source):]
    return name


def restyle_state(state, kind):
    name = state['Name'][1]
    properties = state.get('Properties', (None, {}))[1]
    if name == 'minecraft:lantern' and properties['hanging'][1] == 'false':
        return tag({'Name': 'furry_dimension:marshmallow_torch', 'Properties': {'facing': 'north'}})[1]
    result = dict(state)
    result['Name'] = tag(restyle(name, kind))
    return result


def recolor(root, kind, rename_pool):
    root = copy.deepcopy(root)
    inner, palette = root['palette'][1]
    jigsaws = {index for index, state in enumerate(palette) if state['Name'][1] == 'minecraft:jigsaw'}
    root['palette'] = (root['palette'][0], (inner, [restyle_state(state, kind) for state in palette]))
    for block in root['blocks'][1][1]:
        if block['state'][1] in jigsaws:
            data = block['nbt'][1]
            data['pool'] = tag(rename_pool(data['pool'][1]))
            final = data['final_state'][1]
            data['final_state'] = tag(restyle(final.split('[')[0], kind) + final[len(final.split('[')[0]):])
    return root


# Buildings of captured settlements. The others would only make the mod bigger.
CAPTURED = ['square_small', 'square_medium', *[f'street_{size}_{role}' for size in ('short', 'long') for role in ('guard', 'homes', 'storage')],
            'street_short_pen', 'street_long_pens', 'cottage', 'gable_house', 'hut', 'burrow', 'tall_house', 'smithy', 'bakery', 'watchtower', 'pig_pen',
            'sheep_pen', 'garden', 'pumpkin_patch']


def capture(root):
    """Wolves live where residents and animals used to. The doors are gone, the rest of the damage is done by a processor."""
    root = copy.deepcopy(root)
    palette = root['palette'][1][1]
    palette.append(tag({'Name': 'minecraft:air'})[1])
    air = len(palette) - 1
    for block in root['blocks'][1][1]:
        if palette[block['state'][1]]['Name'][1].endswith(('_door', '_carpet', ':cake')):
            block['state'] = tag(air)
    wolves = []
    for entity in root['entities'][1][1]:
        if entity['nbt'][1]['id'][1].startswith('furry_world:'):
            wolf = {key: entity['nbt'][1][key] for key in ('Pos', 'Rotation') if key in entity['nbt'][1]}
            entity = {**entity, 'nbt': tag({**wolf, 'id': 'furry_world:wolf', 'PersistenceRequired': True})}
            wolves.append(entity)
    root['entities'] = (root['entities'][0], (10 if wolves else 0, wolves))
    return root


def main():
    jar = find_core_jar()
    files = {name[len(SOURCE):-4]: load(jar.read(name)) for name in jar.namelist() if name.startswith(SOURCE) and name.endswith('.nbt')}
    for kind in KINDS:
        for name, root in files.items():
            def rename_pool(pool):
                # Medium settlements only sometimes have a forge. In Furry World the structure decides, here the pool does.
                if pool == 'furry_world:settlement/plots/forge' and not name.startswith('street_big'):
                    pool = 'furry_world:settlement/plots/forge_or_home'
                return pool.replace('furry_world:settlement/', f'furry_dimension:settlement/{kind}/')
            result = recolor(root, kind, rename_pool)
            save(OUT / kind / f'{name}.nbt', result)
            if name in CAPTURED:
                captured = recolor(root, kind, lambda pool: pool.replace('furry_world:settlement/', f'furry_dimension:captured_settlement/{kind}/'))
                save(OUT.parent / 'captured_settlement' / kind / f'{name}.nbt', capture(captured))
    print(len(files), 'buildings in', len(KINDS), 'styles')


if __name__ == '__main__':
    main()
