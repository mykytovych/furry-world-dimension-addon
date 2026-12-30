"""Turns the files that the other scripts describe in the format of Minecraft 1.21.1 into the format of 26.4.1.

The scripts are the same in both branches this way, and all differences of the versions are in this file.
"""
import math
import re

DROPPED = object()


def pick(content, *keys):
    return {key: content[key] for key in keys if key in content}


# ---------------------------------------------------------------- block states

def state(value):
    """{Name, Properties} has become {id, properties}, or just the id."""
    if not isinstance(value, dict) or 'Name' not in value:
        return value
    if value['Name'] in ('minecraft:water', 'minecraft:lava') and value.get('Properties', {}).get('falling') == 'true':
        return {'id': value['Name'], 'properties': {'level': '8', 'source': 'true'}}
    if value['Name'] == 'minecraft:grass_block' or 'Properties' not in value:
        return value['Name']
    return {'id': value['Name'], 'properties': value['Properties']}


def states(value):
    """Converts all states inside."""
    if isinstance(value, dict):
        return state(value) if 'Name' in value else {key: states(entry) for key, entry in value.items()}
    return [states(entry) for entry in value] if isinstance(value, list) else value


# ---------------------------------------------------------------- loot

def is_silk_touch(condition):
    return condition.get('condition') == 'minecraft:match_tool' and 'predicates' in condition.get('predicate', {})


def is_shears(condition):
    return condition.get('condition') == 'minecraft:match_tool' and condition['predicate'].get('items') == 'minecraft:shears'


def entity_predicate(predicate):
    names = {'location': 'minecraft:location', 'type': 'minecraft:entity_type'}
    return {names[key]: value for key, value in predicate.items()}


def condition(old):
    if is_silk_touch(old):
        return 'minecraft:tool/can_silk_touch'
    if is_shears(old):
        return 'minecraft:tool/can_shear'
    new = {'type': old['condition'], **{key: value for key, value in old.items() if key != 'condition'}}
    if new['type'] == 'minecraft:block_state_property':
        return {'type': 'minecraft:match_block', 'blocks': new['block'], 'state': new['properties']}
    if 'terms' in new:
        new['terms'] = [condition(term) for term in new['terms']]
    if 'term' in new:
        new['term'] = condition(new['term'])
    if new['type'] == 'minecraft:entity_properties':
        new['predicate'] = entity_predicate(new['predicate'])
    return new


def all_of(conditions):
    converted = [condition(entry) for entry in conditions]
    return converted[0] if len(converted) == 1 else {'type': 'minecraft:all_of', 'terms': converted}


def loot(value):
    if isinstance(value, list):
        return [loot(entry) for entry in value]
    if not isinstance(value, dict):
        return value
    result = {}
    for key, entry in value.items():
        if key == 'conditions':
            result['condition'] = all_of(entry)
        elif key == 'functions':
            modifiers = [loot({'type': function['function'], **{k: v for k, v in function.items() if k not in ('function', 'add')}}) for function in entry]
            result['modifier'] = modifiers[0] if len(modifiers) == 1 else modifiers
        else:
            result[key] = loot(entry)
    return result


# ---------------------------------------------------------------- recipes and advancements

def ingredient(value):
    if isinstance(value, list):
        return [ingredient(entry) for entry in value]
    return '#' + value['tag'] if 'tag' in value else value['item']


def recipe(content):
    content = dict(content)
    if 'key' in content:
        content['key'] = {letter: ingredient(value) for letter, value in content['key'].items()}
    if 'ingredients' in content:
        content['ingredients'] = ingredient(content['ingredients'])
    if 'ingredient' in content:
        content['ingredient'] = ingredient(content['ingredient'])
    return content


def advancement(content):
    content = dict(content)
    criteria = {}
    for name, criterion in content['criteria'].items():
        conditions = dict(criterion.get('conditions', {}))
        for key in ('player', 'entity'):
            if key in conditions:
                conditions[key] = all_of(conditions[key])
        criteria[name] = {'trigger': criterion['trigger'], **({'conditions': conditions} if conditions else {})}
    content['criteria'] = criteria
    if 'background' in content.get('display', {}):
        # The game adds the folder and the extension itself now.
        background = content['display']['background'].replace('textures/', '').removesuffix('.png')
        content['display'] = {**content['display'], 'background': background}
    return content


# ---------------------------------------------------------------- terrain

