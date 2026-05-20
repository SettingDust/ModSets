package settingdust.mod_sets.minecraft

import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.util.Translatable
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.minecraft.data.rule.RuleEditSession
import settingdust.mod_sets.minecraft.data.rule.EditableRuleEntryRenderer
import settingdust.mod_sets.minecraft.data.rule.RuleEntryRenderer
import settingdust.mod_sets.minecraft.util.ComponentAdapter
import settingdust.mod_sets.minecraft.util.getOrThrow
import java.util.*

class RuleUiBuilder(private val context: EntryCreator.CreatorContext, private var editSession: RuleEditSession? = null) {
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
        entries.forEachIndexed { index, entry -> RuleEntryRenderer.run { entry.render(this@RuleUiBuilder, parentScope.child("entry_$index").at(index)) } }

    fun editableEntries(parentScope: RuleUiScope, entries: List<RuleEntryDefinition>) =
        entries.forEachIndexed { index, entry -> EditableRuleEntryRenderer.run { entry.render(this@RuleUiBuilder, parentScope.child("entry_$index").at(index)) } }

    fun label(scope: RuleUiScope, text: Component, description: Component?) =
        entry(scope, LabelRuleEntry(text, description), text, description)

    fun editText(scope: RuleUiScope, text: Component, description: Component) {
        if (!isEditMode()) return
        val entryPath = scope.path ?: return unsupportedEditText(scope, text, description)
        editComponentString(scope.child("text"), "Text", encodeComponent(text), Component.literal("Edit as Component JSON, or enter plain text for a literal component.")) { component ->
            saveEdit(editSession?.updateEntryText(entryPath, component))
        }
        editComponentString(scope.child("description"), "Description", encodeComponent(description), Component.literal("Edit as Component JSON, or enter plain text for a literal component.")) { component ->
            saveEdit(editSession?.updateEntryDescription(entryPath, component))
        }
    }

    fun editCollapsed(scope: RuleUiScope, value: Boolean, description: Component?) {
        editBoolean(scope, "Collapsed", value, description) { path, input -> saveEdit(editSession?.updateEntryCollapsed(path, input)) }
    }

    fun editShowMods(scope: RuleUiScope, value: Boolean, description: Component?) {
        editBoolean(scope, "Show mods", value, description) { path, input -> saveEdit(editSession?.updateEntryShowMods(path, input)) }
    }

    fun editTarget(scope: RuleUiScope, target: String, description: Component?) {
        if (!isEditMode()) return
        val entryPath = scope.path ?: return editString(scope.child("target"), "Target", target, description)
        editTargetString(scope.child("target"), "Target", target, description) { value ->
            saveEdit(editSession?.updateEntryTarget(entryPath, value))
        }
    }

    fun editTargets(scope: RuleUiScope, targets: List<String>, description: Component?) {
        if (!isEditMode()) return
        val entryPath = scope.path
        val currentTargets = targets.toMutableList()
        grouped(scope.child("targets"), Component.literal("Targets"), description, true) {
            targets.forEachIndexed { index, value ->
                val childScope = scope.child("targets").child(index.toString())
                val name = "Target ${index + 1}"
                if (entryPath == null) {
                    editString(childScope, name, value, description)
                } else {
                    editTargetString(childScope, name, value, description) { input ->
                        currentTargets[index] = input
                        saveEdit(editSession?.updateEntryTargets(entryPath, currentTargets.toList()))
                    }
                }
            }
        }
    }

    private fun editBoolean(
        scope: RuleUiScope,
        name: String,
        value: Boolean,
        description: Component?,
        update: (List<Int>, Boolean) -> Unit
    ) {
        if (!isEditMode()) return
        val entryPath = scope.path
        if (entryPath == null) {
            entry(scope, StaticBooleanRuleEntry(value, Component.literal(name), description), Component.literal(name), description)
        } else {
            entry(
                scope,
                EditableBooleanRuleEntry(value, Component.literal(name), description) { update(entryPath, it) },
                Component.literal(name),
                description
            )
        }
    }

