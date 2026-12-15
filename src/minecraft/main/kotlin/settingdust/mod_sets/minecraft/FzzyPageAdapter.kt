@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER", "DEPRECATION")

package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.impl.ConfigSet
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigSingleUpdateManager
import me.fzzyhmstrs.fzzy_config.screen.widget.Popups
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.ChangesWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.Ref
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.util.LinkedList

/** The only page-construction code coupled to Fzzy's internal configuration API. */
internal class FzzyPageAdapter(private val changes: PendingRuleChanges) {
    companion object {
        fun openInfo(screen: Screen) = Popups.openInfoPopup(screen)
        fun search(font: Font, width: Int): EditBox =
            NavigableTextFieldWidget(font, width, 20, Component.translatable("fc.config.search.desc"))
        fun changes(scope: String, width: () -> Int, manager: UpdateManager): AbstractWidget =
            ChangesWidget(scope, { width() }, manager)
    }

    private val copyBuffer = Ref<Any?>(null)

    class Page(
        val list: DynamicListWidget,
        val manager: UpdateManager,
        val rule: ModSetsRulesEntryCreator?,
        private val invalidate: () -> Unit
    ) {
        var query = ""
        var searchColor = -1
        fun release() = invalidate()
    }

    fun create(config: Config, scope: String, player: Boolean): Page {
        var rule: ModSetsRulesEntryCreator? = null
        // All ModSets properties are validated fields with their own defaults. Fzzy only
        // needs a separate base instance when synthesizing validation for raw properties.
        val permissions = ConfigApiImplClient.getPlayerPermissionLevel()
        val manager = ConfigSingleUpdateManager(ConfigSet(config, config, true, false), mutableListOf(), permissions)
        val entries = mutableListOf<EntryCreator.Creator>()
        ConfigApiImpl.walk(config, scope, 1) { _, _, key, field, _, annotations, globals, _ ->
            if (field is ValidatedField<*>) {
                val groups = LinkedList<String>()
                field.setEntryKey(key)
                field.prepare(key, groups, annotations, globals)
                val texts = ConfigApiImplClient.getText(field, key, key.substringAfterLast('.'), annotations, globals)
                val misc = EntryCreator.CreatorContextMisc()
                    .put(EntryCreators.CONFIG, config)
                    .put(EntryCreators.COPY_BUFFER, copyBuffer)
                    .put(EntryCreators.CONTENT_BUFFER, Ref<Any>(field))
                if (player && field is ModSetsRulesEntryCreator) {
                    rule = field
                    changes.attach(field)
                }
                val actions = if (field is ModSetsRulesEntryCreator) field.actions() else emptySet()
                val context = EntryCreator.CreatorContext(key, groups, true, texts, annotations, actions, misc)
                field.setUpdateManager(manager)
                manager.setUpdatableEntry(field)
                entries.addAll(field.createEntry(context))
            }
        }
        // Rules bind dynamic rows in createEntry; snapshot only after those rows exist.
        manager.pushUpdatableStates(scope)
        val list = DynamicListWidget(
            Minecraft.getInstance(), entries.map { it.entry }, 0, 0, 290, 290,
            DynamicListWidget.ListSpec(verticalPadding = 4)
        )
        return Page(list, manager, rule) { manager.invalidatePush() }
    }
}
