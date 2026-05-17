package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

public record LabelRuleEntryDefinition(
    Component text,
    Component description
) implements RuleEntryDefinition {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();

    public static final MapCodec<LabelRuleEntryDefinition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(LabelRuleEntryDefinition::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(LabelRuleEntryDefinition::description)
    ).apply(instance, LabelRuleEntryDefinition::new));

    @Override
    public MapCodec<LabelRuleEntryDefinition> codec() {
        return CODEC;
    }
}
