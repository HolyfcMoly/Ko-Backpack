# Ko-Backpacked for Minecraft 26.4

Backpacks for Fabric with 20 designs, augments and menu frames.

Based on [Backpacked](https://github.com/MrCrayfish/Backpacked) by MrCrayfish. Modified by HolyfcMoly, 2026.

The code is licensed under [LGPL 2.1](LICENSE). Textures: © 2026 HolyfcMoly, All Rights Reserved. See [NOTICE](NOTICE).

## Requirements

- Minecraft 26.4 or 26.4.1
- Java 25
- Fabric Loader 0.20.1 or newer
- Fabric API 0.169.4+26.4 or newer
- Optional: JEI, Mod Menu

## Build and run

JDK 25 is required. On Linux and macOS use `./gradlew`.

```powershell
.\gradlew.bat build      # build the mod, the JAR is in build/libs
.\gradlew.bat runClient  # start the game with the mod
.\gradlew.bat runServer  # start a server with the mod, accept the EULA in runs/server/eula.txt first
```

## Resource packs

A normal resource pack can change the look of the existing backpacks. Put it in `resourcepacks` and enable it in the game options.

```
my_pack.zip
├─ pack.mcmeta
└─ assets/ko_backpacked/
   ├─ textures/backpack/<backpack>.png       texture
   ├─ models/ko_backpacked/<backpack>.json   model
   └─ lang/en_us.json                        names and descriptions
```

`pack.mcmeta`:

```json
{
  "pack": {
    "description": "My backpack textures",
    "min_format": 104,
    "max_format": 104
  }
}
```

The original files are in [`common/src/main/resources/assets/ko_backpacked`](common/src/main/resources/assets/ko_backpacked). Keep the same file names.

## Addons

An addon is one archive that adds new backpacks, including how they are unlocked.

- Singleplayer: put it in `resourcepacks`. It is enabled automatically.
- Dedicated server: put it in `world/datapacks`. Every player also needs it in `resourcepacks`.

Restart the game or the server after adding it.

This example adds the backpack `my_addon:my_bag`. Use your own names in lowercase. Names that start with `frame_` are reserved for menu frames.

```
my_addon.zip
├─ ko_backpacked_addon.mcmeta
├─ assets/my_addon/
│  ├─ textures/backpack/my_bag.png
│  ├─ models/ko_backpacked/my_bag.json
│  ├─ models/ko_backpacked/my_bag_straps.json   optional, shoulder straps
│  ├─ ko_backpacked/my_bag.json                 optional, position of the model
│  └─ lang/en_us.json
└─ data/my_addon/ko_backpacked/my_bag.json      unlock condition
```

`ko_backpacked_addon.mcmeta` marks the archive as an addon. All fields are required:

```json
{
  "ko_backpacked_addon": {
    "name": "My Addon",
    "description": "Adds a new backpack",
    "author": "Me",
    "addon_format": 1,
    "assets_format": 104,
    "data_format": 129
  }
}
```

`assets/my_addon/models/ko_backpacked/my_bag.json` is a normal Minecraft block model:

```json
{
  "textures": {
    "bag": "my_addon:backpack/my_bag",
    "particle": "my_addon:backpack/my_bag"
  },
  "elements": [
    {
      "from": [4, 1, 8],
      "to": [12, 10, 12],
      "faces": {
        "north": { "uv": [0, 0, 8, 9], "texture": "#bag" },
        "south": { "uv": [0, 0, 8, 9], "texture": "#bag" },
        "east": { "uv": [8, 0, 12, 9], "texture": "#bag" },
        "west": { "uv": [8, 0, 12, 9], "texture": "#bag" },
        "up": { "uv": [0, 9, 8, 13], "texture": "#bag" },
        "down": { "uv": [0, 9, 8, 13], "texture": "#bag" }
      }
    }
  ]
}
```

`assets/my_addon/ko_backpacked/my_bag.json` sets the position in the hand, in menus and on shelves. Copy [`standard.json`](common/src/main/resources/assets/ko_backpacked/ko_backpacked/standard.json) and adjust it.

`assets/my_addon/lang/en_us.json`:

```json
{
  "backpack.my_addon.my_bag": "My Bag",
  "backpack.my_addon.my_bag.desc": "A bag from my addon.",
  "backpack.my_addon.my_bag.unlock": "Kill 50 zombies."
}
```

`data/my_addon/ko_backpacked/my_bag.json`:

```json
{
  "unlock_challenge": {
    "formatter": "ko_backpacked:killed_x_of_x",
    "challenge": {
      "type": "ko_backpacked:kill_mob",
      "mob": { "minecraft:entity_type": "minecraft:zombie" },
      "count": 50
    }
  }
}
```

Use `{}` instead to make the backpack available from the start. A backpack can have only one challenge.

### Challenges

All types start with `ko_backpacked:`. `count` is 1 by default.

| Type | Fields |
|---|---|
| `kill_mob` | `mob`, `item`, `count` |
| `mine_block` | `mined_block`, `item`, `player`, `count` |
| `craft_item` | `crafted_item`, `count` |
| `explore_biome` | `biome` (one or a list, required) |
| `travel_distance` | `total_distance` (required, 100 = 1 block), `movement`, `player` |
| `breed_animal` | `animal`, `count` |
| `feed_animal` | `animal`, `count` |
| `merchant_trade` | `merchant`, `item`, `count` |
| `interact_with_block` | `block`, `item`, `player`, `count` |
| `interact_with_entity` | `entity`, `item`, `player`, `count` |

`movement` is one value or a list: `walk`, `sprint`, `sneak`, `swim`, `walk_underwater`, `walk_on_water`, `climb`, `elytra_flying`, `fly`, `fall`, `vehicle`.

Mobs, items and blocks use the vanilla predicate format. Working examples of the challenges are in [`data/ko_backpacked/ko_backpacked`](common/src/main/resources/data/ko_backpacked/ko_backpacked).

### Formatters

`formatter` sets how the progress is shown. All of them start with `ko_backpacked:`.

`incomplete_complete` (default), `percentage`, `travelled_blocks`, `used_x_times`, `completed_x_of_x`, `collect_x_of_x`, `found_x_of_x`, `explored_x_of_x`, `killed_x_of_x`, `mined_x_of_x`, `cut_x_of_x`, `craft_x_of_x`, `traded_x_of_x`, `fed_x_of_x`, `bred_x_of_x`, `shear_x_of_x`, `pickpocketed_x_of_x`
