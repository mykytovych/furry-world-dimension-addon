"""The stone, ore and wood families of the three biomes."""
from blocks import *

EN = {'owo': 'OwO', 'uwu': 'UwU', 'tot': 'ToT'}
MINERAL_NAMES = {'owonite': ('Owonite', 'ОвОнітова'), 'uwunite': ('UwUnite', 'УвУнітова'), 'totonite': ('ToTonite', 'ТоТонітова')}


def ore(block, stone, overlay, drop, tool=None, functions=None):
    asset(f'models/block/{block}', {'parent': rl('block/ore_overlay', CORE), 'textures': {'base': rl(f'block/{stone}'), 'overlay': overlay}})
    single_state(block)
    block_item(block)
    drop_with_silk(block, drop, functions or [
        FORTUNE, EXPLOSION])
    tag('block', 'minecraft:mineable/pickaxe', block)
    if tool:
        tag('block', f'minecraft:needs_{tool}_tool', block)


def several(low, high):
    return {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': low, 'max': high}, 'add': False}


FORTUNE = {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}
FORTUNE_ONE_MORE = {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:uniform_bonus_count',
                    'parameters': {'bonusMultiplier': 1}}
EXPLOSION = {'function': 'minecraft:explosion_decay'}


def vanilla_ore(kind, mineral, drop, tool, functions, experience, names):
    """An ore of the Overworld in local stone."""
    block = f'{kind}_{mineral}_ore'
    ore(block, f'{kind}_stone', rl(f'block/{mineral}_ore_overlay'), drop, tool, [*functions, EXPLOSION])
    both_tags(f'minecraft:{mineral}_ores', block)
    both_tags(f'c:ores/{mineral}', block)
    smelting(f'{drop.split(":")[1]}_from_{block}', block, drop, experience, blasting=True, group=drop.split(':')[1])
    name(f'block.{MOD}.{block}', f'{EN[kind]} {names[0]} Ore', f'{names[1]} руда в {EN[kind]}-камені')


def stone_family(kind):
    stone, cobble, brick = f'{kind}_stone', f'{kind}_cobblestone', f'{kind}_stone_bricks'
    en = EN[kind]
    cube(stone, loot=False)
    drop_with_silk(stone, cobble)
    cube(cobble)
    cube(brick)
    groups = {
        f'{kind}_stone': (stone, ('stairs', 'slab')),
        f'{kind}_cobblestone': (cobble, ('stairs', 'slab', 'wall')),
        f'{kind}_stone_brick': (brick, ('stairs', 'slab', 'wall')),
    }
    for prefix, (full, shapes) in groups.items():
        texture = f'block/{full}'
        for shape in shapes:
            block = f'{prefix}_{shape}'
            {'stairs': lambda: stairs(block, texture), 'slab': lambda: slab(block, texture, full), 'wall': lambda: wall(block, texture)}[shape]()
            both_tags('minecraft:' + {'stairs': 'stairs', 'slab': 'slabs', 'wall': 'walls'}[shape], block)
            tag('block', 'minecraft:mineable/pickaxe', block)
            pattern, count = {'stairs': (['#  ', '## ', '###'], 4), 'slab': (['###'], 6), 'wall': (['###', '###'], 6)}[shape]
            shaped(block, pattern, block, count, 'misc' if shape == 'wall' else 'building', **{'#': full})
            stonecutting(full, block, 2 if shape == 'slab' else 1)
            if full == brick:
                stonecutting(stone, block, 2 if shape == 'slab' else 1)
    stonecutting(stone, brick)
    shaped(brick, ['##', '##'], brick, 4, **{'#': stone})
    smelting(stone, cobble, stone, 0.1, 'blocks')
    button(f'{kind}_stone_button', f'block/{stone}')
    pressure_plate(f'{kind}_stone_pressure_plate', f'block/{stone}')
    shapeless(f'{kind}_stone_button', [stone], f'{kind}_stone_button', category='redstone')
    shaped(f'{kind}_stone_pressure_plate', ['##'], f'{kind}_stone_pressure_plate', category='redstone', **{'#': stone})

    tag('block', 'minecraft:mineable/pickaxe', stone, cobble, brick, f'{kind}_stone_button', f'{kind}_stone_pressure_plate')
    both_tags('minecraft:stone_bricks', brick)
    both_tags('minecraft:stone_buttons', f'{kind}_stone_button')
    tag('block', 'minecraft:stone_pressure_plates', f'{kind}_stone_pressure_plate')
    # The stone itself behaves like the stone of the Overworld, but vanilla ores in gray stone would look out of place in it.
    tag('block', 'minecraft:base_stone_overworld', stone)
    tag('block', 'minecraft:goats_spawnable_on', stone)
    tag('block', 'minecraft:snaps_goat_horn', stone)
    both_tags('stones', stone)
    both_tags('cobblestones', cobble)

    genitive = f'{en}-каменю'
    name(f'block.{MOD}.{stone}', f'{en} Stone', f'{en}-камінь')
    name(f'block.{MOD}.{stone}_stairs', f'{en} Stone Stairs', f'Сходи з {genitive}')
    name(f'block.{MOD}.{stone}_slab', f'{en} Stone Slab', f'Плита з {genitive}')
    name(f'block.{MOD}.{stone}_button', f'{en} Stone Button', f'Кнопка з {genitive}')
    name(f'block.{MOD}.{stone}_pressure_plate', f'{en} Stone Pressure Plate', f'Натискна плита з {genitive}')
    name(f'block.{MOD}.{cobble}', f'{en} Cobblestone', f'{en}-кругляк')
    name(f'block.{MOD}.{cobble}_stairs', f'{en} Cobblestone Stairs', f'Сходи з {en}-кругляку')
    name(f'block.{MOD}.{cobble}_slab', f'{en} Cobblestone Slab', f'Плита з {en}-кругляку')
    name(f'block.{MOD}.{cobble}_wall', f'{en} Cobblestone Wall', f'Стіна з {en}-кругляку')
    name(f'block.{MOD}.{brick}', f'{en} Stone Bricks', f'{en}-цегла')
    name(f'block.{MOD}.{kind}_stone_brick_stairs', f'{en} Stone Brick Stairs', f'Сходи з {en}-цегли')
    name(f'block.{MOD}.{kind}_stone_brick_slab', f'{en} Stone Brick Slab', f'Плита з {en}-цегли')
    name(f'block.{MOD}.{kind}_stone_brick_wall', f'{en} Stone Brick Wall', f'Стіна з {en}-цегли')

    # Ores.
    marshmallow, iron = f'{kind}_marshmallow_ore', f'{kind}_iron_ore'
    ore(marshmallow, stone, rl('block/fiery_marshmallow_ore_overlay'), 'fiery_marshmallow', functions=[several(2, 4), FORTUNE, EXPLOSION])
    ore(iron, stone, rl('block/iron_ore_overlay'), 'minecraft:raw_iron', 'stone')
    vanilla_ore(kind, 'redstone', 'minecraft:redstone', 'iron', [several(4, 5), FORTUNE_ONE_MORE], 0.7, ('Redstone', 'Редстоунова'))
    vanilla_ore(kind, 'lapis', 'minecraft:lapis_lazuli', 'stone', [several(4, 9), FORTUNE], 0.2, ('Lapis Lazuli', 'Лазуритова'))
    vanilla_ore(kind, 'emerald', 'minecraft:emerald', 'iron', [FORTUNE], 1.0, ('Emerald', 'Смарагдова'))
    for mineral, names in MINERAL_NAMES.items():
        block = f'{kind}_{mineral}_ore'
        ore(block, stone, rl(f'block/{mineral}_ore_overlay', CORE), f'{CORE}:{mineral}', 'diamond' if mineral == 'uwunite' else 'iron')
        both_tags(f'c:ores/{mineral}', block)
        smelting(f'{mineral}_from_{block}', block, f'{CORE}:{mineral}', 1.0, blasting=True, group=mineral)
        name(f'block.{MOD}.{block}', f'{en} {names[0]} Ore', f'{names[1]} руда в {en}-камені')
    tag('block', 'minecraft:iron_ores', iron)
    tag('item', 'minecraft:iron_ores', iron)
    both_tags('marshmallow_ores', marshmallow)
    both_tags('c:ores/iron', iron)
    both_tags('c:ores', '#marshmallow_ores')
    smelting(f'iron_ingot_from_{iron}', iron, 'minecraft:iron_ingot', 0.7, blasting=True, group='iron_ingot')
    name(f'block.{MOD}.{marshmallow}', f'{en} Marshmallow Ore', f'Маршмеллова руда в {en}-камені')
    name(f'block.{MOD}.{iron}', f'{en} Iron Ore', f'Залізна руда в {en}-камені')


def wood_family(kind):
    en = EN[kind]
    log, wood, stripped_log, stripped_wood = f'{kind}_log', f'{kind}_wood', f'stripped_{kind}_log', f'stripped_{kind}_wood'
    planks, leaves, sapling = f'{kind}_planks', f'{kind}_leaves', f'{kind}_sapling'
    texture = f'block/{planks}'
    pillar(log, f'block/{log}', f'block/{log}_top')
    pillar(wood, f'block/{log}', f'block/{log}')
    pillar(stripped_log, f'block/{stripped_log}', f'block/{stripped_log}_top')
    pillar(stripped_wood, f'block/{stripped_log}', f'block/{stripped_log}')
    cube(planks)
    stairs(f'{kind}_stairs', texture)
    slab(f'{kind}_slab', texture, planks)
    fence(f'{kind}_fence', texture)
    fence_gate(f'{kind}_fence_gate', texture)
    door(f'{kind}_door')
    trapdoor(f'{kind}_trapdoor')
    button(f'{kind}_button', texture)
    pressure_plate(f'{kind}_pressure_plate', texture)

    model(f'block/{leaves}', 'block/leaves', 'cutout_mipped', all=f'block/{leaves}')
    single_state(leaves)
    block_item(leaves)
    shears = {'condition': 'minecraft:any_of', 'terms': [{'condition': 'minecraft:match_tool', 'predicate': {'items': 'minecraft:shears'}}, silk_touch()]}
    extra = [{'rolls': 1, 'conditions': [{'condition': 'minecraft:inverted', 'term': shears}], 'entries': [
        {'type': 'minecraft:item', 'name': 'minecraft:stick', 'conditions': [
            {'condition': 'minecraft:table_bonus', 'enchantment': 'minecraft:fortune', 'chances': [0.02, 0.022222223, 0.025, 0.033333335, 0.1]}],
         'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 2}, 'add': False},
                       {'function': 'minecraft:explosion_decay'}]}]}]
    block_loot(leaves, {'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
        {'type': 'minecraft:item', 'name': rl(leaves), 'conditions': [shears]},
        {'type': 'minecraft:item', 'name': rl(sapling), 'conditions': [*survives(), {
            'condition': 'minecraft:table_bonus', 'enchantment': 'minecraft:fortune', 'chances': [0.05, 0.0625, 0.083333336, 0.1]}]}]}]}, *extra)

    model(f'block/{sapling}', 'block/cross', 'cutout', cross=f'block/{sapling}')
    single_state(sapling)
    flat_item(sapling, f'block/{sapling}')
    drop_self(sapling)
    model(f'block/potted_{sapling}', 'block/flower_pot_cross', 'cutout', plant=f'block/{sapling}')
    single_state(f'potted_{sapling}')
    block_loot(f'potted_{sapling}', *[{'rolls': 1, 'conditions': survives(), 'entries': [{'type': 'minecraft:item', 'name': item}]}
                                      for item in ('minecraft:flower_pot', rl(sapling))])

    for sign, wall_sign, particle in ((f'{kind}_sign', f'{kind}_wall_sign', planks), (f'{kind}_hanging_sign', f'{kind}_wall_hanging_sign', stripped_log)):
        asset(f'models/block/{sign}', {'textures': {'particle': rl(f'block/{particle}')}})
        single_state(sign)
        single_state(wall_sign, sign)
        flat_item(sign)
        drop_self(sign)
    flat_item(f'{kind}_boat')
    flat_item(f'{kind}_chest_boat')

    shapeless(planks, [f'#{kind}_logs'], planks, 4, group='planks')
    shaped(wood, ['##', '##'], wood, 3, group='bark', **{'#': log})
    shaped(stripped_wood, ['##', '##'], stripped_wood, 3, group='bark', **{'#': stripped_log})
    shaped(f'{kind}_stairs', ['#  ', '## ', '###'], f'{kind}_stairs', 4, group='wooden_stairs', **{'#': planks})
    shaped(f'{kind}_slab', ['###'], f'{kind}_slab', 6, group='wooden_slab', **{'#': planks})
    shaped(f'{kind}_fence', ['#/#', '#/#'], f'{kind}_fence', 3, 'misc', 'wooden_fence', **{'#': planks, '/': 'minecraft:stick'})
    shaped(f'{kind}_fence_gate', ['/#/', '/#/'], f'{kind}_fence_gate', 1, 'redstone', 'wooden_fence_gate', **{'#': planks, '/': 'minecraft:stick'})
    shaped(f'{kind}_door', ['##', '##', '##'], f'{kind}_door', 3, 'redstone', 'wooden_door', **{'#': planks})
    shaped(f'{kind}_trapdoor', ['###', '###'], f'{kind}_trapdoor', 2, 'redstone', 'wooden_trapdoor', **{'#': planks})
    shapeless(f'{kind}_button', [planks], f'{kind}_button', category='redstone', group='wooden_button')
    shaped(f'{kind}_pressure_plate', ['##'], f'{kind}_pressure_plate', 1, 'redstone', 'wooden_pressure_plate', **{'#': planks})
    shaped(f'{kind}_sign', ['###', '###', ' / '], f'{kind}_sign', 3, 'misc', 'wooden_sign', **{'#': planks, '/': 'minecraft:stick'})
    shaped(f'{kind}_hanging_sign', ['X X', '###', '###'], f'{kind}_hanging_sign', 6, 'misc', 'hanging_sign', **{'#': stripped_log, 'X': CHAIN})
    shaped(f'{kind}_boat', ['# #', '###'], f'{kind}_boat', 1, 'misc', 'boat', **{'#': planks})
    shapeless(f'{kind}_chest_boat', ['minecraft:chest', f'{kind}_boat'], f'{kind}_chest_boat', category='misc', group='chest_boat')

    both_tags(f'{kind}_logs', log, wood, stripped_log, stripped_wood)
    both_tags('minecraft:logs_that_burn', f'#{kind}_logs')
    tag('block', 'minecraft:overworld_natural_logs', log)
    for vanilla, block in (('planks', planks), ('wooden_stairs', f'{kind}_stairs'), ('wooden_slabs', f'{kind}_slab'), ('wooden_fences', f'{kind}_fence'),
                           ('fence_gates', f'{kind}_fence_gate'), ('wooden_doors', f'{kind}_door'), ('wooden_trapdoors', f'{kind}_trapdoor'),
                           ('wooden_buttons', f'{kind}_button'), ('wooden_pressure_plates', f'{kind}_pressure_plate'), ('leaves', leaves), ('saplings', sapling)):
        both_tags('minecraft:' + vanilla, block)
    both_tags('c:fence_gates/wooden', f'{kind}_fence_gate')
    both_tags('c:stripped_logs', stripped_log)
    both_tags('c:stripped_woods', stripped_wood)
    tag('block', 'minecraft:mineable/hoe', leaves)
    tag('block', 'minecraft:flower_pots', f'potted_{sapling}')
    tag('block', 'minecraft:standing_signs', f'{kind}_sign')
    tag('block', 'minecraft:wall_signs', f'{kind}_wall_sign')
    tag('block', 'minecraft:ceiling_hanging_signs', f'{kind}_hanging_sign')
    tag('block', 'minecraft:wall_hanging_signs', f'{kind}_wall_hanging_sign')
    tag('item', 'minecraft:signs', f'{kind}_sign')
    tag('item', 'minecraft:hanging_signs', f'{kind}_hanging_sign')
    tag('item', 'minecraft:boats', f'{kind}_boat')
    tag('item', 'minecraft:chest_boats', f'{kind}_chest_boat')

    of = f'{en}-дерева'
    for block, english, ukrainian in (
            (log, 'Log', f'{en}-колода'), (wood, 'Wood', f'{en}-деревина'), (planks, 'Planks', f'{en}-дошки'),
            (f'{kind}_stairs', 'Stairs', f'Сходи з {of}'), (f'{kind}_slab', 'Slab', f'Плита з {of}'), (f'{kind}_fence', 'Fence', f'Паркан з {of}'),
            (f'{kind}_fence_gate', 'Fence Gate', f'Хвіртка з {of}'), (f'{kind}_door', 'Door', f'Двері з {of}'), (f'{kind}_trapdoor', 'Trapdoor', f'Люк з {of}'),
            (f'{kind}_button', 'Button', f'Кнопка з {of}'), (f'{kind}_pressure_plate', 'Pressure Plate', f'Натискна плита з {of}'),
            (leaves, 'Leaves', f'{en}-листя'), (sapling, 'Sapling', f'Саджанець {of}'), (f'{kind}_sign', 'Sign', f'Табличка з {of}'),
            (f'{kind}_wall_sign', 'Wall Sign', f'Настінна табличка з {of}'), (f'{kind}_hanging_sign', 'Hanging Sign', f'Підвісна табличка з {of}'),
            (f'{kind}_wall_hanging_sign', 'Wall Hanging Sign', f'Настінна підвісна табличка з {of}')):
        name(f'block.{MOD}.{block}', f'{en} {english}', ukrainian)
    name(f'block.{MOD}.{stripped_log}', f'Stripped {en} Log', f'Обтесана {en}-колода')
    name(f'block.{MOD}.{stripped_wood}', f'Stripped {en} Wood', f'Обтесана {en}-деревина')
    name(f'block.{MOD}.potted_{sapling}', f'Potted {en} Sapling', f'Саджанець {of} у горщику')
    name(f'entity.{MOD}.{kind}_boat', f'{en} Boat', f'Човен з {of}')
    name(f'entity.{MOD}.{kind}_chest_boat', f'{en} Boat with Chest', f'Човен зі скринею з {of}')
    name(f'item.{MOD}.{kind}_boat', f'{en} Boat', f'Човен з {of}')
    name(f'item.{MOD}.{kind}_chest_boat', f'{en} Boat with Chest', f'Човен зі скринею з {of}')


CHAIN = 'minecraft:iron_chain'


def shared_stone_recipes():
    """Vanilla recipes that only take gray stone. Those with cobblestone take ours by their tags."""
    both_tags('c:stones', '#stones')
    both_tags('c:cobblestones/normal', '#cobblestones')
    tag('item', 'minecraft:stone_crafting_materials', '#cobblestones')
    tag('item', 'minecraft:stone_tool_materials', '#cobblestones')
    shaped('comparator', [' # ', '#X#', 'III'], 'minecraft:comparator', 1, 'redstone',
           **{'#': 'minecraft:redstone_torch', 'X': 'minecraft:quartz', 'I': '#stones'})
    shaped('repeater', ['#X#', 'III'], 'minecraft:repeater', 1, 'redstone', **{'#': 'minecraft:redstone_torch', 'X': 'minecraft:redstone', 'I': '#stones'})
    shaped('stonecutter', [' I ', '###'], 'minecraft:stonecutter', 1, 'misc', **{'I': 'minecraft:iron_ingot', '#': '#stones'})
    smelting('smooth_stone', '#stones', 'minecraft:smooth_stone', 0.1, 'blocks')
