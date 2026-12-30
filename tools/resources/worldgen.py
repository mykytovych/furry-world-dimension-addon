"""The dimension itself: terrain, biomes, trees, ponds and ores."""
from blocks import *

DIMENSION = 'furry_dimension'


def worldgen(kind, path, content):
    data(f'worldgen/{kind}/{path}', content)


# ---------------------------------------------------------------- terrain

def add(first, second):
    return {'type': 'minecraft:add', 'argument1': first, 'argument2': second}


def mul(first, second):
    return {'type': 'minecraft:mul', 'argument1': first, 'argument2': second}


def smallest(first, second):
    return {'type': 'minecraft:min', 'argument1': first, 'argument2': second}


def biggest(first, second):
    return {'type': 'minecraft:max', 'argument1': first, 'argument2': second}


def noise(noise_name, xz=1.0, y=0.0):
    return {'type': 'minecraft:noise', 'noise': rl(noise_name), 'xz_scale': xz, 'y_scale': y}


def gradient(from_y, from_value, to_y, to_value):
    return {'type': 'minecraft:y_clamped_gradient', 'from_y': from_y, 'from_value': from_value, 'to_y': to_y, 'to_value': to_value}


def flat(function):
    return {'type': 'minecraft:flat_cache', 'argument': {'type': 'minecraft:cache_2d', 'argument': function}}


def spline(coordinate, *points):
    """Points are (location, value). A value may be a spline too."""
    return {'coordinate': rl(coordinate), 'points': [{'location': at, 'value': value, 'derivative': 0.0} for at, value in points]}


def height(y):
    """What the offset has to be for the ground to end up at this height."""
    return round((y - 128) / 128, 5)


def slides(density):
    """Solid ground at the bottom of the world and air at the top, like in the Overworld."""
    top = add(-0.078125, mul(gradient(240, 1.0, 256, 0.0), add(0.078125, density)))
    return add(0.1171875, mul(gradient(-64, 0.0, -40, 1.0), add(-0.1171875, top)))


def caves(terrain):
    """The caves of the Overworld under our own ground."""
    cheese = add(mul(4.0, {'type': 'minecraft:square', 'argument': noise('minecraft:cave_layer', 1.0, 8.0)}),
                 add({'type': 'minecraft:clamp', 'input': add(0.27, noise('minecraft:cave_cheese', 1.0, 0.6666666666666666)), 'min': -1.0, 'max': 1.0},
                     {'type': 'minecraft:clamp', 'input': add(1.5, mul(-0.64, terrain)), 'min': 0.0, 'max': 0.5}))
    entrances = 'minecraft:overworld/caves/entrances'
    pillars = 'minecraft:overworld/caves/pillars'
    deep = biggest(
        smallest(smallest(cheese, entrances), add('minecraft:overworld/caves/spaghetti_2d', 'minecraft:overworld/caves/spaghetti_roughness_function')),
        {'type': 'minecraft:range_choice', 'input': pillars, 'min_inclusive': -1000000.0, 'max_exclusive': 0.03,
         'when_in_range': -1000000.0, 'when_out_of_range': pillars})
    return {'type': 'minecraft:range_choice', 'input': terrain, 'min_inclusive': -1000000.0, 'max_exclusive': 1.5625,
            'when_in_range': smallest(terrain, mul(5.0, entrances)), 'when_out_of_range': deep}


