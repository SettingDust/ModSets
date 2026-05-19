package settingdust.mod_sets.minecraft.data.rule

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.util.CodecAdapter
import settingdust.mod_sets.minecraft.util.RuleEntryCodecAdapter

interface RuleEntryDefinition {
    fun codec(): MapCodec<out RuleEntryDefinition>
    fun render(builder: RuleUiBuilder, scope: RuleUiScope)

    companion object {
        val CODECS: BiMap<String, MapCodec<out RuleEntryDefinition>> by lazy {
            HashBiMap.create<String, MapCodec<out RuleEntryDefinition>>().apply {
                put("label", LabelRuleEntryDefinition.CODEC)
                put("toggle", ToggleRuleEntryDefinition.CODEC)
                put("choice", ChoiceRuleEntryDefinition.CODEC)
                put("mod_set_group", ModSetGroupRuleEntryDefinition.CODEC)
                put("config_group", GroupRuleEntryDefinition.CODEC)
            }
        }

        val CODEC: Codec<RuleEntryDefinition> = RuleEntryCodecAdapter.codec
    }
}
