package settingdust.mod_sets.v20_1.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;

public class ComponentAdapter implements settingdust.mod_sets.game.util.ComponentAdapter {
    private static final Component.Serializer SERIALIZER = new Component.Serializer();
    private static final Codec<Component> CODEC = Codec.PASSTHROUGH.xmap(
        dynamic -> SERIALIZER.deserialize(dynamic.convert(JsonOps.INSTANCE).getValue(), Component.class, null),
        component -> new Dynamic<>(JsonOps.INSTANCE, SERIALIZER.serialize(component, Component.class, null))
    );

    @Override
    public Codec<Component> codec() {
        return CODEC;
    }
}
