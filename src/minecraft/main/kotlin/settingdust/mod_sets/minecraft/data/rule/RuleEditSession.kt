package settingdust.mod_sets.minecraft.data.rule
import net.minecraft.network.chat.Component
import java.nio.file.Path

data class RuleEditSession(val ruleId: String, val path: Path, val ruleSet: RuleSetDefinition) {
    init {
        require(ruleId.isNotBlank()) { "Rule id must not be blank" }
    }
    fun save(): RuleSetDefinition {
        RuleSetDefinition.writeJson(path, ruleSet)
        return RuleSetDefinition.readJson(path)
    }

    fun updateEntry(entryPath: List<Int>, transform: (RuleEntryDefinition) -> RuleEntryDefinition): RuleEditSession =
        copy(ruleSet = ruleSet.copy(entries = updateEntries(ruleSet.entries, entryPath, transform)))

    fun updateEntryText(entryPath: List<Int>, text: Component): RuleEditSession = updateEntry(entryPath) { entry ->
        when (entry) {
            is LabelRuleEntryDefinition -> entry.copy(text = text)
            is ToggleRuleEntryDefinition -> entry.copy(text = text)
            is ChoiceRuleEntryDefinition -> entry.copy(text = text)
            is ModSetGroupRuleEntryDefinition -> entry.copy(text = text)
            is GroupRuleEntryDefinition -> entry.copy(text = text)
            else -> entry
        }
    }

    fun updateEntryDescription(entryPath: List<Int>, description: Component): RuleEditSession = updateEntry(entryPath) { entry ->
        when (entry) {
            is LabelRuleEntryDefinition -> entry.copy(description = description)
            is ToggleRuleEntryDefinition -> entry.copy(description = description)
            is ChoiceRuleEntryDefinition -> entry.copy(description = description)
            is ModSetGroupRuleEntryDefinition -> entry.copy(description = description)
            is GroupRuleEntryDefinition -> entry.copy(description = description)
            else -> entry
        }
    }

    fun updateEntryCollapsed(entryPath: List<Int>, collapsed: Boolean): RuleEditSession = updateEntry(entryPath) { entry ->
        when (entry) {
            is GroupRuleEntryDefinition -> entry.copy(collapsed = collapsed)
            is ModSetGroupRuleEntryDefinition -> entry.copy(collapsed = collapsed)
            else -> entry
        }
    }

    fun updateEntryShowMods(entryPath: List<Int>, showMods: Boolean): RuleEditSession = updateEntry(entryPath) { entry ->
        if (entry is ModSetGroupRuleEntryDefinition) entry.copy(showMods = showMods) else entry
    }

    fun updateEntryTarget(entryPath: List<Int>, target: String): RuleEditSession = updateEntry(entryPath) { entry ->
        if (entry is ToggleRuleEntryDefinition) entry.copy(target = target) else entry
    }

    fun updateEntryTargets(entryPath: List<Int>, targets: List<String>): RuleEditSession = updateEntry(entryPath) { entry ->
        when (entry) {
            is ChoiceRuleEntryDefinition -> entry.copy(targets = targets)
            is ModSetGroupRuleEntryDefinition -> entry.copy(targets = targets)
            else -> entry
        }
    }

    private fun updateEntries(
        entries: List<RuleEntryDefinition>,
        entryPath: List<Int>,
        transform: (RuleEntryDefinition) -> RuleEntryDefinition
    ): List<RuleEntryDefinition> {
        require(entryPath.isNotEmpty()) { "Rule entry path must not be empty" }
        val index = entryPath.first()
        require(index in entries.indices) { "Rule entry path is out of range" }
        return entries.mapIndexed { currentIndex, entry ->
            if (currentIndex != index) return@mapIndexed entry
            if (entryPath.size == 1) return@mapIndexed transform(entry)
            if (entry is GroupRuleEntryDefinition) entry.copy(entries = updateEntries(entry.entries, entryPath.drop(1), transform)) else entry
        }
    }
}
