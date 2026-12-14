package settingdust.mod_sets.minecraft

import net.minecraft.ChatFormatting
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.layouts.GridLayout
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import settingdust.mod_sets.ModSets

interface RuleTabScreen {
    fun modSetsParent(): Screen?
    fun modSetsScope(): String
}

object RuleTabs {
    private fun pages(): List<Config> {
        val rules = ModSetsIngameConfig.rulePages().map { it as Config }.sortedBy { it.translationKey() }
        val common = ModSetsCommonConfig.instance
        return if (common.developerMode.get()) rules + (common as Config) else rules
    }

    @JvmStatic fun initialScope(scope: String): String =
        if (scope == ModSets.ID) pages().firstOrNull()?.translationKey() ?: scope else scope

    @JvmStatic fun parent(scope: String, previous: Screen?): Screen? {
        if (previous !is RuleTabScreen || !scope.startsWith("${ModSets.ID}.")) return previous
        val scopes = pages().map { it.translationKey() }
        return if (scope in scopes && previous.modSetsScope() in scopes) previous.modSetsParent() else previous
    }

    @JvmStatic fun addHeader(scope: String, width: Int, header: HeaderAndFooterLayout, factory: RuleTabButtonFactory): RuleTabButton? {
        if (!scope.startsWith("${ModSets.ID}.")) return null
        val pages = pages()
        val selected = pages.indexOfFirst { it.translationKey() == scope }
        if (selected < 0) return null
        header.setHeaderHeight(RuleTabButton.HEIGHT)
        val row = header.addToHeader(GridLayout())
        val available = (width - 16).coerceAtLeast(70)
        val visible = ((available - 44) / 84).coerceIn(1, pages.size)
        val start = (selected / visible) * visible
        val end = minOf(start + visible, pages.size)
        val overflow = visible < pages.size
        val tabWidth = ((available - (if (overflow) 44 else 0)) / visible).coerceIn(20, 140)
        fun add(index: Int, label: Component, column: Int, size: Int, enabled: Boolean) {
            val button = CustomButtonWidget.builder(label) { ConfigApi.openScreen(pages[index].translationKey()) }
                .size(size, 20).active(enabled).tooltip(label).build()
            row.addChild(button, 0, column)
        }
        if (overflow) add((start - 1).coerceAtLeast(0), Component.literal("‹"), 0, 20, start > 0)
        var selectedButton: RuleTabButton? = null
        for (index in start until end) {
            val page = pages[index]
            val label = page.translation("Common")
            val button = factory.create(label, tabWidth, index == selected) { ConfigApi.openScreen(page.translationKey()) }
            button.setTooltip(Tooltip.create(label))
            row.addChild(button, 0, index - start + 1)
            if (index == selected) selectedButton = button
        }
        if (overflow) add(end.coerceAtMost(pages.lastIndex), Component.literal("›"), visible + 1, 20, end < pages.size)
        return selectedButton
    }

    @JvmStatic fun showRestart(scope: String): Boolean =
        scope.startsWith("${ModSets.ID}.") &&
            ModSetsIngameConfig.rulePages().any { (it as Config).translationKey() == scope } &&
            !ModSetsCommonConfig.instance.editMode.get()

    @JvmStatic fun restartTooltip(original: java.util.function.Function<Boolean, Component>) =
        java.util.function.Function<Boolean, Component> { active ->
            if (active) original.apply(true)
            else Component.translatable("mod_sets.rules.restart").withStyle(ChatFormatting.RED)
        }
}
