package settingdust.mod_sets.minecraft.v26_1.game

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import settingdust.mod_sets.util.MinecraftVersion.Range

interface ScreenOwner {
    val range: Range
    fun current(client: Minecraft): Screen?
    fun show(client: Minecraft, screen: Screen?)
}

class MinecraftScreenOwner : ScreenOwner {
    override val range = Range.between("26.1", "27")

    override fun current(client: Minecraft): Screen? = client.screen
    override fun show(client: Minecraft, screen: Screen?) = client.setScreen(screen)
}
