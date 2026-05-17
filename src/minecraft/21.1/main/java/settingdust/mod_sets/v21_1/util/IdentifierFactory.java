package settingdust.mod_sets.v21_1.util;

import net.minecraft.resources.ResourceLocation;
import settingdust.mod_sets.game.util.CommonIdentifier;
import settingdust.mod_sets.util.MinecraftVersion;

public class IdentifierFactory implements settingdust.mod_sets.game.util.IdentifierFactory {
    public IdentifierFactory() {
        MinecraftVersion.V1211.requireCurrent();
    }

    @Override
    public CommonIdentifier create(String namespace, String path) {
        return (CommonIdentifier) (Object) ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    @Override
    public CommonIdentifier parse(String value) {
        return (CommonIdentifier) (Object) ResourceLocation.parse(value);
    }
}
