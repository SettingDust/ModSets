package settingdust.mod_sets.minecraft.data.rule

import net.minecraft.network.chat.Component
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import settingdust.mod_sets.minecraft.TickBoxBoolean
import settingdust.mod_sets.minecraft.RuleUiState
import settingdust.mod_sets.minecraft.LabelRuleEntry
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope

internal object EditableRuleEntryRenderer {
    fun RuleEntryDefinition.render(builder: RuleUiBuilder, scope: RuleUiScope) {
        when (this) {
            is LabelRuleEntryDefinition -> builder.grouped(scope, text, description, true) {
                builder.editText(scope, text, description)
            }
            is ToggleRuleEntryDefinition -> builder.previewGroup(scope, text, description, {
                TickBoxBoolean(RuleUiState.targetEnabled(target)).widgetEntry()
            }) {
                builder.editText(scope, text, description)
                builder.editTarget(scope, target)
            }
            is ChoiceRuleEntryDefinition -> builder.previewGroup(scope, text, description, {
                val selected = targets.firstOrNull(RuleUiState::targetEnabled) ?: targets.firstOrNull()
                CustomButtonWidget.builder(Component.literal(selected.orEmpty())) {}.width(110).build()
            }) {
                builder.editText(scope, text, description)
                builder.editTargets(scope, targets)
            }
            is ModSetGroupRuleEntryDefinition -> builder.grouped(scope, text, description, true) {
                builder.editText(scope, text, description)
                builder.editCollapsed(scope.child("collapsed"), collapsed, Component.empty())
                builder.editShowMods(scope.child("showMods"), showMods, Component.empty())
                builder.editTargets(scope, targets)
            }
            is GroupRuleEntryDefinition -> builder.grouped(scope, text, description, true) {
                builder.editText(scope, text, description)
                builder.editCollapsed(scope.child("collapsed"), collapsed, Component.empty())
                builder.editableEntries(scope, entries)
            }
        }
    }
}

private fun RuleUiBuilder.editTarget(scope: RuleUiScope, target: String) {
    if (ModSetsCommonConfig.instance.editMode.get() && ModSetsCommonConfig.instance.showInternalIds.get()) {
        editTarget(scope, target, missingTargetDescription(target))
    }
}

private fun RuleUiBuilder.editTargets(scope: RuleUiScope, targets: List<String>) {
    if (!ModSetsCommonConfig.instance.editMode.get() || !ModSetsCommonConfig.instance.showInternalIds.get()) return
    editTargets(scope, targets, Component.empty())
    if (ModSetsCommonConfig.instance.showMissingTargets.get()) targets.filter { ModSetsIngameConfig.resolveTarget(it) == null }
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
    if (ModSetsCommonConfig.instance.showMissingTargets.get() && ModSetsIngameConfig.resolveTarget(target) == null) {
        Component.literal("No mod set with this id is loaded.")
    } else {
        null
    }
