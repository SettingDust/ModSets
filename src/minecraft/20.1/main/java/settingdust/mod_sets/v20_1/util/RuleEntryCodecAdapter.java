package settingdust.mod_sets.v20_1.util;

import com.mojang.serialization.Codec;
import settingdust.mod_sets.game.data.rule.RuleEntryDefinition;
import settingdust.mod_sets.util.MinecraftVersion;

public class RuleEntryCodecAdapter implements settingdust.mod_sets.game.util.RuleEntryCodecAdapter {
    public RuleEntryCodecAdapter() {
        MinecraftVersion.V1201.requireCurrent();
    }

    @Override
    public Codec<RuleEntryDefinition> codec() {
        return Codec.STRING.dispatch(
            "type",
            entry -> RuleEntryDefinition.CODECS.inverse().get(entry.codec()),
            id -> RuleEntryDefinition.CODECS.get(id).codec()
        );
    }
}