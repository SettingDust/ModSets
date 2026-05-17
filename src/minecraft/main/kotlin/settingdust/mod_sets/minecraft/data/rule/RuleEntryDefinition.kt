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
    fun render(builder: RuleUiBuilder, scope: RuleUiScope) = factory().render(builder, scope, this)
    fun factory(): Factory<RuleEntryDefinition> = FACTORIES[codec()] ?: error("No rule entry renderer registered for ${javaClass.name}")

    fun interface Factory<T : RuleEntryDefinition> {
        fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: T)
    }

    companion object {
        @JvmField val CODECS: BiMap<String, MapCodec<out RuleEntryDefinition>> = HashBiMap.create<String, MapCodec<out RuleEntryDefinition>>().apply {
            put("label", LabelRuleEntryDefinition.CODEC)
            put("toggle", ToggleRuleEntryDefinition.CODEC)
            put("choice", ChoiceRuleEntryDefinition.CODEC)
            put("mod_set_group", ModSetGroupRuleEntryDefinition.CODEC)
            put("group", GroupRuleEntryDefinition.CODEC)
        }
        @JvmField val FACTORIES: Map<MapCodec<out RuleEntryDefinition>, Factory<RuleEntryDefinition>> = mapOf(
            LabelRuleEntryDefinition.CODEC to Factory { builder, scope, entry -> (entry as LabelRuleEntryDefinition).let { builder.label(scope, it.text, it.description) } },
            ToggleRuleEntryDefinition.CODEC to Factory { builder, scope, entry -> (entry as ToggleRuleEntryDefinition).let { builder.toggle(scope, it.target, it.text, it.description) } },
            ChoiceRuleEntryDefinition.CODEC to Factory { builder, scope, entry -> (entry as ChoiceRuleEntryDefinition).let { builder.choice(scope, it.targets, it.text, it.description) } },
            ModSetGroupRuleEntryDefinition.CODEC to Factory { builder, scope, entry -> (entry as ModSetGroupRuleEntryDefinition).let { builder.modSetGroup(scope, it.text, it.description, it.targets, it.collapsed, it.showMods) } },
            GroupRuleEntryDefinition.CODEC to Factory { builder, scope, entry -> (entry as GroupRuleEntryDefinition).let { builder.group(scope, it.text, it.description, it.collapsed); builder.entries(scope, it.entries) } },
        )
        @JvmField val CODEC: Codec<RuleEntryDefinition> = RuleEntryCodecAdapter.get().codec()
    }
}