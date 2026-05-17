package settingdust.mod_sets.minecraft
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField.Companion.descriptionProvider
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField.Companion.translationProvider
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.network.chat.Component
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.minecraft.util.ExtraCollectors
import java.util.LinkedList
class RuleUiBuilder(private val context: EntryCreator.CreatorContext) {
    private val result = mutableListOf<EntryCreator.Creator>()
    fun build(): List<EntryCreator.Creator> = result
    fun commonGroup(scope: RuleUiScope) {
        if (!ModSetsCommonConfig.developerMode) return
        group(scope, Component.literal("Common"), Component.literal("ModSets developer settings"), false)
        commonBoolean(scope.child("developerMode"), "developerMode", Component.literal("Developer Mode"), Component.literal("Shows ModSets developer settings. If disabled, re-enable it from the common config file."))
        commonBoolean(scope.child("editMode"), "editMode", Component.literal("Edit Mode"), Component.literal("Shows rule diagnostics and editing affordances in rule groups."))
        commonBoolean(scope.child("badgeInModMenu"), "badgeInModMenu", Component.literal("Badge in Mod Menu"), Component.literal("Shows mod set badges in Mod Menu when supported."))
        commonBoolean(scope.child("showInternalIds"), "showInternalIds", Component.literal("Show Internal Ids"), Component.literal("Shows target ids in edit mode."))
        commonBoolean(scope.child("showMissingTargets"), "showMissingTargets", Component.literal("Show Missing Targets"), Component.literal("Shows missing target diagnostics in edit mode."))
        commonBoolean(scope.child("backupRulesBeforeSave"), "backupRulesBeforeSave", Component.literal("Backup Rules Before Save"), Component.literal("Creates backups before rule editor saves rule files."))
    }
    fun ruleSet(scope: RuleUiScope, id: String, text: Component, description: Component?, entries: List<RuleEntryDefinition>) {
        group(scope, text, description, false)
        if (isEditMode()) label(scope.child("file"), Component.literal("Rule file: $id.json"), Component.literal("This group is generated from a rule definition file."))
        entries(scope, entries)
    }
    fun entries(parentScope: RuleUiScope, entries: List<RuleEntryDefinition>) =
        entries.forEachIndexed { index, entry -> entry.render(this, parentScope.child("entry_$index")) }
    fun label(scope: RuleUiScope, text: Component, description: Component?) =
        entry(scope, LabelRuleEntry(text, description), text, description)
    fun toggle(scope: RuleUiScope, target: String, text: Component, description: Component?) {
        entry(scope, BooleanRuleEntry(target, text, description), text, description)
        editTarget(scope, target)
    }
    fun choice(scope: RuleUiScope, targets: List<String>, text: Component, description: Component?) {
        entry(scope, CyclingRuleEntry(targets, text, description), text, description)
        editTargets(scope, targets)
    }
    fun modSetGroup(scope: RuleUiScope, text: Component, description: Component?, targets: List<String>, collapsed: Boolean, showMods: Boolean) {
        group(scope, text, description, collapsed)
        targets.forEach { modSetGroupTarget(scope, it, showMods) }
        editTargets(scope, targets)
    }
    fun group(scope: RuleUiScope, text: Component, description: Component?, collapsed: Boolean) =
        entry(scope, ConfigGroup(scope.segment, collapsed), text, description)
    private fun commonBoolean(scope: RuleUiScope, field: String, text: Component, description: Component?) =
        entry(scope, CommonBooleanEntry(field, text, description), text, description)
    private fun modSetGroupTarget(scope: RuleUiScope, target: String, showMods: Boolean) {
        modSetToggle(scope, target)
        if (showMods) ModSetsIngameConfig.modSets()[target]?.mods?.filter { it != target }?.forEach { modSetToggle(scope, it) }
    }
    private fun modSetToggle(scope: RuleUiScope, target: String) {
        val modSet = ModSetsIngameConfig.modSets()[target] ?: return
        entry(scope.child(target), BooleanRuleEntry(target, modSet.text, modSet.description), modSet.text, modSet.description)
    }
    private fun editTarget(scope: RuleUiScope, target: String) {
        if (isEditMode() && ModSetsCommonConfig.showInternalIds) label(scope.child("target"), Component.literal("Target: $target"), missingTargetDescription(target))
    }
    private fun editTargets(scope: RuleUiScope, targets: List<String>) {
        if (!isEditMode() || !ModSetsCommonConfig.showInternalIds) return
        label(scope.child("targets"), Component.literal("Targets: ${targets.joinToString() }"), Component.empty())
        if (ModSetsCommonConfig.showMissingTargets) targets.filter { it !in ModSetsIngameConfig.modSets() }.forEach { label(scope.child("missing").child(it), Component.literal("Missing target: $it"), Component.literal("No mod set with this id is loaded.")) }
    }
    private fun entry(scope: RuleUiScope, entry: EntryCreator, text: Component, description: Component?) =
        entry.createEntry(withText(scope, text, description)).forEach(result::add)
    private fun missingTargetDescription(target: String): Component? =
        if (ModSetsCommonConfig.showMissingTargets && target !in ModSetsIngameConfig.modSets()) Component.literal("No mod set with this id is loaded.") else null
    private fun isEditMode() = ModSetsCommonConfig.editMode
    private fun withText(scope: RuleUiScope, name: Component, description: Component?) = EntryCreator.CreatorContext(
        scope.value,
        LinkedList(context.groups),
        context.client,
        Translatable.createResult(name, description),
        emptyList(),
        emptySet(),
        context.misc,
    )
    private class LabelRuleEntry(text: Component, description: Component?) : ValidatedString(text.string) {
        init { applyText(text, description) }
        override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget = CustomButtonWidget.builder(Component.empty()) {}.width(110).active(false).build()
    }
    private class CommonBooleanEntry(private val field: String, text: Component, description: Component?) : ValidatedBoolean(getCommon(field)) {
        init { applyText(text, description) }
        override fun get(): Boolean = getCommon(field)
        override fun setAndUpdate(input: Boolean) { setCommon(field, input); ModSetsCommonConfig.save() }
    }
    private class BooleanRuleEntry(private val id: String, text: Component, description: Component?) : ValidatedBoolean(isEnabled(id)) {
        init { applyText(text, description) }
        override fun get(): Boolean = isEnabled(id)
        override fun setAndUpdate(input: Boolean) { setEnabled(id, input); ModSetsDisabledMods.save() }
    }
    private class CyclingRuleEntry(private val targets: List<String>, text: Component, description: Component?) : ValidatedChoice<String>(getSelected(targets), targets, ValidatedString(), { value, _ -> Component.literal(value) }, { _, _ -> Component.empty() }, WidgetType.CYCLING) {
        init { applyText(text, description) }
        override fun get(): String = getSelected(targets)
        override fun setAndUpdate(input: String) { if (input in targets) { setEnabled(input, true); targets.filter { it != input }.forEach { setEnabled(it, false) }; ModSetsDisabledMods.save() } }
    }
    companion object {
        private fun getCommon(field: String): Boolean = when (field) {
            "developerMode" -> ModSetsCommonConfig.developerMode
            "editMode" -> ModSetsCommonConfig.editMode
            "showInternalIds" -> ModSetsCommonConfig.showInternalIds
            "showMissingTargets" -> ModSetsCommonConfig.showMissingTargets
            "backupRulesBeforeSave" -> ModSetsCommonConfig.backupRulesBeforeSave
            "badgeInModMenu" -> ModSetsCommonConfig.badgeInModMenu
            else -> throw IllegalArgumentException("Unknown common boolean field $field")
        }
        private fun setCommon(field: String, value: Boolean) = when (field) {
            "developerMode" -> ModSetsCommonConfig.developerMode = value
            "editMode" -> ModSetsCommonConfig.editMode = value
            "showInternalIds" -> ModSetsCommonConfig.showInternalIds = value
            "showMissingTargets" -> ModSetsCommonConfig.showMissingTargets = value
            "backupRulesBeforeSave" -> ModSetsCommonConfig.backupRulesBeforeSave = value
            "badgeInModMenu" -> ModSetsCommonConfig.badgeInModMenu = value
            else -> throw IllegalArgumentException("Unknown common boolean field $field")
        }
        private fun <T, F : ValidatedField<T>> F.applyText(text: Component, description: Component?): F = apply {
            translationProvider { _, _ -> text.copy() }
            descriptionProvider { _, _ -> description?.copy() ?: Component.empty() }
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
class RuleUiScope private constructor(val value: String, val segment: String) {
    fun child(segment: String): RuleUiScope = RuleUiScope("$value.${sanitize(segment)}", sanitize(segment))
    companion object {
        fun root(value: String): RuleUiScope = RuleUiScope(value, "")
        private fun sanitize(value: String) = value.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
    }
}
