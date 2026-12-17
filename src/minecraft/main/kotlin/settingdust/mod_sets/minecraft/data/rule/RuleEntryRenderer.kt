package settingdust.mod_sets.minecraft.data.rule

import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.BooleanRuleEntry
import settingdust.mod_sets.minecraft.CyclingRuleEntry
import settingdust.mod_sets.minecraft.GroupBooleanRuleEntry
import settingdust.mod_sets.minecraft.ModSetGroupState
import settingdust.mod_sets.minecraft.data.ModSet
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
                val state = ModSetGroupState()
                val explicit = targets.toSet()
                val shown = mutableSetOf<String>()
                for (target in explicit) {
                    val set = ModSetsIngameConfig.resolveTarget(target) ?: continue
                    builder.modSetToggle(scope, target, set, state)
                    if (!showMods) continue
                    for (id in set.mods) {
                        if (id in explicit || !shown.add(id)) continue
                        val member = ModSetsIngameConfig.resolveTarget(id) ?: continue
                        builder.modSetToggle(scope, id, member, state)
                    }
                }
            }
            is GroupRuleEntryDefinition -> builder.grouped(scope, text, description, collapsed) {
                builder.entries(scope, entries)
            }
        }
    }
}

private fun RuleUiBuilder.modSetToggle(scope: RuleUiScope, target: String, set: ModSet, state: ModSetGroupState) {
    if (set.mods.isEmpty()) return
    entry(
        scope.child(target),
        GroupBooleanRuleEntry(target, set.mods, state, set.text, set.description),
        set.text,
        set.description
    )
}