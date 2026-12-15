
package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.screen.PopupWidgetScreen
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextHandler
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.ContextProvider
import me.fzzyhmstrs.fzzy_config.screen.context.ContextResultBuilder
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.Popups
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component

abstract class ModSetsConfigScreen(
    private var scope: String,
    private val factory: RuleTabButtonFactory
) : PopupWidgetScreen(Component.literal("ModSets")), ContextHandler, ContextProvider {
    private val session = ModSetsConfigSession()
    private lateinit var activePage: FzzyPageAdapter.Page
    private val queries = mutableMapOf<String, String>()
    protected lateinit var selectedTab: RuleTabButton
    private lateinit var searchField: AbstractWidget

    protected fun shortcut(key: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
        if (activeWidget() != null) return false
        val actions = ContextType.getRelevantContext(key, ContextInput.KEYBOARD, ctrl, shift, alt)
        if (actions.isEmpty()) return false
        val target = getFocused() as? AbstractWidget ?: activePage.list
        val position = Position.fromWidget(target, ContextInput.KEYBOARD)
        return actions.any { handleContext(it, position) }
    }

    protected fun clickContext(x: Double, y: Double, button: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
        if (activeWidget() != null) return false
        val actions = ContextType.getRelevantContext(button, ContextInput.MOUSE, ctrl, shift, alt)
        if (actions.isEmpty()) return false
        val position = Position(ContextInput.MOUSE, x.toInt(), y.toInt(), 0, 0, width, height, width, height)
        return actions.any { handleContext(it, position) }
    }

    final override fun handleContext(contextType: ContextType, position: Position): Boolean {
        when (contextType) {
            ContextType.CONTEXT_MOUSE, ContextType.CONTEXT_KEYBOARD -> {
                val builder = ContextProvider.empty(position)
                provideContext(builder)
                Popups.openContextMenuPopup(builder)
            }
            ContextType.INFO -> FzzyPageAdapter.openInfo(this)
            ContextType.FIND -> setFocused(searchField)
            ContextType.SAVE -> activePage.manager.apply(false)
            ContextType.UNDO -> activePage.manager.revertLast()
            ContextType.FULL_EXIT -> onClose()
            else -> {
                // Keep text editing shortcuts and Home/End in the search box.
                if (position.contextInput == ContextInput.KEYBOARD && getFocused() === searchField) return false
                return activePage.list.handleContext(contextType, position)
            }
        }
        return true
    }

    final override fun provideContext(builder: ContextResultBuilder) {
        val position = builder.position()
        val target = if (position.contextInput == ContextInput.MOUSE) {
            children().firstOrNull { it.isMouseOver(position.mX.toDouble(), position.mY.toDouble()) }
        } else getFocused() ?: activePage.list
        (target as? ContextProvider)?.provideContext(builder)
        val save = ContextAction.Builder(Component.translatable("fc.button.save")) { activePage.manager.apply(false); true }
            .active { activePage.manager.hasChanges() }.icon(TextureDeco.CONTEXT_SAVE)
        val find = ContextAction.Builder(Component.translatable("fc.config.search")) { setFocused(searchField); true }
            .icon(TextureDeco.CONTEXT_FIND)
        builder.add(ContextResultBuilder.CONFIG, ContextType.SAVE, save)
        builder.add(ContextResultBuilder.CONFIG, ContextType.FIND, find)
    }

    protected abstract fun placeList(list: DynamicListWidget, height: Int, left: Int)
    protected abstract fun restartIcon(tooltip: Component): AbstractWidget
    protected abstract fun returnToParent()

    final override fun init() {
        super.init()
        val pages = RuleTabs.pages()
        val config = pages.firstOrNull { it.translationKey() == scope } ?: pages.firstOrNull() ?: return onClose()
        scope = config.translationKey()
        val page = session.page(config)
        activePage = page
        val list = page.list
        placeList(list, height - RuleTabButton.HEIGHT - 36, width / 2 - 160)
        addRenderableWidget(list)
        selectedTab = RuleTabs.header(pages, scope, width, factory, { next ->
            scope = next
            rebuildWidgets()
        }) { addRenderableWidget(it) }

        val restart = config is ModSetsRulesConfig &&
            !ModSetsCommonConfig.instance.editMode.get()
        val left = (width - 296) / 2
        fun footer(widget: AbstractWidget, x: Int) {
            widget.x = left + x
            widget.y = height - 28
            addRenderableWidget(widget)
        }
        val pageScope = scope
        val searchWidth = if (restart) 106 else 130
        val search = FzzyPageAdapter.search(font, searchWidth)
        searchField = search
        search.setMaxLength(100)
        search.setTooltip(Tooltip.create(Component.translatable("fc.config.search.desc")))
        fun filter(query: String) {
            val count = list.search(query)
            queries[pageScope] = query
            page.query = query
            page.searchColor = if (count > 0) -1 else if (count == 0) -43691 else -256
            search.setTextColor(page.searchColor)
        }
        // Reapply the filter only to a replacement list; searching resets the scroll offset.
        val query = queries[pageScope].orEmpty()
        search.setValue(query)
        if (page.query != query) filter(query)
        search.setTextColor(page.searchColor)
        search.setResponder(::filter)
        footer(search, 0)
        footer(FzzyPageAdapter.changes(scope, { width }, page.manager), searchWidth + 4)
        footer(CustomButtonWidget.builder(CommonComponents.GUI_DONE) { onClose() }.size(78, 20).build(), searchWidth + 88)
        if (restart) footer(restartIcon(Component.translatable("mod_sets.rules.restart").withStyle(ChatFormatting.RED)), 276)
    }

    final override fun onClose() {
        session.close()
        returnToParent()
    }
}
