package settingdust.mod_sets.minecraft.data.rule

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.util.RuleEntryCodecAdapter

interface RuleEntryDefinition {
    fun codec(): MapCodec<out RuleEntryDefinition>
    fun render(builder: RuleUiBuilder, scope: RuleUiScope)

    fun interface Factory<T : RuleEntryDefinition> {
        fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: T)
    }

    abstract class Render<T : RuleEntryDefinition>(private val codec: MapCodec<T>) : Factory<T> {
        fun codec(): MapCodec<T> = codec
    }

    companion object {
        @JvmField val CODECS: BiMap<String, MapCodec<out RuleEntryDefinition>> = HashBiMap.create<String, MapCodec<out RuleEntryDefinition>>().apply {
            put("label", LabelRuleEntryDefinition.CODEC)
            put("toggle", ToggleRuleEntryDefinition.CODEC)
            put("choice", ChoiceRuleEntryDefinition.CODEC)
            put("mod_set_group", ModSetGroupRuleEntryDefinition.CODEC)
            put("group", GroupRuleEntryDefinition.CODEC)
        }
        @JvmField val FACTORIES: Map<MapCodec<out RuleEntryDefinition>, Render<out RuleEntryDefinition>> = listOf(
            LabelRuleEntryDefinition.RENDER,
            ToggleRuleEntryDefinition.RENDER,
            ChoiceRuleEntryDefinition.RENDER,
            ModSetGroupRuleEntryDefinition.RENDER,
            GroupRuleEntryDefinition.RENDER,
        ).associateBy { it.codec() }
        @JvmField val CODEC: Codec<RuleEntryDefinition> = RuleEntryCodecAdapter.get().codec()
    }
}