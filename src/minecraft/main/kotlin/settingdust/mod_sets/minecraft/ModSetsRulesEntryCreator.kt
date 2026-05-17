package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.data.rule.ChoiceRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.GroupRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.LabelRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.ModSetGroupRuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.ToggleRuleEntryDefinition
import settingdust.mod_sets.minecraft.util.ExtraCollectors
import java.util.LinkedList

class ModSetsRulesEntryCreator : EntryCreator, EntryTransient {
    override fun createEntry(context: EntryCreator.CreatorContext): List<EntryCreator.Creator> {
        val result = mutableListOf<EntryCreator.Creator>()
        val common = ModSetsCommonConfig.data()
        if (common.developerMode()) {
            val scope = context.scope + ".common"
            addGroup(result, context, scope, Component.literal("Common"), Component.literal("ModSets developer settings"), false)
            addCommonBoolean(result, context, scope, "developerMode", Component.literal("Developer Mode"), Component.literal("Shows ModSets developer settings. If disabled, re-enable it from the common config file."))
            addCommonBoolean(result, context, scope, "editMode", Component.literal("Edit Mode"), Component.literal("Shows rule diagnostics and editing affordances in rule groups."))
            addCommonBoolean(result, context, scope, "badgeInModMenu", Component.literal("Badge in Mod Menu"), Component.literal("Shows mod set badges in Mod Menu when supported."))
            addCommonBoolean(result, context, scope, "showInternalIds", Component.literal("Show Internal Ids"), Component.literal("Shows target ids in edit mode."))
            addCommonBoolean(result, context, scope, "showMissingTargets", Component.literal("Show Missing Targets"), Component.literal("Shows missing target diagnostics in edit mode."))
            addCommonBoolean(result, context, scope, "backupRulesBeforeSave", Component.literal("Backup Rules Before Save"), Component.literal("Creates backups before rule editor saves rule files."))
        }
        ModSetsIngameConfig.rules().forEach { (id, ruleSet) ->
            val scope = context.scope + "." + sanitize(id)
            addGroup(result, context, scope, ruleSet.text, ruleSet.description, false)
            if (isEditMode()) addLabel(result, context, "$scope.file", Component.literal("Rule file: $id.json"), Component.literal("This group is generated from a rule definition file."))
            addEntries(result, context, scope, ruleSet.entries)
        }
        return result
    }

    private fun addCommonBoolean(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, parentScope: String, field: String, text: Component, description: Component?) =
        addEntry(result, context, "$parentScope.$field", CommonBooleanEntry(field, text, description), text, description)

    private fun addGroup(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, name: Component, description: Component?, collapsed: Boolean) =
        addEntry(result, context, scope, ConfigGroup(sanitize(scope.substringAfterLast('.')), collapsed), name, description)

    private fun addEntries(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, parentScope: String, entries: List<RuleEntryDefinition>) =
        entries.forEachIndexed { index, entry -> addEntry(result, context, "$parentScope.entry_$index", entry) }

    private fun addEntry(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, entry: RuleEntryDefinition) {
        when (entry) {
            is LabelRuleEntryDefinition -> addLabel(result, context, scope, entry.text, entry.description)
            is ToggleRuleEntryDefinition -> { addEntry(result, context, scope, BooleanRuleEntry(entry.target, entry.text, entry.description), entry.text, entry.description); addEditTarget(result, context, scope, entry.target) }
            is ChoiceRuleEntryDefinition -> { addEntry(result, context, scope, CyclingRuleEntry(entry.targets, entry.text, entry.description), entry.text, entry.description); addEditTargets(result, context, scope, entry.targets) }
            is ModSetGroupRuleEntryDefinition -> { addGroup(result, context, scope, entry.text, entry.description, entry.collapsed); entry.targets.forEach { addModSetGroupTarget(result, context, scope, it, entry.showMods) }; addEditTargets(result, context, scope, entry.targets) }
            is GroupRuleEntryDefinition -> { addGroup(result, context, scope, entry.text, entry.description, entry.collapsed); addEntries(result, context, scope, entry.entries) }
            else -> ModSets.LOGGER.warn("Unsupported rule entry {}", entry.javaClass.name)
        }
    }

    private fun addModSetGroupTarget(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, target: String, showMods: Boolean) {
        addModSetToggle(result, context, scope, target)
        if (showMods) ModSetsIngameConfig.modSets()[target]?.mods?.filter { it != target }?.forEach { addModSetToggle(result, context, scope, it) }
    }

    private fun addModSetToggle(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, target: String) {
        val modSet = ModSetsIngameConfig.modSets()[target] ?: return
        addEntry(result, context, "$scope.${sanitize(target)}", BooleanRuleEntry(target, modSet.text, modSet.description), modSet.text, modSet.description)
    }

    private fun addEditTarget(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, target: String) {
        if (isEditMode() && ModSetsCommonConfig.data().showInternalIds()) addLabel(result, context, "$scope.target", Component.literal("Target: $target"), missingTargetDescription(target))
    }

    private fun addEditTargets(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, targets: List<String>) {
        if (!isEditMode() || !ModSetsCommonConfig.data().showInternalIds()) return
        addLabel(result, context, "$scope.targets", Component.literal("Targets: ${targets.joinToString() }"), Component.empty())
        if (ModSetsCommonConfig.data().showMissingTargets()) targets.filter { it !in ModSetsIngameConfig.modSets() }.forEach { addLabel(result, context, "$scope.missing.${sanitize(it)}", Component.literal("Missing target: $it"), Component.literal("No mod set with this id is loaded.")) }
    }

    private fun addLabel(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, text: Component, description: Component?) =
        addEntry(result, context, scope, LabelRuleEntry(text, description), text, description)

