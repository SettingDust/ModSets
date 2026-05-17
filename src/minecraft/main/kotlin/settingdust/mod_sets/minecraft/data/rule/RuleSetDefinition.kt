package settingdust.mod_sets.minecraft.data.rule

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.ComponentAdapter

data class RuleSetDefinition(val text: Component, val description: Component, val entries: List<RuleEntryDefinition>) {
    companion object {
        private val COMPONENT: Codec<Component> = ComponentAdapter.get().codec()
        @JvmField val CODEC: Codec<RuleSetDefinition> = RecordCodecBuilder.create { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(RuleSetDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(RuleSetDefinition::description),
                RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(RuleSetDefinition::entries),
            ).apply(instance, ::RuleSetDefinition)
        }
    }
}