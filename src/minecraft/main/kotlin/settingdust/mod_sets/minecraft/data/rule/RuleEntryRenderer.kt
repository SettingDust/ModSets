package settingdust.mod_sets.minecraft.data.rule

import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.BooleanRuleEntry
import settingdust.mod_sets.minecraft.CyclingRuleEntry
import settingdust.mod_sets.minecraft.LabelRuleEntry
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.RuleUiState

internal object RuleEntryRenderer {
    fun RuleEntryDefinition.render(builder: RuleUiBuilder, scope: RuleUiScope) {
        when (this) {
            is LabelRuleEntryDefinition -> builder.entry(scope, LabelRuleEntry(text, description), text, description)
            is ToggleRuleEntryDefinition -> {
                if (ModSetsIngameConfig.resolveTarget(target) == null) {
                    val message = Component.translatableWithFallback(
                        "mod_sets.rule.toggle.missing", "%s: missing target %s", text, target
                    )
                    builder.label(scope, message, description)
                } else {
                    builder.entry(scope, BooleanRuleEntry(target, text, description), text, description)
                }
            }
            is ChoiceRuleEntryDefinition -> {
                val duplicates = RuleUiState.duplicateChoiceIds(targets)
                if (duplicates.isEmpty()) {
                    builder.entry(scope, CyclingRuleEntry(targets, text, description), text, description)
                } else {
                    val message = Component.translatableWithFallback(
                        "mod_sets.rule.choice.duplicate_mods", "%s: options have identical mod IDs: %s",
                        text, duplicates.joinToString()
                    )
                    builder.label(scope, message, description)
                }
            }
            is ModSetGroupRuleEntryDefinition -> builder.grouped(scope, text, description, collapsed) {
                targets.forEach { target -> builder.modSetGroupTarget(scope, target, showMods) }
            }
            is GroupRuleEntryDefinition -> builder.grouped(scope, text, description, collapsed) {
                builder.entries(scope, entries)
            }
        }
    }
}

private fun RuleUiBuilder.modSetGroupTarget(scope: RuleUiScope, target: String, showMods: Boolean) {
    modSetToggle(scope, target)
    if (showMods) ModSetsIngameConfig.resolveTarget(target)?.mods?.filter { it != target }
        ?.forEach { modSetToggle(scope, it) }
}

private fun RuleUiBuilder.modSetToggle(scope: RuleUiScope, target: String) {
    val modSet = ModSetsIngameConfig.resolveTarget(target) ?: return
    entry(
        scope.child(target),
        BooleanRuleEntry(target, modSet.text, modSet.description),
        modSet.text,
        modSet.description
    )
}