package settingdust.mod_sets.game.data.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.game.util.ComponentAdapter;

import java.util.List;

public record ModSetGroupRuleEntryDefinition(
    Component text,
    Component description,
    List<String> targets,
    boolean collapsed,
    boolean showMods
) implements RuleEntryDefinition {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();

    public static final MapCodec<ModSetGroupRuleEntryDefinition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(ModSetGroupRuleEntryDefinition::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ModSetGroupRuleEntryDefinition::description),
        Codec.STRING.listOf().fieldOf("targets").forGetter(ModSetGroupRuleEntryDefinition::targets),
        Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(ModSetGroupRuleEntryDefinition::collapsed),
        Codec.BOOL.optionalFieldOf("showMods", true).forGetter(ModSetGroupRuleEntryDefinition::showMods)
    ).apply(instance, ModSetGroupRuleEntryDefinition::new));

    public ModSetGroupRuleEntryDefinition {
        if (targets.isEmpty()) throw new IllegalArgumentException("Mod set group rule entry must have at least one target");
    }

    @Override
    public MapCodec<ModSetGroupRuleEntryDefinition> codec() {
        return CODEC;
    }
}
