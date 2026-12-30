"""Builds the den of the barbarian wolves: a watchtower with a spiral stair down to halls full of plunder."""
from canvas import AIR, Canvas

DEPTH = 21
POOL = 'furry_dimension:wolf_den/{}/{}'
LOOT = 'furry_dimension:chests/wolf_den'
TREASURE = 'furry_dimension:chests/wolf_den_treasure'
WALLS = ['~_cobblestone'] * 5 + ['~_stone'] * 3 + ['~_stone_bricks'] * 2
FLOOR = ['~_stone_bricks'] * 4 + ['~_cobblestone'] * 3 + ['packed_mud'] * 2 + ['coarse_dirt']


def pillar(c, x, z, height, light=True):
    c.fill((x, 1, z), (x, height, z), '~_log', axis='y')
    if light:
        for facing, (dx, dz) in {'north': (0, -1), 'south': (0, 1), 'west': (-1, 0), 'east': (1, 0)}.items():
            if c.inside(x + dx, 4, z + dz) and c.get(x + dx, 4, z + dz) == AIR:
                c.set(x + dx, 4, z + dz, 'furry_dimension:marshmallow_wall_torch', facing=facing)
                break


def campfire(c, x, z):
    c.set(x, 1, z, 'campfire', {'id': 'minecraft:campfire'}, facing='north', lit=True, signal_fire=False, waterlogged=False)


def litter(c, amount):
    """Bones, hay and cobwebs in places where they are not in the way."""
    w, h, d = c.size
    for _ in range(amount):
        x, z = c.random.randrange(2, w - 2), c.random.randrange(2, d - 2)
        if c.get(x, 1, z) != AIR or c.get(x, 0, z) == AIR:
            continue
        thing = c.random.choice(['carpet', 'cobweb', 'bone', 'cauldron'])
        if thing == 'carpet':
            c.set(x, 1, z, ['red_carpet', 'brown_carpet', 'gray_carpet'])
        elif thing == 'cobweb':
            y = h - 2
            if c.get(x, y, z) == AIR:
                c.set(x, y, z, 'cobweb')
        elif thing == 'bone':
            c.set(x, 0, z, 'bone_block', axis=c.random.choice('xz'))


def banner(c, x, y, z, facing):
    c.set(x, y, z, 'red_wall_banner', {'id': 'minecraft:banner', 'patterns': [{'pattern': 'minecraft:skull', 'color': 'black'}]}, facing=facing)


def entrance(kind):
    c = Canvas('entrance', kind, 9, DEPTH + 9, 9)
    c.fill((0, 0, 0), (8, DEPTH - 1, 8), WALLS)
    c.fill((1, 0, 1), (7, 0, 7), FLOOR)
    c.fill((2, 1, 2), (6, DEPTH + 5, 6), AIR)
    c.fill((3, 0, 3), (5, DEPTH - 1, 5), WALLS)
    c.fill((3, DEPTH, 3), (5, DEPTH, 5), '~_planks')
    # Sixteen places around the core. Steps climb along the sides, and corners are flat.
    ring = [(x, 2) for x in range(2, 6)] + [(6, z) for z in range(2, 6)] + [(x, 6) for x in range(6, 2, -1)] + [(2, z) for z in range(6, 2, -1)]
    direction = ['east'] * 4 + ['south'] * 4 + ['west'] * 4 + ['north'] * 4
    # The stair ends in the north-west corner next to the door.
    level, place = DEPTH, -2
    c.fill((2, DEPTH, 2), (6, DEPTH, 2), '~_planks')
    c.set(2, DEPTH, 3, '~_planks')
    while level > 0:
        index = place % 16
        x, z = ring[index]
        corner = index % 4 == 0
        if corner:
            c.set(x, level, z, '~_cobblestone')
        else:
            c.set(x, level, z, '~_cobblestone_stairs', facing=direction[index], half='bottom', shape='straight', waterlogged=False)
            level -= 1
        place -= 1
    for height in range(5, DEPTH - 2, 6):
        for facing, (x, z) in {'north': (4, 2), 'south': (4, 6)}.items():
            if c.get(x, height, z) == AIR:
                c.set(x, height, z, 'furry_dimension:marshmallow_wall_torch', facing=facing)
    # The tower. Time and careless wolves have damaged it.
    for x in range(9):
        for z in range(9):
            if x in (1, 7) or z in (1, 7):
                if 0 < x < 8 and 0 < z < 8:
                    top = DEPTH + 5 + c.random.choice([0, 0, 1, 1, 2])
                    c.fill((x, DEPTH, z), (x, top, z), WALLS)
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7)):
        c.fill((x, DEPTH, z), (x, DEPTH + 7, z), '~_log', axis='y')
        c.set(x, DEPTH + 8, z, 'campfire' if (x + z) == 8 else '~_fence', **({'facing': 'north', 'lit': True, 'signal_fire': False, 'waterlogged': False}
                                                                             if (x + z) == 8 else {}))
    c.fill((3, DEPTH + 1, 1), (5, DEPTH + 3, 1), AIR)
    c.fill((2, DEPTH + 1, 2), (6, DEPTH + 5, 2), AIR)
    for x in (2, 6):
        banner(c, x, DEPTH + 3, 0, 'north')
    # The way out of the shaft at the bottom.
    c.doorway('south', 4, POOL.format(kind, 'hub'))
    c.fill((3, 1, 7), (5, 3, 7), AIR)
    # Railings, so that nobody falls into the shaft.
    for x, z in ((6, 2), (5, 3), (5, 4), (5, 5), (4, 5), (3, 5)):
        c.set(x, DEPTH + 1, z, '~_fence')
    c.wolf(4, DEPTH + 1, 2)
    return c


