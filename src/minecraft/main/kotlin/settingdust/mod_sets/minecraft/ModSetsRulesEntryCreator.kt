package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryParent
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import net.minecraft.network.chat.Component

// Fzzy walks only real config properties on Apply. This transient page is the bridge
// to its dynamic rows; only the rows contribute to the native change count.
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class ModSetsRulesEntryCreator(internal val ruleId: String) : ValidatedBoolean(false), EntryTransient, EntryParent {
    internal val fields = mutableListOf<ValidatedField<*>>()
    internal var changes = PendingRuleChanges()

    override fun actions() = if (ModSetsCommonConfig.instance.editMode.get()) emptySet() else setOf(Action.RESTART)
    override fun changeActions() = if (fields.any { it.peekState() }) setOf(Action.RESTART) else emptySet()

    internal fun bind(key: String, field: ValidatedField<*>) {
        val manager = getUpdateManager() ?: return
        fields.add(field)
        field.setEntryKey(key)
        field.setUpdateManager(object : UpdateManager by manager {
            override fun update(updatable: Updatable, updateMessage: Component) {
                if (field !in fields) return
                changes.record(this@ModSetsRulesEntryCreator, field)
                if (manager.getUpdate(getEntryKey()) == null) {
                    manager.update(this@ModSetsRulesEntryCreator, Action.RESTART.clientPrompt)
                }
                manager.update(updatable, updateMessage)
            }
        })
    }

    override fun pushState() {
        super.pushState()
        changes.reset(this)
        for (field in fields) {
            (field as PlayerRule).refresh()
            field.pushState()
        }
    }

    override fun revert() { /* The manager reverts each changed row independently. */ }

    fun saveChanges() = changes.save(this)

    override fun createEntry(context: EntryCreator.CreatorContext): List<EntryCreator.Creator> {
        fields.clear()
        changes.reset(this)
        setEntryKey(context.scope)
        val builder = RuleUiBuilder(context, ModSetsIngameConfig.editRule(ruleId))
        val ruleSet = ModSetsIngameConfig.rules()[ruleId] ?: return listOf()
        if (ModSetsCommonConfig.instance.editMode.get()) {
            val scope = RuleUiScope.root(context.scope)
            builder.editableEntries(scope, ruleSet.entries)
        } else {
            builder.playerRules = this
            builder.entries(RuleUiScope.root(context.scope), ruleSet.entries)
        }
        return builder.build()
    }
}
