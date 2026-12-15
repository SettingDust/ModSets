package settingdust.mod_sets.minecraft.v26_3.game

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import settingdust.mod_sets.minecraft.v26_1.game.ScreenOwner
import settingdust.mod_sets.util.MinecraftVersion.Range

class GuiScreenOwner : ScreenOwner {
    override val range = Range.between("26.2", "27")

    override fun current(client: Minecraft): Screen? = client.gui.screen()
    override fun show(client: Minecraft, screen: Screen?) = client.gui.setScreen(screen)
}
