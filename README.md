# Hopper Upper

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/hopper-upper"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Aim a hopper at the bottom face of a block and it points up. No new item and no recipe: it is the hopper you already have, aimed the way nobody tries.

![Two hoppers each set between a pair of chests: an ordinary one on the left funnelling down into the chest below, an upward one on the right funnelling up into the chest above](screenshots/hoppers.jpg)

## How it works

Place a hopper while looking up at the **bottom face** of a block and it becomes an upward hopper. Aimed at any other face it is a normal hopper. Broken, an upward hopper drops a regular hopper.

The upward hopper is a normal hopper run backwards:
- **Pulls items from below**: out of the container under it, or off the ground
- **Pushes items upward** into the block above

A column of them lifts a farm's harvest into a chest on the floor above.

## Learning it

Hoppers go down. Everyone knows hoppers go down, which is exactly why nobody tries pointing one up, and why this mod can sit installed for a year unnoticed.

With [village-quests](https://github.com/fatlard1993/village-quests) installed, a farmer who has carried grain up a ladder every harvest of their life asks you to build them something that lifts instead. A librarian whose shelves are upstairs may ask the same. Either wants it within a few blocks of where they stood when they asked.

## Features

- Full hopper functionality:
  - 5-slot inventory with hopper GUI
  - Redstone control (disable with a signal)
  - Comparator output support
  - Waterlogging
- Stacks held in it are capped at vanilla's 64, even where a stack-size mod has lifted the limit elsewhere
- With [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions) installed, the Upward Hopper can be drawn as a suspect in its Guess who game

## For server owners

### Pandorical

Hopper Upper goes on the server with [Fabric API](https://modrinth.com/mod/fabric-api). It registers the Upward Hopper's block and item, and their models and textures, through Pandorical's content sync, so connecting clients render it without a hopper-upper jar of their own.

**[Pandorical](https://github.com/fatlard1993/pandorical) must be installed on the server and client-side.** The Upward Hopper is a real registered block, so a client without Pandorical cannot render it and cannot receive chunks containing one.

### Development

Installing and how the Upward Hopper is built are in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
