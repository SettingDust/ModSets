# Fzzy Dynamic Rules Implementation Plan
> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.
**Goal:** Replace the YACL-style rule controller runtime model with a Fzzy-compatible dynamic rule UI, direct JSON rule migration, and Fzzy-persisted common settings.
**Architecture:** Fzzy persists common ModSets settings, while a transient dynamic `EntryCreator` renders the GUI. Rule files define dynamic groups and entries, and `disabled_mods.json` remains the only user state source. Old `controller` JSON is converted to the new `type/target/targets/entries` structure before runtime parsing, and the new rule model is serialized with Mojang `Codec` over `JsonOps`.
**Tech Stack:** Java, Minecraft multi-version sources, Mojang `Codec`/`JsonOps`, Gson JSON tree/pretty printing only, Fzzy Config `Config`, `EntryCreator`, `EntryTransient`, `ValidatedBoolean`, `ValidatedChoice`, Gradle/Cloche.
---
## File Structure
- Modify: `src/common/main/java/settingdust/mod_sets/data/ModSetsCommonConfig.java`
  - Add developer/edit display settings persisted by Fzzy.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleSetDefinition.java`
  - New rule set root model using `entries`.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleEntryDefinition.java`
  - Base interface for new rule entries and subtype serializer registration.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/LabelRuleEntryDefinition.java`
  - Text-only rule entry.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/ToggleRuleEntryDefinition.java`
  - One mod set on/off rule entry.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/ChoiceRuleEntryDefinition.java`
  - Mutually exclusive target list rule entry.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/ModSetGroupRuleEntryDefinition.java`
  - Expands target mod sets into toggle entries.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/GroupRuleEntryDefinition.java`
  - Nested dynamic rule group.
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleFileMigrator.java`
  - Converts old `controller` JSON to new JSON format and writes `.bak` backups.
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/util/ComponentAdapter.java`
    - Expose cross-version component JSON encode/decode or `Codec<Component>` access for rule codecs.
- Modify: `src/minecraft/20.1/main/java/settingdust/mod_sets/v20_1/util/ComponentAdapter.java`
    - Implement component JSON encode/decode using 1.20.1 `Component.Serializer`.
- Modify: `src/minecraft/21.1/main/java/settingdust/mod_sets/v21_1/util/ComponentAdapter.java`
    - Implement component JSON encode/decode using `ComponentSerialization.CODEC`.
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/ModSetsIngameConfig.java`
  - Load/migrate new rule definitions instead of old `RuleSet`/`ControllerRegistrar` runtime model.
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/ModSetsRulesEntryCreator.java`
  - Render Common group manually when developer mode is enabled and render one dynamic group per rule set.
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/ModSetsRulesConfig.java`
  - Keep transient dynamic renderer field.
- Modify: `example_rules.json`
  - Update to new rule JSON format.
- Modify: `rules.schema.json`
  - Update schema to new `entries`/`type` format.
- Modify: `README.md`
  - Update usage docs from controllers to rule entries.
---
### Task 1: Add Common Fzzy Settings
**Files:**
- Modify: `src/common/main/java/settingdust/mod_sets/data/ModSetsCommonConfig.java`
- [ ] **Step 1: Read current common config**
Read `src/common/main/java/settingdust/mod_sets/data/ModSetsCommonConfig.java` and confirm it already extends Fzzy `Config` and has `badgeInModMenu`.
- [ ] **Step 2: Add settings fields**
Add these public fields to `ModSetsCommonConfig`:
```java
public boolean developerMode = true;
public boolean editMode = true;
public boolean showInternalIds = true;
public boolean showMissingTargets = true;
public boolean backupRulesBeforeSave = true;
```
Keep `badgeInModMenu` unchanged.
- [ ] **Step 3: Verify diagnostics**
Run diagnostics for:
```text
src/common/main/java/settingdust/mod_sets/data/ModSetsCommonConfig.java
```
Expected: no errors.
- [ ] **Step 4: Commit**
```bash
git add src/common/main/java/settingdust/mod_sets/data/ModSetsCommonConfig.java
git commit -m "feat: add ModSets developer config flags"
```
---
### Task 2: Add Component Codec Adapter Boundary
**Files:**
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/util/ComponentAdapter.java`
- Modify: `src/minecraft/20.1/main/java/settingdust/mod_sets/v20_1/util/ComponentAdapter.java`
- Modify: `src/minecraft/21.1/main/java/settingdust/mod_sets/v21_1/util/ComponentAdapter.java`
- [ ] **Step 1: Extend common adapter interface**
Add JSON encode/decode methods while keeping `getTypeAdapter()` for any existing Gson users:
```java
package settingdust.mod_sets.game.util;

