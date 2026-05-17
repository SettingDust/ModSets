package settingdust.mod_sets.minecraft.util

import com.google.common.base.Suppliers
import com.mojang.serialization.Codec
import settingdust.mod_sets.minecraft.data.rule.RuleEntryDefinition
import settingdust.mod_sets.util.ServiceLoaderUtil

interface RuleEntryCodecAdapter {
    fun codec(): Codec<RuleEntryDefinition>

    companion object {
        private val instance = Suppliers.memoize { ServiceLoaderUtil.findService(RuleEntryCodecAdapter::class.java) }
        @JvmStatic fun get(): RuleEntryCodecAdapter = instance.get()
    }
}