package settingdust.mod_sets.minecraft.v26_1.util

import com.mojang.serialization.Codec
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.minecraft.util.RuleEntryCodecAdapter
import settingdust.mod_sets.util.MinecraftVersion

class RuleEntryCodecAdapter : RuleEntryCodecAdapter {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    override val codec: Codec<RuleEntryDefinition> = Codec.STRING.dispatch(
        "type",
        { RuleEntryDefinition.CODECS.inverse()[it.codec()] },
        { RuleEntryDefinition.CODECS[it]!! })
}
