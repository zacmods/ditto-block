# Ditto Block (Fabric, Minecraft Java 26.4)

A block that turns into whatever you place it against. It stays that way until you break it, and then it
drops a Ditto Block again. You never get the copied block's drops, so you can't use it to duplicate ores,
beacons or anything else valuable.

![Ditto Blocks copying the real blocks below them](docs/screenshot.png)

*Bottom row: real blocks. Top row: Ditto Blocks copying them. The plain purple one at the far left is an
unused Ditto Block. Taken automatically by the client game test.*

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
- **Sneak while placing** to put down a plain Ditto Block that doesn't copy anything.
- **Place it against another copy** and it copies the same look. It never turns back into the real block.
- **Break it** and you get a Ditto Block back, never the copied block. Explosions destroy it, the same as
  most blocks.

### What a copy acts like
- **Looks like it:** the textures, the grass and leaf colours for the biome, glass you can see through, and
  the break particles.
- **Mines like it:** a copy of obsidian takes as long as obsidian, and a pickaxe speeds up a copy of
  stone. The drop is always a Ditto Block, whatever tool you use.
- **Gives off its light:** a copy of glowstone or a sea lantern lights the area.
- **Doesn't work like it:** a copy is a disguise, not the real block. Copied sand doesn't fall, copied
  redstone blocks don't power anything, copied farmland can't be planted on, and copies never count
  toward beacon pyramids or conduit frames. Footstep and break sounds stay the Ditto Block's own.

### What it won't copy
- Anything that stores items or data: chests, furnaces, hoppers, beacons, spawners, shulker boxes and so on.
- Anything unbreakable: bedrock, barriers, end portal frames. A copy of those could never be broken back.
- Anything that isn't a full cube: stairs, slabs, fences, plants, torches. (Planned for a later version.)
- Anything in the block tag `dittoblock:cannot_copy`, which only holds reinforced deepslate by default.
  Server owners can add more with a datapack.

If you place it against something it won't copy, you get a plain Ditto Block.

## Known limits (version 1)
- Pistons can't move Ditto Blocks, the same as chests.
- Copied glass on top of real glass shows the edge between them, which two real glass blocks would hide.
- Connected-texture mods should work through Fabric's block appearance API, but this hasn't been tested yet.

## Building
Requires JDK 25.

    ./gradlew build

The jar ends up in `build/libs/`. Every push also builds on GitHub Actions. Download the jar from the
run's **ditto-block** artifact.

The `build` job runs the server game tests (copying, sneak-placing, refused blocks, light, drops).
The `client_game_test` job starts the real game on a virtual screen, takes the screenshot above, and
pushes it to the `ci-screenshots` branch.
