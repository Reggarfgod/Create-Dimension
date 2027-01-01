ChangeLog
# [NEW] [Version: 2.0.1]

Minecraft Version: 1.20.1, 1.21.1 ( NeoForge, Forge and Fabric )
Date: Jan 1, 2027

The Update will be live soon :- https://www.curseforge.com/minecraft/mc-mods/create-dimension-steamworks-realm
checkout full changelogs with image on discord :- https://discord.gg/kb6BntpcYq

## Fixed

- **Ores Missing in Steamworks Realm**: Fixed an issue where ores could fail to generate in some worlds or modpacks, ensuring vanilla and modded ores spawn reliably across every layer ([#17](https://github.com/Reggarfgod/Create-Dimension/issues/17)).
- **Just Dire Things Ores Spawning Naturally**: Stopped special progression-only ores from *Just Dire Things* (Raw Primal Coal, Raw Blaze Ember, Raw Voidflame Coal, Raw Eclipse Ember, Ferricore, Blazegold, Celestigem, and Eclipse Alloy) from spawning naturally and taking over the stone layer.
- **Wrong Ores Appearing in the Stone Layer**: Cleaned up ore spawning so ores from other dimensions (like The Aether, Undergarden, Deeper and Darker, Eternal Starlight, and *AllTheOres* "Other" ores) and ores belonging in the End, Nether, or Deepslate layers no longer mix into the stone layer by mistake.
- **Create: New Age Ore Generation**: *Thorium Ore* and *Magnetite* from *Create: New Age* now generate properly in the Steamworks Realm across NeoForge, Forge, and Fabric.
- **JEI World Gen Tab**: Fixed an issue where JEI's **World Gen** tab only showed Overworld spawns instead of also listing Steamworks Realm ore depths and drops.

## Added / Improved

- **Fabric 1.20.1 Support**: Create: Dimension is now available on **Minecraft 1.20.1 (Fabric)** alongside **1.20.1 (Forge)** and **1.21.1 (NeoForge)**.
- **48 New Languages**: Added translations for 48 more languages (49 total), including Hindi, Kannada, Tamil, Arabic, Chinese (Simplified, Traditional & Hong Kong), French, German, Italian, Japanese, Korean, Polish, Portuguese, Russian, Spanish, Turkish, Ukrainian, Vietnamese, and more.
- **Easy Ore Filtering Configs**: Added two new options to `config/create_dimension/common.toml` so players and modpack makers can hide specific mods or ores (`blacklisted_ores`) and choose whether extra untagged modded ores should spawn (`include_untagged_ores`).
- **Better Library & Welcome Popup**: Added **Better Library (`better_lib` 3.0.0+)** as a required dependency with an in-game welcome popup for Discord, bug reports, and updates. You can turn it off anytime using `enable_in_game_message` in the config.
- **Updated Compatibility**: Updated loader and mod support across Forge `1.20.1`, Fabric `1.20.1`, and NeoForge `1.21.1` for smoother performance and fewer conflicts in modern modpacks.

> **Note:** Existing chunks in old worlds keep any blocks that were already generated. Explore new chunks or reset the Steamworks Realm dimension folder to see the updated ore generation.

------------------------------------------------------------------------------------------------------------
# [OLD] [Version: 2.0.0]

Minecraft Version: 1.20.1, 1.21.1 ( NeoForge and Forge )

The Update will be live soon :- https://www.curseforge.com/minecraft/mc-mods/create-dimension-steamworks-realm
checkout full changelogs with image on discord :- https://discord.gg/kb6BntpcYq

## Fixed

- Fixed world crashing and loading errors when creating or joining worlds.
- Fixed trains not traveling through portals properly on Minecraft 1.21.1.
- Fixed game startup issues and missing library errors on newer Minecraft versions.
- Fixed compatibility timing issues between JEI and JER.
- Fixed graph bounds errors in JER's ore distribution preview.

## Added / Improved

- **Craftable Portal Igniter**: The Dimension Igniter now has a crafting recipe and no longer requires trading with custom villagers.
- **Modded Ore Support**: Ores added by other mods (like copper, zinc, tin, silver, and more) now generate in matching layers of the Steamworks Realm.
- **JEI / JER World Gen Preview**: Shows Steamworks Realm ore spawn heights, vein sizes, and drops right inside JEI's **World Gen** tab across the End, Nether, Deepslate, and Stone/Andesite layers.
- **Customizable Config Options**: Customize ore spawn rates, vein spacing, vein sizes, layer heights (Bedrock through Grass), and ore Y-levels in `config/create_dimension/common.toml`.
- **Taller Dimension**: Increased total world height to 704 blocks for bigger Create mining rigs and train setups.
- **Simpler Setup**: Removed the old `create:bettervillagers` requirement so everything works on its own.
- **Smoother Ore Spawning & Cleanup**: Rebuilt ore generation and streamlined mod files for better performance and modpack compatibility.

------------------------------------------------------------------------------------------------------------
# [OLD] [Version: 1.0.4]

Note: Before updating the mod, please make a backup of your world to prevent any potential data loss or compatibility issues.

## Fixed

- Trains can now travel through portals!

## Added / Improved

- Updated portal textures for a fresh new look.
- Slightly improved world performance.
- You can now set your respawn point in the dimension.
- Added Ponder guides.
- Increased world height to 640 blocks for taller builds.
- Changed the Andesite portal frame block on one side to Train Casing.

------------------------------------------------------------------------------------------------------------
# [OLD] [Version: 1.0.3]

## Fixed

- Fixed a startup crash caused by a missing class error.
- Fixed Emerald ore generation.
