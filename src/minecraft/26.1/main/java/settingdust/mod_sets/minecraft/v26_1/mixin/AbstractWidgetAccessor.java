package settingdust.mod_sets.minecraft.v26_1.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import settingdust.mod_sets.minecraft.PropertyWidgetHeight;

@Mixin(AbstractWidget.class)
public interface AbstractWidgetAccessor extends PropertyWidgetHeight {
    @Override
    @Accessor("height")
    void modSetsSetPropertyHeight(int height);
}
