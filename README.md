# Ditto Block (Minecraft Java 1.21.5 to 26.4: Fabric, NeoForge and Forge)

A clear, aqua-tinted acrylic block that turns into whatever block you place it against.

It stays that way until you break it, and then it
drops a Ditto Block again. You never get the copied block's drops, so you can't use it to duplicate ores,
beacons or anything else valuable.

![Ditto Blocks copying the real blocks below them](docs/screenshot.png)

*Bottom row: real blocks. Top row: Ditto Blocks copying them. The clear blocks at each end are plain
Ditto Blocks that haven't copied anything. Taken automatically by the client game test.*

![A 2x2 wall of plain Ditto Blocks with gold and bricks behind it](docs/closeup.png)

*Plain Ditto Blocks up close.*

![A row of real glass next to a row of Ditto Blocks copying glass](docs/glass_rows.png)

*Real glass (left) and copied glass (right): both join up into one clear pane.*

## Getting some
Crafting table: put 8 junk blocks around a slime ball and you get **8 Ditto Blocks**.

    # # #
    # S #      # = any junk block (see below), mixed however you like
    # # #      S = slime ball

The junk blocks are cobblestone, cobbled deepslate, dirt, coarse dirt, gravel, netherrack, tuff, andesite,
diorite and granite. The list is the item tag `dittoblock:feedstock`, so a datapack can change it.
They're also in the Building Blocks creative tab.

## Using it
- **Place it against a block** and it becomes that block. Logs, pumpkins and other blocks that face a
  direction turn the way they would if you'd placed the real thing.
- **Sneak while placing** to put down a plain Ditto Block that doesn't copy anything. Plain ones are clear
  plastic: light passes through them, and plain blocks placed together look like one clear piece, like glass.
- **Place it against another copy** and it copies the same look. It never turns back into the real block.
- **Break it** and you get a Ditto Block back, never the copied block. Explosions destroy it, the same as
  most blocks.

### What a copy acts like
- **Looks like it:** the textures, the grass and leaf colours for the biome, glass you can see through, and
  the break particles.
- **Mines like it:** a copy of obsidian takes as long as obsidian, and a pickaxe speeds up a copy of
  stone. The drop is always a Ditto Block, whatever tool you use.
- **Gives off its light:** a copy of glowstone or a sea lantern lights the area.
- **Lets light through like it:** light passes through a copy of glass as freely as through real glass,
  without the smooth-lighting shadows a solid block casts. Leaves and ice dim it a little, and tinted
  glass blocks it, the same as the real blocks.
- **Joins up like it:** copies of glass next to each other (or next to real glass) hide the faces between
  them, so a row or wall of copied glass looks like one clear pane instead of a stack of framed cubes.
- **Doesn't work like it:** a copy is a disguise, not the real block. Copied sand doesn't fall, copied
  redstone blocks don't power anything, copied farmland can't be planted on, and copies never count
  toward beacon pyramids or conduit frames. Footstep and break sounds stay the Ditto Block's own:
  a dry plastic knock, and a plastic snap when it breaks.

### What it won't copy
- Anything that stores items or data: chests, furnaces, hoppers, beacons, spawners, shulker boxes and so on.
- Anything unbreakable: bedrock, barriers, end portal frames. A copy of those could never be broken back.
- Anything that isn't a full cube: stairs, slabs, fences, plants, torches. (Planned for a later version.)
- Anything in the block tag `dittoblock:cannot_copy`, which only holds reinforced deepslate by default.
  Server owners can add more with a datapack.

If you place it against something it won't copy, you get a plain Ditto Block.

## Sounds
The Ditto Block has its own sounds for placing, breaking, mining, walking and landing on it. The sound files
live in `assets/dittoblock/sounds/block/ditto_block/`, and the block sound set (26.4's data-driven sound
format) is `data/dittoblock/block_sound_set/plastic.json`. They were generated from scratch for this mod.

