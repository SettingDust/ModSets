package settingdust.mod_sets.minecraft.util

import com.mojang.serialization.Codec
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.util.ServiceLoaderUtil

interface RuleEntryCodecAdapter {
    val codec: Codec<RuleEntryDefinition>

    companion object : RuleEntryCodecAdapter by ServiceLoaderUtil.findService(RuleEntryCodecAdapter::class.java)
}
