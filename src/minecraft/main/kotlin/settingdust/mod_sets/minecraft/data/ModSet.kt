package settingdust.mod_sets.minecraft.data

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.util.ComponentAdapter

data class ModSet(val text: Component, val description: Component, val mods: Set<String>) {
    fun isDisabled(): Boolean = mods.any { it in ModSetsDisabledMods.disabledMods() }
    fun disableMods() { ModSetsDisabledMods.disabledMods().addAll(mods) }
    fun enableMods() { ModSetsDisabledMods.disabledMods().removeAll(mods) }

    companion object {
        private val COMPONENT: Codec<Component> = ComponentAdapter.get().codec()
        private val MODS: Codec<Set<String>> = Codec.STRING.listOf().xmap({ it.toSet() }, { it.toList() })

        @JvmField
        val CODEC: Codec<ModSet> = RecordCodecBuilder.create { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ModSet::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ModSet::description),
                MODS.fieldOf("mods").forGetter(ModSet::mods),
            ).apply(instance, ::ModSet)
        }
    }
}