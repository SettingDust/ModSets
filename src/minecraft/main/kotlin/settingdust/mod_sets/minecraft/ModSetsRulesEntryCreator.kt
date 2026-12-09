package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient

class ModSetsRulesEntryCreator(private val ruleId: String) : EntryCreator, EntryTransient {
    override fun createEntry(context: EntryCreator.CreatorContext): List<EntryCreator.Creator> {
        val builder = RuleUiBuilder(context, ModSetsIngameConfig.editRule(ruleId))
        val ruleSet = ModSetsIngameConfig.rules()[ruleId] ?: return listOf()
        if (ModSetsCommonConfig.instance.editMode.get()) {
            val scope = RuleUiScope.root(context.scope)
            builder.editableEntries(scope, ruleSet.entries)
        } else {
            builder.entries(RuleUiScope.root(context.scope), ruleSet.entries)
        }
        return builder.build()
    }
}
