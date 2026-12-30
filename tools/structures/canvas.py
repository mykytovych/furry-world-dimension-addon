"""A small drawing board for buildings. Names that start with ~ get the kind of the biome: ~_stone becomes furry_dimension:owo_stone."""
import random
import zlib

from nbt import END, LIST, save, tag

DATA_VERSION = 3955
AIR = 'minecraft:air'
FACES = {'north': (0, -1), 'south': (0, 1), 'west': (-1, 0), 'east': (1, 0)}


def block_id(name, kind):
    if name.startswith('~') or name.startswith('stripped_~') or name.startswith('potted_~'):
        return 'furry_dimension:' + name.replace('~', kind)
    return name if ':' in name else 'minecraft:' + name


class Canvas:
    def __init__(self, name, kind, width, height, depth):
        self.name = name
        self.kind = kind
        self.size = (width, height, depth)
        self.blocks = {}
        self.entities = []
        self.random = random.Random(zlib.crc32(name.encode()))

    def inside(self, x, y, z):
        return all(0 <= value < limit for value, limit in zip((x, y, z), self.size))

    def set(self, x, y, z, name, data=None, **properties):
        assert self.inside(x, y, z), f'{self.name}: {x} {y} {z} is outside of {self.size}'
        if isinstance(name, (list, tuple)):
            name = self.random.choice(name)
        self.blocks[x, y, z] = (block_id(name, self.kind), {key: str(value).lower() for key, value in properties.items()}, data)

    def fill(self, start, end, name, **properties):
        for x in range(min(start[0], end[0]), max(start[0], end[0]) + 1):
            for y in range(min(start[1], end[1]), max(start[1], end[1]) + 1):
                for z in range(min(start[2], end[2]), max(start[2], end[2]) + 1):
                    self.set(x, y, z, name, **properties)

    def room(self, start, end, walls, floor=None, ceiling=None):
        """A box with walls around empty space."""
        self.fill(start, end, walls)
        self.fill((start[0], start[1], start[2]), (end[0], start[1], end[2]), floor or walls)
        self.fill((start[0], end[1], start[2]), (end[0], end[1], end[2]), ceiling or walls)
        self.fill([value + 1 for value in start], [value - 1 for value in end], AIR)

    def get(self, x, y, z):
        return self.blocks.get((x, y, z), (AIR, {}, None))[0]

    def entity(self, kind, x, y, z, **data):
        self.entities.append((x + 0.5, float(y), z + 0.5, {'id': kind, **data}))

    def wolf(self, x, y, z):
        self.entity('furry_world:wolf', x, y, z, PersistenceRequired=True)

    def chest(self, x, y, z, facing, table, block='chest'):
        self.set(x, y, z, block, {'id': f'minecraft:{block}', 'LootTable': table}, **({'facing': facing, 'type': 'single', 'waterlogged': False}
                                                                                       if block == 'chest' else {'facing': facing, 'open': False}))

    def spawner(self, x, y, z, entity, limit=5):
        light = {'min_inclusive': 0, 'max_inclusive': 15}
        self.set(x, y, z, 'spawner', {
            'id': 'minecraft:mob_spawner', 'SpawnData': {'entity': {'id': entity}, 'custom_spawn_rules': {'block_light_limit': light, 'sky_light_limit': light}},
            'SpawnCount': (2, 2), 'SpawnRange': (2, 4), 'MaxNearbyEntities': (2, limit), 'MinSpawnDelay': (2, 300), 'MaxSpawnDelay': (2, 700),
            'RequiredPlayerRange': (2, 12), 'Delay': (2, 40)})

    def bed(self, x, y, z, facing, color):
        """The foot is here, the head lies one block further in the given direction."""
        dx, dz = FACES[facing]
        self.set(x, y, z, f'{color}_bed', {'id': 'minecraft:bed'}, facing=facing, part='foot', occupied=False)
        self.set(x + dx, y, z + dz, f'{color}_bed', {'id': 'minecraft:bed'}, facing=facing, part='head', occupied=False)

    def jigsaw(self, x, y, z, facing, pool, final=AIR, first=False):
        """With a pool this is an exit that leads to one more piece, and without one it is the entry of this piece."""
        name, target = ('exit', 'entry') if pool else ('entry', 'exit')
        # Important pieces are placed before the others take their room.
        priority = 10 if first else 0
        self.set(x, y, z, 'jigsaw', {'id': 'minecraft:jigsaw', 'name': f'furry_dimension:{name}', 'target': f'furry_dimension:{target}',
                                     'pool': pool or 'minecraft:empty', 'final_state': block_id(final, self.kind), 'joint': 'aligned',
                                     'placement_priority': priority, 'selection_priority': priority}, orientation=f'{facing}_up')

    def doorway(self, side, middle, pool=None, width=3, height=3, floor=0, first=False):
        """An opening in the outer wall with a connector in the middle of its lowest row."""
        w, _, d = self.size
        x, z = {'north': (middle, 0), 'south': (middle, d - 1), 'west': (0, middle), 'east': (w - 1, middle)}[side]
        along = (1, 0) if side in ('north', 'south') else (0, 1)
        for offset in range(-(width // 2), width // 2 + 1):
            for up in range(height):
                self.set(x + along[0] * offset, floor + 1 + up, z + along[1] * offset, AIR)
        self.jigsaw(x, floor + 1, z, side, pool, first=first)

    def save(self, folder):
        palette, indices, blocks = [], {}, []
        for (x, y, z), (name, properties, data) in sorted(self.blocks.items(), key=lambda entry: (entry[0][1], entry[0][2], entry[0][0])):
            key = (name, tuple(sorted(properties.items())))
            if key not in indices:
                indices[key] = len(palette)
                palette.append({'Name': name, **({'Properties': properties} if properties else {})})
            blocks.append({'pos': [x, y, z], 'state': indices[key], **({'nbt': data} if data else {})})
        entities = [{'pos': [x, y, z], 'blockPos': [int(x), int(y), int(z)], 'nbt': {**data, 'Pos': [x, y, z]}} for x, y, z, data in self.entities]
        root = {'DataVersion': DATA_VERSION, 'size': list(self.size), 'palette': palette, 'blocks': blocks, 'entities': entities or (LIST, (END, []))}
        save(folder / f'{self.name}.nbt', tag(root)[1])
