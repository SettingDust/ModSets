package settingdust.mod_sets.minecraft.v20_1.game;

import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.minecraft.RuleTabButton;

public final class RulePageTab extends RuleTabButton {
    public RulePageTab(Component label, int width, boolean selected, Runnable open) {
        super(label, width, selected, open);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        selectTab();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!CommonInputs.selected(keyCode)) return false;
        selectTab();
        return true;
    }
}
