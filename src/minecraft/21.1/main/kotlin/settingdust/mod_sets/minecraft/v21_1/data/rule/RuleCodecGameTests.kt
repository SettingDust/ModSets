package settingdust.mod_sets.minecraft.v21_1.data.rule

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.serialization.JsonOps
import net.minecraft.gametest.framework.GameTest
import net.minecraft.gametest.framework.GameTestAssertException
import net.minecraft.gametest.framework.GameTestHelper
import settingdust.mod_sets.minecraft.ModSetsRulesConfig
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.data.rule.ChoiceRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.GroupRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.RuleFileMigrator
import settingdust.mod_sets.minecraft.data.rule.RuleSetDefinition
import settingdust.mod_sets.minecraft.data.rule.ToggleRuleEntryDefinition
import settingdust.mod_sets.minecraft.util.getOrThrow

object RuleCodecGameTests {
    @GameTest(template = "empty")
    @JvmStatic
    fun ruleSetCodecRoundtrips(helper: GameTestHelper) {
        val parsed = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
            .getOrThrow { GameTestAssertException("Failed to parse rule set") }
        val encoded = RuleSetDefinition.CODEC.encodeStart(JsonOps.INSTANCE, parsed)
            .getOrThrow { GameTestAssertException("Failed to encode rule set") }
        val reparsed = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, encoded)
            .getOrThrow { GameTestAssertException("Failed to parse encoded rule set") }
        if (parsed != reparsed) throw GameTestAssertException("Rule set codec did not roundtrip")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun legacyControllerMigratesToEntries(helper: GameTestHelper) {
        val parsed = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, RuleFileMigrator.migrateRuleSetForTest(legacyRuleSetJson()))
            .getOrThrow { GameTestAssertException("Migrated legacy rule set is invalid") }
        if (parsed.entries.size != 2) throw GameTestAssertException("Migrated rule set should contain two entries")
        val toggle = parsed.entries[0] as? ToggleRuleEntryDefinition
            ?: throw GameTestAssertException("Legacy boolean controller did not become toggle entry")
        if (toggle.target != "core") throw GameTestAssertException("Legacy boolean controller did not preserve target")
        val group = parsed.entries[1] as? GroupRuleEntryDefinition
            ?: throw GameTestAssertException("Legacy nested rules group did not become group entry")
        val choice = group.entries.singleOrNull() as? ChoiceRuleEntryDefinition
            ?: throw GameTestAssertException("Legacy cycling controller did not become choice entry")
        if ("addon" !in choice.targets) throw GameTestAssertException("Legacy cycling controller did not preserve targets")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun legacyMigrationInitializesRecursiveCodecs(helper: GameTestHelper) {
        val migrated = RuleFileMigrator.migrateRuleSetForTest(legacyRuleSetJson())
        RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, migrated)
            .getOrThrow { GameTestAssertException("Migrated legacy rule set should parse after fresh codec initialization") }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun partiallyMigratedEntriesStillMigrateNestedControllers(helper: GameTestHelper) {
        val parsed = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, RuleFileMigrator.migrateRuleSetForTest(partiallyMigratedRuleSetJson()))
            .getOrThrow { GameTestAssertException("Partially migrated rule set is invalid") }
        val group = parsed.entries.singleOrNull() as? GroupRuleEntryDefinition
            ?: throw GameTestAssertException("Existing group entry was not preserved")
        val toggle = group.entries.singleOrNull() as? ToggleRuleEntryDefinition
            ?: throw GameTestAssertException("Nested legacy boolean controller did not migrate")
        if (toggle.target != "nested_core") throw GameTestAssertException("Nested legacy controller did not preserve target")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiScopeSanitizesAndDisambiguatesSiblings(helper: GameTestHelper) {
        val root = RuleUiScope.root("root")
        val first = root.child("a:b")
        val second = root.child("a/b")
        val third = root.child("")
        if (first.value != "root.a_b") throw GameTestAssertException("First scope segment was not sanitized")
        if (second.value != "root.a_b_2") throw GameTestAssertException("Sibling scope collision was not disambiguated")
        if (third.value != "root.entry") throw GameTestAssertException("Blank scope segment was not stabilized")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleConfigPathIsDeterministicAndSafe(helper: GameTestHelper) {
        if (ModSetsRulesConfig.configPath("Client/Perf") != "rules/client/perf") throw GameTestAssertException("Rule config path should preserve safe path segments")
        if (ModSetsRulesConfig.configPath("Fancy Rule:Pack") != "rules/fancy_rule_pack") throw GameTestAssertException("Rule config path should sanitize unsafe path characters")
        helper.succeed()
    }

    private fun ruleSetJson() = JsonObject().apply {
        addProperty("text", "Rules")
        add("entries", JsonArray().apply {
            add(label("Heading"))
            add(toggle("Core", "core"))
            add(choice("Mode", "lite", "full"))
            add(modSetGroup("Extras", "addon", "decor"))
            add(group("Nested", toggle("Nested core", "nested_core")))
        })
    }

    private fun legacyRuleSetJson() = JsonObject().apply {
        addProperty("text", "Legacy rules")
        add("rules", JsonArray().apply {
            add(legacyBoolean("Core", "core"))
            add(JsonObject().apply {
                addProperty("text", "Group")
                add("controller", JsonObject().apply {
                    addProperty("type", "rules_group")
                    add("rules", JsonArray().apply { add(legacyCycling("Mode", "addon", "decor")) })
                })
            })
        })
    }

    private fun partiallyMigratedRuleSetJson() = JsonObject().apply {
        addProperty("text", "Partial rules")
        add("entries", JsonArray().apply {
            add(JsonObject().apply {
                addProperty("type", "group")
                addProperty("text", "Group")
                add("entries", JsonArray().apply { add(legacyBoolean("Nested core", "nested_core")) })
            })
        })
    }

    private fun label(text: String) = JsonObject().apply { addProperty("type", "label"); addProperty("text", text) }
    private fun toggle(text: String, target: String) = JsonObject().apply { addProperty("type", "toggle"); addProperty("text", text); addProperty("target", target) }
    private fun choice(text: String, vararg targets: String) = JsonObject().apply { addProperty("type", "choice"); addProperty("text", text); add("targets", JsonArray().apply { targets.forEach(::add) }) }
    private fun modSetGroup(text: String, vararg targets: String) = JsonObject().apply { addProperty("type", "mod_set_group"); addProperty("text", text); add("targets", JsonArray().apply { targets.forEach(::add) }) }
    private fun group(text: String, vararg nestedEntries: JsonObject) = JsonObject().apply { addProperty("type", "config_group"); addProperty("text", text); add("entries", JsonArray().apply { nestedEntries.forEach(::add) }) }
    private fun legacyBoolean(text: String, target: String) = JsonObject().apply { addProperty("text", text); add("controller", JsonObject().apply { addProperty("type", "boolean"); addProperty("id", target) }) }
    private fun legacyCycling(text: String, vararg targets: String) = JsonObject().apply {
        addProperty("text", text)
        add("controller", JsonObject().apply {
            addProperty("type", "cycling")
            add("ids", JsonArray().apply { targets.forEach(::add) })
        })
    }
}