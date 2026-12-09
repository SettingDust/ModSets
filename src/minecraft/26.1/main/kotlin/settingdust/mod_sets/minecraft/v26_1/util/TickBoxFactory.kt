package settingdust.mod_sets.minecraft.v26_1.util

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.TickBoxFactory
import settingdust.mod_sets.minecraft.util.drawTickBox
import settingdust.mod_sets.util.MinecraftVersion

class TickBoxFactory : TickBoxFactory {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    override fun create(checked: () -> Boolean, toggle: () -> Unit): Button =
        object : Button(0, 0, 20, 20, Component.empty(), { toggle() }, { it.get() }) {
            override fun getMessage(): Component = Component.translatable(if (checked()) "options.on" else "options.off")

            override fun extractContents(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
                drawTickBox(checked(), graphics::fill)
            }
        }
}