import com.google.common.base.Suppliers;
import com.google.gson.JsonElement;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.util.ServiceLoaderUtil;

import java.util.function.Supplier;

public interface ComponentAdapter {
    Supplier<ComponentAdapter> supplier =
        Suppliers.memoize(() -> ServiceLoaderUtil.findService(ComponentAdapter.class));

    static ComponentAdapter get() {
        return supplier.get();
    }

    Object getTypeAdapter();

    Component decode(JsonElement json);

    JsonElement encode(Component component);
}
```
- [ ] **Step 2: Implement 1.21+ adapter methods**
In `src/minecraft/21.1/main/java/settingdust/mod_sets/v21_1/util/ComponentAdapter.java`, add:
```java
@Override
public Component decode(final JsonElement json) {
    return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
}

@Override
public JsonElement encode(final Component component) {
    return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component).getOrThrow(JsonParseException::new);
}
```
Keep existing `JsonDeserializer`/`JsonSerializer` implementation delegating to these methods if desired.
- [ ] **Step 3: Implement 1.20.1 adapter methods**
In `src/minecraft/20.1/main/java/settingdust/mod_sets/v20_1/util/ComponentAdapter.java`, add Gson imports and:
```java
@Override
public Component decode(final JsonElement json) {
    return SERIALIZER.deserialize(json, Component.class, null);
}

