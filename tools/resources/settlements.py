"""Settlements of the three biomes. The buildings come from tools/structures/recolor.py, the rules from Furry World."""
import glob
import os
import zipfile

from blocks import *
from worldgen import BIOMES

ROOT_POOL = 'worldgen/template_pool/settlement/'
MEDIUM_FORGE_SHARE = 0.5


def core_pools():
    """All building lists of Furry World as path -> content."""
    version = next(line.split('=')[1].strip() for line in (ROOT / 'gradle.properties').read_text().splitlines() if line.startswith('furry_world_version'))
    pattern = f'~/.gradle/caches/modules-2/files-2.1/io.github.mykytovych.furryworld/furry_world/{version}/*/*.jar'
    jar = zipfile.ZipFile(glob.glob(os.path.expanduser(pattern))[0])
    start = f'data/{CORE}/{ROOT_POOL}'
    return {entry[len(start):-5]: json.loads(jar.read(entry)) for entry in jar.namelist() if entry.startswith(start) and entry.endswith('.json')}


def piece(location, projection='rigid', processors='minecraft:empty', weight=1):
    return {'weight': weight, 'element': {'element_type': f'{CORE}:settlement', 'location': rl(location), 'projection': projection, 'processors': processors}}


def local_pools(kind):
    pools = core_pools()
    for path, content in pools.items():
        for entry in content['elements']:
            element = entry['element']
            element['location'] = element['location'].replace(f'{CORE}:settlement/', rl(f'settlement/{kind}/'))
            element['processors'] = element['processors'].replace(f'{CORE}:settlement_street', rl(f'{kind}_settlement_street'))
        data(f'worldgen/template_pool/settlement/{kind}/{path}', content)
    homes = pools['plots/home']['elements']
    total = sum(entry['weight'] for entry in homes)
    forge = {**pools['plots/forge']['elements'][0], 'weight': round(total * MEDIUM_FORGE_SHARE / (1 - MEDIUM_FORGE_SHARE))}
    data(f'worldgen/template_pool/settlement/{kind}/plots/forge_or_home', {'fallback': 'minecraft:empty', 'elements': [forge, *homes]})


def street_processor(kind):
    """The same roads as in Furry World, but the bridges are of local wood."""
    def rule(output, water=False, chance=None):
        tested = {'predicate_type': 'minecraft:block_match', 'block': 'minecraft:dirt_path'} if chance is None else {
            'predicate_type': 'minecraft:random_block_match', 'block': 'minecraft:dirt_path', 'probability': chance}
        place = {'predicate_type': 'minecraft:block_match', 'block': 'minecraft:water'} if water else {'predicate_type': 'minecraft:always_true'}
        return {'input_predicate': tested, 'location_predicate': place, 'output_state': {'Name': rl(output)}}

    data(f'worldgen/processor_list/{kind}_settlement_street', {'processors': [{'processor_type': 'minecraft:rule', 'rules': [
        rule(f'{kind}_planks', water=True), rule('minecraft:gravel', chance=0.12), rule(f'{kind}_cobblestone', chance=0.08)]}]})


def gifts(kind):
    """What beavers and moles share in the furry dimension comes from there too."""
    replaced = {f'minecraft:oak_log': rl(f'{kind}_log'), 'minecraft:oak_sapling': rl(f'{kind}_sapling'), 'minecraft:cobblestone': rl(f'{kind}_cobblestone'),
                'minecraft:cobbled_deepslate': rl(f'{kind}_cobblestone'), 'minecraft:coal': rl('fiery_marshmallow'),
                'minecraft:charcoal': rl('fiery_marshmallow'), 'minecraft:raw_copper': 'minecraft:raw_iron'}
    if kind == 'tot':
        replaced[f'{CORE}:owonite'] = f'{CORE}:totonite'
    data(f'loot_modifiers/{kind}_gifts', {'type': rl('replace_items'), 'items': replaced, 'conditions': [
        {'condition': 'minecraft:any_of', 'terms': [{'condition': 'neoforge:loot_table_id', 'loot_table_id': f'{CORE}:gameplay/{table}'}
                                                    for table in ('miner_gift', 'lumberjack_gift')]},
        {'condition': 'minecraft:location_check', 'predicate': {'biomes': rl(BIOMES[kind])}}]})


def generate():
    for kind in KINDS:
        local_pools(kind)
        street_processor(kind)
        gifts(kind)
        tag('worldgen/biome', f'has_structure/{kind}_settlement', BIOMES[kind])
        data(f'worldgen/structure/{kind}_settlement', {
            'type': f'{CORE}:settlement', 'biomes': '#' + rl(f'has_structure/{kind}_settlement'), 'step': 'surface_structures', 'spawn_overrides': {},
            'terrain_adaptation': 'beard_thin',
            'start_pools': {size: rl(f'settlement/{kind}/squares/{size}') for size in ('small', 'medium', 'large')}})
    data('worldgen/structure_set/settlements', {
        'structures': [{'structure': rl(f'{kind}_settlement'), 'weight': 1} for kind in KINDS],
        'placement': {'type': f'{CORE}:settlement', 'salt': 771202612}})
    tag('worldgen/structure', 'settlements', *[f'{kind}_settlement' for kind in KINDS])
    data('loot_modifiers/global_loot_modifiers', {'replace': False, 'entries': [rl(f'{kind}_gifts') for kind in KINDS]}, 'neoforge')
