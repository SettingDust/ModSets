package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

import java.util.List;

public record GroupRuleEntryDefinition(
    Component text,
    Component description,
    List<RuleEntryDefinition> entries,
    boolean collapsed
) implements RuleEntryDefinition {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();

    public static final MapCodec<GroupRuleEntryDefinition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(GroupRuleEntryDefinition::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(GroupRuleEntryDefinition::description),
        RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(GroupRuleEntryDefinition::entries),
        Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(GroupRuleEntryDefinition::collapsed)
    ).apply(instance, GroupRuleEntryDefinition::new));

    @Override
    public MapCodec<GroupRuleEntryDefinition> codec() {
        return CODEC;
    }
}
