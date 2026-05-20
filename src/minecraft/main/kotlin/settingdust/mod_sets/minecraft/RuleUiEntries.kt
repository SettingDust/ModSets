package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.entry.EntryChecker
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.OnClickTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.AllowableStrings
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField.Companion.descriptionProvider
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField.Companion.translationProvider
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.MultiLineEditBoxFactory

internal class LabelRuleEntry(text: Component, description: Component?) : ValidatedString(text.string) {
    init {
        applyText(text, description)
    }

    override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget =
        CustomButtonWidget.builder(Component.empty()) {}.width(110).active(false).build()
}

internal class StaticBooleanRuleEntry(value: Boolean, text: Component, description: Component?) :
    ValidatedBoolean(value) {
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
    private val onChange: (String) -> Unit,
    suggestions: (() -> List<String>)? = null,
    private val validator: ((String) -> Boolean)? = null
) : ValidatedString(value, stringChecker(suggestions, validator)) {
    init {
        applyText(text, description)
    }

    override fun setAndUpdate(input: String) {
        if (validator?.invoke(input) == false) return
        super.setAndUpdate(input)
        onChange(input)
    }
}

internal class ComponentPopupRuleEntry(
    value: String,
    text: Component,
    description: Component?,
    private val onChange: (String) -> Unit,
    private val validator: (String) -> Boolean
) : ValidatedString(value, EntryChecker.any()) {
    init {
        applyText(text, description)
    }

    override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget =
        OnClickTextFieldWidget({ storedValue }) { widget, isKeyboard, keyCode, scanCode, modifiers ->
            openPopup(choicePredicate)
        }.apply {
            width = 110
        }

    override fun setAndUpdate(input: String) {
        if (!validator(input)) return
        super.setAndUpdate(input)
        onChange(input)
    }

    private fun openPopup(choicePredicate: ChoiceValidator<String>) {
        val editBox = MultiLineEditBoxFactory.create(
            Minecraft.getInstance().font,
            0,
            0,
            220,
            180,
            Component.empty(),
            translation()
        )
        editBox.setCharacterLimit(4096)
        editBox.setValue(get())
        val popup = PopupWidget.Builder(translation())
            .add("input", editBox, LayoutWidget.Position.BELOW, LayoutWidget.Position.ALIGN_LEFT)
            .addDoneWidget({
                val input = editBox.value
                if (validator(input)) {
                    setAndUpdate(input)
                    PopupWidget.pop()
                }
            }, "input")
            .noCloseOnClick()
        PopupWidget.push(popup.build())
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

private fun stringChecker(suggestions: (() -> List<String>)?, validator: ((String) -> Boolean)?): EntryChecker<String> =
    if (suggestions == null) EntryChecker.any() else AllowableStrings({ validator?.invoke(it) ?: true }, suggestions)

private fun <T, F : ValidatedField<T>> F.applyText(text: Component, description: Component?): F = apply {
    translationProvider { _, _ -> text.copy() }
    descriptionProvider { _, _ -> description?.copy() ?: Component.empty() }
}
