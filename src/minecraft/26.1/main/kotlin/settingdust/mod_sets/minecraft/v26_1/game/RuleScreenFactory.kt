package settingdust.mod_sets.minecraft.v26_1.game

import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.ModSetsConfigScreen
import settingdust.mod_sets.util.MinecraftVersion

class RuleScreenFactory : settingdust.mod_sets.minecraft.RuleScreenFactory {
    init { MinecraftVersion.V261.requireCurrent() }

    override fun create(scope: String): Screen = create(scope, currentParent())

    override fun create(scope: String, parent: Screen?): Screen = RuleScreen(scope, parent)

    override fun screenIdentifier(): String = RuleScreen::class.java.name
}

private fun currentParent(): Screen? {
    val gui = Minecraft.getInstance().gui
    val current = gui.javaClass.methods.firstOrNull { it.name == "screen" && it.parameterCount == 0 }
    return if (current == null) Minecraft.getInstance().screen else current.invoke(gui) as Screen?
}

private class RuleScreen(scope: String, private val parent: Screen?) : ModSetsConfigScreen(scope, ::RulePageTab) {
    // In 26.3 screen ownership moved to Gui. This adapter also runs on 26.1.
    private val gui = Minecraft.getInstance().gui
    private val current = gui.javaClass.methods.firstOrNull { it.name == "screen" && it.parameterCount == 0 }

    override fun returnToParent() {
        if (current == null) Minecraft.getInstance().setScreen(parent)
        else gui.javaClass.getMethod("setScreen", Screen::class.java).invoke(gui, parent)
    }

    override fun placeList(list: DynamicListWidget, height: Int, left: Int) {
        list.setRectangle(320, height, left, 24)
    }

    override fun restartIcon(tooltip: Component) = CustomButtonWidget.builder(tooltip) {}
        .size(20, 20).noMessage().texture(Action.RESTART.sprite).active(false).tooltip(tooltip).build()

    override fun keyPressed(input: net.minecraft.client.input.KeyEvent): Boolean =
        shortcut(input.key(), input.hasControlDown(), input.hasShiftDown(), input.hasAltDown()) || super.keyPressed(input)

    override fun renderContents(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.renderContents(context, mouseX, mouseY, delta)
        (selectedTab as RulePageTab).drawBar(context, width)
    }
}
