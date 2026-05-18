package settingdust.mod_sets.minecraft.data

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.util.ComponentAdapter

data class ModSet(val text: Component, val description: Component, val mods: Set<String>) {
    fun withFallbackText(name: String): ModSet = if (text.string.isEmpty()) copy(text = Component.literal(name)) else this

    fun isDisabled(): Boolean = mods.any { it in ModSetsDisabledMods.disabledMods() }
    fun disableMods() { ModSetsDisabledMods.disabledMods().addAll(mods) }
    fun enableMods() { ModSetsDisabledMods.disabledMods().removeAll(mods) }

    companion object {
        private val COMPONENT: Codec<Component> = ComponentAdapter.get().codec()
        private val MODS: Codec<Set<String>> = Codec.STRING.listOf().xmap({ it.toSet() }, { it.toList() })

        @JvmField
        val CODEC: Codec<ModSet> = RecordCodecBuilder.create { instance ->
            instance.group(
                COMPONENT.optionalFieldOf("text", Component.empty()).forGetter(ModSet::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ModSet::description),
                MODS.fieldOf("mods").forGetter(ModSet::mods),
            ).apply(instance, ::ModSet)
        }

        @JvmField
        val MAP_CODEC: Codec<Map<String, ModSet>> = Codec.unboundedMap(Codec.STRING, CODEC)
            .xmap(
                { modSets -> modSets.mapValues { (name, modSet) -> modSet.withFallbackText(name) } },
                { it },
            )
    }
}