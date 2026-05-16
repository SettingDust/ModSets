package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;

import java.util.LinkedHashMap;
import java.util.Map;

public interface RuleEntryDefinition {
    Map<String, Codec<? extends RuleEntryDefinition>> CODECS = createCodecs();

    Codec<RuleEntryDefinition> CODEC = Codec.STRING.dispatch(
        "type",
        RuleEntryDefinition::typeOf,
        type -> CODECS.getOrDefault(type, Codec.error(() -> "Unknown rule entry type " + type))
    );

    private static Map<String, Codec<? extends RuleEntryDefinition>> createCodecs() {
        var codecs = new LinkedHashMap<String, Codec<? extends RuleEntryDefinition>>();
        codecs.put("label", LabelRuleEntryDefinition.CODEC);
        codecs.put("toggle", ToggleRuleEntryDefinition.CODEC);
        codecs.put("choice", ChoiceRuleEntryDefinition.CODEC);
        codecs.put("mod_set_group", ModSetGroupRuleEntryDefinition.CODEC);
        codecs.put("group", GroupRuleEntryDefinition.CODEC);
        return Map.copyOf(codecs);
    }

    private static String typeOf(final RuleEntryDefinition entry) {
        return switch (entry) {
            case LabelRuleEntryDefinition ignored -> "label";
            case ToggleRuleEntryDefinition ignored -> "toggle";
            case ChoiceRuleEntryDefinition ignored -> "choice";
            case ModSetGroupRuleEntryDefinition ignored -> "mod_set_group";
            case GroupRuleEntryDefinition ignored -> "group";
            default -> throw new IllegalArgumentException("Unknown rule entry class " + entry.getClass().getName());
        };
    }
}