def terrain():
    worldgen('noise', 'mood', {'firstOctave': -7, 'amplitudes': [1.0, 0.6, 0.0, 0.15]})
    worldgen('noise', 'hills', {'firstOctave': -6, 'amplitudes': [1.0, 0.25, 0.05]})
    worldgen('noise', 'terraces', {'firstOctave': -7, 'amplitudes': [1.0, 0.3, 0.1]})
    worldgen('noise', 'lakes', {'firstOctave': -6, 'amplitudes': [1.0, 0.5, 0.2]})

    function = lambda path, content: worldgen('density_function', path, content)
    function('mood', flat({'type': 'minecraft:shifted_noise', 'noise': rl('mood'), 'xz_scale': 0.25, 'y_scale': 0.0,
                           'shift_x': 'minecraft:shift_x', 'shift_y': 0.0, 'shift_z': 'minecraft:shift_z'}))
    for shape in ('hills', 'terraces', 'lakes'):
        function(shape, flat(noise(shape)))
    # Lowlands full of lakes, round hills between meadows, and wide terraces.
    tot = spline('lakes', (-0.6, height(48)), (-0.25, height(57)), (-0.05, height(63)), (0.1, height(66)), (0.7, height(69)))
    owo = spline('hills', (-0.7, height(67)), (0.05, height(69)), (0.35, height(80)), (0.75, height(98)))
    uwu = spline('terraces', (-0.2, height(78)), (-0.12, height(91)), (0.16, height(92)), (0.24, height(106)), (0.7, height(108)))
    function('offset', flat({'type': 'minecraft:spline', 'spline': spline('mood', (-0.27, tot), (-0.13, owo), (0.13, owo), (0.27, uwu))}))
    function('depth', add(gradient(-64, 1.5, 320, -1.5), rl('offset')))
    function('terrain', add(mul(4.0, {'type': 'minecraft:quarter_negative', 'argument': mul(rl('depth'), 6.0)}),
                            mul(0.2, 'minecraft:overworld/base_3d_noise')))

    zero = 0.0
    final = smallest({'type': 'minecraft:squeeze', 'argument': mul(0.64, {'type': 'minecraft:interpolated', 'argument': {
        'type': 'minecraft:blend_density', 'argument': slides(caves(rl('terrain')))}})}, 'minecraft:overworld/caves/noodle')
    surface = slides({'type': 'minecraft:clamp', 'min': -64.0, 'max': 64.0, 'input': add(-0.703125, mul(4.0, {
        'type': 'minecraft:quarter_negative', 'argument': mul(rl('depth'), 6.0)}))})
    worldgen('noise_settings', DIMENSION, {
        'aquifers_enabled': True, 'ore_veins_enabled': False, 'disable_mob_generation': False, 'legacy_random_source': False, 'sea_level': 63,
        'default_block': {'Name': rl('owo_stone')}, 'default_fluid': {'Name': 'minecraft:water', 'Properties': {'level': '0'}},
        'noise': {'min_y': -64, 'height': 384, 'size_horizontal': 1, 'size_vertical': 2},
        'noise_router': {
            'barrier': noise('minecraft:aquifer_barrier', 1.0, 0.5),
            'fluid_level_floodedness': noise('minecraft:aquifer_fluid_level_floodedness', 1.0, 0.67),
            'fluid_level_spread': noise('minecraft:aquifer_fluid_level_spread', 1.0, 0.7142857142857143),
            'lava': noise('minecraft:aquifer_lava', 1.0, 1.0),
            'temperature': rl('mood'), 'vegetation': zero, 'continents': zero, 'erosion': zero, 'ridges': zero, 'depth': rl('depth'),
            'initial_density_without_jaggedness': surface, 'final_density': final,
            'vein_toggle': zero, 'vein_ridged': zero, 'vein_gap': zero},
        'spawn_target': [], 'surface_rule': surface_rule()})


def surface_rule():
    def block(name_, **properties):
        return {'type': 'minecraft:block', 'result_state': {'Name': rl(name_), **({'Properties': properties} if properties else {})}}

    def when(condition, then):
        return {'type': 'minecraft:condition', 'if_true': condition, 'then_run': then}

    def sequence(*rules):
        return {'type': 'minecraft:sequence', 'sequence': list(rules)}

    def floor(deep):
        return {'type': 'minecraft:stone_depth', 'surface_type': 'floor', 'offset': 0, 'add_surface_depth': deep, 'secondary_depth_range': 0}

    def dry(offset):
        return {'type': 'minecraft:water', 'offset': offset, 'surface_depth_multiplier': 0, 'add_stone_depth': False}

    def biome(kind):
        return {'type': 'minecraft:biome', 'biome_is': [rl(BIOMES[kind])]}

    under_water = sequence(when(biome('tot'), block('minecraft:mud')), when(biome('owo'), block('minecraft:sand')), block('minecraft:gravel'))
    return sequence(
        when({'type': 'minecraft:vertical_gradient', 'random_name': 'minecraft:bedrock_floor', 'true_at_and_below': {'above_bottom': 0},
              'false_at_and_above': {'above_bottom': 5}}, block('minecraft:bedrock')),
        when({'type': 'minecraft:above_preliminary_surface'}, sequence(
            when(floor(False), sequence(when(dry(0), block('minecraft:grass_block', snowy='false')), under_water)),
            when(floor(True), sequence(when(dry(-6), block('minecraft:dirt')), under_water)))),
        when(biome('uwu'), block('uwu_stone')),
        when(biome('tot'), block('tot_stone')))


