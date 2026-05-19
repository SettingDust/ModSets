package settingdust.mod_sets.minecraft
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField.Companion.descriptionProvider
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField.Companion.translationProvider
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.network.chat.Component
internal class LabelRuleEntry(text: Component, description: Component?) : ValidatedString(text.string) {
    init {
        applyText(text, description)
    }
    override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget =
        CustomButtonWidget.builder(Component.empty()) {}.width(110).active(false).build()
}
internal class StaticBooleanRuleEntry(value: Boolean, text: Component, description: Component?) : ValidatedBoolean(value) {
    init {
        applyText(text, description)
    }
    override fun widgetEntry(choicePredicate: ChoiceValidator<Boolean>): AbstractWidget =
        super.widgetEntry(choicePredicate).apply { active = false }
}
internal class EditableBooleanRuleEntry(
    value: Boolean,
    text: Component,
    description: Component?,
    private val onChange: (Boolean) -> Unit
) : ValidatedBoolean(value) {
    init {
        applyText(text, description)
    }
    override fun setAndUpdate(input: Boolean) {
        super.setAndUpdate(input)
        onChange(input)
    }
}
internal class EditableStringRuleEntry(
    value: String,
    text: Component,
    description: Component?,
    private val onChange: (String) -> Unit
) : ValidatedString(value) {
    init {
        applyText(text, description)
    }
    override fun setAndUpdate(input: String) {
        super.setAndUpdate(input)
        onChange(input)
    }
}
internal class BooleanRuleEntry(private val id: String, text: Component, description: Component?) :
    ValidatedBoolean(RuleUiState.targetEnabled(id)) {
    init {
        applyText(text, description)
    }
    override fun get(): Boolean = RuleUiState.targetEnabled(id)
    override fun setAndUpdate(input: Boolean) {
        RuleUiState.targetEnabled(id, input)
    }
}
internal class CyclingRuleEntry(private val targets: List<String>, text: Component, description: Component?) :
    ValidatedChoice<String>(
        RuleUiState.selectedTarget(targets),
        targets,
        ValidatedString(),
        { value, _ -> Component.literal(value) },
        { _, _ -> Component.empty() },
        WidgetType.CYCLING
    ) {
    init {
        applyText(text, description)
    }
    override fun get(): String = RuleUiState.selectedTarget(targets)
    override fun setAndUpdate(input: String) {
        RuleUiState.selectedTarget(targets, input)
    }
}
private fun <T, F : ValidatedField<T>> F.applyText(text: Component, description: Component?): F = apply {
    translationProvider { _, _ -> text.copy() }
    descriptionProvider { _, _ -> description?.copy() ?: Component.empty() }
}
