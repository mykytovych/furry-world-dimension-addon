"""Dungeons: which pieces they have, where they appear and what is inside."""
from blocks import *
from worldgen import BIOMES


def pool(path, *entries, fallback='minecraft:empty'):
    data(f'worldgen/template_pool/{path}', {'fallback': fallback, 'elements': [
        {'weight': weight, 'element': {'element_type': 'minecraft:single_pool_element', 'location': rl(location), 'projection': 'rigid',
                                       'processors': 'minecraft:empty'}} for location, weight in entries]})


def structure_set(path, dungeon, salt, structures, exclusion=None):
    placement = {'type': rl('configured_spread'), 'dungeon': dungeon, 'salt': salt}
    if exclusion:
        placement['exclusion_zone'] = {'other_set': rl(exclusion), 'chunk_count': 6}
    data(f'worldgen/structure_set/{path}', {'structures': [{'structure': rl(name_), 'weight': 1} for name_ in structures], 'placement': placement})


NO_SPAWNS = {category: {'bounding_box': 'piece', 'spawns': []} for category in ('monster', 'ambient', 'underground_water_creature')}


def item(name_, weight, low=1, high=None, **more):
    entry = {'type': 'minecraft:item', 'name': rl(name_), 'weight': weight}
    functions = []
    if high and high > 1:
        functions.append({'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': low, 'max': high}})
    functions += more.get('functions', [])
    if functions:
        entry['functions'] = functions
    return entry


def rolls(low, high=None):
    return low if high is None else {'type': 'minecraft:uniform', 'min': low, 'max': high}


def chest(path, *pools):
    data(f'loot_table/chests/{path}', {'type': 'minecraft:chest', 'pools': [{'rolls': count, 'entries': list(entries)} for count, entries in pools],
                                       'random_sequence': rl(f'chests/{path}')})


ENCHANT = {'function': 'minecraft:enchant_with_levels', 'levels': {'type': 'minecraft:uniform', 'min': 12, 'max': 28}, 'options': '#minecraft:on_random_loot'}


def wolf_den():
    for kind in KINDS:
        base = f'wolf_den/{kind}'
        pool(f'{base}/entrance', (f'{base}/entrance', 1))
        pool(f'{base}/hub', (f'{base}/hub', 1))
        pool(f'{base}/boss', (f'{base}/corridor', 1))
        pool(f'{base}/throne', (f'{base}/throne', 1))
        chambers = [(f'{base}/barracks', 3), (f'{base}/storage', 3), (f'{base}/training', 2)]
        pool(f'{base}/rooms', *chambers, (f'{base}/tunnel', 4))
        pool(f'{base}/chambers', *chambers)
        tag('worldgen/biome', f'has_structure/{kind}_wolf_den', BIOMES[kind])
        data(f'worldgen/structure/{kind}_wolf_den', {
            'type': rl('sunken'), 'biomes': '#' + rl(f'has_structure/{kind}_wolf_den'), 'step': 'underground_structures', 'spawn_overrides': NO_SPAWNS,
            'terrain_adaptation': 'none', 'start_pool': rl(f'{base}/entrance'), 'size': 7, 'depth': 21})
    structure_set('wolf_dens', 'wolf_den', 480219377, [f'{kind}_wolf_den' for kind in KINDS], 'settlements')
    tag('worldgen/structure', 'wolf_dens', *[f'{kind}_wolf_den' for kind in KINDS])

    # Things that wolves have stolen: food, tools and sacks that settlements would like to have back.
    chest('wolf_den', (rolls(4, 7), [
        item('minecraft:bread', 10, 1, 4), item('minecraft:apple', 8, 1, 4), item('minecraft:arrow', 10, 4, 12), item('fiery_marshmallow', 10, 2, 8),
        item('minecraft:iron_ingot', 8, 1, 4), item('minecraft:gold_nugget', 6, 4, 12), item('minecraft:string', 5, 1, 4), item('minecraft:leather', 5, 1, 4),
        item(f'{CORE}:owonite', 5, 1, 3), item(f'{CORE}:totonite', 3, 1, 2), item('minecraft:emerald', 2, 1, 2), item('minecraft:saddle', 2),
        item('minecraft:iron_sword', 2), item('minecraft:shield', 2), item('marshmallow_torch', 6, 4, 10)]),
          (1, [item(f'{CORE}:stolen_sack', 2), {'type': 'minecraft:empty', 'weight': 3}]))
    chest('wolf_den_treasure', (rolls(4, 6), [
        item('minecraft:iron_ingot', 8, 3, 8), item('minecraft:gold_ingot', 6, 2, 6), item(f'{CORE}:owonite', 8, 2, 6), item(f'{CORE}:totonite', 6, 2, 5),
        item(f'{CORE}:uwunite', 2, 1, 2), item('minecraft:diamond', 3, 1, 3), item('minecraft:emerald', 5, 2, 6), item('minecraft:golden_apple', 3, 1, 2),
        item('minecraft:book', 4, functions=[ENCHANT]), item(f'{CORE}:owonite_sword', 2, functions=[ENCHANT]), item('minecraft:experience_bottle', 4, 2, 6)]),
          (rolls(1, 2), [item(f'{CORE}:stolen_sack', 1)]))

    data('loot_table/entities/barbarian_chieftain', {'type': 'minecraft:entity', 'pools': [
        {'rolls': 1, 'entries': [item('chieftain_horn', 1)]},
        {'rolls': 1, 'entries': [item(f'{CORE}:stolen_sack', 1, 1, 2)]},
        {'rolls': 2, 'conditions': [{'condition': 'minecraft:killed_by_player'}],
         'entries': [{'type': 'minecraft:loot_table', 'value': f'{CORE}:entities/wolf/valuables'}]}], 'random_sequence': rl('entities/barbarian_chieftain')})
    flat_item('chieftain_horn')
    asset('models/item/barbarian_chieftain_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})
    name(f'entity.{MOD}.barbarian_chieftain', 'Barbarian Chieftain', 'Ватажок варварів')
    name(f'item.{MOD}.barbarian_chieftain_spawn_egg', 'Barbarian Chieftain Spawn Egg', 'Яйце виклику ватажка варварів')
    name(f'item.{MOD}.chieftain_horn', "Chieftain's Horn", 'Ріг ватажка')
    name(f'item.{MOD}.chieftain_horn.description', 'Barbarian wolves lose heart when they hear it', 'Почувши його, вовки-варвари занепадають духом')


def generate():
    wolf_den()
