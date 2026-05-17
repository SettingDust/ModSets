package settingdust.mod_sets.game.util;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import settingdust.mod_sets.game.data.rule.RuleEntryDefinition;
import settingdust.mod_sets.util.ServiceLoaderUtil;

public interface RuleEntryCodecAdapter {
    Supplier<RuleEntryCodecAdapter> INSTANCE = Suppliers.memoize(() -> ServiceLoaderUtil.findService(RuleEntryCodecAdapter.class));

    static RuleEntryCodecAdapter get() {
        return INSTANCE.get();
    }

    Codec<RuleEntryDefinition> codec();
}