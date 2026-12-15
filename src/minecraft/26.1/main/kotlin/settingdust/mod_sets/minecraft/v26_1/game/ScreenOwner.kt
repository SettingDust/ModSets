package settingdust.mod_sets.minecraft.v26_1.game

import net.minecraft.client.Minecraft
import settingdust.mod_sets.util.MinecraftVersion.Range

interface ScreenOwner {
    val range: Range
    fun capture(client: Minecraft): () -> Unit
}

class MinecraftScreenOwner : ScreenOwner {
    override val range = Range.between("26.1", "27")

    override fun capture(client: Minecraft): () -> Unit {
        val parent = client.screen
        return { client.setScreen(parent) }
    }
}
