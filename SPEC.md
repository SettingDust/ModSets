# SPEC
§G
G1|Minecraft multi-loader mod that lets pack users enable/disable configured mod sets through generated Fzzy Config UI; restart applies load changes.
§C
C1|Gradle Kotlin DSL + Cloche multi-version project.
C2|Targets Fabric, Forge, NeoForge across Minecraft 1.20.1, 1.21.x, 26.1.
C3|Fzzy Config API differs by MC version; Config impls live in versioned minecraft source sets.
C4|Minecraft-only APIs/adapters live under minecraft source sets, not common.
C5|Rule/model serialization uses Mojang Codec/MapCodec; Gson only for raw JSON IO/migration helpers.
C6|Generated rule UI uses EntryTransient; Fzzy must not persist generated rule values.
C7|Disabled mods state is separate from rules and stored in config/modsets/disabled_mods.json.
C8|Full verification command is ./gradlew.bat build.
§I
I1|config/modsets/modsets.json: map id -> mod set definition; parsed by ModSet.CODEC.
I2|config/modsets/rules/*.json: rule set definitions; parsed by RuleSetDefinition.CODEC.
I3|config/modsets/disabled_mods.json: disabled mod ids; managed by ModSetsDisabledMods.
I4|Fzzy config id mod_sets:common: developer/edit/common booleans.
I5|Fzzy config id mod_sets:rules: transient generated rule screen.
I6|Rule entry types: label,toggle,choice,mod_set_group,group.
I7|ServiceLoader adapters: ComponentAdapter, RuleEntryCodecAdapter, IdentifierFactory, MinecraftAdapter, ModSetsCommonConfig, ModSetsRulesConfig.
I8|Legacy rules[].controller JSON migrates to entries[] with .bak backup.
§V
V1|Rules never store user enable/disable state; only disabled_mods.json does.
V2|RuleEntryDefinition.CODECS is BiMap string id -> implementation MapCodec.
V3|Every RuleEntryDefinition impl exposes its own MapCodec via codec().
V4|Polymorphic rule codec remains flat by using MapCodec dispatch, version-adapted where DFU API differs.
V5|Choice rule keeps at most one target enabled; conflicts are corrected and saved.
V6|Missing mod-set targets do not crash UI generation.
V7|Developer mode gates Common group; Rules groups always render.
V8|Edit mode only adds diagnostics/internal ids; it does not change persisted disabled-mod semantics.
V9|SavingData abstraction is absent; load/save side effects are explicit entrypoint/static calls.
V10|Common source set must not depend on net.minecraft ResourceLocation/Identifier classes.
V11|Old controller/YACL runtime model is absent from rule rendering path.
V12|./gradlew.bat build passes after structural changes.
§T
id|status|task|cites
T1|x|Add Fzzy Config dependency per loader/version|C1,C2,I4,I5
T2|x|Replace YACL/controller UI with Fzzy transient rule UI|C6,I5,V11
T3|x|Move disabled state to disabled_mods.json utility|C7,I3,V1
T4|x|Parse modsets and rules with Codec/MapCodec|C5,I1,I2,V2,V3,V4
T5|x|Migrate legacy controller JSON to entries[]|I8
T6|x|Split Fzzy Config impls by MC version|C3,I7
T7|x|Move Minecraft API adapters to minecraft source sets|C4,V10
T8|x|Remove SavingData and migrate load/save side effects|V9
T9|x|Add RuleEntryCodecAdapter for DFU dispatch differences|V4,I7
T10|.|Refactor ModSetsRulesEntryCreator rendering for simpler structure|V6,V7,V8
T11|.|Add focused tests or sample validation for rule codec roundtrip and migration|V2,V3,V4,I8
§B
id|date|cause|fix
