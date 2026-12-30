"""Writes all generated resources of the mod.

Usage: python tools/resources/generate.py
"""
import advancements
import dungeons
import families
import marshmallow
import portal
import settlements
import worldgen
from blocks import recipe_advancements
from common import *


def data_maps():
    compost = {}
    for kind in KINDS:
        compost[rl(f'{kind}_leaves')] = compost[rl(f'{kind}_sapling')] = {'chance': 0.3}
    data('data_maps/item/compostables', {'values': compost}, 'neoforge')
    data('data_maps/item/furnace_fuels', {'values': {
        rl('fiery_marshmallow'): {'burn_time': 1600}, rl('fiery_marshmallow_block'): {'burn_time': 16000}}}, 'neoforge')
    data('data_maps/block/strippables', {'values': {
        rl(f'{kind}_{part}'): {'stripped_block': rl(f'stripped_{kind}_{part}')} for kind in KINDS for part in ('log', 'wood')}}, 'neoforge')


def main():
    name(f'itemGroup.{MOD}', 'Furry Dimension', 'Furry Dimension')
    marshmallow.generate()
    families.shared_stone_recipes()
    for kind in KINDS:
        families.stone_family(kind)
        families.wood_family(kind)
    portal.generate()
    worldgen.generate()
    settlements.generate()
    dungeons.generate()
    advancements.generate()
    recipe_advancements()
    data_maps()
    flush()


if __name__ == '__main__':
    main()
