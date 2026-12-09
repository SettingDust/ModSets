package settingdust.mod_sets.minecraft.v26_1.game;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import settingdust.mod_sets.minecraft.RuleTabButton;

public final class RulePageTab extends RuleTabButton {
    public RulePageTab(Component label, int width, boolean selected, Runnable open) {
        super(label, width, selected, open);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean selected = isSelected();
        int top = getY() + (selected ? 0 : 3);
        int edge = isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF888888;
        graphics.fill(getX(), top, getRight(), getBottom(), selected ? 0xD0222222 : 0xC0121212);
        graphics.fill(getX(), top, getRight(), top + 1, edge);
        graphics.fill(getX(), top + 1, getX() + 1, getBottom(), edge);
        graphics.fill(getRight() - 1, top + 1, getRight(), getBottom(), edge);
        if (selected) {
            int underlineWidth = Math.min(Minecraft.getInstance().font.width(getMessage()), getWidth() - 4);
            int left = getX() + (getWidth() - underlineWidth) / 2;
            graphics.fill(left, getBottom() - 2, left + underlineWidth, getBottom() - 1, -1);
        } else {
            graphics.fill(getX(), getBottom() - 1, getRight(), getBottom(), edge);
        }
        graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE)
            .acceptScrollingWithDefaultCenter(getMessage(), getX() + 1, getRight() - 1,
                getY() + (selected ? 0 : 3), getBottom());
        handleCursor(graphics);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        selectTab();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!event.isSelection()) return false;
        selectTab();
        return true;
    }
}
