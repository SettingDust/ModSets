package settingdust.mod_sets.minecraft

import com.google.common.collect.HashMultimap
import com.google.common.collect.Multimap
import com.google.gson.JsonParser
import com.mojang.serialization.Codec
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
    private val MOD_SETS_CODEC: Codec<Map<String, ModSet>> = Codec.unboundedMap(Codec.STRING, ModSet.CODEC)
    private val modSetsPath = LoaderAdapter.get().getConfigDirectory().resolve("modsets.json")
    private val rulesPath = LoaderAdapter.get().getConfigDirectory().resolve("rules")
    private val modSets = HashMap<String, ModSet>()
    private val modSetsByMod = HashMultimap.create<String, ModSet>()
    private val definedModSets = HashMap<String, ModSet>()
    private val rules = HashMap<String, RuleSetDefinition>()
    private var rulesConfig: ModSetsRulesConfig? = null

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
                definedModSets.putAll(MOD_SETS_CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                    .getOrThrow { IllegalStateException("Failed to parse mod sets") })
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
        if (rulesConfig == null) rulesConfig = ModSetsRulesConfig.load()
    }
}