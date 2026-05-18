package settingdust.mod_sets.minecraft

import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.util.ExtraCollectors

object RuleUiState {
    fun targetEnabled(id: String): Boolean =
        ModSetsIngameConfig.modSets()[id]?.mods?.any { it !in ModSetsDisabledMods.disabledMods() } ?: false

    fun targetEnabled(id: String, enabled: Boolean) {
        setTargetEnabled(id, enabled)
        ModSetsDisabledMods.save()
    }

    fun selectedTarget(targets: List<String>): String {
        val enabledTargets = targets.filter(::targetEnabled)
        if (enabledTargets.size > 1) enabledTargets.drop(1).forEach { setTargetEnabled(it, false) }
        val firstNonEmptyTarget = targets.firstOrNull { !ModSetsIngameConfig.modSets()[it]?.mods.isNullOrEmpty() }
        val enabledTarget = enabledTargets
            .filter { ModSetsIngameConfig.modSets()[it]?.isDisabled() == false }
            .stream()
            .collect(ExtraCollectors.singleOrNull())
        val selected = enabledTarget ?: firstNonEmptyTarget ?: targets.first()
        setTargetEnabled(selected, true)
        return selected
    }

    fun selectedTarget(targets: List<String>, target: String) {
        if (target !in targets) return
        setTargetEnabled(target, true)
        targets.filter { it != target }.forEach { setTargetEnabled(it, false) }
        ModSetsDisabledMods.save()
    }

    private fun setTargetEnabled(id: String, enabled: Boolean) {
        ModSetsIngameConfig.modSets()[id]?.mods?.let {
            if (enabled) ModSetsDisabledMods.disabledMods().removeAll(it)
            else ModSetsDisabledMods.disabledMods().addAll(it)
        }
    }
}
