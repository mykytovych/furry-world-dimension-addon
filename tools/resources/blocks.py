"""Models, block states, loot tables, recipes, tags and names of simple blocks."""
from common import *

FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


# ---------------------------------------------------------------- models

def model(path, parent, render_type=None, **textures):
    content = {'parent': parent if ':' in parent else 'minecraft:' + parent}
    if render_type:
        content['render_type'] = 'minecraft:' + render_type
    if textures:
        content['textures'] = {key: rl(value) for key, value in textures.items()}
    asset(f'models/{path}', content)


def block_item(block, parent=None):
    asset(f'models/item/{block}', {'parent': rl(f'block/{parent or block}')})


def flat_item(item, texture=None, parent='item/generated'):
    model(f'item/{item}', parent, layer0=texture or f'item/{item}')


def variants(block, states):
    asset(f'blockstates/{block}', {'variants': states})


def single_state(block, path=None):
    variants(block, {'': {'model': rl(f'block/{path or block}')}})


def turned(path, x=0, y=0, uvlock=False):
    result = {'model': rl(f'block/{path}')}
    if x:
        result['x'] = x
    if y % 360:
        result['y'] = y % 360
    if uvlock and (x or y % 360):
        result['uvlock'] = True
    return result


# ---------------------------------------------------------------- loot

def survives():
    return [{'condition': 'minecraft:survives_explosion'}]


def silk_touch():
    return {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {
        'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}


def block_loot(block, *pools):
    data(f'loot_table/blocks/{block}', {'type': 'minecraft:block', 'pools': list(pools), 'random_sequence': rl(f'blocks/{block}')})


def drop_self(block, item=None):
    block_loot(block, {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': rl(item or block)}], 'conditions': survives()})


def drop_with_silk(block, otherwise, functions=()):
    block_loot(block, {'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        {'type': 'minecraft:item', 'name': rl(block), 'conditions': [silk_touch()]},
        {'type': 'minecraft:item', 'name': rl(otherwise), **({'functions': list(functions)} if functions else {'conditions': survives()})},
    ]}]})


# ---------------------------------------------------------------- recipes

def ingredient(value):
    if isinstance(value, (list, tuple)):
        return [ingredient(entry) for entry in value]
    return {'tag': rl(value[1:])} if value.startswith('#') else {'item': rl(value)}


recipes_by_ingredient = {}


def remember(recipe, ingredients):
    """The recipe book shows a recipe as soon as the player has its first ingredient that belongs to this mod."""
    for value in ingredients:
        path = value[1:] if value.startswith('#') else value
        if ':' not in path:
            recipes_by_ingredient.setdefault(value, []).append(rl(recipe))
            return
    raise ValueError(f'{recipe} has no ingredient of this mod')


def recipe_advancements():
    for value, recipes in recipes_by_ingredient.items():
        items = '#' + rl(value[1:]) if value.startswith('#') else rl(value)
        data(f'advancement/recipes/{value.strip("#")}', {
            'parent': 'minecraft:recipes/root',
            'criteria': {'has_ingredient': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': items}]}}},
            'rewards': {'recipes': recipes}})


def shaped(recipe, pattern, result, count=1, category='building', group=None, **key):
    content = {'type': 'minecraft:crafting_shaped', 'category': category, 'pattern': pattern,
               'key': {letter: ingredient(value) for letter, value in key.items()}, 'result': {'id': rl(result), 'count': count}}
    if group:
        content['group'] = group
    remember(recipe, key.values())
    data(f'recipe/{recipe}', content)


def shapeless(recipe, ingredients, result, count=1, category='building', group=None):
    content = {'type': 'minecraft:crafting_shapeless', 'category': category,
               'ingredients': [ingredient(value) for value in ingredients], 'result': {'id': rl(result), 'count': count}}
    if group:
        content['group'] = group
    remember(recipe, ingredients)
    data(f'recipe/{recipe}', content)


def stonecutting(source, result, count=1):
    remember(f'{result}_from_{source}_stonecutting', [source])
    data(f'recipe/{result}_from_{source}_stonecutting', {
        'type': 'minecraft:stonecutting', 'ingredient': ingredient(source), 'result': {'id': rl(result), 'count': count}})


def smelting(recipe, source, result, experience, category='misc', blasting=False, group=None):
    for kind, time in [('smelting', 200)] + ([('blasting', 100)] if blasting else []):
        content = {'type': f'minecraft:{kind}', 'category': category, 'cookingtime': time, 'experience': experience,
                   'ingredient': ingredient(source), 'result': {'id': rl(result)}}
        if group:
            content['group'] = group
        remember(f'{recipe}_from_{kind}', [source])
        data(f'recipe/{recipe}_from_{kind}', content)


# ---------------------------------------------------------------- whole blocks

def cube(block, texture=None, loot=True):
    model(f'block/{block}', 'block/cube_all', all=f'block/{texture or block}')
    single_state(block)
    block_item(block)
    if loot:
        drop_self(block)


def stairs(block, texture):
    for suffix, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
        model(f'block/{block}{suffix}', f'block/{parent}', bottom=texture, top=texture, side=texture)
    states = {}
    for facing, y in {'east': 0, 'south': 90, 'west': 180, 'north': 270}.items():
        for half in ('bottom', 'top'):
            x = 180 if half == 'top' else 0
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                corner = '' if shape == 'straight' else '_' + shape.split('_')[0]
                turn = 0
                if half == 'bottom' and shape.endswith('left'):
                    turn = 270
                if half == 'top' and shape.endswith('right'):
                    turn = 90
                states[f'facing={facing},half={half},shape={shape}'] = turned(block + corner, x, y + turn, True)
    variants(block, states)
    block_item(block)
    drop_self(block)


def slab(block, texture, full):
    model(f'block/{block}', 'block/slab', bottom=texture, top=texture, side=texture)
    model(f'block/{block}_top', 'block/slab_top', bottom=texture, top=texture, side=texture)
    variants(block, {'type=bottom': turned(block), 'type=top': turned(block + '_top'), 'type=double': turned(full)})
    block_item(block)
    block_loot(block, {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': rl(block), 'functions': [
        {'function': 'minecraft:set_count', 'count': 2, 'add': False, 'conditions': [
            {'condition': 'minecraft:block_state_property', 'block': rl(block), 'properties': {'type': 'double'}}]},
        {'function': 'minecraft:explosion_decay'}]}]})


