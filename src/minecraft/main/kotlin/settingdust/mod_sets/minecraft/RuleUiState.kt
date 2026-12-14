package settingdust.mod_sets.minecraft

import settingdust.mod_sets.data.ModSetsDisabledMods

object RuleUiState {
    fun targetEnabled(id: String): Boolean =
        ModSetsIngameConfig.resolveTarget(id)?.mods?.any { it !in ModSetsDisabledMods.disabledMods() } ?: false

    fun targetEnabled(id: String, enabled: Boolean) {
        setTargetEnabled(id, enabled)
        ModSetsDisabledMods.save()
    }

    internal fun sharedModIds(targets: List<String>): Set<String> {
        val seen = mutableSetOf<String>()
        val shared = sortedSetOf<String>()
        for (target in targets) {
            for (id in ModSetsIngameConfig.resolveTarget(target)?.mods.orEmpty()) if (!seen.add(id)) shared.add(id)
        }
        return shared
    }

    fun selectedTarget(targets: List<String>): String? {
        if (sharedModIds(targets).isNotEmpty()) return null
        return targets.firstOrNull(::targetEnabled)
            ?: targets.firstOrNull { !ModSetsIngameConfig.resolveTarget(it)?.mods.isNullOrEmpty() }
            ?: targets.firstOrNull()
    }

    fun selectedTarget(targets: List<String>, target: String) {
        if (target !in targets || sharedModIds(targets).isNotEmpty()) return
        select(targets, target, ModSetsDisabledMods.disabledMods())
        ModSetsDisabledMods.save()
    }

    internal fun select(targets: List<String>, target: String, disabled: MutableSet<String>) {
        if (target !in targets || sharedModIds(targets).isNotEmpty()) return
        targets.forEach { setTargetEnabled(it, it == target, disabled) }
    }

    internal fun setTargetEnabled(id: String, enabled: Boolean, disabled: MutableSet<String> = ModSetsDisabledMods.disabledMods()) {
        ModSetsIngameConfig.resolveTarget(id)?.mods?.let {
            if (enabled) disabled.removeAll(it) else disabled.addAll(it)
        }
    }
}