def hub(kind):
    c = Canvas('hub', kind, 17, 9, 17)
    c.room((0, 0, 0), (16, 8, 16), WALLS, FLOOR)
    for x in (4, 12):
        for z in (4, 12):
            pillar(c, x, z, 7)
    for i in range(1, 16):
        for beam in (4, 12):
            c.set(i, 7, beam, '~_log', axis='x')
    campfire(c, 8, 8)
    for x, z, facing in ((8, 6, 'south'), (8, 10, 'north'), (6, 8, 'east'), (10, 8, 'west')):
        c.set(x, 1, z, '~_stairs', facing=facing, half='bottom', shape='straight', waterlogged=False)
    for x, z in ((1, 1), (2, 1), (1, 2), (15, 15), (14, 15)):
        c.set(x, 1, z, 'hay_block', axis='y')
    c.chest(15, 1, 1, 'south', LOOT, 'barrel')
    c.set(14, 1, 1, 'barrel', facing='up', open=False)
    c.doorway('north', 8)
    c.doorway('south', 8, POOL.format(kind, 'boss'), first=True)
    c.doorway('west', 8, POOL.format(kind, 'rooms'))
    c.doorway('east', 8, POOL.format(kind, 'rooms'))
    for x in (6, 10):
        banner(c, x, 4, 15, 'north')
    for x, z in ((6, 5), (11, 7), (7, 12)):
        c.wolf(x, 1, z)
    litter(c, 14)
    return c


def tunnel(kind):
    """A bend that leads to one more room."""
    c = Canvas('tunnel', kind, 9, 6, 9)
    c.room((0, 0, 0), (8, 5, 8), WALLS, FLOOR)
    pillar(c, 6, 6, 4)
    c.set(1, 1, 7, 'cobweb')
    c.doorway('north', 4)
    c.doorway('west', 4, POOL.format(kind, 'chambers'))
    c.wolf(3, 1, 5)
    litter(c, 5)
    return c


def barracks(kind):
    c = Canvas('barracks', kind, 13, 7, 11)
    c.room((0, 0, 0), (12, 6, 10), WALLS, FLOOR)
    for x in (1, 3, 9, 11):
        c.fill((x, 1, 8), (x, 1, 9), 'hay_block', axis='z')
        c.set(x, 2, 9, ['red_carpet', 'gray_carpet', 'brown_carpet'])
    c.spawner(6, 1, 8, 'furry_world:wolf')
    c.chest(5, 1, 9, 'north', LOOT)
    pillar(c, 2, 4, 5)
    pillar(c, 10, 4, 5)
    c.doorway('north', 6)
    c.wolf(4, 1, 5)
    c.wolf(9, 1, 6)
    litter(c, 8)
    return c


def storage(kind):
    """What they have taken from settlements and never needed."""
    c = Canvas('storage', kind, 11, 7, 11)
    c.room((0, 0, 0), (10, 6, 10), WALLS, FLOOR)
    for x, z in ((1, 9), (2, 9), (1, 8), (9, 9), (9, 8), (9, 6)):
        c.set(x, 1, z, 'barrel', facing='up', open=False)
    c.set(1, 2, 9, 'barrel', facing='east', open=False)
    c.set(9, 2, 9, 'hay_block', axis='x')
    for x, z, block in ((3, 9, 'white_wool'), (4, 9, 'pumpkin'), (6, 9, 'melon'), (7, 9, 'yellow_wool'), (1, 5, 'bookshelf'), (1, 4, 'bookshelf')):
        c.set(x, 1, z, block)
    c.chest(5, 1, 9, 'north', LOOT)
    c.chest(1, 1, 6, 'east', LOOT)
    c.chest(9, 1, 5, 'west', LOOT, 'barrel')
    pillar(c, 5, 5, 5)
    c.doorway('north', 5)
    c.wolf(7, 1, 7)
    litter(c, 5)
    return c