def wall(block, texture):
    model(f'block/{block}_post', 'block/template_wall_post', wall=texture)
    model(f'block/{block}_side', 'block/template_wall_side', wall=texture)
    model(f'block/{block}_side_tall', 'block/template_wall_side_tall', wall=texture)
    model(f'block/{block}_inventory', 'block/wall_inventory', wall=texture)
    parts = [{'when': {'up': 'true'}, 'apply': turned(block + '_post')}]
    for height, suffix in (('low', '_side'), ('tall', '_side_tall')):
        for facing, y in FACING_Y.items():
            parts.append({'when': {facing: height}, 'apply': {**turned(block + suffix, 0, y), 'uvlock': True}})
    asset(f'blockstates/{block}', {'multipart': parts})
    block_item(block, block + '_inventory')
    drop_self(block)


def button(block, texture):
    for suffix, parent in (('', 'button'), ('_pressed', 'button_pressed'), ('_inventory', 'button_inventory')):
        model(f'block/{block}{suffix}', f'block/{parent}', texture=texture)
    states = {}
    for face, x in (('floor', 0), ('wall', 90), ('ceiling', 180)):
        for facing, y in FACING_Y.items():
            for powered in ('false', 'true'):
                turn = y + 180 if face == 'ceiling' else y
                state = turned(block + ('_pressed' if powered == 'true' else ''), x, turn)
                if face == 'wall':
                    state['uvlock'] = True
                states[f'face={face},facing={facing},powered={powered}'] = state
    variants(block, states)
    block_item(block, block + '_inventory')
    drop_self(block)


