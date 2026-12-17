package settingdust.mod_sets.minecraft.v21_1.data.rule

import settingdust.mod_sets.minecraft.TickBoxBoolean

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.updates.BaseUpdateManager
import settingdust.mod_sets.minecraft.ModSetsRulesEntryCreator
import settingdust.mod_sets.minecraft.FancyMenuIntegration
import settingdust.mod_sets.minecraft.PendingRuleChanges
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextMisc
import me.fzzyhmstrs.fzzy_config.util.Translatable
import net.minecraft.gametest.framework.GameTest
import net.minecraft.gametest.framework.GameTestAssertException
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.BooleanRuleEntry
import settingdust.mod_sets.minecraft.GroupBooleanRuleEntry
import settingdust.mod_sets.minecraft.data.rule.ModSetGroupRuleEntryDefinition
import settingdust.mod_sets.minecraft.CyclingRuleEntry
import settingdust.mod_sets.minecraft.LabelRuleEntry
import settingdust.mod_sets.util.LoaderAdapter
import settingdust.mod_sets.minecraft.ModSetsRulesConfig
import settingdust.mod_sets.minecraft.ModSetsCommonConfig as CommonModSetsCommonConfig
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.ComponentPopupRuleEntry
import settingdust.mod_sets.minecraft.EditableStringRuleEntry
import settingdust.mod_sets.minecraft.TargetListRuleEntry
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.minecraft.componentPopupValidationTooltip
import settingdust.mod_sets.minecraft.validateComponentInput
import settingdust.mod_sets.minecraft.data.ModSet
import settingdust.mod_sets.minecraft.data.rule.ChoiceRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.GroupRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.LabelRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.RuleEditSession
import settingdust.mod_sets.minecraft.data.rule.RuleFileMigrator
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.RuleSetDefinition
import settingdust.mod_sets.minecraft.data.rule.ToggleRuleEntryDefinition
import settingdust.mod_sets.minecraft.util.getOrThrow
import settingdust.mod_sets.minecraft.v21_1.game.ModSetsRulesConfig as GameModSetsRulesConfig
import java.nio.file.Files
import java.util.Comparator
import java.util.LinkedList

