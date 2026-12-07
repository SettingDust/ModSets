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
C7|Disabled mods state is separate from rules and stored in config/mod_sets/disabled_mods.json.
C8|Full verification command is ./gradlew.bat build.
C9|Maintain buildSrc by comparing the cloche-project standard sources with local changes; do not regenerate this project from Copier.
C10|Project language setting must move to Kotlin so minecraft source sets can compile Kotlin.
C11|Keep the ModSets target graph, ids, dependencies, services, and runtime packaging in project-owned configuration when merging standard build logic.
C12|Minecraft source-set classes live under settingdust.mod_sets.minecraft package tree to avoid module classloader conflicts.
C13|Old settingdust.mod_sets.game package is renamed to settingdust.mod_sets.minecraft; other minecraft source-set classes keep relative paths under the minecraft package tree.
C14|Minecraft source-set code is Kotlin except mixin classes, which may remain Java.
C15|Rule validation uses Minecraft GameTest, not standalone JVM validation/test source sets.
C16|Config interfaces follow RegistryBlocker style: val/var properties, companion object delegates to loaded Config service; no Java-style getter/setter pairs.
C17|Fzzy generated rules UI treats rule JSON as view model input, not dynamic Config schema/properties.
C18|Dynamic UI generation uses small immutable render context/state APIs; rule data classes stay serialization-focused.
C19|preloading_tricks and fzzy_config real deps attach to concrete loader/minecraft targets via targets.all-like loop; common targets excluded because api stubs exist there.
C20|Resolve target dependencies with MultiversionDependencies, not a Gradle version catalog. Keep loader-specific consumers such as legacyClasspath and modRuntimeOnly separate.
C21|Dev Log4j config must run with loader/runtime Log4j plugin set; optional Mojang LoggerNamePatternSelector may be absent.
C22|DataResult error unwrapping is accessed through minecraft SPI so DFU API differences stay version-local.
C23|Preloading phase removes disabled mod ids before Minecraft finishes mod setup; UI changes require restart.
C24|config/mod_sets is the canonical ModSets runtime config directory across rules, modsets, and disabled_mods state; config/modsets appears only as legacy migration source.
C25|Kotlin implementation references prefer imports or import aliases over fully qualified names when a name conflict exists.
C26|Fzzy Config hierarchy: Config is registered top-level config, ConfigSection is reflected structural sub-screen/layer, ConfigGroup is inline collapsible visual grouping, EntryCreator emits screen entries, EntryTransient prevents persistence.
C27|Rule files are runtime data; they must not require generated Kotlin/Java classes or reflected properties per rule.
§I
I1|config/mod_sets/modsets.json: map id -> mod set definition; parsed by ModSet.CODEC.
I2|config/mod_sets/rules/*.json: rule set definitions; parsed by RuleSetDefinition.CODEC.
I3|config/mod_sets/disabled_mods.json: disabled mod ids; managed by ModSetsDisabledMods.
I4|Fzzy config id mod_sets:common: developer/edit/common booleans; backupRulesBeforeSave absent.
I5|Fzzy config id mod_sets:rules: transient generated rule screen.
I6|Rule entry types: label,toggle,choice,mod_set_group,group.
I7|ServiceLoader adapters: ComponentAdapter, RuleEntryCodecAdapter, IdentifierFactory, MinecraftAdapter, ModSetsCommonConfig, ModSetsRulesConfig.
I8|Legacy rules[].controller JSON migrates to entries[] with .bak backup.
I9|Project identity and source language are configured by Gradle; legacy Copier answers are not build inputs.
I10|Kotlin source roots may exist under src/*/main/kotlin while Java source roots may keep project code that is not migrated.
I11|META-INF/services files declare every ServiceLoader/SPI implementation used at runtime, including loader adapters, entrypoints, config adapters, rule codec adapters, and bootstrapper-related services.
I12|RuleEntryDefinition exposes or registers a Fzzy entry factory; ModSetsRulesEntryCreator renders through registry, not type when chains.
I13|Rule UI design: fixed transient rules Config field -> RuleUiBuilder -> RuleEntryDefinition factory registry -> EntryCreator.Creator list.
I14|Rule UI state adapter maps rule targets to disabled_mods.json; Fzzy fields are transient views over adapter state.
I15|RuleUiBuilder owns Fzzy EntryCreator emission only; RuleUiScope owns sanitized scope paths only.
I16|RuleUiState owns get/set/save for target enabled state and common config booleans.
I17|RuleEntryDefinition renderer registry stores typed renderer objects near rule entry types, not anonymous casts in central map.
I18|Gradle dependency wiring: main loader targets use modImplementation/implementation as needed; version targets use their runtime configs such as legacyClasspath/modRuntimeOnly.
I19|ServiceLoader adapter DataResultAdapter exposes DataResult getOrThrow behavior for minecraft source-set code.
I19a|ServiceLoader adapter CodecAdapter exposes DFU Codec helpers that differ by minecraft version.
I20|PreloadingTricks COLLECT_MOD_CANDIDATES scans non-hidden mods/* subdirectories and adds contained jars as candidates.
I21|PreloadingTricks SETUP_MODS removes ids from ModSetsDisabledMods.disabledMods().
I22|ModSetLoadCallback.EVENT lets loader/version code add discovered mod sets before modSetsByMod index rebuild.
I23|Rule UI target design: each rule file can surface as its own Fzzy Config id/screen backed by one stable transient root entry.
I24|Common config visibility is conditional: keep Common separate from rule configs and expose/hide it through the least invasive Fzzy-supported registration/screen path.
I25|Rule layout schema distinguishes structural screens/sections from inline groups; ConfigGroup-like rule nodes remain visual groups, while per-rule Config root owns top-level navigation.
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
V13|Verify standard build logic updates against the project-specific graph, service resources, and packaged artifacts.
V14|Minecraft source sets compile Kotlin after build logic updates.
V15|Generated Kotlin loader/bootstrap replacements preserve existing entrypoint registration, ServiceLoader contracts, and explicit config load side effects.
V16|Every SPI implementation package/class move updates matching META-INF/services provider files; no service file points to a deleted or wrong package class.
V17|Minecraft source-set packages avoid loader/module conflicts: game package is renamed to minecraft; other minecraft classes are under the same minecraft package tree by relative path.
V18|No Java files remain under minecraft source sets except mixin classes.
V19|Rule codec roundtrip and legacy controller migration validation runs as GameTest.
V20|ModSetsCommonConfig API is property-based; companion object exposes a refreshable instance accessor but does not implement ModSetsCommonConfig.
V21|Rule entry UI dispatch is extensible: entry type -> Fzzy EntryCreator factory map/function; no hardcoded when over RuleEntryDefinition impl classes.
V22|Dynamic rules config generation is based on researched Fzzy Config API for dynamic entries/groups, not ad-hoc string matching where API support exists.
V23|Rules UI does not generate runtime Config subclasses/properties; Fzzy reflection sees one stable EntryTransient root.
V24|Rule scopes are built by one scope builder; render logic does not parse/switch on scope strings.
V25|Rule renderers emit native Fzzy EntryCreator.Creator via ConfigGroup and ValidatedField wrappers; no custom screen fork.
V26|RuleEntryDefinition additions need only codec + renderer registration; central creator stays closed to new entry impl classes.
V27|RuleUiBuilder has no direct disabled_mods mutation; state writes go through RuleUiState.
V28|Renderer registry is type-safe enough that renderer impls do not downcast raw RuleEntryDefinition at call sites.
V29|Scope generation is deterministic and collision-safe within sibling entries by index/id segment.
V30|Common config fields are exposed only by the dedicated Fzzy Common config, not by generated rule UI pseudo-entries.
V31|preloading_tricks and fzzy_config are not added to common targets when api stubs satisfy common compilation.
V32|Version target dependency wiring preserves required config per target; Forge/NeoForge legacy deps go to legacyClasspath where runtime expects it, Fabric runtime deps go to modRuntimeOnly where runtime expects it.
V33|run/log4j-dev.xml does not require LoggerNamePatternSelector to initialize logging.
V34|Minecraft common code does not unwrap DataResult via result().orElseThrow; it uses getOrThrow adapter extension.
V35|modsets.json text is optional; missing mod-set text defaults to the map key.
V36|Runtime config paths use mod id config/mod_sets; legacy config/modsets is read only by migration code.
V37|Legacy rule migration recursively migrates controllers inside existing entries[]/group entries and preserves already-new entry fields.
V38|disabled_mods.json path uses the same config/mod_sets root as modsets.json and rules; no code path writes config/modsets/disabled_mods.json except legacy migration sources if needed.
V39|DataResult parse/encode call sites use minecraft util getOrThrow extension; common minecraft code has no direct DFU version-specific unwrap calls.
V40|Preloading candidate scan ignores hidden subdirectories and only adds *.jar files from visible mods subdirectories.
V41|Mod sets loaded from config are indexed by contained mod id after ModSetLoadCallback.EVENT runs.
V42|Kotlin source does not use fully qualified settingdust.* type names where import or import alias can express the same reference; Java may keep FQNs for same-simple-name interfaces.
V43|Each generated rule Config has deterministic id from rule file id and one stable EntryTransient field; no generated rule Config persists rule state.
V44|Per-rule Config generation must not create runtime subclasses or reflected fields per entry; dynamic content remains EntryCreator output.
V45|Common config is not duplicated inside generated rule Configs; it appears only as its own Fzzy Common config.
V46|Rule JSON nesting maps to Fzzy semantics intentionally: Config root per rule, ConfigGroup for inline collapsible groups, ConfigSection only if a stable reflected section API is introduced.
V47|ModSetsCommonConfig companion uses a refreshable INSTANCE loaded by Fzzy Config; module init loads once, rule UI refreshes INSTANCE before checking developer/common flags, and call sites use ModSetsCommonConfig.instance.
V48|Recursive rule entry codecs use CodecAdapter lazy self-reference so legacy rule migration can initialize from a fresh classloader, using native Codec.lazyInitialized where available.
V49|Generated per-rule Fzzy configs use Fzzy load/save only in edit mode; player mode registers GUI only and never creates/saves config/mod_sets/rules/*.json.
V50|Rule edit mode renders editable rule-definition fields with field-appropriate controls: booleans use boolean controls, enum/choice-like values use choice controls, strings/text use text controls, lists/groups use suitable collection/group controls; labels are only read-only diagnostics.
V51|Rule config edit-mode state follows the latest Common config value when config screens are opened/refreshed; disabling editMode removes edit controls and edit load/save behavior from already-known rule configs without requiring restart.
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
T10|x|Refactor ModSetsRulesEntryCreator rendering for simpler structure|V6,V7,V8
T11|x|Add GameTest validation for rule codec roundtrip and legacy controller migration|C15,V2,V3,V4,V19,I8
T12|x|Update Copier answers/template output to Kotlin language|C9,C10,I9,V14
T13|x|Resolve Copier-overwritten files by preserving project-specific behavior against HEAD|C9,C11,I11,V13,V15,V16
T14|x|Keep/migrate minecraft version adapters and config impls so Kotlin source sets compile|C3,C4,C10,I7,I10,I11,V10,V14,V16
T15|x|Verify Copier update with git diff --check and ./gradlew.bat build|C8,V12,V14,V15
T16|x|Rename game package to minecraft and move minecraft source-set classes under minecraft package tree; update services|C12,C13,I7,I11,V16,V17
T17|x|Convert minecraft source-set Java to Kotlin except mixins|C10,C14,I7,V14,V18
T18|x|Research Fzzy Config dynamic entry/group APIs and choose native path for generated rules screen|C3,C6,C17,I5,I13,V6,V7,V8,V11,V22,V23,V25
T19|x|Refactor ModSetsCommonConfig to RegistryBlocker-style property interface with delegated companion|C16,I4,I7,V20
T20|x|Move rule entry rendering to RuleEntryDefinition factory/registry and remove type when dispatch from ModSetsRulesEntryCreator|I5,I6,I12,I13,I14,V6,V7,V8,V21,V22,V24,V25,V26
T21|x|Extract RuleUiState and move disabled_mods/common config mutation out of RuleUiBuilder|C7,C18,I14,I16,V1,V5,V27
T22|x|Replace anonymous renderer map casts with typed renderer registrations colocated with rule entry definitions|I12,I17,V21,V26,V28
T23|x|Replace common config field-name when chains with metadata-driven common boolean descriptors|I4,I15,V7,V8,V30
T24|x|Harden RuleUiScope for deterministic sibling collision handling and add GameTest/compile-time validation path where practical|I13,I15,V6,V24,V29
T25|x|Refactor preloading_tricks and fzzy_config Gradle deps into targets.all-like wiring for non-common targets; keep version target config-specific deps|C19,C20,I18,V31,V32
T26|x|Replace LoggerNamePatternSelector usage in dev Log4j config with plain PatternLayout patterns|C21,V33
T27|x|Add DataResult getOrThrow SPI extension and replace result().orElseThrow call sites|C22,I19,V34,V39
T28|x|Replace avoidable Kotlin fully qualified settingdust.* type references with imports or import aliases|C25,V42
T29|x|Redesign generated rules UI to register/display one transient Fzzy Config per rule file and conditionally expose Common|C26,C27,I23,I24,V43,V44,V45
T30|x|Revise rule entry schema names/types to separate per-rule Config roots, inline ConfigGroup-style groups, and any future ConfigSection-like structural node|C26,I25,V46
T31|x|Remove backupRulesBeforeSave and gate Common config GUI registration by persisted developerMode|I4,V20,V30,V45,V47
T32|x|Replace ModSetsCommonConfig fixed global delegate with refreshable INSTANCE reloaded when rule UI opens|I4,V20,V30,V45,V47
T33|x|Stop ModSetsCommonConfig companion from implementing the config interface and switch call sites to instance access|I4,V20,V47
T34|x|Remove Common config pseudo-entry dynamic UI from RuleUiBuilder and RuleUiState|I4,V30,V45,V47
T35|x|Fix recursive rule entry codec initialization so legacy rule files migrate on load|I2,I8,V37,V48
T36|x|Add CodecAdapter SPI for version-specific lazy codec initialization|I19a,V48
T37|x|Replace edit-mode rule field rendering with field-type-aware Fzzy controls instead of read-only label-style widgets|I2,I5,I6,I23,V8,V50
T38|x|Refresh/recreate cached per-rule config registration when Common editMode changes so rule configs leave edit mode immediately|I4,I5,I23,V49,V51
§B
id|date|cause|fix
B1|2026-05-18|ModSet.CODEC required text and unbounded map value parsing lacked key default|V35
B2|2026-05-18|Rules loader used LoaderAdapter mod id config path while documented rule files live under config/modsets|V36
B3|2026-05-18|Legacy migration returned existing new entries unchanged, leaving nested old controllers invalid after partial migration|V37
B4|2026-05-19|GroupRuleEntryDefinition.CODEC eagerly referenced RuleEntryDefinition.CODEC during companion initialization, so fresh legacy migration crashed before writing migrated files|V48
B5|2026-05-19|Generated per-rule Fzzy config id saved transient config metadata over authored rule JSON under config/mod_sets/rules|V49
B6|2026-05-19|Edit-mode rule UI reused read-only/target widgets for rule-definition fields, so control types did not match field types|V50
B7|2026-05-19|Per-rule config instances/registration were cached from the old Common editMode state, so turning editMode off left rule configs in edit mode|V51
