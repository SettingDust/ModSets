package settingdust.mod_sets.minecraft.v20_1.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import settingdust.mod_sets.minecraft.RuleTabs;

@Mixin(targets = "me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager", remap = false)
abstract class RuleTabRootMixin {
    @ModifyVariable(method = "provideScopedScreen", at = @At("HEAD"), argsOnly = true)
    private String modSetsFirstTab(String scope) {
        return RuleTabs.initialScope(scope);
    }
}
