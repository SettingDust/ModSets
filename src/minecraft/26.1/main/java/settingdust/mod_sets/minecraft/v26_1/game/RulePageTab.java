package settingdust.mod_sets.minecraft.v26_1.game;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import me.fzzyhmstrs.fzzy_config.util.RenderUtil;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import settingdust.mod_sets.minecraft.RuleTabButton;

public final class RulePageTab extends RuleTabButton {
    // 26.3 moved menu rendering out of TabButton; both versions use the same sprites.
    private static final WidgetSprites SPRITES = new WidgetSprites(
        Identifier.withDefaultNamespace("widget/tab_selected"),
        Identifier.withDefaultNamespace("widget/tab"),
        Identifier.withDefaultNamespace("widget/tab_selected_highlighted"),
        Identifier.withDefaultNamespace("widget/tab_highlighted")
    );

    public RulePageTab(Component label, int width, boolean selected, Runnable open) {
        super(label, width, selected, open);
    }

    public void drawBar(GuiGraphicsExtractor graphics, int screenWidth) {
        if (!isSelected()) return;
        int y = getY() + getHeight() - 2;
        int right = getX() + getWidth();
        RenderUtil.INSTANCE.drawTex(graphics, Screen.HEADER_SEPARATOR, 0, y, 0.0F, 0.0F, getX(), 2, 32, 2);
        RenderUtil.INSTANCE.drawTex(graphics, Screen.HEADER_SEPARATOR, right, y, 0.0F, 0.0F, screenWidth - right, 2, 32, 2);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean selected = isSelected();
        // Fzzy resolves the version-specific RenderPipeline type (RenderPearl since 26.3).
        RenderUtil.INSTANCE.drawTex(graphics, SPRITES.get(selected, isHoveredOrFocused()),
            getX(), getY(), getWidth(), getHeight());
        if (selected) {
            Screen.extractMenuBackgroundTexture(graphics, Screen.MENU_BACKGROUND,
                getX() + 2, getY() + 2, 0.0F, 0.0F, getWidth() - 4, getHeight() - 2);
            int underlineWidth = Math.min(Minecraft.getInstance().font.width(getMessage()), getWidth() - 4);
            int left = getX() + (getWidth() - underlineWidth) / 2;
            graphics.fill(left, getBottom() - 2, left + underlineWidth, getBottom() - 1, -1);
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
