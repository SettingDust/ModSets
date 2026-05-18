package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient

class ModSetsRulesEntryCreator(private val ruleId: String) : EntryCreator, EntryTransient {
    override fun createEntry(context: EntryCreator.CreatorContext): List<EntryCreator.Creator> {
        ModSetsCommonConfig.refresh()
        val builder = RuleUiBuilder(context)
        ModSetsIngameConfig.rules().filterKeys { it == ruleId }.forEach { (id, ruleSet) ->
            builder.ruleSet(RuleUiScope.root(context.scope).child(id), id, ruleSet.text, ruleSet.description, ruleSet.entries)
        }
        return builder.build()
    }
}
