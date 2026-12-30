"""Makes sure that all pieces, pools and blocks that structures refer to exist.

Usage: python tools/structures/check_references.py
"""
import json
import sys
from pathlib import Path

from nbt import load

ROOT = Path(__file__).resolve().parents[2]
STRUCTURES = ROOT / 'src/main/resources/data/furry_dimension/structure'
GENERATED = ROOT / 'src/generated/resources'


def main():
    problems = set()
    folder = GENERATED / 'data/furry_dimension/worldgen/template_pool'
    pools = {'furry_dimension:' + file.relative_to(folder).as_posix()[:-5] for file in folder.rglob('*.json')}
    used = set()
    for file in folder.rglob('*.json'):
        for entry in json.loads(file.read_text(encoding='utf-8'))['elements']:
            piece = entry['element']['location'].split(':')[1]
            used.add(piece)
            if not (STRUCTURES / f'{piece}.nbt').exists():
                problems.add(f'{file.name} refers to the missing piece {piece}')
    blocks = {file.stem for file in (GENERATED / 'assets/furry_dimension/blockstates').glob('*.json')}
    for file in STRUCTURES.rglob('*.nbt'):
        name = file.relative_to(STRUCTURES).as_posix()[:-4]
        if name not in used:
            problems.add(f'{name} is never used')
        root = load(file.read_bytes())
        for state in root['palette'][1][1]:
            namespace, path = state['Name'][1].split(':')
            if namespace == 'furry_dimension' and path not in blocks:
                problems.add(f'{name} has the unknown block {path}')
        for block in root['blocks'][1][1]:
            pool = block.get('nbt', (0, {}))[1].get('pool', (0, 'minecraft:empty'))[1]
            if pool != 'minecraft:empty' and pool not in pools:
                problems.add(f'{name} refers to the missing pool {pool}')
    print(*sorted(problems), sep='\n') if problems else print('all references are fine')
    sys.exit(bool(problems))


if __name__ == '__main__':
    main()
