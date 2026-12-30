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


def temple_blocks():
    cube('tear_tiles')
    cube('cracked_tear_tiles')
    cube('tear_seal', loot=False)
    tag('block', 'minecraft:mineable/pickaxe', 'tear_tiles', 'cracked_tear_tiles')
    stonecutting('tot_stone', 'tear_tiles')
    shapeless('cracked_tear_tiles', ['tear_tiles', 'tear_tiles', 'tear_tiles', 'tear_tiles', 'minecraft:gunpowder'], 'cracked_tear_tiles', 4)
    for mood in KINDS:
        model(f'block/mood_mural_{mood}', 'block/cube_all', all=f'block/mood_mural_{mood}')
        whole = lambda uv, texture='stone': {'uv': uv, 'texture': '#' + texture}

        def box(start, end, front=None):
            width, height, depth = (end[i] - start[i] for i in range(3))
            faces = {side: whole([0, 0, width, height]) for side in ('north', 'south')}
            faces.update({side: whole([0, 0, depth, height]) for side in ('east', 'west')})
            faces.update({side: whole([0, 0, width, depth]) for side in ('up', 'down')})
            if front:
                faces['north'] = whole(front, 'face')
            return {'from': start, 'to': end, 'faces': faces}

        asset(f'models/block/mood_statue_{mood}', {
            'parent': 'minecraft:block/block',
            'textures': {'stone': rl('block/mood_statue'), 'face': rl(f'block/mood_statue_{mood}'), 'particle': rl('block/mood_statue')},
            'elements': [box([2, 0, 2], [14, 3, 14]), box([4, 3, 5], [12, 7, 11]), box([3, 7, 3], [13, 15, 13], [0, 0, 10, 8]),
                         box([3, 15, 6], [6, 18, 9]), box([10, 15, 6], [13, 18, 9])]})
    variants('mood_mural', {f'mood={mood}': turned(f'mood_mural_{mood}') for mood in KINDS})
    variants('mood_statue', {f'facing={facing},mood={mood}': turned(f'mood_statue_{mood}', 0, y) for facing, y in FACING_Y.items() for mood in KINDS})
    block_item('mood_mural', 'mood_mural_tot')
    block_item('mood_statue', 'mood_statue_tot')
    flat_item('comforting_tear')
    name(f'block.{MOD}.tear_tiles', 'Tear Tiles', 'Сльозяні плити')
    name(f'block.{MOD}.cracked_tear_tiles', 'Cracked Tear Tiles', 'Тріснуті сльозяні плити')
    name(f'block.{MOD}.tear_seal', 'Tear Seal', 'Сльозяна печать')
    name(f'block.{MOD}.mood_mural', 'Mood Mural', 'Фреска настрою')
    name(f'block.{MOD}.mood_statue', 'Mood Statue', 'Статуя настрою')
    name(f'item.{MOD}.comforting_tear', 'Comforting Tear', 'Сльоза полегшення')
    name(f'item.{MOD}.comforting_tear.description', 'Removes bad effects, heals and lets you breathe underwater',
         'Знімає погані ефекти, лікує й дає дихати під водою')


TEMPLES = 4


def temple():
    pool('temple_of_tears', *[(f'temple_of_tears/temple_{number}', 1) for number in range(TEMPLES)])
    tag('worldgen/biome', 'has_structure/temple_of_tears', BIOMES['tot'])
    data('worldgen/structure/temple_of_tears', {
        'type': rl('sunken'), 'biomes': '#' + rl('has_structure/temple_of_tears'), 'step': 'underground_structures', 'spawn_overrides': NO_SPAWNS,
        'terrain_adaptation': 'none', 'start_pool': rl('temple_of_tears'), 'size': 1, 'depth': 24})
    structure_set('temples_of_tears', 'temple_of_tears', 319904415, ['temple_of_tears'], 'settlements')
    chest('temple_of_tears', (rolls(3, 5), [
        item(f'{CORE}:totonite', 10, 1, 4), item('minecraft:prismarine_shard', 6, 2, 6), item('minecraft:prismarine_crystals', 6, 2, 6),
        item('minecraft:cooked_cod', 6, 1, 4), item('minecraft:gold_ingot', 5, 1, 4), item('minecraft:iron_ingot', 6, 1, 5), item('minecraft:nautilus_shell', 2),
        item('fiery_marshmallow', 6, 2, 6), item('minecraft:experience_bottle', 4, 1, 4)]))
    chest('temple_of_tears_treasure', (1, [item('comforting_tear', 1)]), (rolls(4, 6), [
        item(f'{CORE}:totonite', 10, 3, 8), item('minecraft:diamond', 3, 1, 3), item('minecraft:book', 5, functions=[ENCHANT]),
        item(f'{CORE}:totonite_pickaxe', 3, functions=[ENCHANT]), item('minecraft:trident', 1), item('minecraft:golden_apple', 3, 1, 2),
        item('minecraft:heart_of_the_sea', 1), item('minecraft:emerald', 5, 2, 6)]))


def generate():
    wolf_den()
    temple_blocks()
    temple()
