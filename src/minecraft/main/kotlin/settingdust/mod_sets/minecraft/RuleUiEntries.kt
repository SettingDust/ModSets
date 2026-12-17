package settingdust.mod_sets.minecraft

import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import me.fzzyhmstrs.fzzy_config.entry.EntryChecker
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry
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
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.network.chat.Component
import settingdust.mod_sets.data.ModSetsDisabledMods
import settingdust.mod_sets.minecraft.util.CommonIdentifier
import settingdust.mod_sets.minecraft.util.ComponentAdapter
import settingdust.mod_sets.minecraft.util.MultiLineEditBoxFactory
import settingdust.mod_sets.minecraft.util.TickBoxFactory
import settingdust.mod_sets.minecraft.util.TextureProviderFactory
import settingdust.mod_sets.minecraft.util.getOrThrow
import java.util.function.UnaryOperator

internal interface PropertyWidgetHeight {
    fun modSetsSetPropertyHeight(height: Int)
}

internal const val PROPERTY_ROW_HEIGHT = 16

private fun AbstractWidget.compactProperty() = apply {
    (this as PropertyWidgetHeight).modSetsSetPropertyHeight(PROPERTY_ROW_HEIGHT)
}

private fun propertyLayout(widget: () -> AbstractWidget, decoration: Decorated.DecoratedOffset?) =
    UnaryOperator<ConfigEntry.ContentBuilder> { builder ->
        @Suppress("DEPRECATION")
        builder.layoutMain { layout ->
            val drawables = mutableListOf<net.minecraft.client.gui.components.Renderable>()
            layout.categorize(mutableListOf(), drawables, mutableListOf())
            drawables.filterIsInstance<PropertyWidgetHeight>().forEach {
                it.modSetsSetPropertyHeight(PROPERTY_ROW_HEIGHT)
            }
            layout.clampHeight(PROPERTY_ROW_HEIGHT)
        }
        builder.layoutContent { layout ->
            layout.add("widget", widget(), LayoutWidget.Position.ALIGN_JUSTIFY, LayoutWidget.Position.BELOW)
        }
        decoration?.let { builder.decoration(it.decorated, it.offsetX, it.offsetY - 2) }
        builder
    }

private val ENTRY_OK_TEXTURE = CommonIdentifier.of("fzzy_config", "widget/entry_ok")
private val ENTRY_ERROR_TEXTURE = CommonIdentifier.of("fzzy_config", "widget/entry_error")
private val ENTRY_ONGOING_TEXTURE = CommonIdentifier.of("fzzy_config", "widget/entry_ongoing")

internal class TargetListRuleEntry(
    targets: List<String>,
    text: Component,
    description: Component?,
    private val onChange: (List<String>) -> Unit
) : me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList<String>(
    targets, ValidatedString("", stringChecker({ ModSetsIngameConfig.modSets().keys.toList() }, null))
) {
    init { applyText(text, description) }

    override fun contentBuilder(context: EntryCreator.CreatorContext) =
        propertyLayout({ widgetEntry() }, entryDeco())

    override fun widgetEntry(choicePredicate: ChoiceValidator<List<String>>): AbstractWidget =
        super.widgetEntry(choicePredicate).compactProperty()

    override fun setAndUpdate(input: List<String>) {
        if (input.isEmpty() || input.any { it.isBlank() } || input == get()) return
        super.setAndUpdate(input)
        onChange(get().toList())
    }
}

internal class LabelRuleEntry(text: Component, description: Component?) : ValidatedString(text.string) {
    init {
        applyText(text, description)
    }

    override fun contentBuilder(context: EntryCreator.CreatorContext) =
        UnaryOperator.identity<ConfigEntry.ContentBuilder>()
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

    override fun contentBuilder(context: EntryCreator.CreatorContext) =
        propertyLayout({ widgetEntry() }, entryDeco())

    override fun widgetEntry(choicePredicate: ChoiceValidator<Boolean>): AbstractWidget =
        super.widgetEntry(choicePredicate).compactProperty()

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

    override fun contentBuilder(context: EntryCreator.CreatorContext) =
        propertyLayout({ widgetEntry() }, entryDeco())

