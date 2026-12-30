"""Builds the structure files of the dungeons.

Usage: python tools/structures/build.py
"""
from pathlib import Path

import prison
import temple
import wolf_den

OUT = Path(__file__).resolve().parents[2] / 'src/main/resources/data/furry_dimension/structure'


def main():
    for kind in ('owo', 'uwu', 'tot'):
        wolf_den.build(kind, OUT)
        prison.build(kind, OUT)
    temple.build(OUT)


if __name__ == '__main__':
    main()
