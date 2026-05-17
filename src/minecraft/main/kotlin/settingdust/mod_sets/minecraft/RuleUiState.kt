package settingdust.mod_sets.minecraft
import net.minecraft.network.chat.Component
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.util.ExtraCollectors
object RuleUiState {
    data class CommonBooleanDescriptor(
        val key: String,
        val text: Component,
        val description: Component,
        val get: () -> Boolean,
        val set: (Boolean) -> Unit,
    )
    val commonBooleans = listOf(
        CommonBooleanDescriptor("developerMode", Component.literal("Developer Mode"), Component.literal("Shows ModSets developer settings. If disabled, re-enable it from the common config file."), { ModSetsCommonConfig.developerMode }, { ModSetsCommonConfig.developerMode = it }),
        CommonBooleanDescriptor("editMode", Component.literal("Edit Mode"), Component.literal("Shows rule diagnostics and editing affordances in rule groups."), { ModSetsCommonConfig.editMode }, { ModSetsCommonConfig.editMode = it }),
        CommonBooleanDescriptor("badgeInModMenu", Component.literal("Badge in Mod Menu"), Component.literal("Shows mod set badges in Mod Menu when supported."), { ModSetsCommonConfig.badgeInModMenu }, { ModSetsCommonConfig.badgeInModMenu = it }),
        CommonBooleanDescriptor("showInternalIds", Component.literal("Show Internal Ids"), Component.literal("Shows target ids in edit mode."), { ModSetsCommonConfig.showInternalIds }, { ModSetsCommonConfig.showInternalIds = it }),
        CommonBooleanDescriptor("showMissingTargets", Component.literal("Show Missing Targets"), Component.literal("Shows missing target diagnostics in edit mode."), { ModSetsCommonConfig.showMissingTargets }, { ModSetsCommonConfig.showMissingTargets = it }),
        CommonBooleanDescriptor("backupRulesBeforeSave", Component.literal("Backup Rules Before Save"), Component.literal("Creates backups before rule editor saves rule files."), { ModSetsCommonConfig.backupRulesBeforeSave }, { ModSetsCommonConfig.backupRulesBeforeSave = it }),
    )
    fun common(descriptor: CommonBooleanDescriptor): Boolean = descriptor.get()
    fun common(descriptor: CommonBooleanDescriptor, value: Boolean) {
        descriptor.set(value)
        ModSetsCommonConfig.save()
    }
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