## Known limits (version 1)
- Pistons can't move Ditto Blocks, the same as chests.
- Where copied glass touches real glass, the real block still draws its face against the copy, so one
  line shows there that two real glass blocks would hide. Copies hide their own side, and copies next to
  copies join up completely.
- Connected-texture mods should work through Fabric's block appearance API, but this hasn't been tested yet.

## Versions
The mod is built for Fabric, NeoForge and Forge, for Minecraft 1.21.5 to 1.21.11 and 26.1 to 26.4. Each
loader and Minecraft version needs its own jar:

| Jar | Loader | Runs on |
|---|---|---|
| `ditto-block-fabric-1.0.0+1.21.5.jar` | Fabric | Minecraft 1.21.5 |
| `ditto-block-fabric-1.0.0+1.21.8.jar` | Fabric | Minecraft 1.21.6, 1.21.7, 1.21.8 |
| `ditto-block-fabric-1.0.0+1.21.10.jar` | Fabric | Minecraft 1.21.9, 1.21.10 |
| `ditto-block-fabric-1.0.0+1.21.11.jar` | Fabric | Minecraft 1.21.11 |
| `ditto-block-fabric-1.0.0+26.1.2.jar` | Fabric | Minecraft 26.1, 26.1.1, 26.1.2 |
| `ditto-block-fabric-1.0.0+26.2.jar` | Fabric | Minecraft 26.2 |
| `ditto-block-fabric-1.0.0+26.3.jar` | Fabric | Minecraft 26.3 |
| `ditto-block-fabric-1.0.0+26.4.jar` | Fabric | Minecraft 26.4, 26.4.1 |
| `ditto-block-neoforge-1.0.0+1.21.5.jar` | NeoForge | Minecraft 1.21.5 |
| `ditto-block-neoforge-1.0.0+1.21.8.jar` | NeoForge | Minecraft 1.21.6, 1.21.7, 1.21.8 |
| `ditto-block-neoforge-1.0.0+1.21.10.jar` | NeoForge | Minecraft 1.21.9, 1.21.10 |
| `ditto-block-neoforge-1.0.0+1.21.11.jar` | NeoForge | Minecraft 1.21.11 |
| `ditto-block-neoforge-1.0.0+26.1.2.jar` | NeoForge | Minecraft 26.1, 26.1.1, 26.1.2 |
| `ditto-block-neoforge-1.0.0+26.2.jar` | NeoForge | Minecraft 26.2 |
| `ditto-block-neoforge-1.0.0+26.3.jar` | NeoForge | Minecraft 26.3 |
| `ditto-block-neoforge-1.0.0+26.4.1.jar` | NeoForge | Minecraft 26.4, 26.4.1 |
| `ditto-block-forge-1.0.0+1.21.5.jar` | Forge 55 | Minecraft 1.21.5 |
| `ditto-block-forge-1.0.0+1.21.6.jar` | Forge 56 | Minecraft 1.21.6 |
| `ditto-block-forge-1.0.0+1.21.7.jar` | Forge 57 | Minecraft 1.21.7 |
| `ditto-block-forge-1.0.0+1.21.8.jar` | Forge 58 | Minecraft 1.21.8 |
| `ditto-block-forge-1.0.0+1.21.9.jar` | Forge 59 | Minecraft 1.21.9 |
| `ditto-block-forge-1.0.0+1.21.10.jar` | Forge 60 | Minecraft 1.21.10 |
| `ditto-block-forge-1.0.0+1.21.11.jar` | Forge 61 | Minecraft 1.21.11 |
| `ditto-block-forge-1.0.0+26.1.2.jar` | Forge 64 | Minecraft 26.1.2 |
| `ditto-block-forge-1.0.0+26.2.jar` | Forge 65 | Minecraft 26.2 |
| `ditto-block-forge-1.0.0+26.3.jar` | Forge 66 | Minecraft 26.3 |
| `ditto-block-forge-1.0.0+26.4.1.jar` | Forge 68 | Minecraft 26.4.1 |

