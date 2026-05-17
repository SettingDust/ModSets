package settingdust.mod_sets.minecraft.v26_1.mixin;

import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.mod_sets.minecraft.util.CommonIdentifier;

@Mixin(Identifier.class)
public abstract class IdentifierMixin implements CommonIdentifier {
    @Shadow
    public abstract String getNamespace();

    @Shadow
    public abstract String getPath();

    @Override
    public String namespace() {
        return getNamespace();
    }

    @Override
    public String path() {
        return getPath();
    }
}