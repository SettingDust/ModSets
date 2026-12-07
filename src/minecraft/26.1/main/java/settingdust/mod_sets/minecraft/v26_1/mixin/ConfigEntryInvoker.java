package settingdust.mod_sets.minecraft.v26_1.mixin;

import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import settingdust.mod_sets.minecraft.PropertyWidgetHeight;

@Mixin(value = ConfigEntry.class, remap = false)
public interface ConfigEntryInvoker extends PropertyWidgetHeight {
    @Override
    @Invoker("setH")
    void modSetsSetPropertyHeight(int height);
}
