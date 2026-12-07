# Mod Sets

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/mod-sets?style=for-the-badge&logo=modrinth)](https://modrinth.com/mod/mod-sets) [![Modrinth Version](https://img.shields.io/modrinth/v/mod-sets?style=for-the-badge&logo=modrinth&label=Latest)](https://modrinth.com/mod/mod-sets/versions) [![Modrinth Game Versions](https://img.shields.io/modrinth/game-versions/mod-sets?style=for-the-badge&logo=modrinth)](https://modrinth.com/mod/mod-sets/versions)
[![](https://cf.way2muchnoise.eu/full_890349_Downloads.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/mod-sets) [![](https://cf.way2muchnoise.eu/versions/890349.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/mod-sets)
[![GitHub](https://img.shields.io/github/license/SettingDust/ModSets?style=for-the-badge&logo=github)](https://github.com/SettingDust/ModSets) [![GitHub issues](https://img.shields.io/github/issues-raw/SettingDust/ModSets?style=for-the-badge&logo=github)](https://github.com/SettingDust/ModSets/issues)
[![Discord](https://img.shields.io/discord/1134045695020642334?style=for-the-badge&logo=discord&label=Discord)](https://discord.gg/exzXHb4aQj)

This project heavily inspired by [ThatOrThis](https://github.com/EZForever/ThatOrThis)
Mod Sets lets modpack authors offer in-game mod selection on Fabric, Forge and NeoForge. See the [build matrix](docs/spec/build-and-adapters.md) for the Minecraft versions built for each loader.

## Feature

- Enable/Disable mods in game with defined mod sets/subdirectory name/mod id(Need restart)
- Using https://github.com/fzzyhmstrs/fzzy_config for config screen
- Custom mod loading rules for modpack developer to make the pack with more user defined options

## Usage

Place rule JSON files in `config/mod_sets/rules/`.
On Fabric, open the Mod Sets configuration screen through Mod Menu.
Full example: https://github.com/SettingDust/ModSets/blob/main/example_rules.json

Configuration reference (中文): [产品需求](docs/prd/rule-configuration.md) · [规则配置](docs/spec/rule-configuration.md) · [领域词汇](CONTEXT.md)

Technical specifications (中文): [模组集合与启动加载](docs/spec/mod-loading.md) · [规则编解码与页面生成](docs/spec/rule-rendering.md) · [构建目标与版本适配](docs/spec/build-and-adapters.md)

## Mod Set

Define named mod sets in `config/mod_sets/modsets.json`. Each definition lists the mod IDs that belong to the set.
Specifically, sub folder name in `mods` folder will be mod sets the mods in it. And mod id will be the mod set only
contains itself.
Notice, the defined mod sets by config will override the folder/mod id with the same name.
Example:
```json
{
    // The `sodium` will target the two mods here.
  // If disable this mod set, the mod in list won't load if it is exist
  "sodium": {
    "text": "Sodium",
    "description": "Performance: +++++",
    "mods": [
      "sodium",
      "indium"
    ]
  }
}
```

## Rule
![img_1.png](https://github.com/SettingDust/ModSets/raw/main/img_1.png)
Every rule entry holds a `type`, `text`, and optional `description` for displaying the info you want.
Each valid rule file defines its own config page. Player choices are stored in `config/mod_sets/disabled_mods.json`.
Example:

```json
{
  "text": {
    "text": "My first rule set",
    "bold": true,
    "color": "green"
  },
  "description": "Awwww",
  "entries": [
    {
      "type": "toggle",
      "text": "text",
      "description": "description",
      "target": "sodium"
    }
  ]
}
```

Upgrading from `config/modsets/rules/`? Back up that directory, then copy its rule JSON files into `config/mod_sets/rules/`. Check for matching filenames before copying so you do not overwrite newer rules. On load, Mod Sets converts legacy `controller` entries in the new location and keeps the original beside each converted file as `<filename>.bak`. Existing backups are kept.

## Rule Entries

### Label

For displaying text on screen
Example:

```json
{
  "type": "label",
  "text": "The label",
  "description": "Text Text"
}
```

### Toggle

For switching a single mod set on/off
Example:
```json
{
  "type": "toggle",
  "text": "The toggle",
  "description": "Text Text",
  "target": "sodium"
}
```

### Choice

Use a choice to switch between mutually exclusive mod sets. A mod ID must not belong to two options in the same choice. For example, if both options need a common library, leave that library out of the switchable sets.

```json
{
  "type": "choice",
  "text": "The choice",
  "description": "Text Text",
  "targets": [
    "sodium",
    "optifabric"
  ]
}
```

### Mod Set Group
Assign a simple boolean controller option to every mods in the mod sets.
Example:

```json
{
  "type": "mod_set_group",
  "text": "The mod set group",
  "description": "Text Text",
  "collapsed": false,
  "showMods": true,
  "targets": [
    "sodium",
    "optifabric"
  ]
}
```
### Group
Group the rules so that it's able to collapse the rules
Example:

```json
{
  "type": "config_group",
  "text": "The nested group",
  "description": "Text Text",
  "collapsed": true,
  "entries": [
    {
      "type": "label",
      "text": "text",
      "description": "description"
    },
    {
      "type": "toggle",
      "text": "text",
      "description": "description",
      "target": "sodium"
    }
  ]
}
```

## Developer Mode

Developer mode and edit mode are enabled by default. To distribute player-facing pages, turn off edit mode and disable developer mode to hide the separate Common settings page.

Notice: Every text and description is text raw json.
Using https://www.minecraftjson.com/ for generating text.
