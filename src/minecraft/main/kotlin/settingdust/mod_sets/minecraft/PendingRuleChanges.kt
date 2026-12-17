@file:Suppress("DEPRECATION")

package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import settingdust.mod_sets.data.ModSetsDisabledMods

/** One edit order across tabs. Fzzy still owns each row’s undo baseline and change history. */
internal class PendingRuleChanges {
    private class Change(
        var owner: ModSetsRulesEntryCreator,
        var field: ValidatedField<*>,
        val ids: MutableSet<String>
    )

    private val pages = mutableSetOf<ModSetsRulesEntryCreator>()
    private val edits = mutableListOf<Change>()

    fun attach(page: ModSetsRulesEntryCreator) {
        page.changes = this
        pages.add(page)
    }

    fun detach(page: ModSetsRulesEntryCreator) {
        reset(page)
        pages.remove(page)
        if (page.changes === this) page.changes = PendingRuleChanges()
    }

    fun reset(page: ModSetsRulesEntryCreator) {
        edits.removeAll { it.owner === page }
    }

    fun record(page: ModSetsRulesEntryCreator, field: ValidatedField<*>) {
        edits.removeAll { it.field === field }
        if (!field.peekState()) return
        val rule = field as PlayerRule
        val ids = if (rule is GroupBooleanRuleEntry) rule.ruleIds.toMutableSet() else
            rule.ruleTargets.flatMapTo(mutableSetOf()) { ModSetsIngameConfig.resolveTarget(it)?.mods.orEmpty() }
        edits.add(Change(page, field, ids))
    }

    /** Rebind matching rows after a rebuild without treating the replay as a newer user edit. */
    fun transfer(old: ModSetsRulesEntryCreator, new: ModSetsRulesEntryCreator) {
        val replacements = new.fields.associateBy { it.getEntryKey() }
        for (edit in edits.filter { it.owner === old && it.field.peekState() }) {
            val source = edit.field
            val target = replacements[source.getEntryKey()] ?: continue
            if (source.javaClass != target.javaClass ||
                (source as PlayerRule).ruleTargets != (target as PlayerRule).ruleTargets) continue
            if (source is GroupBooleanRuleEntry && target is GroupBooleanRuleEntry) {
                if (source.ruleIds != target.ruleIds) continue
                target.setAndUpdate(source.requested ?: continue)
            } else {
                target.trySet(source.get())
                if (target.get() != source.get()) continue
            }
            edits.removeAll { it.field === target }
            edit.owner = new
            edit.field = target
        }
    }

    fun saveAll() = save(null)

    fun save(page: ModSetsRulesEntryCreator?) {
        // Fzzy revert() restores the value without sending an update notification.
        edits.removeAll { !it.field.peekState() }
        if (edits.none { page == null || it.owner === page }) return
        val disabled = ModSetsDisabledMods.disabledMods()
        val result = disabled.toMutableSet()
        val committed = mutableSetOf<String>()
        // A later single-page save supersedes only the overlapping IDs of older edits.
        // Newer unsaved edits and unrelated IDs must still survive until Done.
        for (edit in edits.asReversed()) {
            edit.ids.removeAll(committed)
            if (page != null && edit.owner !== page) continue
            val rule = edit.field as PlayerRule
            // A definition may have changed while this page was suspended. Never
            // interpret a rejected choice or missing target as “enable everything”.
            if (RuleUiState.duplicateChoiceIds(rule.ruleTargets).isNotEmpty()) continue
            val selection = result.intersect(edit.ids).toMutableSet()
            rule.applyTo(selection)
            result.removeAll(edit.ids)
            result.addAll(selection.intersect(edit.ids))
            committed.addAll(edit.ids)
        }
        if (result != disabled) {
            disabled.clear()
            disabled.addAll(result)
            ModSetsDisabledMods.save()
        }
        edits.removeAll { page == null || it.owner === page || it.ids.isEmpty() }
        if (page != null) rebaseOtherPages(page)
    }

    private fun rebaseOtherPages(saved: ModSetsRulesEntryCreator) {
        val pending = edits.associate { it.field to it.field.get() }
        val groups = edits.mapNotNull { edit ->
            val row = edit.field as? GroupBooleanRuleEntry ?: return@mapNotNull null
            row to (row.requested ?: return@mapNotNull null)
        }
        for (page in pages) {
            if (page === saved) continue
            for (field in page.fields) {
                (field as PlayerRule).refresh()
                field.pushState()
                if (field !is GroupBooleanRuleEntry && field in pending) field.trySetQuiet(pending.getValue(field))
            }
        }
        for ((row, value) in groups) row.replay(value)
    }
}