# ---------------------------------------------------------------- features

BIOMES = {'owo': 'owo_hills', 'uwu': 'uwu_terraces', 'tot': 'tot_lowlands'}


def placed(path, feature, *placement):
    worldgen('placed_feature', path, {'feature': rl(feature), 'placement': list(placement)})


def count(amount):
    return {'type': 'minecraft:count', 'count': amount}


def rare(chance):
    return {'type': 'minecraft:rarity_filter', 'chance': chance}


def between(low, high):
    return {'type': 'minecraft:uniform', 'min_inclusive': low, 'max_inclusive': high}


def on(heightmap):
    return {'type': 'minecraft:heightmap', 'heightmap': heightmap}


IN_SQUARE = {'type': 'minecraft:in_square'}
IN_BIOME = {'type': 'minecraft:biome'}


def state(block, **properties):
    return {'Name': rl(block), **({'Properties': properties} if properties else {})}


def provider(block, **properties):
    return {'type': 'minecraft:simple_state_provider', 'state': state(block, **properties)}


def flowers(path, tries, **weights):
    """A patch of different flowers."""
    entries = [{'data': state('minecraft:' + flower), 'weight': weight} for flower, weight in weights.items()]
    worldgen('configured_feature', path, {'type': 'minecraft:flower', 'config': {'tries': tries, 'xz_spread': 7, 'y_spread': 3, 'feature': {
        'feature': {'type': 'minecraft:simple_block', 'config': {'to_place': {'type': 'minecraft:weighted_state_provider', 'entries': entries}}},
        'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'}}]}}})
    placed(path, path, rare(2), IN_SQUARE, on('MOTION_BLOCKING'), IN_BIOME)


def tree(kind, trunk, foliage_height):
    worldgen('configured_feature', f'{kind}_tree', {'type': 'minecraft:tree', 'config': {
        'trunk_provider': provider(f'{kind}_log', axis='y'), 'trunk_placer': trunk,
        'foliage_provider': provider(f'{kind}_leaves', distance='7', persistent='false', waterlogged='false'),
        'foliage_placer': {'type': rl('shaped'), 'shape': {'owo': 'cat', 'uwu': 'heart', 'tot': 'weeping'}[kind], 'radius': 4, 'offset': 0,
                           'height': foliage_height},
        'dirt_provider': provider('minecraft:dirt'), 'decorators': [], 'ignore_vines': True, 'force_dirt': False,
        'minimum_size': {'type': 'minecraft:two_layers_feature_size', 'limit': 2, 'lower_size': 0, 'upper_size': 3}}})


def ore(path, size, block):
    worldgen('configured_feature', path, {'type': 'minecraft:ore', 'config': {'size': size, 'discard_chance_on_air_exposure': 0.0, 'targets': [
        {'target': {'predicate_type': 'minecraft:block_match', 'block': rl(f'{kind}_stone')}, 'state': state(f'{kind}_{block}_ore')} for kind in KINDS]}})
    placed(path, path, {'type': rl('configured_ore'), 'ore': block}, IN_BIOME)
    if block in MINERALS.values():
        placed(f'{path}_elsewhere', path, {'type': rl('configured_ore'), 'ore': f'{block}_elsewhere'}, IN_BIOME)


