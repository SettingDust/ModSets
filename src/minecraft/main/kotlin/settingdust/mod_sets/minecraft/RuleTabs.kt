package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.util.LoaderAdapter
import settingdust.mod_sets.util.ServiceLoaderUtil

interface RuleScreenFactory {
    val screenIdentifier: String
    fun currentScreen(): Screen?
    fun create(scope: String, parent: Screen? = currentScreen()): Screen
}

object RuleTabs {
    @JvmStatic fun pages(): List<Config> {
        val rules = ModSetsIngameConfig.rulePages().map { it as Config }.sortedBy { it.translationKey() }
        val common = ModSetsCommonConfig.instance
        return if (common.developerMode.get()) rules + (common as Config) else rules
    }

    private val provider by lazy {
        val factory = ServiceLoaderUtil.findService(RuleScreenFactory::class.java)
        ConfigApi.registerScreenProvider(ModSets.ID) { _, scope ->
            resolve(scope)?.let { factory.create(it) }
        }
        LoaderAdapter.get().modVersion("fancymenu")?.let { version ->
            FancyMenuIntegration.register(version, factory, pages().map { it.translationKey() })
        }
    }

    internal fun resolve(scope: String): String? {
        val pages = pages()
        val page = if (scope == ModSets.ID) pages.firstOrNull() else pages.find { it.translationKey() == scope }
        return page?.translationKey()
    }

    fun register() {
        if (pages().isNotEmpty()) provider
    }

    fun header(pages: List<Config>, scope: String, width: Int, factory: RuleTabButtonFactory,
               select: (String) -> Unit, add: (AbstractWidget) -> Unit): RuleTabButton {
        val selected = pages.indexOfFirst { it.translationKey() == scope }
        val available = (width - 16).coerceAtLeast(70)
        val overflow = pages.size * 84 > available
        val arrows = if (overflow) 44 else 0
        val visible = ((available - arrows) / 84).coerceIn(1, pages.size)
        val start = selected / visible * visible
        val end = minOf(start + visible, pages.size)
        val tabWidth = ((available - arrows) / visible).coerceIn(20, 140)
        val left = (width - (end - start) * tabWidth) / 2
        fun arrow(label: String, index: Int, x: Int) {
            val button = CustomButtonWidget.builder(Component.literal(label)) { select(pages[index].translationKey()) }
                .size(20, 20).active(index in pages.indices).build()
            button.x = x
            button.y = 2
            add(button)
        }
        if (overflow) {
            arrow("‹", start - 1, left - 22)
            arrow("›", end, left + (end - start) * tabWidth + 2)
        }
        lateinit var current: RuleTabButton
        for (index in start until end) {
            val page = pages[index]
            val label = page.translation("Common")
            val button = factory.create(label, tabWidth, index == selected) { select(page.translationKey()) }
            button.x = left + (index - start) * tabWidth
            button.y = 0
            button.setTooltip(Tooltip.create(label))
            add(button)
            if (index == selected) current = button
        }
        return current
    }
}
