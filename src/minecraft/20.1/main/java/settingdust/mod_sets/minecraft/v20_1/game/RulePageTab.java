package settingdust.mod_sets.minecraft.v20_1.game;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.minecraft.RuleTabButton;

public final class RulePageTab extends RuleTabButton {
    public RulePageTab(Component label, int width, boolean selected, Runnable open) {
        super(label, width, selected, open);
    }

    public void drawBar(GuiGraphics graphics, int screenWidth) {
        if (!isSelected()) return;
        int y = getY() + getHeight() - 2;
        int right = getX() + getWidth();
        graphics.blit(CreateWorldScreen.HEADER_SEPERATOR, 0, y, 0.0F, 0.0F, getX(), 2, 32, 2);
        graphics.blit(CreateWorldScreen.HEADER_SEPERATOR, right, y, 0.0F, 0.0F, screenWidth - right, 2, 32, 2);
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
