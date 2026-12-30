"""Helpers that write resource files. Everything goes to src/generated/resources."""
import json
import shutil
from pathlib import Path

from format_26 import convert

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / 'src/generated/resources'
MOD = 'furry_dimension'
CORE = 'furry_world'
KINDS = ('owo', 'uwu', 'tot')
MINERALS = {'owo': 'owonite', 'uwu': 'uwunite', 'tot': 'totonite'}

written = {}


def rl(name, namespace=MOD):
    return name if ':' in name else f'{namespace}:{name}'


def write(path, content):
    assert path not in written, f'{path} is written twice'
    written[path] = content


def asset(path, content):
    write(f'assets/{MOD}/{path}.json', content)


def data(path, content, namespace=MOD):
    write(f'data/{namespace}/{path}.json', content)


tags = {}


def tag(registry, name, *values):
    """Adds values to a tag. Names without a namespace belong to this mod."""
    entries = tags.setdefault((registry, rl(name)), [])
    for value in values:
        value = '#' + rl(value[1:]) if value.startswith('#') else rl(value)
        if value not in entries:
            entries.append(value)


def both_tags(name, *values):
    tag('block', name, *values)
    tag('item', name, *values)


lang = {'en_us': {}, 'uk_ua': {}}


def name(key, english, ukrainian):
    assert key not in lang['en_us'], key
    lang['en_us'][key] = english
    lang['uk_ua'][key] = ukrainian


def flush():
    """Writes tags, translations and everything else, and removes files that are not generated anymore."""
    for (registry, tag_name), values in tags.items():
        namespace, path = tag_name.split(':')
        write(f'data/{namespace}/tags/{registry}/{path}.json', {'values': values})
    for language, entries in lang.items():
        write(f'assets/{MOD}/lang/{language}.json', entries)
    files = convert(written)
    for folder in ('assets', 'data'):
        for old in (OUT / folder).rglob('*.json'):
            if old.relative_to(OUT).as_posix() not in files:
                old.unlink()
    for path, content in files.items():
        file = OUT / path
        file.parent.mkdir(parents=True, exist_ok=True)
        text = json.dumps(content, indent=2, ensure_ascii=False) + '\n'
        if not file.exists() or file.read_text(encoding='utf-8') != text:
            file.write_text(text, encoding='utf-8', newline='\n')
    print(len(files), 'files')
