"""Builds the flooded temple of tears. The way through it: a well, a flooded corridor with pockets of air and three faces on its
wall, a hall with three statues that want the same faces, a floor that breaks, and a treasury."""
import itertools

from canvas import AIR, Canvas

DEPTH = 24
CENTER = 12
WALLS = ['~_stone_bricks'] * 6 + ['~_cobblestone'] * 2 + ['~_stone']
LOOT = 'furry_dimension:chests/temple_of_tears'
TREASURE = 'furry_dimension:chests/temple_of_tears_treasure'
WATER = 'water'
MOODS = ('owo', 'uwu', 'tot')
# From left to right for somebody who walks in. Boring ones with three equal faces are left out.
ANSWERS = [('uwu', 'tot', 'owo'), ('tot', 'owo', 'tot'), ('owo', 'tot', 'uwu'), ('tot', 'uwu', 'owo')]


def lamp(c, x, y, z):
    c.set(x, y, z, 'sea_lantern')


def torch(c, x, y, z, facing):
    c.set(x, y, z, 'furry_dimension:marshmallow_wall_torch', facing=facing)


def water(c, start, end):
    c.fill(start, end, WATER, level=0)


def shrine(c):
    """A round roof on columns above the well."""
    ground = DEPTH
    c.fill((7, ground - 3, 0), (17, ground, 10), WALLS)
    c.fill((7, ground + 1, 0), (17, ground + 8, 10), AIR)
    for x, z in itertools.product((7, 17), (0, 10)):
        c.fill((x, ground + 1, z), (x, ground + 5, z), '~_log', axis='y')
    for x, z in itertools.product((9, 15), (0, 10)):
        c.fill((x, ground + 1, z), (x, ground + 5, z), '~_stone_brick_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
    for x, z in itertools.product((7, 17), (3, 7)):
        c.fill((x, ground + 1, z), (x, ground + 5, z), '~_stone_brick_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
    for step, inset in enumerate((0, 1, 3, 4)):
        for x in range(7 + inset, 18 - inset):
            for z in range(inset, 11 - inset):
                if step == 3 or x < 7 + inset + 2 or x > 15 - inset or z < inset + 2 or z > 8 - inset:
                    c.set(x, ground + 6 + min(step, 2), z, '~_stone_bricks' if step else '~_planks')
    c.set(CENTER, ground + 1, 8, '~_stone_bricks')
    c.set(CENTER, ground + 2, 8, 'furry_dimension:mood_mural', mood='tot')
    c.set(CENTER, ground + 3, 8, '~_stone_brick_slab', type='bottom', waterlogged=False)
    for x in (10, 14):
        c.set(x, ground + 1, 8, 'furry_dimension:marshmallow_torch', facing='north')


def well(c):
    c.fill((10, 0, 3), (14, DEPTH, 7), WALLS)
    water(c, (11, 1, 4), (13, DEPTH, 6))
    for y in range(5, DEPTH, 6):
        lamp(c, 10, y, 5)
        lamp(c, 14, y, 5)
    for x in range(10, 15):
        for z in (3, 7):
            c.set(x, DEPTH, z, 'furry_dimension:tear_tiles')
    for z in range(4, 7):
        for x in (10, 14):
            c.set(x, DEPTH, z, 'furry_dimension:tear_tiles')


def corridor(c, answer):
    c.fill((9, 0, 3), (15, 7, 25), WALLS)
    water(c, (10, 1, 4), (14, 4, 24))
    # Pockets of air under the ceiling, with a light in each.
    for z in (10, 17):
        c.fill((11, 5, z), (13, 6, z + 2), AIR)
        lamp(c, CENTER, 7, z + 1)
    for z in (8, 15, 22):
        for x in (10, 14):
            c.fill((x, 1, z), (x, 4, z), '~_log', axis='y')
    for z in (6, 13, 20):
        lamp(c, 9, 2, z)
        lamp(c, 15, 2, z)
    for x, y, z in ((10, 1, 11), (14, 1, 12), (10, 1, 19), (13, 1, 18), (14, 1, 5)):
        c.set(x, y, z, 'seagrass')
    # Somebody who swims towards the end sees the faces from left to right. He looks south, so left is east.
    for i, mood in enumerate(answer):
        c.set(13 - i, 3, 25, 'furry_dimension:mood_mural', mood=mood)
    c.entity('minecraft:drowned', 12, 1, 14, PersistenceRequired=True)


def hall(c, answer):
    c.fill((2, 7, 18), (22, 18, 40), WALLS)
    c.fill((3, 9, 19), (21, 17, 39), AIR)
    c.fill((3, 8, 19), (21, 8, 39), ['furry_dimension:tear_tiles', '~_stone_bricks', '~_stone_bricks'])
    # The way up from the corridor ends in a pool in the floor.
    water(c, (11, 5, 21), (13, 8, 23))
    for x in (10, 14):
        for z in (20, 24):
            c.set(x, 9, z, '~_stone_brick_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
            c.set(x, 10, z, 'furry_dimension:marshmallow_torch', facing='north')
    for x in (6, 18):
        for z in (25, 31, 37):
            c.fill((x, 9, z), (x, 17, z), '~_log', axis='y')
            torch(c, x + (1 if x == 6 else -1), 12, z, 'east' if x == 6 else 'west')
    # Tears of leaves under the ceiling.
    for x in range(4, 21, 2):
        for z in range(20, 39, 3):
            if c.get(x, 17, z) == AIR:
                for y in range(17, 17 - c.random.randint(1, 4), -1):
                    c.set(x, y, z, '~_leaves', distance=7, persistent=True, waterlogged=False)
    start = {'owo': 'uwu', 'uwu': 'tot', 'tot': 'owo'}
    for i, wish in enumerate(answer):
        x = 16 - 4 * i
        c.set(x, 9, 34, '~_stone_bricks')
        c.set(x, 10, 34, 'furry_dimension:mood_statue', facing='north', mood=start[wish], wish=wish)
        lamp(c, x, 8, 33)
    c.fill((11, 9, 40), (13, 11, 40), 'furry_dimension:tear_seal')
    # Greedy hands get arrows.
    arrows = {'id': 'minecraft:dispenser', 'Items': [{'Slot': (1, slot), 'id': 'minecraft:arrow', 'count': 12} for slot in range(3)]}
    for z, side in ((29, 'west'), (35, 'east')):
        x, wall, facing = (3, 2, 'east') if side == 'west' else (21, 22, 'west')
        c.chest(x, 9, z, facing, LOOT)
        for offset in (-1, 1):
            c.set(x, 9, z + offset, '~_stone_pressure_plate', powered=False)
            c.set(wall, 9, z + offset, 'dispenser', arrows, facing=facing, triggered=False)
        c.set(x + (1 if side == 'west' else -1), 9, z, '~_stone_pressure_plate', powered=False)
    c.spawner(20, 9, 20, 'minecraft:drowned', 4)


def pit(c):
    """Only the tiles without cracks hold. Who falls lands in water and may climb back to the beginning."""
    c.fill((9, 1, 40), (15, 13, 55), WALLS)
    for x in (11, 12, 13):
        for y in (9, 10, 11):
            c.set(x, y, 40, 'furry_dimension:tear_seal')
    c.fill((10, 9, 41), (14, 12, 54), AIR)
    c.fill((10, 5, 41), (14, 7, 54), AIR)
    water(c, (10, 2, 41), (14, 4, 54))
    c.fill((10, 8, 41), (14, 8, 41), 'furry_dimension:tear_tiles')
    c.fill((10, 8, 42), (14, 8, 53), 'furry_dimension:cracked_tear_tiles')
    c.fill((10, 8, 54), (14, 8, 54), 'furry_dimension:tear_tiles')
    x = 12
    c.set(x, 8, 42, 'furry_dimension:tear_tiles')
    for z in range(43, 54):
        c.set(x, 8, z, 'furry_dimension:tear_tiles')
        if z % 2 == 0:
            step = c.random.choice([-1, 1])
            if not 10 <= x + step <= 14:
                step = -step
            x += step
            c.set(x, 8, z, 'furry_dimension:tear_tiles')
    for y in range(2, 9):
        c.set(10, y, 41, 'ladder', facing='east', waterlogged=y <= 4)
    for z in (44, 51):
        lamp(c, 9, 3, z)
        lamp(c, 15, 3, z)
        torch(c, 10, 11, z, 'east')
        torch(c, 14, 11, z, 'west')
    c.entity('minecraft:drowned', 12, 2, 48, PersistenceRequired=True)


def treasury(c):
    c.fill((6, 7, 55), (18, 17, 67), WALLS)
    c.fill((7, 9, 56), (17, 16, 66), AIR)
    c.fill((7, 8, 56), (17, 8, 66), ['furry_dimension:tear_tiles', '~_stone_bricks'])
    c.fill((11, 9, 55), (13, 11, 55), AIR)
    c.fill((10, 9, 62), (14, 9, 66), '~_stone_bricks')
    c.fill((10, 9, 61), (14, 9, 61), '~_stone_brick_stairs', facing='south', half='bottom', shape='straight', waterlogged=False)
    c.chest(CENTER, 10, 64, 'north', TREASURE)
    for x in (10, 14):
        c.chest(x, 10, 65, 'north', LOOT)
        c.fill((x, 10, 66), (x, 15, 66), '~_log', axis='y')
    c.fill((11, 10, 66), (13, 12, 66), '~_stone_bricks')
    for i, mood in enumerate(MOODS):
        c.set(11 + i, 13, 66, 'furry_dimension:mood_mural', mood=mood)
    c.set(CENTER, 10, 66, 'furry_world:totonite_block')
    # Two basins with quiet water.
    for x in (8, 15):
        for z in (57, 58):
            for dx in (0, 1):
                c.set(x + dx, 8, z, WATER, level=0)
    for x in (7, 17):
        for z in (60, 64):
            torch(c, x, 12, z, 'east' if x == 7 else 'west')
    c.fill((8, 16, 57), (16, 16, 57), '~_leaves', distance=7, persistent=True, waterlogged=False)


def temple(number, kind='tot'):
    answer = ANSWERS[number]
    c = Canvas(f'temple_{number}', kind, 25, DEPTH + 9, 68)
    corridor(c, answer)
    well(c)
    hall(c, answer)
    pit(c)
    treasury(c)
    shrine(c)
    # The well goes through the floor of the shrine and the corridor.
    water(c, (11, 1, 4), (13, DEPTH, 6))
    water(c, (11, 1, 7), (13, 4, 7))
    return c


def build(folder):
    for number in range(len(ANSWERS)):
        temple(number).save(folder / 'temple_of_tears')
