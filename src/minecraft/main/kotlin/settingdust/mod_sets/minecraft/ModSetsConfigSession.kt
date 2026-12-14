@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER", "DEPRECATION")

package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.impl.ConfigSet
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigSingleUpdateManager
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.Ref
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.Minecraft
import java.util.LinkedList

/** One native change history and one list per visited tab, including across screen resizes. */
class ModSetsConfigSession : AutoCloseable {
    private class Page(val list: DynamicListWidget, val manager: ConfigSingleUpdateManager)

    private val configs = RuleTabs.pages().associateBy { it.translationKey() }
    private val pages = linkedMapOf<String, Page>()
    private val copyBuffer = Ref<Any?>(null)
    private var closed = false

    fun list(scope: String): DynamicListWidget = page(scope).list
    fun manager(scope: String): UpdateManager = page(scope).manager

    private fun page(scope: String): Page {
        check(!closed) { "Configuration session is closed" }
        return pages.getOrPut(scope) { createPage(configs.getValue(scope), scope) }
    }

    private fun createPage(config: Config, scope: String): Page {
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
        return Page(list, manager)
    }

    override fun close() {
        if (closed) return
        closed = true
        for (page in pages.values) {
            page.manager.apply(true)
            page.manager.invalidatePush()
        }
        pages.clear()
    }
}