def features():
    straight = lambda base, a: {'type': 'minecraft:straight_trunk_placer', 'base_height': base, 'height_rand_a': a, 'height_rand_b': 0}
    tree('owo', straight(6, 2), 4)
    tree('uwu', straight(8, 2), 8)
    tree('tot', {**straight(6, 3), 'type': rl('crossed')}, 4)
    for kind, chances in (('owo', (3, 1)), ('uwu', (2, 1)), ('tot', (3, 2))):
        base, extra = chances
        placed(f'{kind}_trees', f'{kind}_tree',
               count({'type': 'minecraft:weighted_list', 'distribution': [{'data': base, 'weight': 4}, {'data': base + extra, 'weight': 1}, {'data': 0, 'weight': 4}]}),
               IN_SQUARE, {'type': 'minecraft:surface_water_depth_filter', 'max_water_depth': 0}, on('OCEAN_FLOOR'), IN_BIOME,
               {'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:would_survive', 'state': state(f'{kind}_sapling', stage='0')}})

    flowers('owo_flowers', 48, pink_tulip=3, allium=1, white_tulip=1)
    flowers('uwu_flowers', 48, orange_tulip=3, dandelion=2, red_tulip=1)
    flowers('tot_flowers', 48, blue_orchid=3, cornflower=2, azure_bluet=1)
    placed('owo_petals', 'minecraft:flower_cherry', count(2), IN_SQUARE, on('MOTION_BLOCKING'), IN_BIOME)

    # Ponds in the shape of paws and hearts, and rocks that weep.
    for shape, kind in (('paw', 'owo'), ('heart', 'uwu')):
        worldgen('configured_feature', f'{shape}_pond', {'type': rl('shaped_pond'), 'config': {'shape': shape}})
        placed(f'{shape}_pond', f'{shape}_pond', rare(9 if shape == 'paw' else 7), IN_SQUARE, on('WORLD_SURFACE_WG'), IN_BIOME)
    worldgen('configured_feature', 'weeping_rock', {'type': rl('weeping_rock'), 'config': {}})
    placed('weeping_rock', 'weeping_rock', rare(12), IN_SQUARE, on('OCEAN_FLOOR_WG'), IN_BIOME)

    ore('ore_fiery_marshmallow', 14, 'marshmallow')
    ore('ore_iron', 8, 'iron')
    ore('ore_redstone', 8, 'redstone')
    ore('ore_lapis', 7, 'lapis')
    ore('ore_emerald', 3, 'emerald')
    ore('ore_owonite', 8, 'owonite')
    ore('ore_uwunite', 5, 'uwunite')
    ore('ore_totonite', 8, 'totonite')

    stones = [rl(f'{kind}_stone') for kind in KINDS]
    for fluid, amount, top in (('water', 20, 192), ('lava', 10, 0)):
        worldgen('configured_feature', f'spring_{fluid}', {'type': 'minecraft:spring_feature', 'config': {
            'state': state(f'minecraft:{fluid}', falling='true'), 'requires_block_below': True, 'rock_count': 4, 'hole_count': 1,
            'valid_blocks': [*stones, 'minecraft:dirt']}})
        placed(f'spring_{fluid}', f'spring_{fluid}', count(amount), IN_SQUARE,
               {'type': 'minecraft:height_range', 'height': between({'above_bottom': 0}, {'absolute': top})}, IN_BIOME)


# ---------------------------------------------------------------- biomes

def color(text):
    return int(text[1:], 16)


def spawner(entity, weight, low, high):
    return {'type': rl(entity, 'minecraft'), 'weight': weight, 'minCount': low, 'maxCount': high}


MONSTERS = [spawner('spider', 100, 2, 4), spawner('zombie', 95, 2, 4), spawner('skeleton', 100, 2, 4), spawner('creeper', 60, 1, 3),
            spawner('enderman', 10, 1, 2), spawner('witch', 5, 1, 1)]


def biome(kind, sky, fog, water, water_fog, grass, leaves, temperature, downfall, rain, particle, chance, ponds, plants, animals, water_animals=()):
    worldgen('biome', BIOMES[kind], {
        'has_precipitation': rain, 'temperature': temperature, 'downfall': downfall,
        'effects': {
            'sky_color': color(sky), 'fog_color': color(fog), 'water_color': color(water), 'water_fog_color': color(water_fog),
            'grass_color': color(grass), 'foliage_color': color(leaves),
            'particle': {'options': {'type': particle}, 'probability': chance},
            'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0},
            'music': {'sound': {'owo': 'minecraft:music.overworld.cherry_grove', 'uwu': 'minecraft:music.overworld.flower_forest',
                                'tot': 'minecraft:music.overworld.lush_caves'}[kind], 'min_delay': 12000, 'max_delay': 24000, 'replace_current_music': False}},
        'carvers': {'air': ['minecraft:cave', 'minecraft:cave_extra_underground', 'minecraft:canyon']},
        'spawn_costs': {},
        'spawners': {
            'monster': MONSTERS, 'creature': [spawner(*animal) for animal in animals], 'ambient': [spawner('bat', 10, 4, 8)], 'axolotls': [],
            'underground_water_creature': [spawner('glow_squid', 10, 4, 6)], 'water_creature': [], 'water_ambient': [spawner(*fish) for fish in water_animals],
            'misc': []},
        'features': [
            [], [rl(pond) for pond in ponds], [], [], [], [],
            [*[rl(f'ore_{common}') for common in ('fiery_marshmallow', 'iron', 'redstone', 'lapis', 'emerald')],
             *[rl(f'ore_{mineral}' if home == kind else f'ore_{mineral}_elsewhere') for home, mineral in MINERALS.items()], 'minecraft:disk_clay'], [],
            [rl('spring_water'), rl('spring_lava')],
            ['minecraft:glow_lichen', rl(f'{kind}_trees'), *[rl(plant) for plant in plants]], ['minecraft:freeze_top_layer']]})
    tag('worldgen/biome', 'is_furry', BIOMES[kind])
    english, ukrainian = {'owo': ('OwO Hills', 'OwO-пагорби'), 'uwu': ('UwU Terraces', 'UwU-тераси'), 'tot': ('ToT Lowlands', 'ToT-низини')}[kind]
    name(f'biome.{MOD}.{BIOMES[kind]}', english, ukrainian)


