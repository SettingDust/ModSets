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
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import java.util.*

class RuleUiBuilder(private val context: EntryCreator.CreatorContext) {
    private val result = mutableListOf<EntryCreator.Creator>()
    private val groups = LinkedList(context.groups)
    fun build(): List<EntryCreator.Creator> = result

    fun ruleSet(
        scope: RuleUiScope,
        id: String,
        text: Component,
        description: Component?,
        entries: List<RuleEntryDefinition>
    ) {
        group(scope, text, description, false)
        inGroup(scope.segment) {
            if (isEditMode()) diagnostic(scope.child("file"), "Rule file", id, Component.literal("This group is generated from a rule definition file."))
            entries(scope, entries)
        }
    }

    fun entries(parentScope: RuleUiScope, entries: List<RuleEntryDefinition>) =
        entries.forEachIndexed { index, entry -> entry.render(this, parentScope.child("entry_$index")) }

    fun label(scope: RuleUiScope, text: Component, description: Component?) =
        entry(scope, LabelRuleEntry(text, description), text, description)

    fun editEntryType(scope: RuleUiScope, entry: RuleEntryDefinition) {
    }

    fun editText(scope: RuleUiScope, text: Component, description: Component) {
        if (!isEditMode()) return
        editString(scope.child("text"), "Text", text.string, Component.empty())
        editString(scope.child("description"), "Description", description.string, Component.empty())
    }

    fun editBoolean(scope: RuleUiScope, name: String, value: Boolean, description: Component?) {
        if (isEditMode()) entry(scope, StaticBooleanRuleEntry(value, Component.literal(name), description), Component.literal(name), description)
    }

    fun editString(scope: RuleUiScope, name: String, value: String, description: Component?) {
        if (isEditMode()) diagnostic(scope, name, value, description)
    }

    fun editStringList(scope: RuleUiScope, name: String, values: List<String>, description: Component?) {
        if (!isEditMode()) return
        group(scope, Component.literal(name), description, true)
        inGroup(scope.segment) {
            values.forEachIndexed { index, value ->
                editString(scope.child(index.toString()), "${name.dropLastWhile { it == 's' }} ${index + 1}", value, description)
            }
        }
    }

    fun toggle(scope: RuleUiScope, target: String, text: Component, description: Component?) {
        entry(scope, BooleanRuleEntry(target, text, description), text, description)
        editTarget(scope, target)
    }

    fun choice(scope: RuleUiScope, targets: List<String>, text: Component, description: Component?) {
        entry(scope, CyclingRuleEntry(targets, text, description), text, description)
        editTargets(scope, targets)
    }

    fun modSetGroup(
        scope: RuleUiScope,
        text: Component,
        description: Component?,
        targets: List<String>,
        collapsed: Boolean,
        showMods: Boolean
    ) {
        group(scope, text, description, collapsed)
        inGroup(scope.segment) {
            targets.forEach { modSetGroupTarget(scope, it, showMods) }
            editTargets(scope, targets)
        }
    }

    fun group(scope: RuleUiScope, text: Component, description: Component?, collapsed: Boolean) =
        entry(scope, ConfigGroup(scope.segment, collapsed), text, description)

    fun grouped(scope: RuleUiScope, text: Component, description: Component?, collapsed: Boolean, children: () -> Unit) {
        group(scope, text, description, collapsed)
        inGroup(scope.segment, children)
    }

    fun diagnostic(scope: RuleUiScope, name: String, value: String, description: Component?) {
        if (isEditMode()) entry(scope, LabelRuleEntry(Component.literal(value), description), Component.literal(name), description)
    }

    private fun modSetGroupTarget(scope: RuleUiScope, target: String, showMods: Boolean) {
        modSetToggle(scope, target)
        if (showMods) ModSetsIngameConfig.modSets()[target]?.mods?.filter { it != target }
            ?.forEach { modSetToggle(scope, it) }
    }

    private fun modSetToggle(scope: RuleUiScope, target: String) {
        val modSet = ModSetsIngameConfig.modSets()[target] ?: return
        entry(
            scope.child(target),
            BooleanRuleEntry(target, modSet.text, modSet.description),
            modSet.text,
            modSet.description
        )
    }

