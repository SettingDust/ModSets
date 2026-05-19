package settingdust.mod_sets.minecraft.data.rule

import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.BooleanRuleEntry
import settingdust.mod_sets.minecraft.CyclingRuleEntry
import settingdust.mod_sets.minecraft.LabelRuleEntry
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope

internal object EditableRuleEntryRenderer {
    fun RuleEntryDefinition.render(builder: RuleUiBuilder, scope: RuleUiScope) {
        when (this) {
            is LabelRuleEntryDefinition -> {
                builder.editText(scope, text, description)
            }
            is ToggleRuleEntryDefinition -> {
                builder.editText(scope, text, description)
                builder.editTarget(scope, target)
            }
            is ChoiceRuleEntryDefinition -> {
                builder.editText(scope, text, description)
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
        editTarget(scope, target, missingTargetDescription(target))
    }
}

private fun RuleUiBuilder.editTargets(scope: RuleUiScope, targets: List<String>) {
    if (!ModSetsCommonConfig.instance.editMode || !ModSetsCommonConfig.instance.showInternalIds) return
    editTargets(scope, targets, Component.empty())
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

private fun missingTargetDescription(target: String): Component? =
    if (ModSetsCommonConfig.instance.showMissingTargets && target !in ModSetsIngameConfig.modSets()) {
        Component.literal("No mod set with this id is loaded.")
    } else {
        null
    }
