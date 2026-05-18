package settingdust.mod_sets.minecraft.data.rule

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.util.getOrThrow
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.reader

object RuleFileMigrator {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    @JvmStatic
    fun migrateIfNeeded(path: Path) {
        try {
            val root = JsonParser.parseReader(path.reader()).asJsonObject
            if (!containsLegacyController(root)) return
            val backup = path.resolveSibling(path.fileName.toString() + ".bak")
            if (!Files.exists(backup)) Files.copy(path, backup, StandardCopyOption.COPY_ATTRIBUTES)
            val migrated = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, migrateRuleSet(root))
                .getOrThrow { IllegalStateException("Invalid migrated rule file") }
            val encoded = RuleSetDefinition.CODEC.encodeStart(JsonOps.INSTANCE, migrated)
                .getOrThrow { IllegalStateException("Failed to encode migrated rule file") }
            Files.writeString(path, gson.toJson(encoded))
            ModSets.LOGGER.info("Migrated rule file {} to new format", path.fileName)
        } catch (e: Exception) {
            ModSets.LOGGER.error("Failed to migrate rule file {}", path.fileName, e)
        }
    }

    @JvmStatic
    fun migrateRuleSetForTest(oldRoot: JsonObject): JsonObject = migrateRuleSet(oldRoot)

    private fun containsLegacyController(root: JsonObject): Boolean =
        root.array("rules").any(::containsLegacyControllerInRule) || root.array("entries").any(::containsLegacyControllerInRule) || root.array("entries").any(::containsLegacyGroupType)

    private fun containsLegacyControllerInRule(rule: JsonObject): Boolean =
        rule.has("controller") || rule.array("entries").any(::containsLegacyControllerInRule) ||
            rule.obj("controller")?.array("rules")?.any(::containsLegacyControllerInRule) == true

    private fun containsLegacyGroupType(rule: JsonObject): Boolean =
        rule.get("type")?.asString == "group" || rule.array("entries").any(::containsLegacyGroupType)

    private fun migrateRuleSet(oldRoot: JsonObject): JsonObject = copyDescription(oldRoot).apply {
        add("entries", JsonArray().also { entries ->
            val source = if (oldRoot.has("rules")) oldRoot.array("rules") else oldRoot.array("entries")
            source.forEach { entries.add(migrateRule(it)) }
        })
    }

    private fun migrateRule(oldRule: JsonObject): JsonObject {
        if (!oldRule.has("controller")) return copyEntry(oldRule)
        val result = copyDescription(oldRule)
        val controller = oldRule.getAsJsonObject("controller")
        when (val type = controller.get("type").asString) {
            "label" -> result.addProperty("type", "label")
            "boolean" -> { result.addProperty("type", "toggle"); result.add("target", controller.get("id")) }
            "cycling" -> { result.addProperty("type", "choice"); result.add("targets", controller.getAsJsonArray("ids")) }
            "mods_group" -> {
                result.addProperty("type", "mod_set_group")
                result.add("targets", controller.getAsJsonArray("ids"))
                if (controller.has("collapsed")) result.add("collapsed", controller.get("collapsed"))
                if (controller.has("show_mods")) result.add("showMods", controller.get("show_mods"))
            }
            "rules_group" -> {
                result.addProperty("type", "config_group")
                if (controller.has("collapsed")) result.add("collapsed", controller.get("collapsed"))
                result.add("entries", JsonArray().also { entries -> controller.array("rules").forEach { entries.add(migrateRule(it)) } })
            }
            else -> throw IllegalArgumentException("Unsupported legacy controller type $type")
        }
        return result
    }

    private fun copyDescription(source: JsonObject): JsonObject = JsonObject().apply {
        if (source.has("text")) add("text", source.get("text"))
        if (source.has("description")) add("description", source.get("description"))
    }

    private fun copyEntry(source: JsonObject): JsonObject = copyDescription(source).apply {
        if (source.has("type")) addProperty("type", if (source.get("type").asString == "group") "config_group" else source.get("type").asString)
        if (source.has("target")) add("target", source.get("target"))
        if (source.has("targets")) add("targets", source.get("targets"))
        if (source.has("collapsed")) add("collapsed", source.get("collapsed"))
        if (source.has("showMods")) add("showMods", source.get("showMods"))
        if (source.has("entries")) add("entries", JsonArray().also { entries -> source.array("entries").forEach { entries.add(migrateRule(it)) } })
    }

    private fun JsonObject.array(name: String): List<JsonObject> =
        if (has(name) && get(name).isJsonArray) getAsJsonArray(name).map { it.asJsonObject } else emptyList()

    private fun JsonObject.obj(name: String): JsonObject? =
        if (has(name) && get(name).isJsonObject) getAsJsonObject(name) else null
}