    override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget =
        super.widgetEntry(choicePredicate).compactProperty()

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
    private val validator: (String) -> ComponentValidationResult
) : ValidatedString(value, EntryChecker.any()) {
    init {
        applyText(text, description)
    }

    override fun contentBuilder(context: EntryCreator.CreatorContext) =
        propertyLayout({ widgetEntry() }, entryDeco())

    override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget =
        OnClickTextFieldWidget({ storedValue }) { widget, isKeyboard, keyCode, scanCode, modifiers ->
            openPopup(choicePredicate)
        }.apply {
            compactProperty()
        }

    override fun setAndUpdate(input: String) {
        if (!validator(input).valid) return
        super.setAndUpdate(input)
        onChange(input)
    }

    private fun openPopup(choicePredicate: ChoiceValidator<String>) {
        val font = Minecraft.getInstance().font
        val editBox = MultiLineEditBoxFactory.create(
            font,
            0,
            0,
            220,
            180,
            Component.empty(),
            translation()
        )
        editBox.setCharacterLimit(4096)
        editBox.setValue(get())
        val statusIcon = ComponentValidationIconWidget({ editBox.value }) { validator(editBox.value) }.build()
        val popup = PopupWidget.Builder(translation())
            .add("input", editBox, LayoutWidget.Position.BELOW, LayoutWidget.Position.ALIGN_LEFT)
            .add(
                "statusIcon",
                statusIcon,
                "input",
                LayoutWidget.Position.VERTICAL_TO_RIGHT_EDGE,
                LayoutWidget.Position.HORIZONTAL_TO_TOP_EDGE
            )
            .add(
                "done",
                CustomButtonWidget.builder(Component.literal("Done")) {
                    val input = editBox.value
                    if (validator(input).valid) {
                        setAndUpdate(input)
                        PopupWidget.pop()
                    }
                }.size(50, 20).activeSupplier { validator(editBox.value).valid }.build(),
                "input",
                LayoutWidget.Position.BELOW,
                LayoutWidget.Position.ALIGN_JUSTIFY_WEAK
            )
            .noCloseOnClick()
        PopupWidget.push(popup.build())
    }
}

private class ComponentValidationIconWidget(
    private val valueSupplier: () -> String,
    private val resultSupplier: () -> ComponentValidationResult
) {
    private var lastValue = ""
    private var lastChangedTime = 0L

    fun build(): CustomButtonWidget = CustomButtonWidget.builder(Component.empty()) { }
        .size(20, 20)
        .noMessage()
        .textures(TextureProviderFactory.create { currentTexture() })
        .tooltipSupplier { currentResult().takeUnless(ComponentValidationResult::valid)?.message ?: Component.empty() }
        .build()

    private fun currentResult(): ComponentValidationResult {
        val value = valueSupplier()
        if (value != lastValue) {
            lastValue = value
            lastChangedTime = System.currentTimeMillis()
        } else if (lastChangedTime == 0L) {
            lastChangedTime = System.currentTimeMillis()
        }
        return resultSupplier()
    }

    private fun currentTexture() = currentResult().let { result ->
        if (result.valid) {
            if (System.currentTimeMillis() - lastChangedTime <= 350L) ENTRY_ONGOING_TEXTURE else ENTRY_OK_TEXTURE
        } else {
            ENTRY_ERROR_TEXTURE
        }
    }
}

internal data class ComponentValidationResult(val valid: Boolean, val message: Component)

internal fun validateComponentInput(input: String): ComponentValidationResult {
    val trimmed = input.trim()
    val first = trimmed.firstOrNull()
    if (first != '{' && first != '[' && first != '"') return componentValidationOk()
    return runCatching {
        ComponentAdapter.codec.parse(JsonOps.INSTANCE, JsonParser.parseString(trimmed))
            .getOrThrow(::IllegalArgumentException)
    }.fold(
        onSuccess = { componentValidationOk() },
        onFailure = {
            ComponentValidationResult(
                false,
                Component.literal("✕ Invalid Component JSON: ${it.message ?: it::class.java.simpleName}")
                    .withStyle(ChatFormatting.RED)
            )
        }
    )
}

private fun componentValidationOk() =
    ComponentValidationResult(true, Component.literal("✓ Valid").withStyle(ChatFormatting.GREEN))

internal fun componentPopupValidationTooltip(
    input: String,
    validator: (String) -> ComponentValidationResult
): Tooltip? =
    componentPopupValidationTooltip(validator(input))

private fun componentPopupValidationTooltip(result: ComponentValidationResult): Tooltip? =
    if (result.valid) null else Tooltip.create(result.message)