    private fun addEntry(result: MutableList<EntryCreator.Creator>, context: EntryCreator.CreatorContext, scope: String, entry: EntryCreator, text: Component, description: Component?) =
        entry.createEntry(withText(context, scope, text, description)).forEach(result::add)

    private fun missingTargetDescription(target: String): Component? =
        if (ModSetsCommonConfig.data().showMissingTargets() && target !in ModSetsIngameConfig.modSets()) Component.literal("No mod set with this id is loaded.") else null

    private fun isEditMode() = ModSetsCommonConfig.data().editMode()

    private fun withText(context: EntryCreator.CreatorContext, scope: String, name: Component, description: Component?) = EntryCreator.CreatorContext(
        scope,
        LinkedList(context.groups),
        context.client,
        Translatable.createResult(name, description),
        emptyList(),
        emptySet(),
        context.misc,
    )

    private fun sanitize(value: String) = value.replace(Regex("[^A-Za-z0-9_\\-]"), "_")

    private class LabelRuleEntry(private val text: Component, private val description: Component?) : ValidatedString(text.string) {
        override fun provideTranslation(fallback: String?): MutableComponent = text.copy()
        override fun provideDescription(fallback: String?): MutableComponent = description?.copy() ?: Component.empty()
        override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget = CustomButtonWidget.builder(Component.empty()) {}.width(110).active(false).build()
    }

    private class CommonBooleanEntry(private val field: String, private val text: Component, private val description: Component?) : ValidatedBoolean(getCommon(field)) {
        override fun get(): Boolean = getCommon(field)
        override fun setAndUpdate(input: Boolean) { setCommon(field, input); ModSetsCommonConfig.data().save() }
        override fun provideTranslation(fallback: String?): MutableComponent = text.copy()
        override fun provideDescription(fallback: String?): MutableComponent = description?.copy() ?: Component.empty()
    }

    private class BooleanRuleEntry(private val id: String, private val text: Component, private val description: Component?) : ValidatedBoolean(isEnabled(id)) {
        override fun get(): Boolean = isEnabled(id)
        override fun setAndUpdate(input: Boolean) { setEnabled(id, input); ModSetsDisabledMods.save() }
        override fun provideTranslation(fallback: String?): MutableComponent = text.copy()
        override fun provideDescription(fallback: String?): MutableComponent = description?.copy() ?: Component.empty()
    }

    private class CyclingRuleEntry(private val targets: List<String>, private val text: Component, private val description: Component?) : ValidatedChoice<String>(getSelected(targets), targets, ValidatedString(), { value, _ -> Component.literal(value) }, { _, _ -> Component.empty() }, WidgetType.CYCLING) {
        override fun get(): String = getSelected(targets)
        override fun setAndUpdate(input: String) { if (input in targets) { setEnabled(input, true); targets.filter { it != input }.forEach { setEnabled(it, false) }; ModSetsDisabledMods.save() } }
        override fun provideTranslation(fallback: String?): MutableComponent = text.copy()
        override fun provideDescription(fallback: String?): MutableComponent = description?.copy() ?: Component.empty()
    }

    companion object {
        private fun getCommon(field: String): Boolean = when (field) {
            "developerMode" -> ModSetsCommonConfig.data().developerMode()
            "editMode" -> ModSetsCommonConfig.data().editMode()
            "showInternalIds" -> ModSetsCommonConfig.data().showInternalIds()
            "showMissingTargets" -> ModSetsCommonConfig.data().showMissingTargets()
            "backupRulesBeforeSave" -> ModSetsCommonConfig.data().backupRulesBeforeSave()
            "badgeInModMenu" -> ModSetsCommonConfig.data().badgeInModMenu()
            else -> throw IllegalArgumentException("Unknown common boolean field $field")
        }

        private fun setCommon(field: String, value: Boolean) = when (field) {
            "developerMode" -> ModSetsCommonConfig.data().developerMode(value)
            "editMode" -> ModSetsCommonConfig.data().editMode(value)
            "showInternalIds" -> ModSetsCommonConfig.data().showInternalIds(value)
            "showMissingTargets" -> ModSetsCommonConfig.data().showMissingTargets(value)
            "backupRulesBeforeSave" -> ModSetsCommonConfig.data().backupRulesBeforeSave(value)
            "badgeInModMenu" -> ModSetsCommonConfig.data().badgeInModMenu(value)
            else -> throw IllegalArgumentException("Unknown common boolean field $field")
        }

        private fun isEnabled(id: String): Boolean = ModSetsIngameConfig.modSets()[id]?.mods?.any { it !in ModSetsDisabledMods.disabledMods() } ?: false
        private fun setEnabled(id: String, enabled: Boolean) { ModSetsIngameConfig.modSets()[id]?.mods?.let { if (enabled) ModSetsDisabledMods.disabledMods().removeAll(it) else ModSetsDisabledMods.disabledMods().addAll(it) } }
        private fun getSelected(targets: List<String>): String {
            val enabledTargets = targets.filter(::isEnabled)
            if (enabledTargets.size > 1) enabledTargets.drop(1).forEach { setEnabled(it, false) }
            val firstNonEmptyTarget = targets.firstOrNull { !ModSetsIngameConfig.modSets()[it]?.mods.isNullOrEmpty() }
            val enabledTarget = enabledTargets.filter { ModSetsIngameConfig.modSets()[it]?.isDisabled() == false }.stream().collect(ExtraCollectors.singleOrNull())
            val selected = enabledTarget ?: firstNonEmptyTarget ?: targets.first()
            setEnabled(selected, true)
            return selected
        }
    }
}