package settingdust.mod_sets.minecraft

import settingdust.mod_sets.data.ModSetsDisabledMods

object RuleUiState {
    fun targetEnabled(id: String): Boolean =
        ModSetsIngameConfig.resolveTarget(id)?.mods?.any { it !in ModSetsDisabledMods.disabledMods() } ?: false

    fun targetEnabled(id: String, enabled: Boolean) {
        setTargetEnabled(id, enabled)
        ModSetsDisabledMods.save()
    }

    internal fun duplicateChoiceIds(targets: List<String>): Set<String> {
        val seen = mutableSetOf<Set<String>>()
        val duplicates = sortedSetOf<String>()
        for (target in targets) {
            val ids = ModSetsIngameConfig.resolveTarget(target)?.mods ?: continue
            if (!seen.add(ids)) duplicates.addAll(ids)
        }
        return duplicates
    }

    fun selectedTarget(targets: List<String>): String? {
        if (duplicateChoiceIds(targets).isNotEmpty()) return null
        val enabled = targets.flatMapTo(mutableSetOf()) { ModSetsIngameConfig.resolveTarget(it)?.mods.orEmpty() }
        enabled.removeAll(ModSetsDisabledMods.disabledMods())
        // Prefer an exact preset; keep the old fallback for partially configured packs.
        return targets.firstOrNull { ModSetsIngameConfig.resolveTarget(it)?.mods == enabled }
            ?: targets.firstOrNull(::targetEnabled)
            ?: targets.firstOrNull { !ModSetsIngameConfig.resolveTarget(it)?.mods.isNullOrEmpty() }
            ?: targets.firstOrNull()
    }

    fun selectedTarget(targets: List<String>, target: String) {
        if (select(targets, target, ModSetsDisabledMods.disabledMods())) ModSetsDisabledMods.save()
    }

    internal fun select(targets: List<String>, target: String, disabled: MutableSet<String>): Boolean {
        if (target !in targets || duplicateChoiceIds(targets).isNotEmpty()) return false
        val selected = ModSetsIngameConfig.resolveTarget(target)?.mods ?: return false
        // Apply the selected set last so shared members win regardless of option order.
        targets.forEach { disabled.addAll(ModSetsIngameConfig.resolveTarget(it)?.mods.orEmpty()) }
        disabled.removeAll(selected)
        return true
    }

    internal fun setTargetEnabled(id: String, enabled: Boolean, disabled: MutableSet<String> = ModSetsDisabledMods.disabledMods()) {
        ModSetsIngameConfig.resolveTarget(id)?.mods?.let {
            if (enabled) disabled.removeAll(it) else disabled.addAll(it)
        }
    }
}