open class TickBoxBoolean(value: Boolean) : ValidatedBoolean(value) {
    override fun widgetEntry(choicePredicate: ChoiceValidator<Boolean>): AbstractWidget =
        TickBoxFactory.create(::get) { setAndUpdate(!get()) }
}

internal interface PlayerRule {
    val ruleTargets: List<String>
    fun refresh()
    fun applyTo(disabled: MutableSet<String>)
}

/** Replay explicit clicks, not the derived checkmarks. Fzzy can revert rows in any order. */
internal class ModSetGroupState {
    private val entries = mutableListOf<GroupBooleanRuleEntry>()
    private val edits = linkedMapOf<GroupBooleanRuleEntry, Boolean>()
    private val disabled = ModSetsDisabledMods.disabledMods().toMutableSet()

    fun register(entry: GroupBooleanRuleEntry) {
        entries.add(entry)
    }

    fun enabled(ids: Set<String>) = ids.any { it !in disabled }

    fun reset() = edits.clear()

    fun change(entry: GroupBooleanRuleEntry, value: Boolean?, publishing: Boolean = false) {
        edits.remove(entry)
        if (value != null) edits[entry] = value
        val baseline = ModSetsDisabledMods.disabledMods()
        disabled.clear()
        disabled.addAll(baseline)
        for (row in edits.keys) row.applyTo(disabled)
        if (disabled == baseline) edits.clear()
        for (row in entries) {
            // The clicked field publishes its own change through Fzzy after its siblings sync.
            if (!publishing || row !== entry) row.trySetQuiet(enabled(row.ruleIds))
        }
    }

    fun requested(entry: GroupBooleanRuleEntry) = edits[entry]
}

@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
internal class GroupBooleanRuleEntry(
    target: String,
    val ruleIds: Set<String>,
    private val state: ModSetGroupState,
    text: Component,
    description: Component?
) : TickBoxBoolean(state.enabled(ruleIds)), PlayerRule {
    override val ruleTargets = listOf(target)
    val requested get() = state.requested(this)

    init {
        state.register(this)
        applyText(text, description)
    }

    override fun setAndUpdate(input: Boolean) {
        if (input == get()) return
        state.change(this, input, publishing = true)
        super.setAndUpdate(input)
    }

    override fun peekState() = requested != null

    override fun revert() {
        super.revert()
        state.change(this, null)
    }

    override fun refresh() {
        state.reset()
        trySetQuiet(ruleIds.any { it !in ModSetsDisabledMods.disabledMods() })
    }

    fun replay(value: Boolean) = state.change(this, value)

    override fun applyTo(disabled: MutableSet<String>) {
        if (requested == true) disabled.removeAll(ruleIds) else disabled.addAll(ruleIds)
    }
}

internal class BooleanRuleEntry(private val id: String, text: Component, description: Component?) :
    TickBoxBoolean(RuleUiState.targetEnabled(id)), PlayerRule {
    override val ruleTargets = listOf(id)
    init {
        applyText(text, description)
    }

    override fun refresh() = set(RuleUiState.targetEnabled(id))
    override fun applyTo(disabled: MutableSet<String>) = RuleUiState.setTargetEnabled(id, get(), disabled)
}

internal class CyclingRuleEntry(private val targets: List<String>, text: Component, description: Component?) :
    ValidatedChoice<String>(
        RuleUiState.selectedTarget(targets) ?: targets.first(),
        targets,
        ValidatedString(),
        { value, _ -> Component.literal(value) },
        { _, _ -> Component.empty() },
        WidgetType.CYCLING
    ), PlayerRule {
    override val ruleTargets get() = targets
    init {
        applyText(text, description)
    }

    override fun refresh() = set(RuleUiState.selectedTarget(targets) ?: targets.first())

    override fun setAndUpdate(input: String) {
        if (RuleUiState.duplicateChoiceIds(targets).isEmpty()) super.setAndUpdate(input)
    }

    override fun applyTo(disabled: MutableSet<String>) {
        RuleUiState.select(targets, get(), disabled)
    }
}

private fun stringChecker(suggestions: (() -> List<String>)?, validator: ((String) -> Boolean)?): EntryChecker<String> =
    if (suggestions == null) EntryChecker.any() else AllowableStrings({ validator?.invoke(it) ?: true }, suggestions)

private fun <T, F : ValidatedField<T>> F.applyText(text: Component, description: Component?): F = apply {
    translationProvider { _, _ -> text.copy() }
    descriptionProvider { _, _ -> description?.copy() ?: Component.empty() }
}
