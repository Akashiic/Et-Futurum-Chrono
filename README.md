<p align="center">
  <img src=".github/assets/logo.png" alt="Et Futurum Chrono" width="720">
</p>

# Et Futurum Chrono

Et Futurum Chrono is a Minecraft 1.7.10 mod, forked from
[Et Futurum Requiem](https://github.com/Roadhog360/Et-Futurum-Requiem) through the
[GT New Horizons fork](https://github.com/GTNewHorizons/Et-Futurum-Requiem).

## Goal

The aim of this fork is to backport **everything** from newer Minecraft versions to 1.7.10, using
[UniMixins](https://modrinth.com/mod/unimixins) and any other technology that helps.

This is a goal, not a list of finished features. The first step is a study of what changed in newer versions, starting
with blocks and textures.

## Status

The fork has just started. So far it replaces the 1.7.10 block and item textures with the newer ones, and adds blocks of up to
Minecraft 26.4.1 that Et Futurum Requiem doesn't have: pale oak and poplar, sulfur, cinnabar, calcite, packed ice, snow and
resin variants, concrete and wool stairs and slabs, copper bars, chains, lanterns and torches, froglights, plants such as
dripleaves, eyeblossoms and torchflowers, candles, hanging signs, shelves, furniture such as
campfires, lecterns, grindstones and crafters, copper chests, corals, kelp, seagrass, sea pickles, the conduit, trial spawners,
vaults, suspicious sand and gravel, mob eggs, chain and repeating command blocks, structure blocks, and some others. The rest of the code is still that of Et Futurum Requiem, and the mod still identifies itself in game as *Et Futurum Requiem* (mod ID `etfuturum`). There are no Et Futurum Chrono releases yet.

## Dependencies

The mod requires [UniMixins](https://modrinth.com/mod/unimixins), more specifically the GTNH module, and
[GTNHLib](https://github.com/GTNewHorizons/GTNHLib).

In a big modpack it also needs [EndlessIDs](https://modrinth.com/mod/endlessids) (or another mod that extends the ID
limit): the mod adds several hundred blocks, and Minecraft 1.7.10 stops at 4096 with all the mods together. Without it
the game closes while loading with `Invalid id ... maximum id range exceeded`.

It uses MCLib's AssetDirector module to download assets from Mojang's servers.
Check [its wiki page](https://github.com/makamys/MCLib/wiki/AssetDirector) for more information.

The vanilla textures of blocks, items, mobs and effect icons are replaced with the ones of Minecraft 26.4.1. They are not in the
mod: the first time the game is opened, AssetDirector downloads that version from Mojang (about 42 MB). Which texture replaces
which is listed in [modern_block_textures.txt](src/main/resources/assets/etfuturum/modern_block_textures.txt),
[modern_item_textures.txt](src/main/resources/assets/etfuturum/modern_item_textures.txt),
[modern_mob_textures.txt](src/main/resources/assets/etfuturum/modern_mob_textures.txt) and
[modern_effect_icons.txt](src/main/resources/assets/etfuturum/modern_effect_icons.txt). Resource packs still go over them, and
`enableNewTextures` in `config/etfuturum/functions.cfg` turns them off.

The textures of the blocks added by this fork come from the same download, and are listed in
[new_block_textures.txt](src/main/resources/assets/etfuturum/new_block_textures.txt).

## Contributing

To enable incomplete test features, add `-Detfuturum.testing=true` to your JVM arguments. This also enables a debug item.

## Credits

Et Futurum Chrono is built on the work of others:

* **KryptonCaptain**, author of the Et Futurum build this line descends from.
* **jss2a98aj**, whose fork of that build became the base of Requiem.
* **Roadhog360**, who maintains Et Futurum Requiem.
* **makamys**, who among other things helped set up mixins, ported the expanded container code for Iron Shulker Boxes,
  and worked on CI and `nomixin` support in the Gradle and GitHub scripts.
* **embeddedt**, who contributed large backports such as the Backlytra port, spectator mode and the F3 gamemode
  switcher.
* The **GT New Horizons** team, who maintain the fork this repository was created from.

Everyone who contributed to Et Futurum Requiem:

<a href="https://github.com/Roadhog360/Et-Futurum-Requiem/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Roadhog360/Et-Futurum-Requiem" alt="Et Futurum Requiem contributors" />
</a>

## License

Licensed under the [LGPL-3.0](LICENSE), like the original project.

> **Warning:** although this project is licensed under the LGPL-3.0, a lot of the code here is a direct copy or
> adaptation of Mojang's original code. Be careful with what you do with it.
