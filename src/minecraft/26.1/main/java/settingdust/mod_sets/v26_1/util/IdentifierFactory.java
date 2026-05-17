package settingdust.mod_sets.v26_1.util;

import net.minecraft.resources.Identifier;
import settingdust.mod_sets.game.util.CommonIdentifier;
import settingdust.mod_sets.util.MinecraftVersion;

public class IdentifierFactory implements settingdust.mod_sets.game.util.IdentifierFactory {
    public IdentifierFactory() {
        MinecraftVersion.V261.requireCurrent();
    }

    @Override
    public CommonIdentifier create(String namespace, String path) {
        return (CommonIdentifier) (Object) Identifier.fromNamespaceAndPath(namespace, path);
    }

    @Override
    public CommonIdentifier parse(String value) {
        return (CommonIdentifier) (Object) Identifier.parse(value);
    }
}
