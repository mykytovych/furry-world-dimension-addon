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


# Which plots of a captured settlement get what. The storage has become a prison.
CAPTURED_PLOTS = {
    'plots/home': [('cottage', 3), ('gable_house', 3), ('tall_house', 2), ('burrow', 2), ('hut', 1)],
    'plots/small_home': [('hut', 2), ('cottage', 1), ('burrow', 1)],
    'plots/storage': [('prison', 1)],
    'plots/guard': [('watchtower', 1)],
    'plots/work': [('smithy', 1), ('bakery', 1)],
    'plots/workshop': [('smithy', 1), ('bakery', 1)],
    'plots/forge': [('gable_house', 1), ('cottage', 1)],
    'plots/leisure': [('garden', 1), ('pumpkin_patch', 1)],
    'plots/garden': [('garden', 1), ('pumpkin_patch', 1)],
    'plots/pen': [('pig_pen', 1), ('sheep_pen', 1)],
    'plots/small_pen': [('pig_pen', 1)],
    'plots/cattle_pen': [('sheep_pen', 1)],
    'squares/small': [('square_small', 1)],
    'squares/medium': [('square_medium', 1)],
    'streets/small/guard': [('street_short_guard', 1)],
    'streets/small/pens': [('street_short_pen', 1)],
    'streets/small/storage': [('street_short_storage', 1)],
    'streets/medium/guard': [('street_short_guard', 1), ('street_long_guard', 1)],
    'streets/medium/pens': [('street_short_pen', 1), ('street_long_pens', 1)],
    'streets/medium/storage': [('street_short_storage', 1), ('street_long_storage', 1)],
    'streets/medium/homes': [('street_short_homes', 1), ('street_long_homes', 1)],
}


def ruins(kind):
    """What wolves do to houses in a few weeks."""
    def rule(block, chance, output='minecraft:air'):
        return {'input_predicate': {'predicate_type': 'minecraft:random_block_match', 'block': rl(block), 'probability': chance},
                'location_predicate': {'predicate_type': 'minecraft:always_true'}, 'output_state': {'Name': output}}

    data(f'worldgen/processor_list/{kind}_ruins', {'processors': [{'processor_type': 'minecraft:rule', 'rules': [
        rule(f'{kind}_stone_brick_stairs', 0.13), rule(f'{kind}_stone_brick_slab', 0.15), rule(f'{kind}_planks', 0.05), rule('minecraft:glass_pane', 0.7),
        rule('marshmallow_torch', 0.5), rule('minecraft:lantern', 0.5), rule(f'{kind}_fence', 0.12), rule('minecraft:barrel', 0.4),
        rule(f'{kind}_cobblestone', 0.03), rule('minecraft:bookshelf', 0.5), rule('minecraft:dirt_path', 0.25, 'minecraft:coarse_dirt'),
        rule('minecraft:hay_block', 0.4), rule('minecraft:air', 0.003, 'minecraft:cobweb')]}]})


def captured_settlement():
    for kind in KINDS:
        ruins(kind)
        base = f'captured_settlement/{kind}'
        for path, entries in CAPTURED_PLOTS.items():
            street = path.startswith('streets')
            data(f'worldgen/template_pool/{base}/{path}', {'fallback': 'minecraft:empty', 'elements': [
                {'weight': weight, 'element': {
                    'element_type': f'{CORE}:settlement', 'location': rl(f'{base}/{building}'), 'projection': 'terrain_matching' if street else 'rigid',
                    'processors': rl(f'{kind}_settlement_street') if street else 'minecraft:empty' if building == 'prison' else rl(f'{kind}_ruins')}}
                for building, weight in entries]})
        tag('worldgen/biome', f'has_structure/captured_{kind}_settlement', BIOMES[kind])
        data(f'worldgen/structure/captured_{kind}_settlement', {
            'type': f'{CORE}:settlement', 'biomes': '#' + rl(f'has_structure/captured_{kind}_settlement'), 'step': 'surface_structures', 'spawn_overrides': {},
            'terrain_adaptation': 'beard_thin',
            'start_pools': {size: rl(f'{base}/squares/{square}') for size, square in (('small', 'small'), ('medium', 'medium'), ('large', 'medium'))}})
    names = [f'captured_{kind}_settlement' for kind in KINDS]
    structure_set('captured_settlements', 'captured_settlement', 655017223, names, 'settlements')
    tag('worldgen/structure', 'captured_settlements', *names)
    chest('captured_settlement', (rolls(4, 6), [
        item('minecraft:bread', 8, 1, 4), item('minecraft:iron_ingot', 8, 1, 4), item('minecraft:arrow', 8, 4, 12), item('fiery_marshmallow', 8, 2, 8),
        item(f'{CORE}:owonite', 5, 1, 3), item(f'{CORE}:totonite', 3, 1, 2), item('minecraft:emerald', 4, 1, 3), item('minecraft:gold_ingot', 4, 1, 3),
        item('minecraft:shield', 2), item('minecraft:golden_carrot', 3, 1, 3)]), (1, [item(f'{CORE}:stolen_sack', 1, 1, 2)]))
    key = f'message.{MOD}.captive'
    name(f'{key}.guarded', "Shh! They'll hear you. Wolves nearby: %s", 'Тсс! Почують. Вовків поруч: %s')
    name(f'{key}.freed.1', 'My paws are free! I could hug you. So I will', 'Лапи вільні! Так би й обійняв. От зараз і обійму')
    name(f'{key}.freed.2', "They ate all our jam. All of it. But we're home again", 'Вони зʼїли все наше варення. Геть усе. Зате ми знову вдома')
    name(f'{key}.freed.3', 'I knew somebody would come. Well, I hoped. Loudly', 'Я знав, що хтось прийде. Ну, сподівався. Дуже голосно')
    name(f'{key}.stand', 'The notes are torn off. The residents are locked up somewhere here', 'Записки зірвано. Жителів тримають десь тут під замком')


def generate():
    wolf_den()
    temple_blocks()
    temple()
    captured_settlement()
