@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER", "DEPRECATION")

package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.screen.PopupWidgetScreen
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.ChangesWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component

abstract class ModSetsConfigScreen(
    private var scope: String,
    private val factory: RuleTabButtonFactory
) : PopupWidgetScreen(Component.literal("ModSets")) {
    private val session = ModSetsConfigSession()
    private val pages = RuleTabs.pages()
    private val queries = mutableMapOf<String, String>()
    protected lateinit var selectedTab: RuleTabButton
    private lateinit var searchField: AbstractWidget

    protected fun shortcut(key: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
        if (activeWidget() != null) return false
        for (action in ContextType.getRelevantContext(key, ContextInput.KEYBOARD, ctrl, shift, alt)) {
            when (action) {
                ContextType.FIND -> setFocused(searchField)
                ContextType.SAVE -> session.manager(scope).apply(false)
                ContextType.UNDO -> session.manager(scope).revertLast()
                ContextType.FULL_EXIT -> onClose()
                else -> continue
            }
            return true
        }
        return false
    }

    protected abstract fun placeList(list: DynamicListWidget, height: Int, left: Int)
    protected abstract fun restartIcon(tooltip: Component): AbstractWidget
    protected abstract fun returnToParent()

    final override fun init() {
        super.init()
        val list = session.list(scope)
        val manager = session.manager(scope)
        placeList(list, height - RuleTabButton.HEIGHT - 36, width / 2 - 160)
        addRenderableWidget(list)
        selectedTab = RuleTabs.header(pages, scope, width, factory, { next ->
            scope = next
            rebuildWidgets()
        }) { addRenderableWidget(it) }

        val restart = pages.any { it is ModSetsRulesConfig && it.translationKey() == scope } &&
            !ModSetsCommonConfig.instance.editMode.get()
        val left = (width - 296) / 2
        fun footer(widget: AbstractWidget, x: Int) {
            widget.x = left + x
            widget.y = height - 28
            addRenderableWidget(widget)
        }
        val pageScope = scope
        val searchWidth = if (restart) 106 else 130
        val search = NavigableTextFieldWidget(font, searchWidth, 20, Component.translatable("fc.config.search.desc"))
        searchField = search
        search.setMaxLength(100)
        search.setTooltip(Tooltip.create(Component.translatable("fc.config.search.desc")))
        // The cached list already has this filter and scroll offset. Do not search again on resize.
        queries[pageScope]?.let { search.setValue(it) }
        search.setResponder { query ->
            queries[pageScope] = query
            val count = list.search(query)
            search.setTextColor(if (count > 0) -1 else if (count == 0) -43691 else -256)
        }
        footer(search, 0)
        footer(ChangesWidget(scope, { width }, manager), searchWidth + 4)
        footer(CustomButtonWidget.builder(CommonComponents.GUI_DONE) { onClose() }.size(78, 20).build(), searchWidth + 88)
        if (restart) footer(restartIcon(Component.translatable("mod_sets.rules.restart").withStyle(ChatFormatting.RED)), 276)
    }

    final override fun onClose() {
        session.close()
        returnToParent()
    }
}
