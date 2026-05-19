package settingdust.mod_sets.minecraft.data.rule

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.ComponentAdapter
import settingdust.mod_sets.minecraft.util.getOrThrow
import java.nio.file.Files
import java.nio.file.Path

data class RuleSetDefinition(val text: Component, val description: Component, val entries: List<RuleEntryDefinition>) {
    companion object {
        private val GSON = GsonBuilder().setPrettyPrinting().create()
        @JvmField
        val CODEC: Codec<RuleSetDefinition> = RecordCodecBuilder.create { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(RuleSetDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(RuleSetDefinition::description),
                RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(RuleSetDefinition::entries),
            ).apply(instance, ::RuleSetDefinition)
        }

        @JvmStatic
        fun readJson(path: Path): RuleSetDefinition = Files.newBufferedReader(path).use { reader ->
            CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                .getOrThrow { IllegalStateException("Failed to parse rule file ${path.fileName}: $it") }
        }

        @JvmStatic
        fun writeJson(path: Path, ruleSet: RuleSetDefinition) {
            val encoded = CODEC.encodeStart(JsonOps.INSTANCE, ruleSet)
                .getOrThrow { IllegalStateException("Failed to encode rule file ${path.fileName}: $it") }
            CODEC.parse(JsonOps.INSTANCE, encoded)
                .getOrThrow { IllegalStateException("Encoded rule file ${path.fileName} failed validation: $it") }
            Files.writeString(path, GSON.toJson(encoded))
        }
    }
}