def pressure_plate(block, texture):
    model(f'block/{block}', 'block/pressure_plate_up', texture=texture)
    model(f'block/{block}_down', 'block/pressure_plate_down', texture=texture)
    variants(block, {'powered=false': turned(block), 'powered=true': turned(block + '_down')})
    block_item(block)
    drop_self(block)


def pillar(block, side, end):
    model(f'block/{block}', 'block/cube_column', side=side, end=end)
    model(f'block/{block}_horizontal', 'block/cube_column_horizontal', side=side, end=end)
    variants(block, {'axis=y': turned(block), 'axis=z': turned(block + '_horizontal', 90), 'axis=x': turned(block + '_horizontal', 90, 90)})
    block_item(block)
    drop_self(block)


def fence(block, texture):
    model(f'block/{block}_post', 'block/fence_post', texture=texture)
    model(f'block/{block}_side', 'block/fence_side', texture=texture)
    model(f'block/{block}_inventory', 'block/fence_inventory', texture=texture)
    parts = [{'apply': turned(block + '_post')}]
    for facing, y in FACING_Y.items():
        parts.append({'when': {facing: 'true'}, 'apply': {**turned(block + '_side', 0, y), 'uvlock': True}})
    asset(f'blockstates/{block}', {'multipart': parts})
    block_item(block, block + '_inventory')
    drop_self(block)


def fence_gate(block, texture):
    for suffix in ('', '_open', '_wall', '_wall_open'):
        model(f'block/{block}{suffix}', f'block/template_fence_gate{suffix}', texture=texture)
    states = {}
    for facing, y in {'south': 0, 'west': 90, 'north': 180, 'east': 270}.items():
        for in_wall in ('false', 'true'):
            for opened in ('false', 'true'):
                path = block + ('_wall' if in_wall == 'true' else '') + ('_open' if opened == 'true' else '')
                states[f'facing={facing},in_wall={in_wall},open={opened}'] = {**turned(path, 0, y), 'uvlock': True}
    variants(block, states)
    block_item(block)
    drop_self(block)


def door(block):
    for half in ('bottom', 'top'):
        for hinge in ('left', 'right'):
            for opened in ('', '_open'):
                model(f'block/{block}_{half}_{hinge}{opened}', f'block/door_{half}_{hinge}{opened}', 'cutout',
                      bottom=f'block/{block}_bottom', top=f'block/{block}_top')
    states = {}
    for facing, y in {'east': 0, 'south': 90, 'west': 180, 'north': 270}.items():
        for half, part in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for opened in ('false', 'true'):
                    turn = 0 if opened == 'false' else 90 if hinge == 'left' else 270
                    path = f'{block}_{part}_{hinge}' + ('_open' if opened == 'true' else '')
                    states[f'facing={facing},half={half},hinge={hinge},open={opened}'] = turned(path, 0, y + turn)
    variants(block, states)
    flat_item(block)
    block_loot(block, {'rolls': 1, 'conditions': survives(), 'entries': [{'type': 'minecraft:item', 'name': rl(block), 'conditions': [
        {'condition': 'minecraft:block_state_property', 'block': rl(block), 'properties': {'half': 'lower'}}]}]})


def trapdoor(block):
    for suffix in ('bottom', 'top', 'open'):
        model(f'block/{block}_{suffix}', f'block/template_orientable_trapdoor_{suffix}', 'cutout', texture=f'block/{block}')
    states = {}
    for facing, y in FACING_Y.items():
        states[f'facing={facing},half=bottom,open=false'] = turned(block + '_bottom', 0, y)
        states[f'facing={facing},half=top,open=false'] = turned(block + '_top', 0, y)
        states[f'facing={facing},half=bottom,open=true'] = turned(block + '_open', 0, y)
        states[f'facing={facing},half=top,open=true'] = turned(block + '_open', 180, y + 180)
    variants(block, states)
    block_item(block, block + '_bottom')
    drop_self(block)
