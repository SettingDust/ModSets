package settingdust.mod_sets.game.data.rule;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import settingdust.mod_sets.game.util.RuleEntryCodecAdapter;

public interface RuleEntryDefinition {
    BiMap<String, MapCodec<? extends RuleEntryDefinition>> CODECS = createCodecs();

    Codec<RuleEntryDefinition> CODEC = RuleEntryCodecAdapter.get().codec();

    private static BiMap<String, MapCodec<? extends RuleEntryDefinition>> createCodecs() {
        var map = HashBiMap.<String, MapCodec<? extends RuleEntryDefinition>>create();
        map.put("label", LabelRuleEntryDefinition.CODEC);
        map.put("toggle", ToggleRuleEntryDefinition.CODEC);
        map.put("choice", ChoiceRuleEntryDefinition.CODEC);
        map.put("mod_set_group", ModSetGroupRuleEntryDefinition.CODEC);
        map.put("group", GroupRuleEntryDefinition.CODEC);
        return map;
    }

    MapCodec<? extends RuleEntryDefinition> codec();
}