def base_amplitude(amplitudes):
    """Keeps noises as strong as they were in the old versions. The same formula as in NormalNoise.createParity of the game."""
    count = len(amplitudes)
    first = 0.5 ** -(count - 1) / (0.5 ** -count - 1.0)
    octaves = [abs(first * 0.5 ** i * modifier) for i, modifier in enumerate(amplitudes) if modifier]
    deviation = math.sqrt(sum((0.2702247831245211 * octave) ** 2 for octave in octaves))
    new = sum(octaves) / 3 / (deviation * math.sqrt(2))
    used = [i for i, modifier in enumerate(amplitudes) if modifier]
    old = 0.5 / 3 / (0.1 * (1.0 + 1.0 / (used[-1] - used[0] + 1)))
    return old / new


def noise(content):
    amplitudes = content['amplitudes']
    result = {'base_octave': content['firstOctave'], 'octave_count': len(amplitudes), 'base_amplitude': base_amplitude(amplitudes)}
    if any(modifier != 1.0 for modifier in amplitudes):
        result['amplitude_modifiers'] = amplitudes
    return result


def cells(size):
    return {'cell_size': size, 'mode': 'interpolate_linear'}


def density(value):
    if not isinstance(value, dict):
        return value
    kind = value['type'].split(':')[1]
    if kind in ('add', 'mul', 'min', 'max'):
        return {'type': value['type'], 'left': density(value['argument1']), 'right': density(value['argument2'])}
    if kind == 'flat_cache':
        return {'type': 'minecraft:cache', 'input': density(value['argument']['argument'])}
    if kind == 'interpolated':
        return {'type': 'minecraft:upscale', 'input': density(value['argument']), 'x': cells(4), 'y': cells(8), 'z': cells(4)}
    if kind == 'y_clamped_gradient':
        return {'type': 'minecraft:gradient', 'axis': 'y', 'from_coordinate': value['from_y'], 'from_value': value['from_value'],
                'to_coordinate': value['to_y'], 'to_value': value['to_value']}
    if kind == 'shifted_noise':
        return {'type': 'minecraft:noise', **pick(value, 'noise', 'shift_x', 'shift_z', 'xz_scale', 'y_scale')}
    if 'argument' in value:
        return {'type': value['type'], 'input': density(value['argument'])}
    return {key: density(entry) for key, entry in value.items()} if kind != 'spline' else value


def material(rule):
    """Lists of biomes with one entry are fine, only the states look different."""
    return states(rule)


def noise_settings(content, files, path):
    router = content['noise_router']
    folder = path.replace('noise_settings/furry_dimension', 'density_function/')
    mod = 'furry_dimension:'
    surface = {'type': 'minecraft:find_top_surface', 'cell_height': 8, 'lower_bound': -64,
               'density': {'type': 'minecraft:add', 'left': density(router['initial_density_without_jaggedness']), 'right': -0.390625},
               # The highest place where the ground may be, from the same formula as in the Overworld.
               'upper_bound': {'type': 'minecraft:clamp', 'min': -40.0, 'max': 320.0, 'input': {
                   'type': 'minecraft:add', 'right': 128.0, 'left': {'type': 'minecraft:mul', 'right': -128.0, 'left': {
                       'type': 'minecraft:sub', 'left': 0.2734375 / 6.0, 'right': mod + 'offset'}}}}}
    files[folder + 'preliminary_surface_level.json'] = surface
    files[folder + 'chunk_surface_level.json'] = {'type': 'minecraft:upscale', 'input': mod + 'preliminary_surface_level', 'x': cells(16), 'y': cells(1),
                                                  'z': cells(16)}
    rule = material(content['surface_rule'])
    rule['sequence'].append({'type': 'minecraft:block', 'result_state': state(content['default_block'])})
    return {
        'noise': pick(content['noise'], 'min_y', 'height'), 'sea_level': content['sea_level'], 'default_fluid': content['default_fluid']['Name'],
        'disable_mob_generation': False, 'legacy_random_source': False, 'spawn_target': [], 'material_rule': rule,
        'aquifers': {**{key: density(router[key]) for key in ('barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava')},
                     # Nothing is excluded: there is no deep dark here.
                     'exclusion': -1.0, 'surface_level': mod + 'preliminary_surface_level'},
        'noise_router': {**{key: density(router[key]) for key in ('temperature', 'vegetation', 'continents', 'erosion', 'depth', 'ridges')},
                         'chunk_surface_level': mod + 'chunk_surface_level',
                         # Without the last part the ground would not adapt to buildings.
                         'final_density': {'type': 'minecraft:add', 'left': density(router['final_density']), 'right': {'type': 'minecraft:beardifier'}}}}


# ---------------------------------------------------------------- features and biomes

PATCHES = {'minecraft:flower_cherry': (96, 6, 2)}


def provider(value):
    if value['type'] == 'minecraft:simple_state_provider':
        return state(value['state'])
    return {'type': 'minecraft:weighted', 'entries': [{'data': state(entry['data']), 'weight': entry['weight']} for entry in value['entries']]}