def biomes():
    # Features have to come in the same order in all biomes.
    biome('owo', '#ffb8dc', '#ffdcee', '#ff3fbe', '#b01c80', '#ff96d2', '#f283bd', 0.6, 0.6, True, 'minecraft:cherry_leaves', 0.0015,
          ['paw_pond'], ['owo_flowers', 'owo_petals', 'minecraft:patch_grass_plain'], [('sheep', 12, 3, 4), ('pig', 10, 3, 4), ('rabbit', 6, 2, 4), ('cow', 8, 2, 4)])
    biome('uwu', '#ffd2a8', '#ffe8d2', '#ff5240', '#b02c20', '#ffc878', '#fba474', 0.8, 0.3, False, 'minecraft:wax_on', 0.0006,
          ['heart_pond'], ['uwu_flowers', 'minecraft:patch_grass_plain'], [('chicken', 12, 3, 4), ('cow', 10, 2, 4), ('goat', 6, 1, 3), ('sheep', 8, 2, 4)])
    biome('tot', '#8ccbe0', '#b4dde4', '#12c8f0', '#0a5f80', '#4fe0c6', '#38c2ae', 0.5, 0.9, True, 'minecraft:warped_spore', 0.006,
          ['weeping_rock'], ['tot_flowers', 'minecraft:patch_grass_plain', 'minecraft:patch_waterlily', 'minecraft:patch_sugar_cane_swamp', 'minecraft:seagrass_normal'],
          [('chicken', 10, 2, 4), ('cow', 8, 2, 4), ('pig', 8, 2, 4), ('frog', 10, 2, 5)], [('tropical_fish', 10, 4, 8), ('cod', 6, 3, 6)])
    data('neoforge/biome_modifier/wolf_spawns', {'type': 'furry_world:wolf_spawns', 'biomes': '#' + rl('is_furry')})


def dimension():
    data(f'dimension_type/{DIMENSION}', {
        # Settlements need days and nights, so the time is not fixed.
        'ultrawarm': False, 'natural': True, 'piglin_safe': False, 'respawn_anchor_works': False, 'bed_works': True, 'has_raids': True,
        'has_skylight': True, 'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': 0.0, 'logical_height': 384, 'min_y': -64, 'height': 384,
        'effects': 'minecraft:overworld', 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_block_light_limit': 0,
        'monster_spawn_light_level': {'type': 'minecraft:uniform', 'min_inclusive': 0, 'max_inclusive': 7}})

    def climate(low, high):
        return {'temperature': [low, high], 'humidity': 0.0, 'continentalness': 0.0, 'erosion': 0.0, 'weirdness': 0.0, 'depth': 0.0, 'offset': 0.0}

    data(f'dimension/{DIMENSION}', {'type': rl(DIMENSION), 'generator': {'type': 'minecraft:noise', 'settings': rl(DIMENSION), 'biome_source': {
        'type': 'minecraft:multi_noise', 'biomes': [
            {'biome': rl(BIOMES['tot']), 'parameters': climate(-2.0, -0.2)},
            {'biome': rl(BIOMES['owo']), 'parameters': climate(-0.2, 0.2)},
            {'biome': rl(BIOMES['uwu']), 'parameters': climate(0.2, 2.0)}]}}})
    name(f'dimension.{MOD}.{DIMENSION}', 'Furry Dimension', 'Вимір фурі')


def generate():
    terrain()
    features()
    biomes()
    dimension()