object RuleCodecGameTests {
    @GameTest(template = "empty")
    @JvmStatic
    fun fancyMenuAliasesAndApiBoundary(helper: GameTestHelper) {
        val scope = "mod_sets.rules/navigation"
        val aliases = FancyMenuIntegration.identifiers("example.RuleScreen", listOf(scope, scope))
        if (aliases != mapOf("mod_sets" to "mod_sets", "example.RuleScreen" to "mod_sets", scope to scope)) {
            throw GameTestAssertException("FancyMenu aliases should resolve to the root or exact page")
        }
        if (listOf("3.9.6", "3.8.0", "unknown").any(FancyMenuIntegration::supportsContext) ||
            !listOf("3.9.7", "3.9.14", "3.10.0", "3.11.2+fabric").all(FancyMenuIntegration::supportsContext)) {
            throw GameTestAssertException("Only FancyMenu 3.9.7+ provides a construction context")
        }
        helper.succeed()
    }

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
    fun ruleSetSaveBoundaryWritesParseableJson(helper: GameTestHelper) {
        val ruleSet = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
            .getOrThrow { GameTestAssertException("Rule set fixture should parse") }
        val path = Files.createTempFile("mod_sets_rule", ".json")
        try {
            RuleSetDefinition.writeJson(path, ruleSet)
            val reader = Files.newBufferedReader(path)
            val saved = try {
                JsonParser.parseReader(reader)
            } finally {
                reader.close()
            }
            RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, saved)
                .getOrThrow { GameTestAssertException("Saved rule set should parse through authoritative codec") }
        } finally {
            Files.deleteIfExists(path)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleEditSessionSavePreservesRichComponentJson(helper: GameTestHelper) {
        val ruleSet = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, styledRuleSetJson())
            .getOrThrow { GameTestAssertException("Styled rule set fixture should parse") }
        val path = Files.createTempFile("mod_sets_rule_edit", ".json")
        try {
            val edited = RuleEditSession("styled", path, ruleSet).copy(
                ruleSet = ruleSet.copy(entries = ruleSet.entries + LabelRuleEntryDefinition(net.minecraft.network.chat.Component.literal("Added"), net.minecraft.network.chat.Component.empty()))
            )
            val saved = edited.save()
            Files.newBufferedReader(path).use { reader ->
                RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                    .getOrThrow { GameTestAssertException("Edited rule set should parse through authoritative codec") }
            }
            val encoded = RuleSetDefinition.CODEC.encodeStart(JsonOps.INSTANCE, saved)
                .getOrThrow { GameTestAssertException("Edited rule set should encode") }
            val text = encoded.asJsonObject.get("text").asJsonObject
            if (text.get("translate").asString != "mod_sets.test.title") throw GameTestAssertException("Rich Component translate key was not preserved")
            if (text.get("color").asString != "gold") throw GameTestAssertException("Rich Component color was not preserved")
        } finally {
            Files.deleteIfExists(path)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleEditSessionUpdatesSupportedEntryFields(helper: GameTestHelper) {
        val ruleSet = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
            .getOrThrow { GameTestAssertException("Rule set fixture should parse") }
        val path = Files.createTempFile("mod_sets_rule_edit_fields", ".json")
        try {
            val saved = RuleEditSession("fields", path, ruleSet)
                .updateEntryText(listOf(0), net.minecraft.network.chat.Component.literal("Edited heading"))
                .updateEntryDescription(listOf(0), net.minecraft.network.chat.Component.literal("Edited description"))
                .updateEntryCollapsed(listOf(4), false)
                .save()
            val label = saved.entries[0] as? LabelRuleEntryDefinition
                ?: throw GameTestAssertException("Edited label should remain a label")
            if (label.text.string != "Edited heading") throw GameTestAssertException("Supported text edit was not saved")
            if (label.description.string != "Edited description") throw GameTestAssertException("Supported description edit was not saved")
            val group = saved.entries[4] as? GroupRuleEntryDefinition
                ?: throw GameTestAssertException("Edited group should remain a group")
            if (group.collapsed) throw GameTestAssertException("Supported collapsed edit was not saved")
            RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(path)))
                .getOrThrow { GameTestAssertException("Edited fields should save parseable JSON") }
        } finally {
            Files.deleteIfExists(path)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleEditSessionUpdatesEntryTargets(helper: GameTestHelper) {
        val ruleSet = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
            .getOrThrow { GameTestAssertException("Rule set fixture should parse") }
        val path = Files.createTempFile("mod_sets_rule_edit_targets", ".json")
        try {
            val saved = RuleEditSession("targets", path, ruleSet)
                .updateEntryTarget(listOf(1), "edited_core")
                .updateEntryTargets(listOf(2), listOf("edited_lite", "edited_full"))
                .save()
            val toggle = saved.entries[1] as? ToggleRuleEntryDefinition
                ?: throw GameTestAssertException("Edited toggle should remain a toggle")
            if (toggle.target != "edited_core") throw GameTestAssertException("Supported target edit was not saved")
            val choice = saved.entries[2] as? ChoiceRuleEntryDefinition
                ?: throw GameTestAssertException("Edited choice should remain a choice")
            if (choice.targets != listOf("edited_lite", "edited_full")) throw GameTestAssertException("Supported targets edit was not saved")

            val savedJson = JsonParser.parseString(Files.readString(path)).asJsonObject
            val entries = savedJson.getAsJsonArray("entries")
            if (entries[1].asJsonObject.get("target").asString != "edited_core") throw GameTestAssertException("Saved JSON target was not updated")
            val targets = entries[2].asJsonObject.getAsJsonArray("targets").map { it.asString }
            if (targets != listOf("edited_lite", "edited_full")) throw GameTestAssertException("Saved JSON targets were not updated")

            RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, savedJson)
                .getOrThrow { GameTestAssertException("Edited targets should save parseable JSON") }
        } finally {
            Files.deleteIfExists(path)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiConsecutiveTargetEditsPreserveSiblings(helper: GameTestHelper) {
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        val directory = Files.createTempDirectory("mod_sets_rule_ui_targets")
        try {
            RuleSetDefinition.writeJson(directory.resolve("targets.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
                .getOrThrow { GameTestAssertException("Rule set fixture should parse") })
            settingdust.mod_sets.minecraft.ModSetsIngameConfig.scanRulesForTest(directory)
            val editSession = settingdust.mod_sets.minecraft.ModSetsIngameConfig.editRule("targets")
                ?: throw GameTestAssertException("Rule edit session should be available")
            val builder = RuleUiBuilder(creatorContext(), editSession)
            builder.editableEntries(RuleUiScope.root("entry"), editSession.ruleSet.entries)
            val entries = builder.build()
            val targetList = entries.ruleField<TargetListRuleEntry>("entry.entry_2.targets")
            targetList.setAndUpdate(listOf("edited_lite", targetList.get().last()))
            targetList.setAndUpdate(listOf(targetList.get().first(), "edited_full"))

            val saved = RuleSetDefinition.readJson(directory.resolve("targets.json"))
            val choice = saved.entries[2] as? ChoiceRuleEntryDefinition
                ?: throw GameTestAssertException("Edited choice should remain a choice")
            if (choice.targets != listOf("edited_lite", "edited_full")) {
                throw GameTestAssertException("Consecutive target edits from one rendered UI did not preserve sibling changes")
            }
        } finally {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiTextAndDescriptionEditsPreserveComponentJson(helper: GameTestHelper) {
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        val directory = Files.createTempDirectory("mod_sets_rule_ui_components")
        try {
            RuleSetDefinition.writeJson(directory.resolve("components.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, componentEntryRuleSetJson())
                .getOrThrow { GameTestAssertException("Component rule set fixture should parse") })
            settingdust.mod_sets.minecraft.ModSetsIngameConfig.scanRulesForTest(directory)
            val editSession = settingdust.mod_sets.minecraft.ModSetsIngameConfig.editRule("components")
                ?: throw GameTestAssertException("Rule edit session should be available")
            val builder = RuleUiBuilder(creatorContext(), editSession)
            builder.editableEntries(RuleUiScope.root("entry"), editSession.ruleSet.entries)
            val entries = builder.build()
            val text = entries.firstComponentPopup("entry.entry_0.text")
            val description = entries.firstComponentPopup("entry.entry_0.description")

            val multilineText = "Edited\ntitle"
            text.setAndUpdate(multilineText)
            description.setAndUpdate("{\"text\":\"Edited description\",\"italic\":true}")
            text.setAndUpdate("{")

            val savedJson = JsonParser.parseString(Files.readString(directory.resolve("components.json"))).asJsonObject
            RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, savedJson)
                .getOrThrow { GameTestAssertException("Component edits should save parseable JSON") }
            val entry = savedJson.getAsJsonArray("entries")[0].asJsonObject
            if (entry.get("text").asString != multilineText) throw GameTestAssertException("Edited multiline Component text was not saved")
            val savedDescription = entry.getAsJsonObject("description")
            if (savedDescription.get("text").asString != "Edited description") throw GameTestAssertException("Edited Component description text was not saved")
            if (!savedDescription.get("italic").asBoolean) throw GameTestAssertException("Edited Component description style was not preserved")
        } finally {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiMalformedComponentJsonDoesNotOverwritePreviousValue(helper: GameTestHelper) {
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        val directory = Files.createTempDirectory("mod_sets_rule_ui_malformed_components")
        try {
            RuleSetDefinition.writeJson(directory.resolve("components.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, componentEntryRuleSetJson())
                .getOrThrow { GameTestAssertException("Component rule set fixture should parse") })
            ModSetsIngameConfig.scanRulesForTest(directory)
            val editSession = ModSetsIngameConfig.editRule("components")
                ?: throw GameTestAssertException("Rule edit session should be available")
            val builder = RuleUiBuilder(creatorContext(), editSession)
            builder.editableEntries(RuleUiScope.root("entry"), editSession.ruleSet.entries)
            val text = builder.build().firstComponentPopup("entry.entry_0.text")

            text.setAndUpdate("{\"translate\":\"mod_sets.edited.title\",\"color\":\"red\"}")
            text.setAndUpdate("{")

            val savedJson = JsonParser.parseString(Files.readString(directory.resolve("components.json"))).asJsonObject
            RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, savedJson)
                .getOrThrow { GameTestAssertException("Malformed Component input should leave parseable JSON") }
            val savedText = savedJson.getAsJsonArray("entries")[0].asJsonObject.getAsJsonObject("text")
            if (savedText.get("translate").asString != "mod_sets.edited.title") throw GameTestAssertException("Malformed Component JSON overwrote previous valid translate key")
            if (savedText.get("color").asString != "red") throw GameTestAssertException("Malformed Component JSON overwrote previous valid style")
        } finally {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun componentPopupValidationTooltipReflectsInvalidComponentInputState(helper: GameTestHelper) {
        val invalid = validateComponentInput("{")
        if (invalid.valid) throw GameTestAssertException("Malformed JSON-like Component input did not expose invalid popup state")
        if (invalid.message.string == "Invalid Component JSON") {
            throw GameTestAssertException("Malformed JSON-like Component input did not expose a detailed validation message")
        }
        if (componentPopupValidationTooltip("{", ::validateComponentInput) == null) {
            throw GameTestAssertException("Malformed JSON-like Component input did not expose detailed invalid popup tooltip state")
        }
        if (componentPopupValidationTooltip("Plain\ntext", ::validateComponentInput) != null) {
            throw GameTestAssertException("Plain multiline Component input exposed visible valid popup status text")
        }
        if (componentPopupValidationTooltip("{\"text\":\"Styled\",\"bold\":true}", ::validateComponentInput) != null) {
            throw GameTestAssertException("Valid Component JSON input exposed visible valid popup status text")
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiPlainTextComponentEditsStillSave(helper: GameTestHelper) {
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        val directory = Files.createTempDirectory("mod_sets_rule_ui_plain_components")
        try {
            RuleSetDefinition.writeJson(directory.resolve("plain.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, componentEntryRuleSetJson())
                .getOrThrow { GameTestAssertException("Component rule set fixture should parse") })
            ModSetsIngameConfig.scanRulesForTest(directory)
            val editSession = ModSetsIngameConfig.editRule("plain")
                ?: throw GameTestAssertException("Rule edit session should be available")
            val builder = RuleUiBuilder(creatorContext(), editSession)
            builder.editableEntries(RuleUiScope.root("entry"), editSession.ruleSet.entries)

            builder.build().firstComponentPopup("entry.entry_0.text").setAndUpdate("Plain title")

            val savedText = JsonParser.parseString(Files.readString(directory.resolve("plain.json")))
                .asJsonObject.getAsJsonArray("entries")[0].asJsonObject.get("text").asString
            if (savedText != "Plain title") throw GameTestAssertException("Plain Component text edit was not saved as a literal")
        } finally {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiTargetEditsExposeCurrentModSetSuggestions(helper: GameTestHelper) {
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        val modSets = ModSetsIngameConfig.modSets() as MutableMap<String, ModSet>
        modSets.clear()
        modSets["suggested_core"] = ModSet(Component.literal("Suggested core"), Component.empty(), setOf("minecraft"))
        modSets["suggested_extra"] = ModSet(Component.literal("Suggested extra"), Component.empty(), setOf("minecraft"))

        val path = Files.createTempFile("mod_sets_rule_ui_target", ".json")
        try {
            val builder = RuleUiBuilder(creatorContext(), RuleEditSession("memory", path, RuleSetDefinition(Component.literal("Rules"), Component.empty(), listOf())))
            builder.editTarget(RuleUiScope.root("entry").at(0), "suggested_core", null)
            val target = builder.build().firstEditableString("entry.target")

            val checker = target::class.java.superclass.declaredFields.firstNotNullOfOrNull { field ->
                if (!me.fzzyhmstrs.fzzy_config.entry.EntryChecker::class.java.isAssignableFrom(field.type)) return@firstNotNullOfOrNull null
                field.isAccessible = true
                field.get(target) as? me.fzzyhmstrs.fzzy_config.entry.EntryChecker<String>
            } ?: throw GameTestAssertException("Editable target did not expose a checker")
            if (checker::class.java.name.substringAfterLast('.') != "AllowableStrings") throw GameTestAssertException("Editable target did not use suggestion-enabled entry checker")
        } finally {
            Files.deleteIfExists(path)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiTargetSuggestionEntryAcceptsUnknownFreeformTarget(helper: GameTestHelper) {
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        val modSets = ModSetsIngameConfig.modSets() as MutableMap<String, ModSet>
        modSets.clear()
        modSets["suggested_core"] = ModSet(Component.literal("Suggested core"), Component.empty(), setOf("minecraft"))

        val directory = Files.createTempDirectory("mod_sets_rule_ui_freeform_target")
        try {
            RuleSetDefinition.writeJson(directory.resolve("targets.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
                .getOrThrow { GameTestAssertException("Rule set fixture should parse") })
            ModSetsIngameConfig.scanRulesForTest(directory)
            val editSession = ModSetsIngameConfig.editRule("targets")
                ?: throw GameTestAssertException("Rule edit session should be available")
            val builder = RuleUiBuilder(creatorContext(), editSession)
            builder.editableEntries(RuleUiScope.root("entry"), editSession.ruleSet.entries)
            val target = builder.build().firstEditableString("entry.entry_1.target")

            target.setAndUpdate("unknown_freeform_target")

            val saved = RuleSetDefinition.readJson(directory.resolve("targets.json"))
            val toggle = saved.entries[1] as? ToggleRuleEntryDefinition
                ?: throw GameTestAssertException("Edited toggle should remain a toggle")
            if (toggle.target != "unknown_freeform_target") throw GameTestAssertException("Suggestion-backed target edit did not accept unknown freeform input")
        } finally {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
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
        if (ModSetsRulesConfig.configPath("visual") != "rules/visual") throw GameTestAssertException("Generated rule config path should preserve authored rule namespace")
        if (ModSetsRulesConfig.configPath("Client/Perf") != "rules/client/perf") throw GameTestAssertException("Rule config path should preserve safe path segments in authored rule namespace")
        if (ModSetsRulesConfig.configPath("Fancy Rule:Pack") != "rules/fancy_rule_pack") throw GameTestAssertException("Rule config path should sanitize unsafe path characters")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleConfigExposesDynamicDisplayMetadata(helper: GameTestHelper) {
        val config = GameModSetsRulesConfig("missing_rule")
        if (!config.hasTranslation()) throw GameTestAssertException("Generated rule config should advertise dynamic translation")
        if (config.translation(null).string != "missing_rule") throw GameTestAssertException("Generated rule config should use rule id fallback for display name")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleConfigReloadTracksEditModeAndRuleIds(helper: GameTestHelper) {
        val first = setOf("alpha")
        if (!settingdust.mod_sets.minecraft.ModSetsIngameConfig.shouldReloadRulesConfigsForTest(true, first, true, first, false)) {
            throw GameTestAssertException("Missing generated rule config cache should register generated configs")
        }
        if (!settingdust.mod_sets.minecraft.ModSetsIngameConfig.shouldReloadRulesConfigsForTest(null, null, false, first)) {
            throw GameTestAssertException("Initial rule config load should register generated configs")
        }
        if (settingdust.mod_sets.minecraft.ModSetsIngameConfig.shouldReloadRulesConfigsForTest(false, first, false, first)) {
            throw GameTestAssertException("Unchanged normal rule config load should not duplicate registrations")
        }
        if (!settingdust.mod_sets.minecraft.ModSetsIngameConfig.shouldReloadRulesConfigsForTest(false, first, true, first)) {
            throw GameTestAssertException("editMode change should refresh generated rule config registration")
        }
        if (!settingdust.mod_sets.minecraft.ModSetsIngameConfig.shouldReloadRulesConfigsForTest(true, first, true, setOf("alpha", "beta"))) {
            throw GameTestAssertException("Rule id changes should refresh generated rule config registration")
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleScanRefreshesCacheFromDiskAndSkipsInvalidFiles(helper: GameTestHelper) {
        val directory = Files.createTempDirectory("mod_sets_rules")
        try {
            RuleSetDefinition.writeJson(directory.resolve("alpha.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleSetJson())
                .getOrThrow { GameTestAssertException("Rule set fixture should parse") })
            Files.writeString(directory.resolve("broken.json"), "{")
            settingdust.mod_sets.minecraft.ModSetsIngameConfig.scanRulesForTest(directory)
            val first = settingdust.mod_sets.minecraft.ModSetsIngameConfig.rules()
            if (first.keys != setOf("alpha")) throw GameTestAssertException("Initial scan should load valid rule files only")

            Files.delete(directory.resolve("alpha.json"))
            RuleSetDefinition.writeJson(directory.resolve("beta.json"), RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, styledRuleSetJson())
                .getOrThrow { GameTestAssertException("Styled rule set fixture should parse") })
            settingdust.mod_sets.minecraft.ModSetsIngameConfig.scanRulesForTest(directory)
            val second = settingdust.mod_sets.minecraft.ModSetsIngameConfig.rules()
            if (second.keys != setOf("beta")) throw GameTestAssertException("Rescan should replace stale rule cache with latest disk files")
        } finally {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun commonConfigUpdateRefreshesRuleConfigCacheBeforeEntryCreation(helper: GameTestHelper) {
        settingdust.mod_sets.minecraft.ModSetsIngameConfig.setRulesConfigsCacheForTest(false, emptySet(), true)
        testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
        if (settingdust.mod_sets.minecraft.ModSetsIngameConfig.rulesConfigsEditModeForTest() != true) {
            throw GameTestAssertException("Common config update should refresh generated rule config cache before entry creation")
        }
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiGroupsOwnGeneratedChildren(helper: GameTestHelper) {
        val builder = RuleUiBuilder(creatorContext())
        builder.ruleSet(
            RuleUiScope.root("rule").child("sample"),
            "sample",
            net.minecraft.network.chat.Component.literal("Sample"),
            null,
            listOf(group("Nested", label("Child"))).map {
                RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, JsonObject().apply {
                    addProperty("text", "Wrapper")
                    add("entries", JsonArray().apply { add(it) })
                }).getOrThrow { GameTestAssertException("Failed to parse generated UI fixture") }.entries.single()
            }
        )
        val scopes = builder.build().map { it.scope }
        if ("rule.sample" !in scopes) throw GameTestAssertException("Rule group anchor is missing")
        if ("rule.sample.entry_0" !in scopes) throw GameTestAssertException("Nested group anchor is missing")
        if ("rule.sample.entry_0.entry_0" !in scopes) throw GameTestAssertException("Nested child did not render under group scope")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiRootEntriesDoNotDuplicateRuleGroup(helper: GameTestHelper) {
        val builder = RuleUiBuilder(creatorContext())
        builder.entries(
            RuleUiScope.root("rule"),
            listOf(group("Nested", label("Child"))).map {
                RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, JsonObject().apply {
                    addProperty("text", "Wrapper")
                    add("entries", JsonArray().apply { add(it) })
                }).getOrThrow { GameTestAssertException("Failed to parse generated UI fixture") }.entries.single()
            }
        )
        val scopes = builder.build().map { it.scope }
        if ("rule.sample" in scopes) throw GameTestAssertException("Rule title should not render as synthetic outer group")
        if ("rule.entry_0" !in scopes) throw GameTestAssertException("Nested group anchor should render directly under config root")
        if ("rule.entry_0.entry_0" !in scopes) throw GameTestAssertException("Nested child did not render under authored group")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiNestedChildrenInheritConfigGroupContext(helper: GameTestHelper) {
        val builder = RuleUiBuilder(creatorContext())
        builder.grouped(RuleUiScope.root("rule").child("group"), net.minecraft.network.chat.Component.literal("Group"), null, true) {
            builder.label(RuleUiScope.root("rule.group").child("child"), net.minecraft.network.chat.Component.literal("Child"), null)
        }
        val entries = builder.build()
        val child = entries.firstOrNull { it.scope == "rule.group.child" }
            ?: throw GameTestAssertException("Nested child did not render")
        val groups = child.javaClass.declaredFields.firstNotNullOfOrNull { field ->
            if (!List::class.java.isAssignableFrom(field.type)) return@firstNotNullOfOrNull null
            field.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            field.get(child) as? List<String>
        } ?: throw GameTestAssertException("Nested child group context was not available")
        if ("group" !in groups) throw GameTestAssertException("Nested child did not inherit ConfigGroup context")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun ruleUiReadOnlyDiagnosticsDoNotRenderTypeEditor(helper: GameTestHelper) {
        val builder = RuleUiBuilder(creatorContext())
        builder.editableEntries(RuleUiScope.root("entry"), listOf(LabelRuleEntryDefinition(
            net.minecraft.network.chat.Component.literal("Label"),
            net.minecraft.network.chat.Component.empty()
        )))
        val scopes = builder.build().map { it.scope }
        if (scopes.any { it.endsWith(".type") || it == "entry.type" }) throw GameTestAssertException("Unsupported type editor should not render")
        helper.succeed()
    }

    @GameTest(template = "empty")
    @JvmStatic
    fun identicalChoiceIsReadOnlyAndRepairable(helper: GameTestHelper) {
        val modSets = ModSetsIngameConfig.modSets() as MutableMap<String, ModSet>
        val originalSets = modSets.toMap()
        val disabledFile = LoaderAdapter.get().configDirectory.resolve("disabled_mods.json")
        fun disabledFileBytes() = if (Files.exists(disabledFile)) Files.readAllBytes(disabledFile) else null
        val originalFile = disabledFileBytes()
        if (ModSetsDisabledMods.disabledMods() == null) ModSetsDisabledMods.load()
        val disabled = ModSetsDisabledMods.disabledMods()
        val originalDisabled = disabled.toSet()
        val ruleDir = Files.createTempDirectory("overlapping_choice")
        val ruleFile = ruleDir.resolve("overlap.json")
        val originalConfig = CommonModSetsCommonConfig.instance
        val title = Component.literal("Choice")
        val empty = Component.empty()
        val choice = ChoiceRuleEntryDefinition(title, empty, listOf("left", "right"))
        val manager = BaseUpdateManager()
        val page = ModSetsRulesEntryCreator("overlap").apply {
            setEntryKey("rule")
            setUpdateManager(manager)
        }
        val entries = listOf(choice, ToggleRuleEntryDefinition(title, empty, "other"))
        fun playerRows(rules: List<RuleEntryDefinition> = entries) = RuleUiBuilder(creatorContext()).apply {
            playerRules = page
            entries(RuleUiScope.root("rule"), rules)
        }.build().also { page.pushState() }
        try {
            testCommonConfig(false).refreshRulesConfigsAfterClientUpdate()
            modSets["left"] = ModSet(title, empty, setOf("left_mod", "shared_mod"))
            modSets["right"] = ModSet(title, empty, setOf("right_mod"))
            modSets["other"] = ModSet(title, empty, setOf("other_mod"))
            disabled.clear()
            val staleChoice = playerRows().ruleField<CyclingRuleEntry>("rule.entry_0")
            if (staleChoice.get() != "left" || disabled.isNotEmpty()) {
                throw GameTestAssertException("Reading a choice must not disable its alternatives")
            }
            modSets["right"] = ModSet(title, empty, setOf("shared_mod", "left_mod"))
            disabled.add("unrelated_mod")
            val before = disabled.toSet()
            val beforeFile = disabledFileBytes()
            val rows = playerRows()
            val diagnostic = rows.ruleField<LabelRuleEntry>("rule.entry_0").get()
            if ("shared_mod" !in diagnostic) throw GameTestAssertException("Missing shared mod ID: $diagnostic")
            staleChoice.get()
            staleChoice.setAndUpdate("right")
            if (disabled != before || !disabledFileBytes().contentEquals(beforeFile)) {
                throw GameTestAssertException("Rendering, reading or clicking a conflicting choice changed disabled mods")
            }
            val toggle = rows.ruleField<BooleanRuleEntry>("rule.entry_1")
            toggle.setAndUpdate(false)
            check(manager.changeCount() == 1 && manager.getUpdate("rule") === page)
            check(manager.hasChangeHistory() && Action.RESTART in page.changeActions())
            check(disabled == before && disabledFileBytes().contentEquals(beforeFile))
            manager.revertLast()
            check(toggle.get() && !manager.hasChanges() && page.changeActions().isEmpty())
            toggle.setAndUpdate(false)
            page.saveChanges()
            manager.flush()
            page.pushState()
            check(disabled == before + "other_mod" && !toggle.peekState())
            testCommonConfig(true).refreshRulesConfigsAfterClientUpdate()
            RuleSetDefinition.writeJson(ruleFile, RuleSetDefinition(title, empty, entries))
            ModSetsIngameConfig.scanRulesForTest(ruleDir)
            val session = ModSetsIngameConfig.editRule("overlap") ?: throw GameTestAssertException("Missing rule edit session")
            val editor = RuleUiBuilder(creatorContext(), session)
            editor.editableEntries(RuleUiScope.root("rule"), entries)
            val editRows = editor.build()
            val targetList = editRows.ruleField<TargetListRuleEntry>("rule.entry_0.targets")
            modSets["fixed"] = ModSet(title, empty, setOf("right_mod"))
            targetList.setAndUpdate(listOf(targetList.get().first(), "fixed"))
            val repaired = playerRows(RuleSetDefinition.readJson(ruleFile).entries).ruleField<CyclingRuleEntry>("rule.entry_0")
            repaired.setAndUpdate("fixed")
            check(manager.changeCount() == 1 && disabled == before + "other_mod")
            manager.revert()
            check(!manager.hasChanges() && repaired.get() == "left")
            repaired.setAndUpdate("fixed")
            page.saveChanges()
            if (repaired.get() != "fixed" || disabled != setOf("left_mod", "shared_mod", "other_mod", "unrelated_mod")) {
                throw GameTestAssertException("Disjoint selection should enable the selected set and disable only alternatives")
            }
            checkCrossPageChanges(disabled)
            checkModSetGroup(disabled, modSets, title, empty, ::disabledFileBytes)
        } finally {
            modSets.clear()
            modSets.putAll(originalSets)
            disabled.clear()
            disabled.addAll(originalDisabled)
            if (originalFile == null) Files.deleteIfExists(disabledFile) else Files.write(disabledFile, originalFile)
            Files.deleteIfExists(ruleFile)
            Files.deleteIfExists(ruleDir)
            originalConfig.refreshRulesConfigsAfterClientUpdate()
        }
        helper.succeed()
    }

    private fun checkModSetGroup(
        disabled: MutableSet<String>,
        modSets: MutableMap<String, ModSet>,
        title: Component,
        empty: Component,
        disabledFileBytes: () -> ByteArray?
    ) {
        modSets["left"] = ModSet(title, empty, setOf("left_mod", "shared_mod"))
        modSets["right"] = ModSet(title, empty, setOf("shared_mod", "right_mod"))
        disabled.clear()
        disabled.addAll(setOf("left_mod", "shared_mod", "right_mod", "unrelated_mod"))
        val manager = BaseUpdateManager()
        val page = ModSetsRulesEntryCreator("group").apply {
            setEntryKey("group")
            setUpdateManager(manager)
        }
        val definition = ModSetGroupRuleEntryDefinition(
            title, empty, listOf("left", "right", "left", "right_mod"), false, true
        )
        val builder = RuleUiBuilder(creatorContext()).apply {
            playerRules = page
            entries(RuleUiScope.root("rule"), listOf(definition))
        }
        builder.build()
        page.pushState()
        val rows = page.fields.filterIsInstance<GroupBooleanRuleEntry>().associateBy { it.ruleTargets.single() }
        check(page.fields.size == rows.size)
        check(rows.keys == setOf("left", "right", "left_mod", "shared_mod", "right_mod"))
        val left = rows.getValue("left")
        val right = rows.getValue("right")
        val shared = rows.getValue("shared_mod")
        val rightMod = rows.getValue("right_mod")
        val beforeFile = disabledFileBytes()
        left.setAndUpdate(true)
        right.setAndUpdate(false)
        check(manager.changeCount() == 2 && Action.RESTART in page.changeActions())
        manager.revert()
        check(!manager.hasChanges() && rows.values.none { it.get() })
        manager.flush()
        left.setAndUpdate(true)
        check(left.get() && right.get() && rows.getValue("left_mod").get() && shared.get())
        right.setAndUpdate(false)
        check(left.get() && !right.get() && !shared.get() && !rows.getValue("right_mod").get())
        rightMod.setAndUpdate(true)
        check(right.get() && rightMod.get())
        manager.revertLast()
        check(!right.get() && !rightMod.get() && left.get())
        check(disabled == setOf("left_mod", "shared_mod", "right_mod", "unrelated_mod"))
        check(disabledFileBytes().contentEquals(beforeFile))
        page.saveChanges()
        manager.flush()
        page.pushState()
        check(disabled == setOf("shared_mod", "right_mod", "unrelated_mod"))
        shared.setAndUpdate(true)
        check(left.get() && right.get() && shared.get())
        page.saveChanges()
        manager.flush()
        page.pushState()
        check(disabled == setOf("right_mod", "unrelated_mod"))
        left.setAndUpdate(false)
        shared.setAndUpdate(true)
        check(left.get() && right.get() && !rows.getValue("left_mod").get())
        page.saveChanges()
        manager.flush()
        page.pushState()
        check(disabled == setOf("left_mod", "right_mod", "unrelated_mod"))
    }

    private fun checkCrossPageChanges(disabled: MutableSet<String>) {
        val changes = PendingRuleChanges()
        val targets = listOf("left", "fixed", "other")
        fun tab(id: String): Triple<ModSetsRulesEntryCreator, BaseUpdateManager, CyclingRuleEntry> {
            val page = ModSetsRulesEntryCreator(id)
            val manager = BaseUpdateManager()
            val row = CyclingRuleEntry(targets, Component.literal(id), null)
            page.setEntryKey(id)
            page.setUpdateManager(manager)
            changes.attach(page)
            page.bind("$id.choice", row)
            page.pushState()
            return Triple(page, manager, row)
        }
        disabled.clear()
        disabled.addAll(setOf("right_mod", "other_mod", "unrelated_mod"))
        val initial = disabled.toSet()
        val (a, managerA, first) = tab("a")
        val (b, managerB, second) = tab("b")
        second.setAndUpdate("fixed")
        first.setAndUpdate("other")
        managerA.revertLast()
        check(disabled == initial && !managerA.hasChanges())
        b.saveChanges()
        managerB.flush()
        b.pushState()
        check(first.get() == "fixed" && !first.peekState())
        first.setAndUpdate("other")
        second.setAndUpdate("left")
        b.saveChanges()
        managerB.flush()
        b.pushState()
        check(disabled == initial && first.get() == "left" && !managerA.hasChanges())
        first.setAndUpdate("fixed")
        second.setAndUpdate("other")
        a.saveChanges()
        managerA.flush()
        a.pushState()
        check(second.get() == "other" && managerB.hasChanges())
        managerB.revert()
        check(second.get() == "fixed" && !managerB.hasChanges())
        second.setAndUpdate("left")
        first.setAndUpdate("other")
        val (replacement, nextManager, migrated) = tab("b")
        changes.transfer(b, replacement)
        check(migrated.get() == "left" && nextManager.hasChanges())
        changes.saveAll()
        a.saveChanges()
        replacement.saveChanges()
        check(disabled == setOf("left_mod", "shared_mod", "right_mod", "unrelated_mod"))
    }

    private inline fun <reified T> List<EntryCreator.Creator>.ruleField(scope: String): T {
        val factory = single { it.scope == scope }.entry
        return factory.capturedField<T>()
            ?: factory.capturedField<EntryCreator.Creator>()?.entry?.capturedField<T>()
            ?: throw GameTestAssertException("Expected ${T::class.java.simpleName} at $scope")
    }

    private inline fun <reified T> Any.capturedField(): T? {
        return javaClass.declaredFields.firstNotNullOfOrNull { field ->
            field.isAccessible = true
            field.get(this) as? T
        }
    }

    private fun creatorContext() = EntryCreator.CreatorContext(
        "rule",
        LinkedList(),
        false,
        Translatable.createResult(net.minecraft.network.chat.Component.empty(), null),
        emptyList(),
        emptySet(),
        creatorContextMisc(),
    )

    private fun creatorContextMisc(): CreatorContextMisc = CreatorContextMisc::class.java.getDeclaredConstructor().apply { isAccessible = true }.newInstance()

    private fun List<EntryCreator.Creator>.firstEditableString(scope: String) = ruleField<EditableStringRuleEntry>(scope)

    private fun List<EntryCreator.Creator>.firstComponentPopup(scope: String) = ruleField<ComponentPopupRuleEntry>(scope)

    private fun testCommonConfig(editMode: Boolean) = object : CommonModSetsCommonConfig {
        override var badgeInModMenu = TickBoxBoolean(true)
        override var developerMode = TickBoxBoolean(true)
        override var editMode = TickBoxBoolean(editMode)
        override var showInternalIds = TickBoxBoolean(true)
        override var showMissingTargets = TickBoxBoolean(true)
        override fun save() {}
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

    private fun styledRuleSetJson() = JsonObject().apply {
        add("text", JsonObject().apply {
            addProperty("translate", "mod_sets.test.title")
            addProperty("color", "gold")
        })
        addProperty("description", "Description")
        add("entries", JsonArray().apply { add(label("Heading")) })
    }


    private fun componentEntryRuleSetJson() = JsonObject().apply {
        addProperty("text", "Rules")
        add("entries", JsonArray().apply {
            add(JsonObject().apply {
                addProperty("type", "label")
                add("text", JsonObject().apply {
                    addProperty("translate", "mod_sets.original.title")
                    addProperty("color", "gold")
                })
                add("description", JsonObject().apply {
                    addProperty("text", "Original description")
                    addProperty("italic", false)
                })
            })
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
