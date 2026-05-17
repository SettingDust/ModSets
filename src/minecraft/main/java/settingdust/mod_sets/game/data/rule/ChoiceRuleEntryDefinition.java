package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

import java.util.List;

public record ChoiceRuleEntryDefinition(
    Component text,
    Component description,
    List<String> targets
) implements RuleEntryDefinition {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();

    public static final MapCodec<ChoiceRuleEntryDefinition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(ChoiceRuleEntryDefinition::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ChoiceRuleEntryDefinition::description),
        Codec.STRING.listOf().fieldOf("targets").forGetter(ChoiceRuleEntryDefinition::targets)
    ).apply(instance, ChoiceRuleEntryDefinition::new));

    public ChoiceRuleEntryDefinition {
        if (targets.isEmpty()) throw new IllegalArgumentException("Choice rule entry must have at least one target");
    }

    @Override
    public MapCodec<ChoiceRuleEntryDefinition> codec() {
        return CODEC;
    }
}
