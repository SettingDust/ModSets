package settingdust.mod_sets.minecraft.v26_1.util

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.MultiLineEditBox
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.MultiLineEditBoxFactory
import settingdust.mod_sets.util.MinecraftVersion

class MultiLineEditBoxFactory : MultiLineEditBoxFactory {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    override fun create(
        font: Font,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        placeholder: Component,
        message: Component
    ): MultiLineEditBox = MultiLineEditBox.builder()
        .setX(x)
        .setY(y)
        .setPlaceholder(placeholder)
        .build(font, width, height, message)
}