@Override
public JsonElement encode(final Component component) {
    return SERIALIZER.serialize(component, Component.class, null);
}
```
If the compiler rejects direct `deserialize`/`serialize` calls, use the exact public methods exposed by the mapped `Component.Serializer` in this source set and keep the same interface contract.
- [ ] **Step 4: Verify diagnostics**
Run diagnostics for all three component adapter files.
Expected: no errors.
- [ ] **Step 5: Commit**
```bash
git add src/minecraft/main/java/settingdust/mod_sets/game/util/ComponentAdapter.java src/minecraft/20.1/main/java/settingdust/mod_sets/v20_1/util/ComponentAdapter.java src/minecraft/21.1/main/java/settingdust/mod_sets/v21_1/util/ComponentAdapter.java
git commit -m "feat: expose component json codec adapter"
```
---
### Task 3: Create New Rule Definition Model with Codecs
**Files:**
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleSetDefinition.java`
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleEntryDefinition.java`
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/LabelRuleEntryDefinition.java`
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/ToggleRuleEntryDefinition.java`
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/ChoiceRuleEntryDefinition.java`
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/ModSetGroupRuleEntryDefinition.java`
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/GroupRuleEntryDefinition.java`
- [ ] **Step 1: Create `RuleEntryDefinition` with dispatch codec**
```java
package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public interface RuleEntryDefinition {
    Codec<RuleEntryDefinition> CODEC = Codec.STRING.dispatch(
        "type",
        RuleEntryDefinition::type,
        type -> switch (type) {
            case "label" -> LabelRuleEntryDefinition.CODEC;
            case "toggle" -> ToggleRuleEntryDefinition.CODEC;
            case "choice" -> ChoiceRuleEntryDefinition.CODEC;
            case "mod_set_group" -> ModSetGroupRuleEntryDefinition.CODEC;
            case "group" -> GroupRuleEntryDefinition.CODEC;
            default -> Codec.error(() -> "Unknown rule entry type " + type);
        }
    );

    String type();
}
```
- [ ] **Step 2: Create rule set root**
```java
package settingdust.mod_sets.game.data.rule;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
public record RuleSetDefinition(
    Component text,
    Component description,
    List<RuleEntryDefinition> entries
) {
    public static final Codec<RuleSetDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RuleCodecs.COMPONENT.fieldOf("text").forGetter(RuleSetDefinition::text),
        RuleCodecs.COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(RuleSetDefinition::description),
        RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(RuleSetDefinition::entries)
    ).apply(instance, RuleSetDefinition::new));
}
```
- [ ] **Step 3: Create shared rule codecs helper**
Create `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleCodecs.java`:
```java
package settingdust.mod_sets.game.data.rule;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

public final class RuleCodecs {
    private RuleCodecs() {}

    public static final Codec<Component> COMPONENT = Codec.PASSTHROUGH.xmap(
        dynamic -> ComponentAdapter.get().decode(dynamic.convert(JsonOps.INSTANCE).getValue()),
        component -> new com.mojang.serialization.Dynamic<>(JsonOps.INSTANCE, ComponentAdapter.get().encode(component))
    );
}
```
- [ ] **Step 3: Create label entry**
```java
package settingdust.mod_sets.game.data.rule;
import net.minecraft.network.chat.Component;
public record LabelRuleEntryDefinition(
    Component text,
    Component description
) implements RuleEntryDefinition {
    public static final Codec<LabelRuleEntryDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RuleCodecs.COMPONENT.fieldOf("text").forGetter(LabelRuleEntryDefinition::text),
        RuleCodecs.COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(LabelRuleEntryDefinition::description)
    ).apply(instance, LabelRuleEntryDefinition::new));

    @Override
    public String type() {
        return "label";
    }
}
```
- [ ] **Step 4: Create toggle entry**
```java
package settingdust.mod_sets.game.data.rule;
import net.minecraft.network.chat.Component;
public record ToggleRuleEntryDefinition(
    Component text,
    Component description,
    String target
) implements RuleEntryDefinition {
    public static final Codec<ToggleRuleEntryDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RuleCodecs.COMPONENT.fieldOf("text").forGetter(ToggleRuleEntryDefinition::text),
        RuleCodecs.COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ToggleRuleEntryDefinition::description),
        Codec.STRING.fieldOf("target").forGetter(ToggleRuleEntryDefinition::target)
    ).apply(instance, ToggleRuleEntryDefinition::new));

    @Override
    public String type() {
        return "toggle";
    }
}
```
- [ ] **Step 5: Create choice entry**
```java
package settingdust.mod_sets.game.data.rule;
import net.minecraft.network.chat.Component;
import java.util.List;
public record ChoiceRuleEntryDefinition(
    Component text,
    Component description,
    List<String> targets
) implements RuleEntryDefinition {
    public static final Codec<ChoiceRuleEntryDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RuleCodecs.COMPONENT.fieldOf("text").forGetter(ChoiceRuleEntryDefinition::text),
        RuleCodecs.COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ChoiceRuleEntryDefinition::description),
        Codec.STRING.listOf().fieldOf("targets").forGetter(ChoiceRuleEntryDefinition::targets)
    ).apply(instance, ChoiceRuleEntryDefinition::new));

    public ChoiceRuleEntryDefinition {
        if (targets.isEmpty()) throw new IllegalArgumentException("Choice rule entry must have at least one target");
    }

    @Override
    public String type() {
        return "choice";
    }
}
```
- [ ] **Step 6: Create mod set group entry**
```java
package settingdust.mod_sets.game.data.rule;
import net.minecraft.network.chat.Component;
import java.util.List;
public record ModSetGroupRuleEntryDefinition(
    Component text,
    Component description,
    List<String> targets,
    boolean collapsed,
    boolean showMods
) implements RuleEntryDefinition {
    public static final Codec<ModSetGroupRuleEntryDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RuleCodecs.COMPONENT.fieldOf("text").forGetter(ModSetGroupRuleEntryDefinition::text),
        RuleCodecs.COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ModSetGroupRuleEntryDefinition::description),
        Codec.STRING.listOf().fieldOf("targets").forGetter(ModSetGroupRuleEntryDefinition::targets),
        Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(ModSetGroupRuleEntryDefinition::collapsed),
        Codec.BOOL.optionalFieldOf("showMods", true).forGetter(ModSetGroupRuleEntryDefinition::showMods)
    ).apply(instance, ModSetGroupRuleEntryDefinition::new));

    public ModSetGroupRuleEntryDefinition {
        if (targets.isEmpty()) throw new IllegalArgumentException("Mod set group rule entry must have at least one target");
    }

    @Override
    public String type() {
        return "mod_set_group";
    }
}
```
- [ ] **Step 7: Create nested group entry**
```java
package settingdust.mod_sets.game.data.rule;
import net.minecraft.network.chat.Component;
import java.util.List;
public record GroupRuleEntryDefinition(
    Component text,
    Component description,
    List<RuleEntryDefinition> entries,
    boolean collapsed
) implements RuleEntryDefinition {
    public static final Codec<GroupRuleEntryDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RuleCodecs.COMPONENT.fieldOf("text").forGetter(GroupRuleEntryDefinition::text),
        RuleCodecs.COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(GroupRuleEntryDefinition::description),
        RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(GroupRuleEntryDefinition::entries),
        Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(GroupRuleEntryDefinition::collapsed)
    ).apply(instance, GroupRuleEntryDefinition::new));

    @Override
    public String type() {
        return "group";
    }
}
```
- [ ] **Step 8: Verify diagnostics**
Run diagnostics for all created files.
Expected: no errors.
- [ ] **Step 9: Commit**
```bash
git add src/minecraft/main/java/settingdust/mod_sets/game/data/rule
git commit -m "feat: add rule definition model"
```
---
### Task 4: Add Direct JSON Rule Migrator Using Codecs for Final Output
**Files:**
- Create: `src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleFileMigrator.java`
- [ ] **Step 1: Create migrator class**
```java
package settingdust.mod_sets.game.data.rule;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.GsonBuilder;
import com.mojang.serialization.JsonOps;
import settingdust.mod_sets.ModSets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
public final class RuleFileMigrator {
    private RuleFileMigrator() {}
    private static final com.google.gson.Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void migrateIfNeeded(final Path path) {
        try {
            var source = Files.readString(path);
            var root = JsonParser.parseString(source).getAsJsonObject();
            if (!containsLegacyController(root)) return;
            var backup = path.resolveSibling(path.getFileName() + ".bak");
            if (!Files.exists(backup)) {
                Files.copy(path, backup, StandardCopyOption.COPY_ATTRIBUTES);
            }
            var migratedJson = migrateRuleSet(root);
            var migrated = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, migratedJson)
                .getOrThrow(message -> new IllegalStateException("Invalid migrated rule file: " + message));
            var encoded = RuleSetDefinition.CODEC.encodeStart(JsonOps.INSTANCE, migrated)
                .getOrThrow(message -> new IllegalStateException("Failed to encode migrated rule file: " + message));
            Files.writeString(path, GSON.toJson(encoded));
            ModSets.LOGGER.info("Migrated rule file {} to new format", path.getFileName());
        } catch (IOException | IllegalStateException e) {
            ModSets.LOGGER.error("Failed to migrate rule file {}", path.getFileName(), e);
        }
    }
    private static boolean containsLegacyController(final JsonObject root) {
        if (!root.has("rules") || !root.get("rules").isJsonArray()) return false;
        for (var rule : root.getAsJsonArray("rules")) {
            if (containsLegacyControllerInRule(rule.getAsJsonObject())) return true;
        }
        return false;
    }
    private static boolean containsLegacyControllerInRule(final JsonObject rule) {
        if (rule.has("controller")) return true;
        if (!rule.has("controller")) return false;
        return false;
    }
    private static JsonObject migrateRuleSet(final JsonObject oldRoot) {
        var root = copyDescription(oldRoot);
        var entries = new JsonArray();
        if (oldRoot.has("rules") && oldRoot.get("rules").isJsonArray()) {
            for (var rule : oldRoot.getAsJsonArray("rules")) {
                entries.add(migrateRule(rule.getAsJsonObject()));
            }
        }
        root.add("entries", entries);
        return root;
    }
    private static JsonObject migrateRule(final JsonObject oldRule) {
        var result = copyDescription(oldRule);
        var controller = oldRule.getAsJsonObject("controller");
        var type = controller.get("type").getAsString();
        switch (type) {
            case "label" -> result.addProperty("type", "label");
            case "boolean" -> {
                result.addProperty("type", "toggle");
                result.add("target", controller.get("id"));
            }
            case "cycling" -> {
                result.addProperty("type", "choice");
                result.add("targets", controller.getAsJsonArray("ids"));
            }
            case "mods_group" -> {
                result.addProperty("type", "mod_set_group");
                result.add("targets", controller.getAsJsonArray("ids"));
                if (controller.has("collapsed")) result.add("collapsed", controller.get("collapsed"));
                if (controller.has("show_mods")) result.add("showMods", controller.get("show_mods"));
            }
            case "rules_group" -> {
                result.addProperty("type", "group");
                if (controller.has("collapsed")) result.add("collapsed", controller.get("collapsed"));
                var entries = new JsonArray();
                for (var nested : controller.getAsJsonArray("rules")) {
                    entries.add(migrateRule(nested.getAsJsonObject()));
                }
                result.add("entries", entries);
            }
            default -> throw new IllegalArgumentException("Unsupported legacy controller type " + type);
        }
        return result;
    }
    private static JsonObject copyDescription(final JsonObject source) {
        var result = new JsonObject();
        if (source.has("text")) result.add("text", source.get("text"));
        if (source.has("description")) result.add("description", source.get("description"));
        return result;
    }
}
```
- [ ] **Step 2: Fix recursive legacy detection**
Replace `containsLegacyControllerInRule` with:
```java
private static boolean containsLegacyControllerInRule(final JsonObject rule) {
    if (rule.has("controller")) return true;
    if (rule.has("entries") && rule.get("entries").isJsonArray()) {
        for (var entry : rule.getAsJsonArray("entries")) {
            if (containsLegacyControllerInRule(entry.getAsJsonObject())) return true;
        }
    }
    return false;
}
```
- [ ] **Step 3: Verify diagnostics**
Run diagnostics for `RuleFileMigrator.java`.
Expected: no errors.
- [ ] **Step 4: Commit**
```bash
git add src/minecraft/main/java/settingdust/mod_sets/game/data/rule/RuleFileMigrator.java
git commit -m "feat: migrate legacy rule json"
```
---
### Task 5: Load New Rule Definitions with Codecs
**Files:**
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/ModSetsIngameConfig.java`
- [ ] **Step 1: Update imports**
Remove imports for old `ControllerRegistrar`, `RuleSet`, `GsonBuilder`, `Gson`, and `TypeToken` if no longer used for other data in this class. Add:
```java
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import settingdust.mod_sets.game.data.rule.RuleFileMigrator;
import settingdust.mod_sets.game.data.rule.RuleSetDefinition;
```
- [ ] **Step 2: Keep Gson only where still required**
Keep the existing `GSON` instance only for `modsets.json` if `ModSet` still depends on the existing component Gson adapter. Remove the rule entry type adapter registration entirely:
```java
.registerTypeAdapterFactory(ControllerRegistrar.SERIALIZER)
```
Do not replace it with a new Gson rule adapter. New rules must use `RuleSetDefinition.CODEC`.
- [ ] **Step 3: Update rule map type**
Replace:
```java
private static Map<String, RuleSet> rules = new HashMap<>();
public static Map<String, RuleSet> rules() {
    return rules;
}
```
with:
```java
private static Map<String, RuleSetDefinition> rules = new HashMap<>();
public static Map<String, RuleSetDefinition> rules() {
    return rules;
}
```
- [ ] **Step 4: Call migrator before parsing**
In the rule loading loop, before parsing, add:
```java
RuleFileMigrator.migrateIfNeeded(rulePath);
```
Then parse with the codec:
```java
var ruleJson = JsonParser.parseReader(Files.newBufferedReader(rulePath));
var rule = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleJson)
    .getOrThrow(message -> new IllegalStateException("Failed to parse rule file " + rulePath.getFileName() + ": " + message));