    private fun editTarget(scope: RuleUiScope, target: String) {
        if (isEditMode() && ModSetsCommonConfig.instance.showInternalIds) editString(
            scope.child("target"),
            "Target",
            target,
            missingTargetDescription(target)
        )
    }

    private fun editTargets(scope: RuleUiScope, targets: List<String>) {
        if (!isEditMode() || !ModSetsCommonConfig.instance.showInternalIds) return
        editStringList(scope.child("targets"), "Targets", targets, Component.empty())
        if (ModSetsCommonConfig.instance.showMissingTargets) targets.filter { it !in ModSetsIngameConfig.modSets() }
            .forEach {
                label(
                    scope.child("missing").child(it),
                    Component.literal("Missing target: $it"),
                    Component.literal("No mod set with this id is loaded.")
                )
            }
    }

    private fun entry(scope: RuleUiScope, entry: EntryCreator, text: Component, description: Component?) =
        entry.createEntry(withText(scope, text, description)).forEach(result::add)

    private fun inGroup(group: String, children: () -> Unit) {
        groups.add(group)
        try {
            children()
        } finally {
            groups.removeLast()
        }
    }

    private fun missingTargetDescription(target: String): Component? =
        if (ModSetsCommonConfig.instance.showMissingTargets && target !in ModSetsIngameConfig.modSets()) Component.literal(
            "No mod set with this id is loaded."
        ) else null

    private fun isEditMode() = ModSetsCommonConfig.instance.editMode
    private fun withText(scope: RuleUiScope, name: Component, description: Component?) = EntryCreator.CreatorContext(
        scope.value,
        LinkedList(groups),
        context.client,
        Translatable.createResult(name, description),
        emptyList(),
        emptySet(),
        context.misc,
    )

    private class LabelRuleEntry(text: Component, description: Component?) : ValidatedString(text.string) {
        init {
            applyText(text, description)
        }

        override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget =
            CustomButtonWidget.builder(Component.empty()) {}.width(110).active(false).build()
    }

    private class StaticBooleanRuleEntry(value: Boolean, text: Component, description: Component?) : ValidatedBoolean(value) {
        init {
            applyText(text, description)
        }

        override fun widgetEntry(choicePredicate: ChoiceValidator<Boolean>): AbstractWidget =
            super.widgetEntry(choicePredicate).apply { active = false }
    }

    private class BooleanRuleEntry(private val id: String, text: Component, description: Component?) :
        ValidatedBoolean(RuleUiState.targetEnabled(id)) {
        init {
            applyText(text, description)
        }

        override fun get(): Boolean = RuleUiState.targetEnabled(id)
        override fun setAndUpdate(input: Boolean) {
            RuleUiState.targetEnabled(id, input)
        }
    }

    private class CyclingRuleEntry(private val targets: List<String>, text: Component, description: Component?) :
        ValidatedChoice<String>(
            RuleUiState.selectedTarget(targets),
            targets,
            ValidatedString(),
            { value, _ -> Component.literal(value) },
            { _, _ -> Component.empty() },
            ValidatedChoice.WidgetType.CYCLING
        ) {
        init {
            applyText(text, description)
        }

        override fun get(): String = RuleUiState.selectedTarget(targets)
        override fun setAndUpdate(input: String) {
            RuleUiState.selectedTarget(targets, input)
        }
    }

    companion object {
        private fun <T, F : ValidatedField<T>> F.applyText(text: Component, description: Component?): F = apply {
            translationProvider { _, _ -> text.copy() }
            descriptionProvider { _, _ -> description?.copy() ?: Component.empty() }
        }
    }
}

class RuleUiScope private constructor(val value: String, val segment: String) {
    private val childSegments = linkedMapOf<String, Int>()
    fun child(segment: String): RuleUiScope {
        val uniqueSegment = uniqueSegment(sanitize(segment))
        return RuleUiScope("$value.$uniqueSegment", uniqueSegment)
    }

    private fun uniqueSegment(segment: String): String {
        val index = childSegments.merge(segment, 1, Int::plus) ?: 1
        return if (index == 1) segment else "${segment}_$index"
    }

    companion object {
        fun root(value: String): RuleUiScope = RuleUiScope(value, "")
        private fun sanitize(value: String) = value.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifEmpty { "entry" }
    }
}
