package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient

class ModSetsRulesEntryCreator(private val ruleId: String) : EntryCreator, EntryTransient {
    override fun createEntry(context: EntryCreator.CreatorContext): List<EntryCreator.Creator> {
        ModSetsIngameConfig.refreshRulesConfigsIfNeeded()
        val builder = RuleUiBuilder(context, ModSetsIngameConfig.editRule(ruleId))
        val ruleSet = ModSetsIngameConfig.rules()[ruleId] ?: return listOf()
        builder.ruleSet(RuleUiScope.root(context.scope).child(ruleId), ruleId, ruleSet.text, ruleSet.description, ruleSet.entries)
        return builder.build()
    }
}