```
- [ ] **Step 5: Verify diagnostics**
Run diagnostics for `ModSetsIngameConfig.java`.
Expected: errors only in `ModSetsRulesEntryCreator.java` until the next task if it still expects old `Rule`/controller types.
- [ ] **Step 6: Commit**
```bash
git add src/minecraft/main/java/settingdust/mod_sets/game/ModSetsIngameConfig.java
git commit -m "feat: load new rule definitions"
```
---
### Task 6: Rewrite Dynamic Entry Creator for Common and Rule Set Groups
**Files:**
- Modify: `src/minecraft/main/java/settingdust/mod_sets/game/ModSetsRulesEntryCreator.java`
- [ ] **Step 1: Replace old controller imports**
Remove imports for old controller classes and `Rule`. Add imports for:
```java
import settingdust.mod_sets.data.ModSetsCommonConfig;
import settingdust.mod_sets.game.data.rule.ChoiceRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.GroupRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.LabelRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.ModSetGroupRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.RuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.ToggleRuleEntryDefinition;
```
- [ ] **Step 2: Add Common group generation**
At the beginning of `createEntry`, add:
```java
var common = ModSetsCommonConfig.data;
if (common != null && common.developerMode) {
    addGroup(result, context, context.getScope() + ".common", Component.literal("Common"), Component.literal("ModSets developer settings"), false);
    new CommonBooleanEntry("developerMode", Component.literal("Developer Mode"), Component.literal("Shows ModSets developer settings. If disabled, re-enable it from the common config file."))
        .createEntry(withText(context, context.getScope() + ".common.developerMode", Component.literal("Developer Mode"), Component.literal("Shows ModSets developer settings. If disabled, re-enable it from the common config file.")))
        .forEach(result::add);
    new CommonBooleanEntry("editMode", Component.literal("Edit Mode"), Component.literal("Shows rule diagnostics and editing affordances in rule groups."))
        .createEntry(withText(context, context.getScope() + ".common.editMode", Component.literal("Edit Mode"), Component.literal("Shows rule diagnostics and editing affordances in rule groups.")))
        .forEach(result::add);
}
```
- [ ] **Step 3: Add group helper**
Add a helper that creates group entries using `ConfigGroup`:
```java
private static void addGroup(
    final List<Creator> result,
    final CreatorContext context,
    final String scope,
    final Component name,
    final Component description,
    final boolean collapsed
) {
    new me.fzzyhmstrs.fzzy_config.config.ConfigGroup(sanitize(scope), collapsed)
        .createEntry(withText(context, scope, name, description))
        .forEach(result::add);
}
```
- [ ] **Step 4: Render one group per rule set**
Replace the old `ModSetsIngameConfig.rules().forEach` body with:
```java
ModSetsIngameConfig.rules().forEach((id, ruleSet) -> {
    var scope = context.getScope() + "." + sanitize(id);
    addGroup(result, context, scope, ruleSet.text(), ruleSet.description(), false);
    if (ModSetsCommonConfig.data != null && ModSetsCommonConfig.data.editMode) {
        createLabel(Component.literal("Rule file: " + id + ".json"), Component.literal("This group is generated from a rule definition file."))
            .createEntry(withText(context, scope + ".file", Component.literal("Rule file: " + id + ".json"), Component.literal("This group is generated from a rule definition file.")))
            .forEach(result::add);
    }
    addEntries(result, context, scope, ruleSet.entries());
});
```
- [ ] **Step 5: Replace `addRules` with `addEntries`**
Implement:
```java
private static void addEntries(
    final List<Creator> result,
    final CreatorContext parentContext,
    final String parentScope,
    final List<RuleEntryDefinition> entries
) {
    for (var index = 0; index < entries.size(); index++) {
        var entry = entries.get(index);
        var scope = parentScope + ".entry_" + index;
        if (entry instanceof LabelRuleEntryDefinition label) {
            createLabel(label.text(), label.description()).createEntry(withText(parentContext, scope, label.text(), label.description())).forEach(result::add);
        } else if (entry instanceof ToggleRuleEntryDefinition toggle) {
            new BooleanRuleEntry(toggle.target(), toggle.text(), toggle.description()).createEntry(withText(parentContext, scope, toggle.text(), toggle.description())).forEach(result::add);
            addEditTarget(result, parentContext, scope, toggle.target());
        } else if (entry instanceof ChoiceRuleEntryDefinition choice) {
            new CyclingRuleEntry(choice.targets(), choice.text(), choice.description()).createEntry(withText(parentContext, scope, choice.text(), choice.description())).forEach(result::add);
            addEditTargets(result, parentContext, scope, choice.targets());
        } else if (entry instanceof ModSetGroupRuleEntryDefinition group) {
            addGroup(result, parentContext, scope, group.text(), group.description(), group.collapsed());
            for (var target : group.targets()) {
                new BooleanRuleEntry(target, Component.literal(target), null).createEntry(withText(parentContext, scope + "." + sanitize(target), Component.literal(target), null)).forEach(result::add);
            }
            addEditTargets(result, parentContext, scope, group.targets());
        } else if (entry instanceof GroupRuleEntryDefinition group) {
            addGroup(result, parentContext, scope, group.text(), group.description(), group.collapsed());
            addEntries(result, parentContext, scope, group.entries());
        } else {
            ModSets.LOGGER.warn("Unsupported rule entry {}", entry.getClass().getName());
        }
    }
}
```
- [ ] **Step 6: Add edit diagnostics helpers**
```java
private static void addEditTarget(final List<Creator> result, final CreatorContext context, final String scope, final String target) {
    if (ModSetsCommonConfig.data == null || !ModSetsCommonConfig.data.editMode || !ModSetsCommonConfig.data.showInternalIds) return;
    createLabel(Component.literal("Target: " + target), null)
        .createEntry(withText(context, scope + ".target", Component.literal("Target: " + target), null))
        .forEach(result::add);
}
private static void addEditTargets(final List<Creator> result, final CreatorContext context, final String scope, final List<String> targets) {
    if (ModSetsCommonConfig.data == null || !ModSetsCommonConfig.data.editMode || !ModSetsCommonConfig.data.showInternalIds) return;
    createLabel(Component.literal("Targets: " + String.join(", ", targets)), null)
        .createEntry(withText(context, scope + ".targets", Component.literal("Targets: " + String.join(", ", targets)), null))
        .forEach(result::add);
}
```
- [ ] **Step 7: Add CommonBooleanEntry**
Add nested class:
```java
private static class CommonBooleanEntry extends ValidatedBoolean {
    private final String field;
    private final Component text;
    private final @Nullable Component description;
    private CommonBooleanEntry(final String field, final Component text, final @Nullable Component description) {
        super(getCommon(field));
        this.field = field;
        this.text = text;
        this.description = description;
    }
    @Override
    public @NotNull Boolean get() {
        return getCommon(field);
    }
    @Override
    public void setAndUpdate(@NotNull Boolean input) {
        var common = ModSetsCommonConfig.data;
        if (common == null) return;
        switch (field) {
            case "developerMode" -> common.developerMode = input;
            case "editMode" -> common.editMode = input;
            case "showInternalIds" -> common.showInternalIds = input;
            case "showMissingTargets" -> common.showMissingTargets = input;
            case "backupRulesBeforeSave" -> common.backupRulesBeforeSave = input;
            case "badgeInModMenu" -> common.badgeInModMenu = input;
            default -> throw new IllegalArgumentException("Unknown common boolean field " + field);
        }
        common.save();
    }
    @Override
    public @NotNull Component provideTranslation(@Nullable String fallback) {
        return text.copy();
    }
    @Override
    public @NotNull Component provideDescription(@Nullable String fallback) {
        return description == null ? Component.empty() : description.copy();
    }
}
private static boolean getCommon(final String field) {
    var common = ModSetsCommonConfig.data;
    if (common == null) return false;
    return switch (field) {
        case "developerMode" -> common.developerMode;
        case "editMode" -> common.editMode;
        case "showInternalIds" -> common.showInternalIds;
        case "showMissingTargets" -> common.showMissingTargets;
        case "backupRulesBeforeSave" -> common.backupRulesBeforeSave;
        case "badgeInModMenu" -> common.badgeInModMenu;
        default -> throw new IllegalArgumentException("Unknown common boolean field " + field);
    };
}
```
- [ ] **Step 8: Verify diagnostics**
Run diagnostics for `ModSetsRulesEntryCreator.java`.
Expected: no errors. If `ConfigGroup` constructor signatures do not match Java expectations, inspect `javap me.fzzyhmstrs.fzzy_config.config.ConfigGroup` and adjust helper accordingly.
- [ ] **Step 9: Commit**
```bash
git add src/minecraft/main/java/settingdust/mod_sets/game/ModSetsRulesEntryCreator.java
git commit -m "feat: render fzzy dynamic rule groups"
```
---
### Task 7: Remove Old Runtime Controller Model
**Files:**
- Delete: `src/minecraft/main/java/settingdust/mod_sets/game/data/ControllerRegistrar.java`
- Delete: `src/minecraft/main/java/settingdust/mod_sets/game/data/Rule.java`
- Delete: `src/minecraft/main/java/settingdust/mod_sets/game/data/RuleSet.java`
- Delete old controller classes if no references remain:
  - `src/minecraft/main/java/settingdust/mod_sets/game/data/controller/BooleanControllerRegistrar.java`
  - `src/minecraft/main/java/settingdust/mod_sets/game/data/controller/CyclingControllerRegistrar.java`
  - `src/minecraft/main/java/settingdust/mod_sets/game/data/controller/LabelControllerRegistrar.java`
  - `src/minecraft/main/java/settingdust/mod_sets/game/data/controller/ModsGroupControllerRegistrar.java`
  - `src/minecraft/main/java/settingdust/mod_sets/game/data/controller/RulesGroupControllerRegistrar.java`
- [ ] **Step 1: Search references**
Search for:
```text
ControllerRegistrar|BooleanControllerRegistrar|CyclingControllerRegistrar|LabelControllerRegistrar|ModsGroupControllerRegistrar|RulesGroupControllerRegistrar|settingdust.mod_sets.game.data.Rule|RuleSet
```
Expected: no references outside old files after Task 6, except documentation if not yet updated.
- [ ] **Step 2: Delete old files**
Delete only files with no source references.
- [ ] **Step 3: Verify diagnostics**
Run diagnostics for all source files.
Expected: no errors.
- [ ] **Step 4: Commit**
```bash
git add -u src/minecraft/main/java/settingdust/mod_sets/game/data
git commit -m "refactor: remove legacy rule controllers"
```
---
### Task 8: Update Example, Schema, and README
**Files:**
- Modify: `example_rules.json`
- Modify: `rules.schema.json`
- Modify: `README.md`
- [ ] **Step 1: Update `example_rules.json`**
Replace old `rules`/`controller` structure with new `entries`/`type` structure:
```json
{
  "$schema": "https://github.com/SettingDust/ModSets/raw/main/rules.schema.json",
  "text": {
    "text": "My first rule set",
    "bold": true,
    "color": "green"
  },
  "description": "Aww",
  "entries": [
    {
      "type": "label",
      "text": "The label",
      "description": "Text Text"
    },
    {
      "type": "toggle",
      "text": "The boolean",
      "description": "Text Text",
      "target": "sodium"
    },
    {
      "type": "choice",
      "text": "The cycling",
      "description": "Text Text",
      "targets": ["sodium", "optifabric"]
    },
    {
      "type": "mod_set_group",
      "text": "The mods group",
      "description": "Text Text",
      "collapsed": false,
      "showMods": true,
      "targets": ["sodium", "optifabric"]
    },
    {
      "type": "group",
      "text": "The rules group",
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
  ]
}
```
- [ ] **Step 2: Update schema**
Update `rules.schema.json` to require `entries` at root and `type` per entry, with enum values:
```json
["label", "toggle", "choice", "mod_set_group", "group"]
```
Use `target` for `toggle`, `targets` for `choice` and `mod_set_group`, and `entries` for `group`.
- [ ] **Step 3: Update README terminology**
Replace “Controllers” section with “Rule Entries”. Document:
- `label`
- `toggle`
- `choice`
- `mod_set_group`
- `group`
Explain that rule entries do not store user state; they update `disabled_mods.json`.
- [ ] **Step 4: Validate structured files**
Run a JSON validation or parse command for:
```text
example_rules.json
rules.schema.json
```
Expected: valid JSON.
- [ ] **Step 5: Commit**
```bash
git add example_rules.json rules.schema.json README.md
git commit -m "docs: document new rule format"
```
---
### Task 9: Full Verification
**Files:**
- All modified source and docs files.
- [ ] **Step 1: Run diagnostics**
Run diagnostics for all source files.
Expected: no errors.
- [ ] **Step 2: Run Gradle classes**
```powershell
.\gradlew.bat classes
```
Expected: `BUILD SUCCESSFUL`.
- [ ] **Step 3: Check changed files**
```powershell
git status --short
```
Expected: only intended files changed, or clean if commits were made after each task.
- [ ] **Step 4: Review migration safety**
Confirm `RuleFileMigrator`:
- Writes `.bak` before overwriting.
- Skips files already in new format.
- Logs migration failures without crashing the whole config load.
- [ ] **Step 5: Final commit if needed**
```bash
git add .
git commit -m "feat: port dynamic rules to fzzy"
```
---
## Self-Review
Spec coverage:
- Codec-based rule model is covered by Task 2 and Task 3.
- Direct JSON migration is covered by Task 4 and Task 5.
- No long-term old runtime data classes is covered by Task 7.
- Common group visible only in developer mode is covered by Task 6.
- Dynamic rule-set groups based on rule files are covered by Task 6.
- Edit mode affects each dynamic group's contents via diagnostics entries in Task 6.
- Fzzy persists common settings while dynamic UI stays `EntryTransient` is covered by Task 1 and Task 6.
Placeholder scan:
- The plan intentionally leaves full add/remove/reorder editing out of scope, matching the design.
- No task depends on an undefined function without a step defining it.
Type consistency:
- New rule root consistently uses `RuleSetDefinition.entries()`.
- New entry model consistently uses `target` for one mod set and `targets` for many.
- `ModSetsIngameConfig.rules()` consistently returns `Map<String, RuleSetDefinition>`.
