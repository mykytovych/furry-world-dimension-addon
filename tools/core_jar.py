"""Finds the file of Furry World in the cache of Gradle. Files for different versions of Minecraft have the same name there."""
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def properties():
    lines = (ROOT / 'gradle.properties').read_text(encoding='utf-8').splitlines()
    return dict(line.split('=', 1) for line in lines if '=' in line and not line.startswith('#'))


def find_core_jar():
    values = properties()
    folder = Path.home() / '.gradle/caches/modules-2/files-2.1/io.github.mykytovych.furryworld/furry_world' / values['furry_world_version']
    for file in folder.glob('*/*.jar'):
        jar = zipfile.ZipFile(file)
        if f'versionRange="{values["minecraft_version_range"]}"' in jar.read('META-INF/neoforge.mods.toml').decode('utf-8'):
            return jar
    raise SystemExit('Run ./gradlew build first. It downloads Furry World.')