def feature(content, name):
    kind, config = content['type'], content['config']
    if kind == 'minecraft:flower':
        PATCHES[name] = (config['tries'], config['xz_spread'], config['y_spread'])
        return {'type': 'minecraft:simple_block', 'to_place': provider(config['feature']['feature']['config']['to_place'])}
    if kind == 'minecraft:tree':
        config = {key: value for key, value in config.items() if key not in ('dirt_provider', 'force_dirt')}
        config['trunk_provider'] = provider(config['trunk_provider'])
        config['foliage_provider'] = provider(config['foliage_provider'])
        config['below_trunk_provider'] = 'minecraft:soil_beneath_tree'
    return {'type': kind, **states(config)}


def placed_feature(content):
    placement = states(content['placement'])
    if content['feature'] in PATCHES:
        # Patches are no features of their own anymore: every plant of a patch is placed separately.
        tries, xz, y = PATCHES[content['feature']]
        spread = lambda size: {'type': 'minecraft:trapezoid', 'min': -size, 'max': size, 'plateau': 0}
        placement += [{'type': 'minecraft:count', 'count': tries}, {'type': 'minecraft:offset', 'x': spread(xz), 'y': spread(y), 'z': spread(xz)},
                      {'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:air'}}]
    return {'feature': content['feature'], 'placement': placement}


def color(number):
    return f'#{number:06x}'


def biome(content):
    effects = content['effects']
    spawns = {category: [{'type': entry['type'], 'weight': entry['weight'],
                          'count': {'type': 'minecraft:uniform', 'min_inclusive': entry['minCount'], 'max_inclusive': entry['maxCount']}} for entry in entries]
              for category, entries in content['spawners'].items() if entries}
    music = {'sound': effects['music']['sound'], 'min_delay': effects['music']['min_delay'], 'max_delay': effects['music']['max_delay']}
    return {
        **pick(content, 'has_precipitation', 'temperature', 'downfall', 'features'), 'carvers': content['carvers']['air'],
        'effects': {key: color(effects[key]) for key in ('water_color', 'grass_color', 'foliage_color')},
        'attributes': {
            'minecraft:visual/sky_color': color(effects['sky_color']), 'minecraft:visual/fog_color': color(effects['fog_color']),
            'minecraft:visual/water_fog_color': color(effects['water_fog_color']),
            'minecraft:visual/ambient_particles': {'modifier': 'append', 'argument': [
                {'particle': effects['particle']['options'], 'probability': effects['particle']['probability']}]},
            'minecraft:audio/background_music': {'default': music},
            'minecraft:gameplay/natural_mob_spawns': {'modifier': 'overlay', 'argument': {'spawn_costs': {}, 'spawns_by_category': spawns}}}}


def dimension_type(content):
    """Rules that used to be single switches are attributes now. These are the values of the Overworld."""
    sleep = {'error_message': {'translate': 'block.minecraft.bed.no_sleep'}, 'can_sleep': 'when_dark'}
    return {
        **pick(content, 'ambient_light', 'coordinate_scale', 'has_ceiling', 'has_skylight', 'height', 'infiniburn', 'logical_height', 'min_y',
               'monster_spawn_block_light_limit', 'monster_spawn_light_level'),
        'has_ender_dragon_fight': False, 'default_clock': 'minecraft:overworld', 'timelines': '#minecraft:in_overworld',
        'attributes': {
            'minecraft:audio/ambient_sounds': {'mood': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0}},
            'minecraft:gameplay/bed_rule': {'can_set_spawn': 'always', **sleep},
            'minecraft:gameplay/straw_bed_rule': {'can_set_spawn': 'never', 'destroy_on_leave': True, **sleep},
            'minecraft:gameplay/respawn_anchor_works': False, 'minecraft:gameplay/nether_portal_spawns_piglin': False,
            'minecraft:visual/ambient_light_color': '#0a0a0a', 'minecraft:visual/cloud_color': '#ccffffff', 'minecraft:visual/cloud_height': 192.33,
            'minecraft:visual/has_sky_occluder': True}}


# ---------------------------------------------------------------- data maps and models

