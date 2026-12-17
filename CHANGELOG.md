## [2.2.11] - 2026-12-17
### :sparkles: New Features
- [`d050dd0`](https://github.com/SettingDust/ModSets/commit/d050dd06ec28475d83d7a43fe225128b4c0ab465) - load early services from mod subfolders *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`ea13ec2`](https://github.com/SettingDust/ModSets/commit/ea13ec2c49b83254ca053294ebeb4caeac7d7d33) - sync overlapping mod set toggles *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9971777`](https://github.com/SettingDust/ModSets/commit/9971777e414cec58868293faff45292b616bc9a1) - register NeoForge mixins statically *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.10] - 2026-12-17
### :boom: BREAKING CHANGES
- due to [`b1ca1a1`](https://github.com/SettingDust/ModSets/commit/b1ca1a122ef44c97b0ba2a7ed040d0ce8df515a7) - split Minecraft 26.x screen baselines *(commit by [@SettingDust](https://github.com/SettingDust))*:

  MinecraftVersion.select takes Iterable instead of List.


### :bug: Bug Fixes
- [`a36a548`](https://github.com/SettingDust/ModSets/commit/a36a5487627b8ebe205657961c6960a057a3df4e) - support overlapping choice presets *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`b1ca1a1`](https://github.com/SettingDust/ModSets/commit/b1ca1a122ef44c97b0ba2a7ed040d0ce8df515a7) - split Minecraft 26.x screen baselines *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.9] - 2026-12-15
### :sparkles: New Features
- [`4d41056`](https://github.com/SettingDust/ModSets/commit/4d410560244c9c18a281ed22d577523f70e9d47d) - **ui**: add a dedicated ModSets config screen *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a6ad905`](https://github.com/SettingDust/ModSets/commit/a6ad9050b3df664507b488d5e89cf481eafc419d) - expose rule screens to FancyMenu *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`1ac5737`](https://github.com/SettingDust/ModSets/commit/1ac57379bf68b3bae7de6f8325620a16f301fc7f) - **ui**: preserve edit order across config tabs *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`11ef1df`](https://github.com/SettingDust/ModSets/commit/11ef1dfe8c0716c783633242697a113050394829) - select typed screen owners by version range *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.8] - 2026-12-14
### :bug: Bug Fixes
- [`eb8e88c`](https://github.com/SettingDust/ModSets/commit/eb8e88cbb8d60df4538da1adfe10fb20ac98d86c) - show one restart hint next to Changes *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.7] - 2026-12-14
### :sparkles: New Features
- [`e5817df`](https://github.com/SettingDust/ModSets/commit/e5817dfddf035e64c8f8dc44df71b34fe481b041) - integrate rule controls with Fzzy Changes *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.6] - 2026-12-14
### :sparkles: New Features
- [`dd0a7ba`](https://github.com/SettingDust/ModSets/commit/dd0a7ba626f80b812f4f2bede48dc73a73b2feae) - match Minecraft 26.1 through 26.4 *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`139fa19`](https://github.com/SettingDust/ModSets/commit/139fa19fb86f5b8a5735d9d07f3febe4de62f52d) - **forge**: require Preloading Tricks on load *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c2bcd14`](https://github.com/SettingDust/ModSets/commit/c2bcd14afb3131b2907692477ff0d0413892db19) - restore Forge config and package metadata *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.4] - 2026-12-10
### :bug: Bug Fixes
- [`a728879`](https://github.com/SettingDust/ModSets/commit/a7288797d7dd2346488acf305c3a89379f88b788) - initialize disabledMods with an empty HashSet instead of null *(PR [#57](https://github.com/SettingDust/ModSets/pull/57) by [@iFamished](https://github.com/iFamished))*
- [`181132d`](https://github.com/SettingDust/ModSets/commit/181132d16a05fe6a75ccacfdd6ce09e7f8a3fac2) - require Fzzy Config in mod metadata *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.3] - 2026-12-09
### :sparkles: New Features
- [`fc64c0e`](https://github.com/SettingDust/ModSets/commit/fc64c0e27c1c5727ed6576af7d2c67133c0d9d1d) - use tick boxes for common settings *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.2] - 2026-12-09
### :sparkles: New Features
- [`5ec3e95`](https://github.com/SettingDust/ModSets/commit/5ec3e9579ed2cd72c06922f29ea625ad37d278f4) - draw rule toggles as tick boxes *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0f9c340`](https://github.com/SettingDust/ModSets/commit/0f9c340605221af96bc3836aa7352cf74af8b742) - add tabs for rule configuration pages *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`2469820`](https://github.com/SettingDust/ModSets/commit/2469820d42dc3aef8eedf813730fbf3d85b12f2b) - **build**: flatten merged sources jar *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.1.3] - 2026-01-28
### :bug: Bug Fixes
- [`59cac30`](https://github.com/SettingDust/ModSets/commit/59cac30627a86fe09d31d6c8523163ee5e10f443) - fail to load fabric mods in sub directories by wrong `connector.additionalModLocations` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.1.2] - 2026-01-28
### :bug: Bug Fixes
- [`ec4217b`](https://github.com/SettingDust/ModSets/commit/ec4217b46d6e3f704d72805fb9c9cf7bd8721092) - failing to load fabric mods in sub directories *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.1.1] - 2026-01-27
### :bug: Bug Fixes
- [`36b536b`](https://github.com/SettingDust/ModSets/commit/36b536bf4da5664b80a1abcd2492bbcb1725c3df) - avoid load mods contains connector placeholder *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.1.0] - 2026-01-26
### :sparkles: New Features
- [`9839cda`](https://github.com/SettingDust/ModSets/commit/9839cda6a75fa98445eba2a12a8bf2f493fc7525) - add support for connector *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`8a0e786`](https://github.com/SettingDust/ModSets/commit/8a0e786164ba8b40b78550d1f91fe9dd4db3f353) - bump dependencies *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.0.5] - 2025-12-21
### :bug: Bug Fixes
- [`8972d72`](https://github.com/SettingDust/ModSets/commit/8972d72339d0eee9efa39974fcc052d0449eb831) - adapt with YACL 3.8 *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`36f8c71`](https://github.com/SettingDust/ModSets/commit/36f8c71bbcc341640bbe62a4a2e751c6a48facff) - fix icon *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.0.4] - 2025-12-20
### :bug: Bug Fixes
- [`a5f9700`](https://github.com/SettingDust/ModSets/commit/a5f9700d55e82a9ac0c3c0503cc8402e0afc4f86) - **fabric**: crash with mixins target game classes *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`badef28`](https://github.com/SettingDust/ModSets/commit/badef28f49a0a828453300888bd118c7aab03d07) - bump cloche *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.0.3] - 2025-12-07
### :bug: Bug Fixes
- [`decdae7`](https://github.com/SettingDust/ModSets/commit/decdae7a9d6895deb67cc22dbb419cc1c3516e97) - bump cloche to fix isn't loading on NF and Forge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.0.2] - 2025-12-05
### :bug: Bug Fixes
- [`afb5f42`](https://github.com/SettingDust/ModSets/commit/afb5f42778eddf60def7a2796dedad1eb0d9c25a) - **fabric**: include configs spi *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`fef1a7d`](https://github.com/SettingDust/ModSets/commit/fef1a7d1e445495c24f716935cda0c9692c69fcf) - **fabric**: add name for implementations *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.0.1] - 2025-12-04
### :bug: Bug Fixes
- [`4ded2b0`](https://github.com/SettingDust/ModSets/commit/4ded2b0d4c3bfc943f6afba9aa5453ebc156b297) - **fabric**: remove client entrypoint *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.0.0] - 2025-12-04
### :sparkles: New Features
- [`ba061b7`](https://github.com/SettingDust/ModSets/commit/ba061b75cbc6bdff9291d3a5efce9f3af210ba04) - start rewriting *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6de8e6f`](https://github.com/SettingDust/ModSets/commit/6de8e6fbe53123c8bc287416481fd3d10d9827a8) - add back rules definition *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c9b76f1`](https://github.com/SettingDust/ModSets/commit/c9b76f190862a28ab9c4e9b987293ffd9cd193a3) - add back fabric implementation *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d89d54c`](https://github.com/SettingDust/ModSets/commit/d89d54cb410cd856cadb30dca8fa8ee19ef26aab) - **fabric**: add back modmenu config screen *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`01ad7d1`](https://github.com/SettingDust/ModSets/commit/01ad7d1da82fb64d7eb6b917e3e32b810cbcdb94) - add implementation for forge, neoforge 1.21 and fabric *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`003eb6d`](https://github.com/SettingDust/ModSets/commit/003eb6d5b9a6a04f7b4ef202720e45f4822f0719) - try to split the forge into service module *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`df36f8d`](https://github.com/SettingDust/ModSets/commit/df36f8d5786e2869d01d82235000b8d7d4e42f24) - implement the group dsl for versions *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3762cc1`](https://github.com/SettingDust/ModSets/commit/3762cc15a2cc99936c9006d52727966e9b7dd052) - add neoforge support *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`d8116cd`](https://github.com/SettingDust/ModSets/commit/d8116cd354d1925834cb3a1cc73d942670ac5886) - **forge**: isn't loaded at all *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7914459`](https://github.com/SettingDust/ModSets/commit/79144593982b48f43d15da44034fcf31fdc0022b) - creating config in mods dir *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`75a6478`](https://github.com/SettingDust/ModSets/commit/75a6478aff0b18e392a8b24d9c203fec5f74f667) - copier the template *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`023ed7e`](https://github.com/SettingDust/ModSets/commit/023ed7e4f2d60b70e3823820fc2c814c188ea38b) - using java implement *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`5844d24`](https://github.com/SettingDust/ModSets/commit/5844d247d68a4a6407a9803e49f056efa9e39c95) - implement config path adapter *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7f49a5b`](https://github.com/SettingDust/ModSets/commit/7f49a5b7a9cf10650b6bcd816649daaf8cbe02c2) - wrongly added unused files *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7a7271a`](https://github.com/SettingDust/ModSets/commit/7a7271a6ea22733bd29271e42d39a41ce7a88ce5) - rename ingame to game *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`06aa2f8`](https://github.com/SettingDust/ModSets/commit/06aa2f856519b25db53f72eb9dffff04f9e58d13) - move the `COLLECT_ADDITIONAL_DEPENDENCY_SOURCES` listener out *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.11.0] - 2025-02-21
### :sparkles: New Features
- [`a15856e`](https://github.com/SettingDust/ModSets/commit/a15856e294a3dc58732182000a34ad73f1f51cda) - support fancymenu open screen by split the config screen into class *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.10.7] - 2025-02-21
### :bug: Bug Fixes
- [`9c37512`](https://github.com/SettingDust/ModSets/commit/9c375125a9ca17d14d14e1d0b865ceb7c5bfc9dd) - after the disabled mods activated there will be error since the disabled mods won't be mod set *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.10.6] - 2025-02-21
### :bug: Bug Fixes
- [`910ec8e`](https://github.com/SettingDust/ModSets/commit/910ec8ec19270803c767e4580d5a4cae6fa50f58) - not save disabled mods in game config *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`e6874b4`](https://github.com/SettingDust/ModSets/commit/e6874b4872114241661051d7c710ef12ffbcb65b) - allowing any kinecraft serialization *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.10.5] - 2025-01-20
### :bug: Bug Fixes
- [`ce375fd`](https://github.com/SettingDust/ModSets/commit/ce375fd17d842d637537b8ab85e7524ae7771b09) - fix crash when generating the config screen *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a7e6403`](https://github.com/SettingDust/ModSets/commit/a7e6403bb75d6104c199149659d45ed5ff09aa08) - fix crash when generating the config screen by wrong usage for state manager *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`033bcc6`](https://github.com/SettingDust/ModSets/commit/033bcc6210cf428a6ead7b253f25c76fe2a4e12d) - rules group isn't working *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.10.4] - 2024-11-17
### :bug: Bug Fixes
- [`5323773`](https://github.com/SettingDust/ModSets/commit/532377350a2d27ae8db762c453789bf0e65d05bd) - deserialize the gson element correctly *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.10.3] - 2024-11-14
### :bug: Bug Fixes
- [`f657849`](https://github.com/SettingDust/ModSets/commit/f657849051ef0f43a3a49aac41ee392a2c529500) - the mod sets json name is wrong *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`460b985`](https://github.com/SettingDust/ModSets/commit/460b9857f1ee966dbba9ba4692ef67bb628bf525) - bump the kinecraft serialization *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.10.2] - 2024-11-11
### :bug: Bug Fixes
- [`40d7525`](https://github.com/SettingDust/ModSets/commit/40d7525425572e23107c757c742b269b82a4bca7) - remap the fabric ingame jar *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.10.1] - 2024-10-21
### :wrench: Chores
- [`e404108`](https://github.com/SettingDust/ModSets/commit/e4041087a92a4c3543026ad7b6b9c220d45c63b2) - pretty print the jsons *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.10.0] - 2024-10-21
### :sparkles: New Features
- [`04fd8e0`](https://github.com/SettingDust/ModSets/commit/04fd8e0de695a9a05952ac99ae28e8690498f276) - update to yacl 3.6.0 *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.7] - 2024-10-11
### :bug: Bug Fixes
- [`1cb08ba`](https://github.com/SettingDust/ModSets/commit/1cb08ba9769bb9f7c2cfc609380b3ae7e3a33d23) - bump preloading tricks so that it's working on Forge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.6] - 2024-10-09
### :bug: Bug Fixes
- [`5b2b16d`](https://github.com/SettingDust/ModSets/commit/5b2b16df8819263af779175e58fa2bb1850331e9) - include the `FMLModType` manifest attribute *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.5] - 2024-10-09
### :bug: Bug Fixes
- [`0f042f1`](https://github.com/SettingDust/ModSets/commit/0f042f15f303200f290c039275b27f1bf5b80ce4) - shadow the forge jars *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.4] - 2024-10-09
### :bug: Bug Fixes
- [`cca6f83`](https://github.com/SettingDust/ModSets/commit/cca6f83d3878bcf1ba94aa0e9751fd040ef87dd2) - jarJar the forge reobfed jars correctly *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.3] - 2024-10-09
### :bug: Bug Fixes
- [`bbbd881`](https://github.com/SettingDust/ModSets/commit/bbbd8815f6ffb5ae7968cb3353c6775661a30304) - avoid using game layer class in `ModSets` to work on Forge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.2] - 2024-10-07
### :bug: Bug Fixes
- [`286ccec`](https://github.com/SettingDust/ModSets/commit/286ccecedc0fe26fdacbbb072ee0c62593510e79) - don't reference connector before exist check *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`65f261c`](https://github.com/SettingDust/ModSets/commit/65f261c9b37424901f4b1ba29838f97f57eac4a3) - update preloading tricks since it's crashing *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.1] - 2024-10-07
### :bug: Bug Fixes
- [`e6aad21`](https://github.com/SettingDust/ModSets/commit/e6aad21916880eb76eb9c0dc59f7d8893f28ad47) - the config path is wrong *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.9.0] - 2024-10-05
### :sparkles: New Features
- [`f53f6d8`](https://github.com/SettingDust/ModSets/commit/f53f6d8a5e86a2c8181f5e851fb02292fc294e1a) - use new yacl api for rules *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5eeb2fe`](https://github.com/SettingDust/ModSets/commit/5eeb2fe9cae14d2a46def1167b3ffa86f10b3868) - make fabric use new config *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ce0ee90`](https://github.com/SettingDust/ModSets/commit/ce0ee90af92f6cac8c6cb96aed9c3f0185276db1) - re-enable the quilt module *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`451ba3b`](https://github.com/SettingDust/ModSets/commit/451ba3b73fcb598fe4e85a07e4bf73faeb0a62bf) - re-enable the forge module *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`af585de`](https://github.com/SettingDust/ModSets/commit/af585de700196a8facd9d078a7861c316e9dd8ed) - use new config api *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`30dd6db`](https://github.com/SettingDust/ModSets/commit/30dd6db0a50338cda4c2046984a3f29bcc8a7aaa) - move the jarJar into jars for thiner file *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6006302`](https://github.com/SettingDust/ModSets/commit/600630278ed35e53773ac75331d3d6438628d2b1) - add "compat" with connector *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`aeaf49c`](https://github.com/SettingDust/ModSets/commit/aeaf49ca8d7941a929468ea26df266ea91104c4d) - errors avoid from build *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`e6a159a`](https://github.com/SettingDust/ModSets/commit/e6a159a6dfdeae5d76fe0dd4f5772a5884ce3791) - quilt module port to new api *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f746c5a`](https://github.com/SettingDust/ModSets/commit/f746c5a3782137dcd876aea0f06b7b2801b98ce6) - use kotlin serialization since codec isn't loaded before game launching *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`521cab4`](https://github.com/SettingDust/ModSets/commit/521cab4298820d2ef6dbe6c835b8e781e571e42d) - use fabric loom and vanilla gradle instead of architectury *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`140f6c0`](https://github.com/SettingDust/ModSets/commit/140f6c08e5ab2db4cd1c41ca83be4f0b53dbb61a) - rewrite the config with codec *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`17d0a25`](https://github.com/SettingDust/ModSets/commit/17d0a25d01afdb3b428c62315e4147cd6ac0f134) - move the config module to common module *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3822b19`](https://github.com/SettingDust/ModSets/commit/3822b19c15f57dad66deacc0b45bc80f48c825ab) - use new yacl api for config screen *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`fd2660d`](https://github.com/SettingDust/ModSets/commit/fd2660d719969d805534b9ed0f22335d6275ca29) - simply PlatformHelper *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f4dc1ba`](https://github.com/SettingDust/ModSets/commit/f4dc1bae6c47c03fe35845725209ad341d4429cf) - use `ModSetsConfig` *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fce41b9`](https://github.com/SettingDust/ModSets/commit/fce41b983deaedaa0db5861ee960a15820917b54) - bump min yacl *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.8.0] - 2024-09-16
### :sparkles: New Features
- [`934fb3b`](https://github.com/SettingDust/ModSets/commit/934fb3b31c952eebb8ae357518e5395ff18879a9) - support fabric 0.16.2+ *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`00f0f84`](https://github.com/SettingDust/ModSets/commit/00f0f8486e7da049f6ca897f51658dac9ca4bb0b) - usable on quilt *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.7.2] - 2024-04-20
### :bug: Bug Fixes
- [`db23fd0`](https://github.com/SettingDust/ModSets/commit/db23fd01a42e8e756ac1185a4ca4a0c099c7fa2b) - avoid loading for JiJ non-forge mods *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d4da4c8`](https://github.com/SettingDust/ModSets/commit/d4da4c8c7666bc01a4e015d829411dd98c7323b5) - merge the manifest correctly *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`23bcff8`](https://github.com/SettingDust/ModSets/commit/23bcff834d952ff62b79b842388aec62e36f51e9) - produce only one jar *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.7.1] - 2024-04-19
### :bug: Bug Fixes
- [`7460df5`](https://github.com/SettingDust/ModSets/commit/7460df51639c1580b1518eebaf206e8a1edbe3a0) - wrong group causing crash in prod *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.7.0] - 2024-04-18
### :sparkles: New Features
- [`37ee792`](https://github.com/SettingDust/ModSets/commit/37ee7923c7a3d296368b55f83887ab659ee7cb68) - add badge for modmenu *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`13fbf8c`](https://github.com/SettingDust/ModSets/commit/13fbf8c389c97d426a7eb32bd8a2a73cc67bddac) - use catalog from `settings.gradle.kts` *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fd64553`](https://github.com/SettingDust/ModSets/commit/fd64553e4e3c331f4f2111952602dc532f7b784b) - regroup the modules *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.6.1] - 2024-03-14
### :bug: Bug Fixes
- [`78e2e9c`](https://github.com/SettingDust/ModSets/commit/78e2e9c30233eb71dc960ac1bc107650610de5e6) - **forge**: crashing when loading on forge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.6.0] - 2024-03-01
### :bug: Bug Fixes
- [`7d9de3c`](https://github.com/SettingDust/ModSets/commit/7d9de3cdeeaac29856a8ed3269c3a7cdc1f9deb6) - **rule**: fix the duplicate entries in mods group *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`23bf300`](https://github.com/SettingDust/ModSets/commit/23bf3001c4b8a9d93ceff2655fe6ed2efe99d97c) - **deps**: bump dependencies *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.5.0] - 2024-01-15
### :sparkles: New Features
- [`a17d09c`](https://github.com/SettingDust/ModSets/commit/a17d09c3d3a69d7d255939bd386ed5a626e564c6) - support non windows & log error of rules instead of crash *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.4.8] - 2023-12-16
### :sparkles: New Features
- [`a847472`](https://github.com/SettingDust/ModSets/commit/a847472f835513904f5b6a0783cbe9f7317aac8d) - add a blacklist avoid loading mods in that *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.4.7] - 2023-11-26
### :bug: Bug Fixes
- [`6fc2f9f`](https://github.com/SettingDust/ModSets/commit/6fc2f9f7f4f3d1ac4f37cf3356baedbc85c676fa) - can't run on forge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9deb15e`](https://github.com/SettingDust/ModSets/commit/9deb15ee892ec1f74944335403aad5f5bd5314f1) - don't commit changelog before build & mark quilt correctly *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.4.6] - 2023-11-15
### :sparkles: New Features
- [`73e761a`](https://github.com/SettingDust/ModSets/commit/73e761a500418ac8663cb0d3a6f5dd34aff4b5ba) - **fabric**: better mod list logging *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`9a96263`](https://github.com/SettingDust/ModSets/commit/9a9626328cecbc910f595cbda0028610b70938ae) - **ci**: publish with CI instead of gradle *(commit by [@SettingDust](https://github.com/SettingDust))*


[1.4.6]: https://github.com/SettingDust/ModSets/compare/1.4.5...1.4.6

[1.4.7]: https://github.com/SettingDust/ModSets/compare/1.4.6...1.4.7
[1.4.8]: https://github.com/SettingDust/ModSets/compare/1.4.7...1.4.8
[1.5.0]: https://github.com/SettingDust/ModSets/compare/1.4.8...1.5.0
[1.6.0]: https://github.com/SettingDust/ModSets/compare/1.5.0...1.6.0
[1.6.1]: https://github.com/SettingDust/ModSets/compare/1.6.0...1.6.1
[1.7.0]: https://github.com/SettingDust/ModSets/compare/1.6.1...1.7.0
[1.7.1]: https://github.com/SettingDust/ModSets/compare/1.7.0...1.7.1
[1.7.2]: https://github.com/SettingDust/ModSets/compare/1.7.1...1.7.2
[1.8.0]: https://github.com/SettingDust/ModSets/compare/1.7.2...1.8.0
[1.9.0]: https://github.com/SettingDust/ModSets/compare/1.8.0...1.9.0
[1.9.1]: https://github.com/SettingDust/ModSets/compare/1.9.0...1.9.1
[1.9.2]: https://github.com/SettingDust/ModSets/compare/1.9.1...1.9.2
[1.9.3]: https://github.com/SettingDust/ModSets/compare/1.9.2...1.9.3
[1.9.4]: https://github.com/SettingDust/ModSets/compare/1.9.3...1.9.4
[1.9.5]: https://github.com/SettingDust/ModSets/compare/1.9.4...1.9.5
[1.9.6]: https://github.com/SettingDust/ModSets/compare/1.9.5...1.9.6
[1.9.7]: https://github.com/SettingDust/ModSets/compare/1.9.6...1.9.7
[1.10.0]: https://github.com/SettingDust/ModSets/compare/1.9.7...1.10.0
[1.10.1]: https://github.com/SettingDust/ModSets/compare/1.10.0...1.10.1
[1.10.2]: https://github.com/SettingDust/ModSets/compare/1.10.1...1.10.2
[1.10.3]: https://github.com/SettingDust/ModSets/compare/1.10.2...1.10.3
[1.10.4]: https://github.com/SettingDust/ModSets/compare/1.10.3...1.10.4
[1.10.5]: https://github.com/SettingDust/ModSets/compare/1.10.4...1.10.5
[0.10.6]: https://github.com/SettingDust/ModSets/compare/1.10.5...0.10.6
[0.10.7]: https://github.com/SettingDust/ModSets/compare/0.10.6...0.10.7
[0.11.0]: https://github.com/SettingDust/ModSets/compare/0.10.7...0.11.0
[1.0.0]: https://github.com/SettingDust/ModSets/compare/0.11.0...1.0.0
[1.0.1]: https://github.com/SettingDust/ModSets/compare/1.0.0...1.0.1
[1.0.2]: https://github.com/SettingDust/ModSets/compare/1.0.1...1.0.2
[1.0.3]: https://github.com/SettingDust/ModSets/compare/1.0.2...1.0.3
[1.0.4]: https://github.com/SettingDust/ModSets/compare/1.0.3...1.0.4
[1.0.5]: https://github.com/SettingDust/ModSets/compare/1.0.4...1.0.5
[2.1.0]: https://github.com/SettingDust/ModSets/compare/1.0.5...2.1.0
[2.1.1]: https://github.com/SettingDust/ModSets/compare/2.1.0...2.1.1
[2.1.2]: https://github.com/SettingDust/ModSets/compare/2.1.1...2.1.2
[2.1.3]: https://github.com/SettingDust/ModSets/compare/2.1.2...2.1.3
[2.2.2]: https://github.com/SettingDust/ModSets/compare/2.2.1...2.2.2
[2.2.3]: https://github.com/SettingDust/ModSets/compare/2.2.2...2.2.3
[2.2.4]: https://github.com/SettingDust/ModSets/compare/2.2.3...2.2.4
[2.2.6]: https://github.com/SettingDust/ModSets/compare/2.2.4...2.2.6
[2.2.7]: https://github.com/SettingDust/ModSets/compare/2.2.6...2.2.7
[2.2.8]: https://github.com/SettingDust/ModSets/compare/2.2.7...2.2.8
[2.2.9]: https://github.com/SettingDust/ModSets/compare/2.2.8...2.2.9
[2.2.10]: https://github.com/SettingDust/ModSets/compare/2.2.9...2.2.10
[2.2.11]: https://github.com/SettingDust/ModSets/compare/2.2.10...2.2.11