Forge starts a new major version for every Minecraft release, hotfixes included, so each Forge jar runs on
exactly one Minecraft version. Players on 26.1, 26.1.1 or 26.4 should update to the hotfix (26.1.2 or 26.4.1).

Everything above works the same on all three loaders, with these differences:
- **NeoForge:** real glass next to a copy of glass also hides its face, so the line described under
  *Known limits* doesn't show there.
- **Forge:** Forge has no way for one block to report another block's look, so connected-texture mods see a
  copy as a Ditto Block.
- **1.21.5 to 26.3:** block sounds aren't data files yet in these versions, so the plastic sounds are set in
  code instead of `data/dittoblock/block_sound_set/plastic.json`. They sound the same.
- **1.21.x:** needs Java 21, like Minecraft 1.21 itself. NeoForge only finished 1.21.5, 1.21.8, 1.21.10 and
  1.21.11 (its 1.21.6, 1.21.7 and 1.21.9 builds stayed in beta), so the NeoForge 1.21.8 and 1.21.10 jars
  also cover the versions before them.

## Renamed from Mimic Block
This mod used to be called Mimic Block (`mimicblock:mimic_block`). The old block and item IDs are mapped to
the new ones, so Mimic Blocks in existing worlds and inventories turn into Ditto Blocks and keep their
disguises. Datapacks that add to the old `mimicblock:cannot_copy` or `mimicblock:feedstock` tags need to
use `dittoblock:` instead.

## Building
Requires JDK 25 (Gradle downloads JDK 21 by itself for the 1.21.x builds).

The Fabric build lives in the repository root and builds one Minecraft version at a time:

    ./gradlew build                (26.4)
    ./gradlew build -Pmc=26.1      (or 26.2, 26.3)
    ./gradlew build -Pmc=1.21.8    (or 1.21.5, 1.21.10, 1.21.11)

The jar ends up in `build/libs/`. Code that differs between Minecraft versions lives in folders named after
them, such as `src/mc26.4` or `src/mc26.1-26.3`, each with `main/`, `client/` and `gametest/` inside.
Minecraft 1.21.x changed too much to share that code, so it has its own folder, `src-1.21`, laid out the same
way. The Minecraft and Fabric API versions for each one are in `gradle.properties`.

Every push also builds all eight Fabric versions on GitHub Actions. Download the jars from the run's
`ditto-block-fabric-<version>` artifacts. The `build` jobs run the server game tests (copying, sneak-placing,
refused blocks, light, drops). The `client_game_test` jobs start the real game on a virtual screen and take
screenshots like the one above: 26.4's go to the `ci-screenshots` branch, the others to
`ci-screenshots-<version>`, such as `ci-screenshots-1.21.8`.

### NeoForge and Forge
Each loader has its own folder (`neoforge/`, `forge/`) and builds one Minecraft version at a time:

    ./gradlew -p neoforge build -Pmc=26.3
    ./gradlew -p forge build -Pmc=1.21.7

The jar ends up in `neoforge/build/libs/` or `forge/build/libs/`. Textures, sounds, recipes, tags and loot
tables come from `src/main/resources`, shared with the Fabric build. Code that differs between Minecraft
versions lives in folders named after them, such as `neoforge/src/mc26.4` or `neoforge/src/mc26.1-26.3`,
and 1.21.x has its own folder in each, such as `neoforge/src-1.21`. The version numbers of NeoForge and Forge for each Minecraft version are in each folder's
`gradle.properties`.

On GitHub Actions the **neoforge and forge** workflow builds all nineteen jars (download them from the run's
`ditto-block-neoforge-<version>` and `ditto-block-forge-<version>` artifacts), runs the server game tests in
`loader-tests/` on each one, and starts each client on a virtual screen to check the Ditto Block model loads.
