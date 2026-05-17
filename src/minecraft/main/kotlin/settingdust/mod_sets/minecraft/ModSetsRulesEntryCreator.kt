package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient

class ModSetsRulesEntryCreator : EntryCreator, EntryTransient {
    override fun createEntry(context: EntryCreator.CreatorContext): List<EntryCreator.Creator> {
        val builder = RuleUiBuilder(context)
        builder.commonGroup(RuleUiScope.root(context.scope).child("common"))
        ModSetsIngameConfig.rules().forEach { (id, ruleSet) ->
            builder.ruleSet(RuleUiScope.root(context.scope).child(id), id, ruleSet.text, ruleSet.description, ruleSet.entries)
        }
        return builder.build()
    }
}
