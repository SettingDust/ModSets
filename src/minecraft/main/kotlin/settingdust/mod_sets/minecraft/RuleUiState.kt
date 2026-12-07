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

    internal fun sharedModIds(targets: List<String>): Set<String> {
        val modSets = ModSetsIngameConfig.modSets()
        val seen = mutableSetOf<String>()
        val shared = sortedSetOf<String>()
        for (target in targets) {
            for (id in modSets[target]?.mods.orEmpty()) if (!seen.add(id)) shared.add(id)
        }
        return shared
    }

    fun selectedTarget(targets: List<String>): String? {
        if (sharedModIds(targets).isNotEmpty()) return null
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
        if (target !in targets || sharedModIds(targets).isNotEmpty()) return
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
