package settingdust.mod_sets.minecraft

import com.google.common.collect.HashMultimap
import com.google.common.collect.Multimap
import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import org.apache.commons.io.FilenameUtils
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.data.ModSet
import settingdust.mod_sets.minecraft.data.rule.RuleFileMigrator
import settingdust.mod_sets.minecraft.data.rule.RuleSetDefinition
import settingdust.mod_sets.minecraft.util.getOrThrow
import settingdust.mod_sets.minecraft.util.ModSetLoadCallback
import settingdust.mod_sets.util.LoaderAdapter
import java.nio.file.Files

object ModSetsIngameConfig {
    private val configPath = LoaderAdapter.get().configDirectory
    private val modSetsPath = configPath.resolve("modsets.json")
    private val rulesPath = configPath.resolve("rules")
    private val modSets = HashMap<String, ModSet>()
    private val modSetsByMod = HashMultimap.create<String, ModSet>()
    private val definedModSets = HashMap<String, ModSet>()
    private val rules = HashMap<String, RuleSetDefinition>()
    private var rulesConfigs: List<ModSetsRulesConfig>? = null
    private var rulesConfigsEditMode: Boolean? = null
    private var rulesConfigsRuleIds: Set<String>? = null

    @JvmStatic fun modSets(): Map<String, ModSet> = modSets
    @JvmStatic fun rules(): Map<String, RuleSetDefinition> = rules
    @JvmStatic fun modSetsByMod(): Multimap<String, ModSet> = modSetsByMod
    @JvmStatic fun getModSetOrThrow(name: String): ModSet = modSets[name] ?: throw IllegalArgumentException("No mod set named $name")

    @JvmStatic
    fun load() {
        if (!LoaderAdapter.get().isInGame) return
        runCatching { Files.createDirectories(modSetsPath.parent) }
        runCatching { Files.createFile(modSetsPath); Files.writeString(modSetsPath, "{}") }
        runCatching {
            Files.newBufferedReader(modSetsPath).use { reader ->
                definedModSets.clear()
                definedModSets.putAll(ModSet.MAP_CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                    .getOrThrow { IllegalStateException("Failed to parse mod sets: $it") })
            }
        }.onFailure { ModSets.LOGGER.error("Fail to load mod sets", it) }
        modSets.clear()
        modSets.putAll(definedModSets)
        ModSetLoadCallback.EVENT.invoker.onLoad()
        modSetsByMod.clear()
        modSets.values.forEach { modSet -> modSet.mods.forEach { modSetsByMod.put(it, modSet) } }
        rules.clear()
        runCatching { Files.createDirectories(rulesPath) }
        runCatching {
            Files.newDirectoryStream(rulesPath, "*.json").use { paths ->
                paths.forEach { rulePath ->
                    runCatching {
                        RuleFileMigrator.migrateIfNeeded(rulePath)
                        Files.newBufferedReader(rulePath).use { reader ->
                            val rule = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                                .getOrThrow { IllegalStateException("Failed to parse rule file ${rulePath.fileName}") }
                            rules[FilenameUtils.getBaseName(rulePath.fileName.toString())] = rule
                        }
                    }.onFailure { ModSets.LOGGER.error("Fail to load rule {}", rulePath.fileName, it) }
                }
            }
        }.onFailure { ModSets.LOGGER.error("Fail to load rules", it) }
        refreshRulesConfigsIfNeeded(false)
    }

    @JvmStatic
    fun refreshRulesConfigsIfNeeded(refreshCommonConfig: Boolean = true) {
        if (refreshCommonConfig) ModSetsCommonConfig.refresh()
        val editMode = ModSetsCommonConfig.instance.editMode
        val ruleIds = rules.keys.toSet()
        if (shouldReloadRulesConfigs(rulesConfigsEditMode, rulesConfigsRuleIds, editMode, ruleIds, rulesConfigs != null)) {
            rulesConfigs = ModSetsRulesConfig.load(ruleIds)
            rulesConfigsEditMode = editMode
            rulesConfigsRuleIds = ruleIds
        }
    }

    private fun shouldReloadRulesConfigs(
        previousEditMode: Boolean?,
        previousRuleIds: Set<String>?,
        currentEditMode: Boolean,
        currentRuleIds: Set<String>,
        hasRulesConfigs: Boolean
    ) = !hasRulesConfigs || previousEditMode != currentEditMode || previousRuleIds != currentRuleIds

    @JvmStatic
    fun shouldReloadRulesConfigsForTest(
        previousEditMode: Boolean?,
        previousRuleIds: Set<String>?,
        currentEditMode: Boolean,
        currentRuleIds: Set<String>,
        hasRulesConfigs: Boolean = true
    ) = shouldReloadRulesConfigs(previousEditMode, previousRuleIds, currentEditMode, currentRuleIds, hasRulesConfigs)

    @JvmStatic
    fun setRulesConfigsCacheForTest(editMode: Boolean?, ruleIds: Set<String>?, hasRulesConfigs: Boolean) {
        rulesConfigsEditMode = editMode
        rulesConfigsRuleIds = ruleIds
        rulesConfigs = if (hasRulesConfigs) emptyList() else null
    }

    @JvmStatic fun rulesConfigsEditModeForTest(): Boolean? = rulesConfigsEditMode
}
