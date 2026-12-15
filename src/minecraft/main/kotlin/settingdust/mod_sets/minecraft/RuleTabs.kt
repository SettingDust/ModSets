package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.util.ServiceLoaderUtil
import settingdust.mod_sets.util.LoaderAdapter
import java.util.function.Function

interface RuleScreenFactory {
    fun create(scope: String): Screen

    fun create(scope: String, parent: Screen?): Screen = create(scope)

    fun screenIdentifier(): String
}

object RuleTabs {
    private const val FANCY_MENU_SCREEN_FACTORY = "de.keksuccino.fancymenu.customization.screen.ScreenInstanceFactory"

    @JvmStatic fun pages(): List<Config> {
        val rules = ModSetsIngameConfig.rulePages().map { it as Config }.sortedBy { it.translationKey() }
        val common = ModSetsCommonConfig.instance
        return if (common.developerMode.get()) rules + (common as Config) else rules
    }

    private val screenFactory by lazy { ServiceLoaderUtil.findService(RuleScreenFactory::class.java) }
    private val provider by lazy {
        ConfigApi.registerScreenProvider(ModSets.ID) { _, scope ->
            val pages = pages()
            val page = if (scope == ModSets.ID) pages.firstOrNull() else pages.find { it.translationKey() == scope }
            page?.let { screenFactory.create(it.translationKey()) }
        }
    }

    fun register() {
        if (pages().isEmpty()) return
        provider
        registerFancyMenuScreens()
    }

    @JvmStatic
    fun fancyMenuIdentifierScopes(ruleScopes: Set<String>? = null): Map<String, String> {
        val identifiers = linkedMapOf(
            ModSets.ID to ModSets.ID,
            screenFactory.screenIdentifier() to ModSets.ID,
        )
        val scopes = ruleScopes ?: pages().map { it.translationKey() }.toSet()
        scopes.forEach { scope -> identifiers[scope] = scope }
        ModSetsIngameConfig.rules().keys.forEach { ruleId ->
            val scope = ModSetsRulesConfig.ruleScope(ruleId)
            identifiers[scope] = scope
        }
        return identifiers
    }

    private fun registerFancyMenuScreens() {
        if (!LoaderAdapter.get().isModLoaded("fancymenu")) return

        runCatching {
            val screenFactoryClass = Class.forName(FANCY_MENU_SCREEN_FACTORY, true, Thread.currentThread().contextClassLoader)
            val registerProvider = screenFactoryClass.getMethod(
                "registerContextAwareScreenProvider",
                String::class.java,
                Function::class.java,
            )
            val identifiers = fancyMenuIdentifierScopes()
            ModSets.LOGGER.info("Registering FancyMenu Mod Sets scopes: {}", identifiers.keys.joinToString())
            ModSetsIngameConfig.rules().keys.forEach { ruleId ->
                ModSets.LOGGER.info("Mod Sets rule scope: {}", ModSetsRulesConfig.ruleScope(ruleId))
            }
            identifiers.forEach { (identifier, scope) ->
                val screenProvider = Function<Any, Screen?> { context ->
                    val availablePages = pages()
                    val page = if (scope == ModSets.ID) availablePages.firstOrNull()
                    else availablePages.firstOrNull { page ->
                        page.translationKey() == scope
                    }
                    page?.let {
                        val parent = context.javaClass.getMethod("parentScreen").invoke(context) as? Screen
                        screenFactory.create(it.translationKey(), parent)
                    }
                }
                registerProvider.invoke(null, identifier, screenProvider)
            }
        }.onFailure { ModSets.LOGGER.warn("Failed to register Mod Sets screens with FancyMenu", it) }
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
