package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

import java.util.List;

public record RuleSetDefinition(
    Component text,
    Component description,
    List<RuleEntryDefinition> entries
) {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();

    public static final Codec<RuleSetDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(RuleSetDefinition::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(RuleSetDefinition::description),
        RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(RuleSetDefinition::entries)
    ).apply(instance, RuleSetDefinition::new));
}
