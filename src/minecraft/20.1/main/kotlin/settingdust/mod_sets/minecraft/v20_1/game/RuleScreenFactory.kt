package settingdust.mod_sets.minecraft.v20_1.game

import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.ModSetsConfigScreen
import settingdust.mod_sets.util.MinecraftVersion

class RuleScreenFactory : settingdust.mod_sets.minecraft.RuleScreenFactory {
    init { MinecraftVersion.V1201.requireCurrent() }

    override fun create(scope: String): Screen = RuleScreen(scope)
}

private class RuleScreen(scope: String) : ModSetsConfigScreen(scope, ::RulePageTab) {
    private val parent = Minecraft.getInstance().screen

    override fun returnToParent() = Minecraft.getInstance().setScreen(parent)

    override fun placeList(list: DynamicListWidget, height: Int, left: Int) {
        list.setDimensionsAndPosition(320, height, left, 24)
    }

    override fun restartIcon(tooltip: Component) = CustomButtonWidget.builder(tooltip) {}
        .size(20, 20).noMessage().texture(Action.RESTART.sprite).active(false).tooltip(tooltip).build()

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean =
        shortcut(keyCode, hasControlDown(), hasShiftDown(), hasAltDown()) || super.keyPressed(keyCode, scanCode, modifiers)

    override fun onClick(mouseX: Double, mouseY: Double, button: Int): Boolean =
        clickContext(mouseX, mouseY, button, hasControlDown(), hasShiftDown(), hasAltDown()) ||
            super.onClick(mouseX, mouseY, button)

    override fun renderContents(context: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context)
        super.renderContents(context, mouseX, mouseY, delta)
        (selectedTab as RulePageTab).drawBar(context, width)
    }
}