    fun editString(scope: RuleUiScope, name: String, value: String, description: Component?) {
        if (isEditMode()) diagnostic(scope, name, value, description)
    }

    private fun editString(scope: RuleUiScope, name: String, value: String, description: Component?, onChange: (String) -> Unit) {
        if (isEditMode()) entry(scope, EditableStringRuleEntry(value, Component.literal(name), description, onChange), Component.literal(name), description)
    }

    private fun editComponentString(scope: RuleUiScope, name: String, value: String, description: Component?, onChange: (Component) -> Unit) {
        if (isEditMode()) entry(
            scope,
            ComponentPopupRuleEntry(value, Component.literal(name), description, { input -> parseComponent(input)?.let(onChange) }, ::isValidComponentInput),
            Component.literal(name),
            description
        )
    }

    private fun editTargetString(scope: RuleUiScope, name: String, value: String, description: Component?, onChange: (String) -> Unit) {
        if (isEditMode()) entry(
            scope,
            EditableStringRuleEntry(value, Component.literal(name), description, onChange, suggestions = { ModSetsIngameConfig.modSets().keys.toList() }),
            Component.literal(name),
            description
        )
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

    fun entry(scope: RuleUiScope, entry: EntryCreator, text: Component, description: Component?) =
        entry.createEntry(withText(scope, text, description)).forEach(result::add)

    private fun inGroup(group: String, children: () -> Unit) {
        groups.add(group)
        try {
            children()
        } finally {
            groups.removeLast()
        }
    }

    private fun isEditMode() = ModSetsCommonConfig.instance.editMode

    private fun saveEdit(session: RuleEditSession?) {
        if (session == null) return
        editSession = ModSetsIngameConfig.saveRuleEdit(session).let { session.copy(ruleSet = it) }
    }

    private fun unsupportedEditText(scope: RuleUiScope, text: Component, description: Component) {
        editString(scope.child("text"), "Text", encodeComponent(text), Component.literal("This field is diagnostic because no rule edit session is available."))
        editString(scope.child("description"), "Description", encodeComponent(description), Component.literal("This field is diagnostic because no rule edit session is available."))
    }

    private fun encodeComponent(component: Component): String = ComponentAdapter.codec.encodeStart(JsonOps.INSTANCE, component)
        .getOrThrow(::IllegalStateException)
        .toString()

    private fun parseComponent(input: String): Component? {
        val trimmed = input.trim()
        val first = trimmed.firstOrNull()
        if (first != '{' && first != '[' && first != '"') return Component.literal(input)
        return runCatching {
            ComponentAdapter.codec.parse(JsonOps.INSTANCE, JsonParser.parseString(trimmed))
                .getOrThrow(::IllegalArgumentException)
        }.getOrNull()
    }

    private fun isValidComponentInput(input: String): Boolean {
        val trimmed = input.trim()
        val first = trimmed.firstOrNull()
        return first != '{' && first != '[' && first != '"' || parseComponent(input) != null
    }

    private fun withText(scope: RuleUiScope, name: Component, description: Component?) = EntryCreator.CreatorContext(
        scope.value,
        LinkedList(groups),
        context.client,
        Translatable.createResult(name, description),
        emptyList(),
        emptySet(),
        context.misc,
    )

}

class RuleUiScope private constructor(val value: String, val segment: String, val path: List<Int>? = null) {
    private val childSegments = linkedMapOf<String, Int>()
    fun child(segment: String): RuleUiScope {
        val uniqueSegment = uniqueSegment(sanitize(segment))
        return RuleUiScope("$value.$uniqueSegment", uniqueSegment, path)
    }

    fun at(index: Int): RuleUiScope = RuleUiScope(value, segment, (path ?: emptyList()) + index)

    private fun uniqueSegment(segment: String): String {
        val index = childSegments.merge(segment, 1, Int::plus) ?: 1
        return if (index == 1) segment else "${segment}_$index"
    }

    companion object {
        fun root(value: String): RuleUiScope = RuleUiScope(value, "")
        private fun sanitize(value: String) = value.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifEmpty { "entry" }
    }
}
