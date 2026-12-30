# Furry Dimension

![Furry Dimension](src/main/resources/furry_dimension_logo.png)

An addon for [Furry World](https://github.com/mykytovych/furry-world) that adds a dimension of its own. Everything there has a mood: pink OwO hills, peach UwU terraces and turquoise ToT lowlands, each with its own stone, trees, settlements and dungeons.

The mod is in beta: balance may still change between versions, so back up worlds you care about.

| | |
|---|---|
| ![Pink hills with trees that have cat ears](docs/images/owo.jpg) OwO Hills | ![Terraces with heart-shaped trees](docs/images/uwu.jpg) UwU Terraces |
| ![Lowlands with lakes and weeping trees](docs/images/tot.jpg) ToT Lowlands | ![A settlement of local wood and stone](docs/images/settlement.jpg) A settlement |
| ![A big wolf with a crown and a red cape in his hall](docs/images/den.jpg) The den of the barbarians | ![Three statues in a hall under the ground](docs/images/temple.jpg) The temple of tears |

![The way in and the way back](docs/images/portal.jpg)

## Installation

This page is about the version for Minecraft 26.4.1. There is also a version for [Minecraft 1.21.1](https://github.com/mykytovych/furry-world-dimension-addon/tree/mc-1.21.1). Download both from [Releases](https://github.com/mykytovych/furry-world-dimension-addon/releases).

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.4.1.
2. Download [Furry World](https://github.com/mykytovych/furry-world/releases) 0.1.2 or newer and [GeckoLib](https://modrinth.com/mod/geckolib) for NeoForge 26.4.1. The addon does not start without them.
3. Put all three files, `furry_dimension-26.4.1-<version>.jar`, Furry World and GeckoLib, into the `mods` folder. In multiplayer the server and every player need them.

## How to get there

Build a frame of Owonite blocks like a Nether portal: at least 4 blocks wide and 5 high, and the corners do not matter. Then use one UwUnite on the inside of the frame. The UwUnite is used up.

On the other side the game builds a frame of dormant Owonite. It drops nothing when it is mined. The way back works like the way there, and distances are the same in both worlds. You can sleep in the dimension, and the night passes for everybody.

## What is in the mod

- **OwO Hills**: round hills, trees with cat ears and ponds in the shape of a paw. The pink stone is rich in Owonite.
- **UwU Terraces**: wide steps, heart-shaped trees and heart-shaped ponds. The peach stone is rich in UwUnite.
- **ToT Lowlands**: lakes, weeping trees and rocks in the shape of a tear with springs that run down their sides. The turquoise stone is rich in ToTonite.
- **Stone**: every biome has stone, cobblestone and bricks with stairs, slabs, walls, a button and a pressure plate. You can use them wherever vanilla recipes need stone or cobblestone.
- **Wood**: every biome has a full set, from logs and planks to doors, trapdoors, signs, hanging signs, boats and saplings.
- **Ores**: Owonite, UwUnite and ToTonite are in every biome, but about three times more common in their own. There are also iron, redstone, lapis lazuli and emeralds, all in local stone.
- **Fiery marshmallow**: the local coal. An ore drops two to four. It burns as long as coal, and works in campfires, fire charges and soul torches. Nine make a block. There is no ordinary coal in the dimension.
- **Marshmallow torch**: a marshmallow on a stick makes four. He is as bright as an ordinary torch and looks at the one who placed him, with his arms up.
- **Settlements**: the same foxes, dogs, bears, moles and beavers live here, in houses of local blocks. Everything works like in Furry World: reputation, requests, gifts, cubs and raids. Beavers and moles share local wood, stone and marshmallows.
- **Den of the barbarians**: a ruined tower leads down to halls full of wolves and things they have stolen. In the last hall the chieftain sits. He charges at his enemies after a growl and calls the pack twice in a fight. He drops his horn: wolves who hear it become slow and weak and glow for a while. In a full fursuit you can walk past all of them, if you do not hit anybody first.
- **Temple of tears**: only in the ToT Lowlands, under a small shrine with a well. Take a deep breath, look for pockets of air and remember the three faces on the wall at the end of the flooded corridor. The statues in the hall want to have the same faces. Behind the seal, watch where you step. The treasure is a Comforting Tear, which removes bad effects, heals and lets you breathe underwater, again and again.
- **Captured settlements**: wolves live in the houses, and the residents are tied up in a stone building. Drive the wolves away and right-click the captives. They move back in, remember who has helped them, and the settlement comes back to life.

A companion fox does not go through portals, because Furry World keeps him in his own dimension.

## Advancements

The mod has its own tab with 11 advancements.

## Settings

Everything is in `config/furry_dimension-synced.toml`: how often ores appear and where, how long the portal takes and how far it looks for an existing one, how far apart dungeons are, how strong the chieftain is and how big his pack, what his horn and the Comforting Tear do, and how much reputation a freed captive brings. Ore and dungeon distance changes only affect newly generated chunks.

Settlements use the settings of Furry World. Only the chance of a forge in medium settlements is fixed here: about one in two has it.

`/locate structure #furry_dimension:settlements` finds the nearest settlement. For dungeons use `#furry_dimension:wolf_dens`, `furry_dimension:temple_of_tears` and `#furry_dimension:captured_settlements`.

## Requirements

- Minecraft 26.4.1
- NeoForge 26.4.1.7-beta or newer
- Furry World 0.1.2 or newer
- GeckoLib 5.6 or newer for NeoForge 26.4.1

## Building

You need Java 25.

```
./gradlew build
```

The mod file appears in `build/libs`. To start a test client:

```
./gradlew runClient
```

### Generated files

Textures, models, recipes, worldgen files and buildings are made by scripts in `tools`. They need Python 3.12 or newer with Pillow, and the file of Furry World, which `./gradlew build` downloads.

```
python tools/textures/draw_all.py
python tools/structures/recolor.py
python tools/structures/build.py
python tools/resources/generate.py
python tools/structures/check_paths.py
python tools/structures/check_references.py
```

The scripts describe files in the format of Minecraft 1.21.1, and `tools/resources/format_26.py` turns them into the format of 26.4.1. This way the scripts are the same for both versions.

### Automatic checks

`./gradlew runScenario -Pscenario=portal` starts the game, plays a scenario from `src/dev/scenarios` and closes the game. Look for lines with `SCENARIO` in the log. Screenshots are in `run/scenario/screenshots`. The helper mod in `src/dev` is not a part of the released file.

## Use of generative AI

This mod was created using generative AI. It helped to make the code, models, textures, buildings and texts. The idea and the final decisions are human.

## License

MIT, see [LICENSE](LICENSE). Third-party assets are listed in [CREDITS.md](CREDITS.md).
