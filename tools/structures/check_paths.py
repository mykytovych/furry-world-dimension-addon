"""Makes sure that a player can walk through the dungeons: up and down stairs, through doors and, where there is water, by swimming.

Usage: python tools/structures/check_paths.py
"""
from collections import deque

import wolf_den

PASSABLE = ('air', 'carpet', 'torch', 'banner', 'cobweb', 'water', 'ladder', 'jigsaw', 'pressure_plate', 'tripwire', 'bubble_column', 'tear_seal')


def passable(name):
    return any(name.split(':')[1].endswith(part) for part in PASSABLE)


def reach(canvas, start):
    """All places a player can get to from the start without breaking anything. He jumps one block and falls down three."""
    def stands(x, y, z):
        body = all(canvas.inside(x, y + up, z) and passable(canvas.get(x, y + up, z)) for up in (0, 1))
        swims = canvas.get(x, y, z).endswith(('water', 'ladder'))
        return body and canvas.inside(x, y - 1, z) and (swims or not passable(canvas.get(x, y - 1, z)))

    seen, queue = {start}, deque([start])
    assert stands(*start), f'{canvas.name}: nobody can stand at {start}, there is {canvas.get(*start)}'
    while queue:
        x, y, z = queue.popleft()
        options = [(x + dx, y + dy, z + dz) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)) for dy in (1, 0, -1, -2, -3)]
        if canvas.get(x, y, z).endswith(('water', 'ladder')):
            options += [(x, y + 1, z), (x, y - 1, z)]
        for option in options:
            if option in seen or not canvas.inside(*option) or not stands(*option):
                continue
            ox, oy, oz = option
            if oy > y and not passable(canvas.get(x, y + 2, z)) or oy < y and not all(passable(canvas.get(ox, up, oz)) for up in range(oy, y + 2)):
                continue
            seen.add(option)
            queue.append(option)
    return seen


def check_den():
    den = wolf_den.entrance('owo')
    seen = reach(den, (4, wolf_den.DEPTH + 1, 1))
    assert (4, 1, 8) in seen, 'there is no way down into the den'
    back = reach(den, (4, 1, 8))
    assert (4, wolf_den.DEPTH + 1, 1) in back, 'there is no way out of the den'
    for piece in (wolf_den.hub, wolf_den.tunnel, wolf_den.barracks, wolf_den.storage, wolf_den.training, wolf_den.corridor, wolf_den.throne):
        canvas = piece('owo')
        doors = [position for position in canvas.blocks if canvas.get(*position) == 'minecraft:jigsaw']
        seen = reach(canvas, doors[0])
        for door in doors:
            assert door in seen, f'{canvas.name}: door {door} cannot be reached'
        for position in canvas.blocks:
            if canvas.get(*position) in ('minecraft:chest', 'minecraft:barrel') and canvas.blocks[position][2]:
                x, y, z = position
                near = [(x + dx, y + dy, z + dz) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)) for dy in (0, -1)]
                assert any(place in seen for place in near), f'{canvas.name}: {position} cannot be reached'


if __name__ == '__main__':
    check_den()
    print('all paths are open')
