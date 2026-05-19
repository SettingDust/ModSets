package settingdust.mod_sets.minecraft.data.rule

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.BooleanRuleEntry
import settingdust.mod_sets.minecraft.CyclingRuleEntry
import settingdust.mod_sets.minecraft.LabelRuleEntry
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.util.ComponentAdapter

data class LabelRuleEntryDefinition(val text: Component, val description: Component) : RuleEntryDefinition {
    override fun codec(): MapCodec<LabelRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<LabelRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(LabelRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(LabelRuleEntryDefinition::description),
            ).apply(instance, ::LabelRuleEntryDefinition)
        }
    }
}

data class ToggleRuleEntryDefinition(val text: Component, val description: Component, val target: String) :
    RuleEntryDefinition {
    override fun codec(): MapCodec<ToggleRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<ToggleRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(ToggleRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(ToggleRuleEntryDefinition::description),
                Codec.STRING.fieldOf("target").forGetter(ToggleRuleEntryDefinition::target),
            ).apply(instance, ::ToggleRuleEntryDefinition)
        }
    }
}

data class ChoiceRuleEntryDefinition(val text: Component, val description: Component, val targets: List<String>) :
    RuleEntryDefinition {
    init {
        require(targets.isNotEmpty()) { "Choice rule entry must have at least one target" }
    }

    override fun codec(): MapCodec<ChoiceRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<ChoiceRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(ChoiceRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(ChoiceRuleEntryDefinition::description),
                Codec.STRING.listOf().fieldOf("targets").forGetter(ChoiceRuleEntryDefinition::targets),
            ).apply(instance, ::ChoiceRuleEntryDefinition)
        }
    }
}

data class ModSetGroupRuleEntryDefinition(
    val text: Component,
    val description: Component,
    val targets: List<String>,
    val collapsed: Boolean,
    val showMods: Boolean,
) : RuleEntryDefinition {
    init {
        require(targets.isNotEmpty()) { "Mod set group rule entry must have at least one target" }
    }

    override fun codec(): MapCodec<ModSetGroupRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<ModSetGroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(ModSetGroupRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(ModSetGroupRuleEntryDefinition::description),
                Codec.STRING.listOf().fieldOf("targets").forGetter(ModSetGroupRuleEntryDefinition::targets),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(ModSetGroupRuleEntryDefinition::collapsed),
                Codec.BOOL.optionalFieldOf("showMods", true).forGetter(ModSetGroupRuleEntryDefinition::showMods),
            ).apply(instance, ::ModSetGroupRuleEntryDefinition)
        }
    }
}

data class GroupRuleEntryDefinition(
    val text: Component,
    val description: Component,
    val entries: List<RuleEntryDefinition>,
    val collapsed: Boolean,
) : RuleEntryDefinition {
    override fun codec(): MapCodec<GroupRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<GroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(GroupRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(GroupRuleEntryDefinition::description),
                RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(GroupRuleEntryDefinition::entries),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(GroupRuleEntryDefinition::collapsed),
            ).apply(instance, ::GroupRuleEntryDefinition)
        }
    }
}

internal object RuleEntryRenderer {
    fun RuleEntryDefinition.render(builder: RuleUiBuilder, scope: RuleUiScope) {
        when (this) {
            is LabelRuleEntryDefinition -> builder.entry(scope, LabelRuleEntry(text, description), text, description)
            is ToggleRuleEntryDefinition -> builder.entry(scope, BooleanRuleEntry(target, text, description), text, description)
            is ChoiceRuleEntryDefinition -> builder.entry(scope, CyclingRuleEntry(targets, text, description), text, description)
            is ModSetGroupRuleEntryDefinition -> builder.grouped(scope, text, description, collapsed) {
                targets.forEach { target -> builder.modSetGroupTarget(scope, target, showMods) }
            }
            is GroupRuleEntryDefinition -> builder.grouped(scope, text, description, collapsed) {
                builder.entries(scope, entries)
            }
        }
    }
}

