package settingdust.mod_sets.minecraft

import net.minecraft.client.gui.components.TabButton
import net.minecraft.client.gui.components.tabs.GridLayoutTab
import net.minecraft.client.gui.components.tabs.TabManager
import net.minecraft.network.chat.Component

fun interface RuleTabButtonFactory {
    fun create(label: Component, width: Int, selected: Boolean, open: Runnable): RuleTabButton
}

abstract class RuleTabButton(label: Component, width: Int, private val selected: Boolean, private val open: Runnable) :
    TabButton(TabManager({}, {}), GridLayoutTab(label), width, HEIGHT) {
    final override fun isSelected(): Boolean = selected

    protected fun selectTab() {
        if (!selected) open.run()
    }

    companion object {
        const val HEIGHT = 24
    }
}
