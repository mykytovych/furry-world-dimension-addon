# Furry Dimension

An addon for [Furry World](https://github.com/mykytovych/furry-world) that adds a dimension of its own with OwO, UwU and ToT biomes.

The addon is at the very beginning of its development: for now it only loads together with Furry World.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.268 or newer
- [Furry World](https://github.com/mykytovych/furry-world/releases) 0.1.2 or newer
- [GeckoLib](https://modrinth.com/mod/geckolib) 4.9.6 or newer for NeoForge 1.21.1, because Furry World needs it

## Building

You need Java 21.

```
./gradlew build
```

The mod file appears in `build/libs`. To start a test client:

```
./gradlew runClient
```

The marshmallow and stone textures are drawn by a script. It needs Python with Pillow:

```
python tools/textures/draw_marshmallow.py src/main/resources/assets/furry_dimension/textures
```

## Use of generative AI

This mod is created using generative AI. It helps to make the code, models, textures, buildings and texts. The idea, the design decisions and the playtesting are human.

## License

MIT, see [LICENSE](LICENSE). Third-party assets are listed in [CREDITS.md](CREDITS.md).
