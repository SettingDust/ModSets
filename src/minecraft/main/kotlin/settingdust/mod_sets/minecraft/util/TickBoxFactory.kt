package settingdust.mod_sets.minecraft.util

import net.minecraft.client.gui.components.AbstractWidget
import settingdust.mod_sets.util.ServiceLoaderUtil

interface TickBoxFactory {
    fun create(checked: () -> Boolean, toggle: () -> Unit): AbstractWidget

    companion object : TickBoxFactory by ServiceLoaderUtil.findService(TickBoxFactory::class.java)
}

fun AbstractWidget.drawTickBox(checked: Boolean, fill: (Int, Int, Int, Int, Int) -> Unit) {
    val left = x + width - 15
    val top = y + (height - 10) / 2
    val color = when {
        !active -> 0xff888888.toInt()
        isHoveredOrFocused -> -1
        else -> 0xffcccccc.toInt()
    }
    fill(left, top, left + 10, top + 1, color)
    fill(left, top + 9, left + 10, top + 10, color)
    fill(left, top + 1, left + 1, top + 9, color)
    fill(left + 9, top + 1, left + 10, top + 9, color)
    if (checked) fill(left + 2, top + 2, left + 8, top + 8, color)
}
