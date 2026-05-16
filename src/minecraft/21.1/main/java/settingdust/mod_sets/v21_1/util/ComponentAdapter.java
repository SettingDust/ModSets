package settingdust.mod_sets.v21_1.util;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public class ComponentAdapter implements settingdust.mod_sets.game.util.ComponentAdapter {
    @Override
    public Codec<Component> codec() {
        return ComponentSerialization.CODEC;
    }
}