def training(kind):
    c = Canvas('training', kind, 13, 8, 13)
    c.room((0, 0, 0), (12, 7, 12), WALLS, FLOOR)
    c.fill((3, 0, 3), (9, 0, 9), ['coarse_dirt', 'packed_mud', 'gravel'])
    for x in (2, 10):
        for z in (2, 10):
            c.set(x, 1, z, '~_fence')
            c.set(x, 2, z, 'furry_dimension:marshmallow_torch', facing='south')
    for x in (4, 6, 8):
        c.set(x, 1, 11, 'hay_block', axis='y')
        c.set(x, 2, 11, 'target')
    c.set(1, 1, 6, 'grindstone', face='floor', facing='east')
    c.chest(11, 1, 6, 'west', LOOT)
    c.doorway('north', 6)
    for x, z in ((4, 5), (8, 5), (6, 8)):
        c.wolf(x, 1, z)
    return c


def corridor(kind):
    c = Canvas('corridor', kind, 7, 7, 9)
    c.room((0, 0, 0), (6, 6, 8), WALLS, FLOOR)
    for z in (2, 6):
        for x in (1, 5):
            c.fill((x, 1, z), (x, 5, z), '~_log', axis='y')
        c.fill((2, 5, z), (4, 5, z), '~_log', axis='x')
        c.set(3, 4, z, 'lantern', hanging=True, waterlogged=False)
    for x, facing in ((1, 'east'), (5, 'west')):
        banner(c, x, 3, 4, facing)
    c.doorway('north', 3)
    c.doorway('south', 3, POOL.format(kind, 'throne'), first=True)
    return c


def throne(kind):
    c = Canvas('throne', kind, 25, 12, 25)
    c.room((0, 0, 0), (24, 11, 24), WALLS, FLOOR)
    for x in (5, 19):
        for z in (5, 12, 19):
            for dx in (0, 1):
                for dz in (0, 1):
                    c.fill((x + dx - 1, 1, z + dz), (x + dx - 1, 10, z + dz), '~_log' if dx == dz else 'stripped_~_log', axis='y')
            c.set(x + 1 if x == 5 else x - 2, 4, z, 'furry_dimension:marshmallow_wall_torch', facing='east' if x == 5 else 'west')
    # A carpet leads to the throne on a platform.
    c.fill((11, 1, 1), (13, 1, 17), 'red_carpet')
    c.fill((8, 1, 18), (16, 1, 23), '~_stone_bricks')
    c.fill((9, 1, 18), (15, 1, 18), '~_stone_brick_stairs', facing='south', half='bottom', shape='straight', waterlogged=False)
    c.fill((11, 2, 22), (13, 2, 22), '~_planks')
    c.fill((11, 3, 23), (13, 6, 23), '~_planks')
    c.set(12, 3, 22, 'red_carpet')
    for x in (11, 13):
        c.set(x, 3, 22, '~_fence')
    c.set(12, 7, 23, 'bone_block', axis='y')
    for x in (9, 15):
        banner(c, x, 6, 23, 'north')
    for x in (3, 21):
        campfire(c, x, 22)
        campfire(c, x, 2)
    c.chest(9, 2, 23, 'north', TREASURE)
    c.chest(15, 2, 23, 'north', TREASURE)
    c.set(8, 2, 23, 'raw_iron_block')
    c.set(16, 2, 23, 'raw_copper_block')
    c.fill((1, 1, 23), (2, 2, 23), 'barrel', facing='north', open=False)
    c.fill((22, 1, 23), (23, 1, 23), 'hay_block', axis='x')
    c.doorway('north', 12)
    c.entity('furry_dimension:barbarian_chieftain', 12, 2, 20, PersistenceRequired=True)
    c.wolf(9, 1, 14)
    c.wolf(15, 1, 14)
    litter(c, 22)
    return c


def build(kind, folder):
    for piece in (entrance, hub, tunnel, barracks, storage, training, corridor, throne):
        piece(kind).save(folder / 'wolf_den' / kind)
