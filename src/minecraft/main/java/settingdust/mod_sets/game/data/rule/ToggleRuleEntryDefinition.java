package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

public record ToggleRuleEntryDefinition(
    Component text,
    Component description,
    String target
) implements RuleEntryDefinition {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();

    public static final MapCodec<ToggleRuleEntryDefinition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(ToggleRuleEntryDefinition::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ToggleRuleEntryDefinition::description),
        Codec.STRING.fieldOf("target").forGetter(ToggleRuleEntryDefinition::target)
    ).apply(instance, ToggleRuleEntryDefinition::new));

    @Override
    public MapCodec<ToggleRuleEntryDefinition> codec() {
        return CODEC;
    }
}