def data_map(path, content, files):
    """Fuel and compost are properties of items now, and what axes strip is a list of rules."""
    if path.endswith('strippables.json'):
        rules = [{'if_true': {'type': 'minecraft:matching_blocks', 'blocks': block},
                  'then': {'type': 'minecraft:copy_properties', 'source': {'id': entry['stripped_block'], 'properties': {'axis': 'y'}}}}
                 for block, entry in content['values'].items()]
        files['data/neoforge/data_maps/block_transformer/block_transform_appenders.json'] = {'values': {'minecraft:axe': [
            {'block_state_provider': {'type': 'minecraft:rule_based', 'rules': rules}, **STRIPPING}]}}
        flammable = {}
        for block in content['values']:
            kind, part = re.fullmatch(r'(furry_dimension:\w+)_(log|wood)', block).groups()
            stripped = content['values'][block]['stripped_block']
            flammable[block] = flammable[stripped] = {'ignite_odds': 5, 'burn_odds': 5}
            for boards in ('planks', 'stairs', 'slab', 'fence', 'fence_gate'):
                flammable[f'{kind}_{boards}'] = {'ignite_odds': 5, 'burn_odds': 20}
            flammable[f'{kind}_leaves'] = {'ignite_odds': 30, 'burn_odds': 60}
        flammable['furry_dimension:fiery_marshmallow_block'] = {'ignite_odds': 5, 'burn_odds': 5}
        files['data/neoforge/data_maps/block/flammable.json'] = {'values': flammable}
    return DROPPED


STRIPPING = {'item_damage_per_use': 1, 'sound': 'minecraft:item.axe.strip'}


def signs(path, content, files):
    """Signs are ordinary block models now, turned in steps of a sixteenth."""
    match = re.fullmatch(r'assets/furry_dimension/blockstates/(\w+?)_(wall_)?(hanging_)?sign\.json', path)
    if not match:
        return content
    kind, wall, hanging = match.groups()
    name = f'{kind}_{hanging or ""}sign'
    textures = {'all': f'furry_dimension:block/{name}', 'particle': f'furry_dimension:block/' + (f'stripped_{kind}_log' if hanging else f'{kind}_planks')}

    def model(model_name, template):
        files[f'assets/furry_dimension/models/block/{model_name}.json'] = {'parent': f'minecraft:block/{template}', 'textures': textures}
        return f'furry_dimension:block/{model_name}'

    def turned(target, y):
        return {'model': target, **({'y': y} if y else {})}

    if wall:
        target = model(f'{kind}_wall_{hanging or ""}sign', f'template_wall_{hanging or ""}sign')
        return {'variants': {f'facing={facing}': turned(target, y) for facing, y in {'south': 0, 'west': 90, 'north': 180, 'east': 270}.items()}}
    variants = {}
    for attached in (('false', 'true') if hanging else (None,)):
        middle = '_attached' if attached == 'true' else ''
        template = 'template_attached_hanging_sign' if middle else f'template_{hanging or ""}sign'
        for rotation in range(16):
            target = model(f'{name}{middle}_rot_{rotation % 4}', f'{template}_rot_{rotation % 4}')
            key = f'rotation={rotation}' if attached is None else f'attached={attached},rotation={rotation}'
            variants[key] = turned(target, rotation // 4 * 90)
    return {'variants': variants}


# ---------------------------------------------------------------- everything together

def convert(written):
    files = {}
    # Features come first, because placed ones depend on them.
    for path in sorted(written, key=lambda name: 'worldgen/placed_feature' in name):
        content = written[path]
        target = path
        if '/loot_table/' in path:
            content = loot(content)
        elif path.endswith('global_loot_modifiers.json'):
            # The game finds all modifiers itself now.
            content = DROPPED
        elif '/loot_modifiers/' in path:
            content = loot(content)
        elif '/recipe/' in path:
            content = recipe(content)
        elif '/advancement/' in path:
            content = advancement(content)
        elif '/data_maps/' in path:
            content = data_map(path, content, files)
        elif '/worldgen/noise/' in path:
            content = noise(content)
        elif '/worldgen/density_function/' in path:
            content = density(content)
        elif '/worldgen/noise_settings/' in path:
            content = noise_settings(content, files, path[:-5])
        elif '/worldgen/configured_feature/' in path:
            target = path.replace('configured_feature', 'feature')
            content = feature(content, 'furry_dimension:' + path.split('configured_feature/')[1][:-5])
        elif '/worldgen/placed_feature/' in path:
            content = placed_feature(content)
        elif '/worldgen/biome/' in path and '/tags/' not in path:
            content = biome(content)
        elif '/worldgen/processor_list/' in path:
            content = states(content)
        elif '/dimension_type/' in path:
            content = dimension_type(content)
        elif '/blockstates/' in path:
            content = signs(path, content, files)
        elif '/models/item/' in path:
            name = path.split('/models/item/')[1][:-5]
            files[f'assets/furry_dimension/items/{name}.json'] = {'model': {'type': 'minecraft:model', 'model': f'furry_dimension:item/{name}'}}
            if name.endswith('_spawn_egg'):
                content = {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'furry_dimension:item/{name}'}}
        elif re.search(r'/models/block/\w+_sign\.json', path):
            content = DROPPED
        if content is not DROPPED:
            files[target] = content
    return files
