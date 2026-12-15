package settingdust.mod_sets.minecraft.v26_3.game

import net.minecraft.client.Minecraft
import settingdust.mod_sets.minecraft.v26_1.game.ScreenOwner
import settingdust.mod_sets.util.MinecraftVersion.Range

class GuiScreenOwner : ScreenOwner {
    override val range = Range.between("26.2", "27")

    override fun capture(client: Minecraft): () -> Unit {
        val gui = client.gui
        val parent = gui.screen()
        return { gui.setScreen(parent) }
    }
}
