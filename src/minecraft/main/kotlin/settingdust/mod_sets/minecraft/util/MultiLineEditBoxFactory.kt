package settingdust.mod_sets.minecraft.util

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.MultiLineEditBox
import net.minecraft.network.chat.Component
import settingdust.mod_sets.util.ServiceLoaderUtil

interface MultiLineEditBoxFactory {
    fun create(
        font: Font,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        placeholder: Component,
        message: Component
    ): MultiLineEditBox

    companion object : MultiLineEditBoxFactory by ServiceLoaderUtil.findService(MultiLineEditBoxFactory::class.java)
}
