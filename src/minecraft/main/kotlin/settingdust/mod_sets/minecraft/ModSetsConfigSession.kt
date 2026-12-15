package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.config.Config

/** Keep independent native histories; switching tabs never commits a change. */
internal class ModSetsConfigSession : AutoCloseable {
    private data class EditorOptions(val internalIds: Boolean, val missingTargets: Boolean)
    private class Cached(val config: Config, val editor: EditorOptions?, val page: FzzyPageAdapter.Page)

    private val changes = PendingRuleChanges()
    private val adapter = FzzyPageAdapter(changes)
    private val cache = linkedMapOf<String, Cached>()
    private val suspended = mutableMapOf<String, Cached>()
    private val retired = mutableListOf<ModSetsRulesEntryCreator>()
    private var closed = false

    fun page(config: Config): FzzyPageAdapter.Page {
        check(!closed) { "Configuration session is closed" }
        val scope = config.translationKey()
        val common = ModSetsCommonConfig.instance
        val editor = if (config is ModSetsRulesConfig && common.editMode.get()) {
            EditorOptions(common.showInternalIds.get(), common.showMissingTargets.get())
        } else null

        cache[scope]?.let { old ->
            if (old.config === config && old.editor == editor) return old.page
            val rule = old.page.rule
            if (rule != null && old.page.manager.hasChanges()) {
                suspended[scope] = old
            } else {
                rule?.let(changes::detach)
                old.page.release()
            }
        }

        val pending = suspended[scope]
        val previous = pending?.page?.rule
        // Common toggles take effect before Apply. Never let an editor reset the
        // player fields on the same config instance while they still have edits.
        val sameConfig = pending?.config === config
        if (editor == null && pending != null && sameConfig) {
            suspended.remove(scope)
            cache[scope] = pending
            return pending.page
        }
        val source = if (editor != null && sameConfig && previous != null) {
            (config as ModSetsRulesConfig).create(previous.ruleId) as Config
        } else config
        val page = adapter.create(source, scope, config is ModSetsRulesConfig && editor == null)
        if (previous != null && page.rule != null) {
            changes.transfer(previous, page.rule)
            // Unmatched edits still belong to the old rule until Done.
            retired.add(previous)
            suspended.remove(scope)?.page?.release()
        }
        cache[scope] = Cached(config, editor, page)
        return page
    }

    override fun close() {
        if (closed) return
        closed = true
        changes.saveAll()
        for (cached in cache.values + suspended.values) {
            cached.page.manager.apply(true)
            cached.page.rule?.let(changes::detach)
            cached.page.release()
        }
        retired.forEach(changes::detach)
        retired.clear()
        suspended.clear()
        cache.clear()
    }
}