internal object EditableRuleEntryRenderer {
    fun RuleEntryDefinition.render(builder: RuleUiBuilder, scope: RuleUiScope) {
        when (this) {
            is LabelRuleEntryDefinition -> {
                builder.editText(scope, text, description)
                RuleEntryRenderer.run { render(builder, scope) }
            }
            is ToggleRuleEntryDefinition -> {
                builder.editText(scope, text, description)
                RuleEntryRenderer.run { render(builder, scope) }
                builder.editTarget(scope, target)
            }
            is ChoiceRuleEntryDefinition -> {
                builder.editText(scope, text, description)
                RuleEntryRenderer.run { render(builder, scope) }
                builder.editTargets(scope, targets)
            }
            is ModSetGroupRuleEntryDefinition -> {
                builder.editText(scope, text, description)
                builder.editCollapsed(scope.child("collapsed"), collapsed, Component.empty())
                builder.editShowMods(scope.child("showMods"), showMods, Component.empty())
                builder.grouped(scope, text, description, collapsed) {
                    targets.forEach { target -> builder.modSetGroupTarget(scope, target, showMods) }
                    builder.editTargets(scope, targets)
                }
            }
            is GroupRuleEntryDefinition -> {
                builder.editText(scope, text, description)
                builder.editCollapsed(scope.child("collapsed"), collapsed, Component.empty())
                builder.grouped(scope, text, description, collapsed) {
                    builder.editableEntries(scope, entries)
                }
            }
        }
    }
}

private fun RuleUiBuilder.editTarget(scope: RuleUiScope, target: String) {
    if (ModSetsCommonConfig.instance.editMode && ModSetsCommonConfig.instance.showInternalIds) {
        editString(scope.child("target"), "Target", target, missingTargetDescription(target))
    }
}

private fun RuleUiBuilder.editTargets(scope: RuleUiScope, targets: List<String>) {
    if (!ModSetsCommonConfig.instance.editMode || !ModSetsCommonConfig.instance.showInternalIds) return
    editStringList(scope.child("targets"), "Targets", targets, Component.empty())
    if (ModSetsCommonConfig.instance.showMissingTargets) targets.filter { it !in ModSetsIngameConfig.modSets() }
        .forEach {
            entry(
                scope.child("missing").child(it),
                LabelRuleEntry(
                    Component.literal("Missing target: $it"),
                    Component.literal("No mod set with this id is loaded.")
                ),
                Component.literal("Missing target: $it"),
                Component.literal("No mod set with this id is loaded.")
            )
        }
}

private fun RuleUiBuilder.editStringList(
    scope: RuleUiScope,
    name: String,
    values: List<String>,
    description: Component?
) {
    if (!ModSetsCommonConfig.instance.editMode) return
    grouped(scope, Component.literal(name), description, true) {
        values.forEachIndexed { index, value ->
            editString(
                scope.child(index.toString()),
                "${name.dropLastWhile { it == 's' }} ${index + 1}",
                value,
                description
            )
        }
    }
}

private fun RuleUiBuilder.modSetGroupTarget(scope: RuleUiScope, target: String, showMods: Boolean) {
    modSetToggle(scope, target)
    if (showMods) ModSetsIngameConfig.modSets()[target]?.mods?.filter { it != target }
        ?.forEach { modSetToggle(scope, it) }
}

private fun RuleUiBuilder.modSetToggle(scope: RuleUiScope, target: String) {
    val modSet = ModSetsIngameConfig.modSets()[target] ?: return
    entry(
        scope.child(target),
        BooleanRuleEntry(target, modSet.text, modSet.description),
        modSet.text,
        modSet.description
    )
}

private fun missingTargetDescription(target: String): Component? =
    if (ModSetsCommonConfig.instance.showMissingTargets && target !in ModSetsIngameConfig.modSets()) {
        Component.literal("No mod set with this id is loaded.")
    } else {
        null
    }
