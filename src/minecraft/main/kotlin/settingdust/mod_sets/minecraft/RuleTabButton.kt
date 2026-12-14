package settingdust.mod_sets.minecraft

import net.minecraft.client.gui.components.TabButton
import net.minecraft.client.gui.components.tabs.GridLayoutTab
import net.minecraft.client.gui.components.tabs.TabManager
import net.minecraft.network.chat.Component

fun interface RuleTabButtonFactory {
    fun create(label: Component, width: Int, selected: Boolean, open: Runnable): RuleTabButton
}

abstract class RuleTabButton private constructor(
    private val manager: TabManager, private val page: GridLayoutTab, width: Int,
    private val selected: Boolean, private val open: Runnable
) : TabButton(manager, page, width, HEIGHT) {
    constructor(label: Component, width: Int, selected: Boolean, open: Runnable) :
        this(TabManager({}, {}), GridLayoutTab(label), width, selected, open)

    final override fun isSelected(): Boolean = selected

    protected fun selectTab() {
        if (selected) return
        manager.setCurrentTab(page, true)
        open.run()
    }

    companion object {
        const val HEIGHT = 24
    }
}
