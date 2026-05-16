package settingdust.mod_sets.game.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.data.ModSetsDisabledMods;
import settingdust.mod_sets.game.util.ComponentAdapter;

import java.util.List;
import java.util.Set;

public record ModSet(
    Component text,
    Component description,
    Set<String> mods
) {
    private static final Codec<Component> COMPONENT = ComponentAdapter.get().codec();
    private static final Codec<Set<String>> MODS = Codec.STRING.listOf().xmap(Set::copyOf, List::copyOf);

    public static final Codec<ModSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        COMPONENT.fieldOf("text").forGetter(ModSet::text),
        COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ModSet::description),
        MODS.fieldOf("mods").forGetter(ModSet::mods)
    ).apply(instance, ModSet::new));

    public boolean isDisabled() {
        return mods().stream().anyMatch(mod -> ModSetsDisabledMods.disabledMods().contains(mod));
    }

    public void disableMods() {
        ModSetsDisabledMods.disabledMods().addAll(mods());
    }

    public void enableMods() {
        ModSetsDisabledMods.disabledMods().removeAll(mods());
    }
}
