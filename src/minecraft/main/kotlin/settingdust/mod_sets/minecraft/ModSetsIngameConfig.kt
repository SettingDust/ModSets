package settingdust.mod_sets.minecraft

import com.google.common.collect.HashMultimap
import com.google.common.collect.Multimap
import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import net.minecraft.network.chat.Component
import org.apache.commons.io.FilenameUtils
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.data.ModSet
import settingdust.mod_sets.minecraft.data.rule.RuleEditSession
import settingdust.mod_sets.minecraft.data.rule.RuleFileMigrator
import settingdust.mod_sets.minecraft.data.rule.RuleSetDefinition
import settingdust.mod_sets.minecraft.util.getOrThrow
import settingdust.mod_sets.minecraft.util.ModSetLoadCallback
import settingdust.mod_sets.util.LoaderAdapter
import java.nio.file.Files
import java.nio.file.Path

object ModSetsIngameConfig {
    private val configPath = LoaderAdapter.get().configDirectory
    private val modSetsPath = configPath.resolve("modsets.json")
    private val rulesPath = configPath.resolve("rules")
    private val modSets = HashMap<String, ModSet>()
    private val individualMods = HashMap<String, ModSet>()
    private val modSetsByMod = HashMultimap.create<String, ModSet>()
    private val definedModSets = HashMap<String, ModSet>()
    private val rules = HashMap<String, RuleSetDefinition>()
    private val rulePaths = HashMap<String, Path>()
    private var rulesConfigs: List<ModSetsRulesConfig>? = null
    private var rulesConfigsEditMode: Boolean? = null
    private var rulesConfigsRules: Map<String, RuleSetDefinition>? = null

    internal fun rulePages(): List<ModSetsRulesConfig> = rulesConfigs.orEmpty()

    @JvmStatic fun modSets(): Map<String, ModSet> = modSets

    internal fun resolveTarget(id: String): ModSet? {
        modSets[id]?.let { return it }
        individualMods[id]?.let { return it }
        // A disabled mod is absent from the loader, even after re-enabling it until restart.
        val isEarlyServiceModule = id.startsWith("module:") && id.length > "module:".length
        if (id !in ModSetsDisabledMods.disabledMods() && !isEarlyServiceModule && !LoaderAdapter.get().isModLoaded(id)) return null
        return ModSet(Component.literal(id), Component.empty(), setOf(id)).also { individualMods[id] = it }
    }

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
        individualMods.clear()
        modSets.putAll(definedModSets)
        ModSetLoadCallback.EVENT.invoker.onLoad()
        modSetsByMod.clear()
        modSets.values.forEach { modSet -> modSet.mods.forEach { modSetsByMod.put(it, modSet) } }
        refreshRulesConfigsIfNeeded(false)
        if (LoaderAdapter.get().isClient) RuleTabs.register()
    }

    @JvmStatic
    fun scanRules() {
        scanRules(rulesPath)
    }

    private fun scanRules(directory: Path) {
        val loadedRules = HashMap<String, RuleSetDefinition>()
        val loadedRulePaths = HashMap<String, Path>()
        runCatching { Files.createDirectories(directory) }
        runCatching {
            Files.newDirectoryStream(directory, "*.json").use { paths ->
                paths.forEach { rulePath ->
                    runCatching {
                        RuleFileMigrator.migrateIfNeeded(rulePath)
                        val ruleId = FilenameUtils.getBaseName(rulePath.fileName.toString())
                        loadedRules[ruleId] = RuleSetDefinition.readJson(rulePath)
                        loadedRulePaths[ruleId] = rulePath
                    }.onFailure { ModSets.LOGGER.error("Fail to load rule {}", rulePath.fileName, it) }
                }
            }
        }.onFailure { ModSets.LOGGER.error("Fail to load rules", it) }
        rules.clear()
        rules.putAll(loadedRules)
        rulePaths.clear()
        rulePaths.putAll(loadedRulePaths)
    }

    @JvmStatic
    fun scanRulesForTest(directory: Path) {
        scanRules(directory)
    }

    @JvmStatic
    fun editRule(ruleId: String): RuleEditSession? {
        val ruleSet = rules[ruleId] ?: return null
        val path = rulePaths[ruleId] ?: return null
        return RuleEditSession(ruleId, path, ruleSet)
    }

    @JvmStatic
    fun saveRuleEdit(session: RuleEditSession): RuleSetDefinition {
        if (rulePaths[session.ruleId] != session.path) throw IllegalArgumentException("Rule edit path does not match loaded rule ${session.ruleId}")
        val saved = session.save()
        rules[session.ruleId] = saved
        refreshRulesConfigsIfNeeded(false)
        return saved
    }

    @JvmStatic
    fun refreshRulesConfigsIfNeeded(refreshCommonConfig: Boolean = true) {
        if (refreshCommonConfig) ModSetsCommonConfig.refresh()
        val editMode = ModSetsCommonConfig.instance.editMode.get()
        scanRules()
        val currentRules = rules.toMap()
        if (shouldReloadRulesConfigs(rulesConfigsEditMode, rulesConfigsRules, editMode, currentRules, rulesConfigs != null)) {
            rulesConfigs = ModSetsRulesConfig.load(currentRules.keys)
            rulesConfigsEditMode = editMode
            rulesConfigsRules = currentRules
        }
    }

    private fun shouldReloadRulesConfigs(
        previousEditMode: Boolean?,
        previousRules: Map<String, RuleSetDefinition>?,
        currentEditMode: Boolean,
        currentRules: Map<String, RuleSetDefinition>,
        hasRulesConfigs: Boolean
    ) = !hasRulesConfigs || previousEditMode != currentEditMode || previousRules != currentRules

    @JvmStatic
    fun shouldReloadRulesConfigsForTest(
        previousEditMode: Boolean?,
        previousRuleIds: Set<String>?,
        currentEditMode: Boolean,
        currentRuleIds: Set<String>,
        hasRulesConfigs: Boolean = true
    ) = !hasRulesConfigs || previousEditMode != currentEditMode || previousRuleIds != currentRuleIds

    @JvmStatic
    fun setRulesConfigsCacheForTest(editMode: Boolean?, ruleIds: Set<String>?, hasRulesConfigs: Boolean) {
        rulesConfigsEditMode = editMode
        rulesConfigsRules = ruleIds?.associateWith { RuleSetDefinition(net.minecraft.network.chat.Component.literal(it), net.minecraft.network.chat.Component.empty(), emptyList()) }
        rulesConfigs = if (hasRulesConfigs) emptyList() else null
    }

    @JvmStatic fun rulesConfigsEditModeForTest(): Boolean? = rulesConfigsEditMode
}
