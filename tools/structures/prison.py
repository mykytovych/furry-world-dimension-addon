"""Builds the place where barbarians keep the residents of a captured settlement. It stands where the storage used to be."""
from canvas import AIR, Canvas

WALLS = ['~_cobblestone'] * 4 + ['~_stone'] * 2 + ['~_stone_bricks']
CAPTIVES = {'owo': ('fox', 'dog', 'beaver'), 'uwu': ('fox', 'mole', 'dog'), 'tot': ('fox', 'beaver', 'mole')}


def prison(kind):
    c = Canvas('prison', kind, 9, 8, 9)
    c.fill((0, 0, 0), (8, 0, 8), WALLS)
    c.fill((0, 1, 1), (8, 5, 8), WALLS)
    c.fill((1, 1, 2), (7, 4, 7), AIR)
    c.fill((0, 1, 0), (8, 7, 0), AIR)
    c.fill((0, 6, 1), (8, 7, 8), AIR)
    for x in (0, 8):
        for z in (1, 8):
            c.fill((x, 1, z), (x, 6, z), '~_log', axis='y')
    c.fill((0, 6, 2), (8, 6, 7), '~_slab', type='bottom', waterlogged=False)
    c.fill((3, 1, 1), (5, 3, 1), AIR)
    c.set(4, 0, 0, 'dirt_path')
    # Bars with a gate. Those behind them are tied up, so nobody can see the point of a lock.
    c.fill((1, 1, 5), (7, 3, 5), 'iron_bars', north=False, south=False, east=True, west=True, waterlogged=False)
    c.fill((1, 4, 5), (7, 4, 5), '~_log', axis='x')
    c.set(4, 1, 5, '~_fence_gate', facing='north', in_wall=False, open=False, powered=False)
    c.set(4, 2, 5, AIR)
    c.fill((1, 0, 6), (7, 0, 7), ['coarse_dirt', 'packed_mud'])
    for x in (1, 5, 7):
        c.set(x, 1, 7, 'hay_block', axis='x')
    c.set(4, 4, 3, 'lantern', hanging=True, waterlogged=False)
    c.chest(1, 1, 2, 'south', 'furry_dimension:chests/captured_settlement', 'barrel')
    c.chest(7, 1, 2, 'west', 'furry_dimension:chests/captured_settlement')
    c.set(4, 4, 0, 'red_wall_banner', {'id': 'minecraft:banner', 'patterns': [{'pattern': 'minecraft:skull', 'color': 'black'}]}, facing='north')
    for x, resident in zip((2, 4, 6), CAPTIVES[kind]):
        c.entity(f'furry_world:{resident}', x, 1, 6, NoAI=True, PersistenceRequired=True, NeoForgeData={'furry_dimension:captive': True},
                 Rotation=(9, (5, [180.0, 0.0])))
    c.wolf(3, 1, 3)
    c.wolf(5, 1, 3)
    c.set(4, 1, 0, 'jigsaw', {'id': 'minecraft:jigsaw', 'name': 'furry_world:plot', 'target': 'furry_world:plot', 'pool': 'minecraft:empty',
                              'final_state': 'minecraft:air', 'joint': 'aligned', 'placement_priority': 0, 'selection_priority': 0}, orientation='north_up')
    return c


def build(kind, folder):
    prison(kind).save(folder / 'captured_settlement' / kind)
