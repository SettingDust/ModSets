package settingdust.mod_sets.minecraft.data.rule

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.util.CodecAdapter
import settingdust.mod_sets.minecraft.util.ComponentAdapter

private val COMPONENT: Codec<Component> = ComponentAdapter.get().codec()
private val RULE_ENTRY_CODEC: Codec<RuleEntryDefinition> =
    CodecAdapter.get().lazyInitialized { RuleEntryDefinition.CODEC }

data class LabelRuleEntryDefinition(val text: Component, val description: Component) : RuleEntryDefinition {
    override fun codec(): MapCodec<LabelRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) {
        builder.editEntryType(scope, this)
        builder.editText(scope, text, description)
        builder.label(scope, text, description)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<LabelRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(LabelRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty())
                    .forGetter(LabelRuleEntryDefinition::description),
            ).apply(instance, ::LabelRuleEntryDefinition)
        }
    }
}

data class ToggleRuleEntryDefinition(val text: Component, val description: Component, val target: String) :
    RuleEntryDefinition {
    override fun codec(): MapCodec<ToggleRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) {
        builder.editEntryType(scope, this)
        builder.editText(scope, text, description)
        builder.toggle(scope, target, text, description)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<ToggleRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ToggleRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty())
                    .forGetter(ToggleRuleEntryDefinition::description),
                Codec.STRING.fieldOf("target").forGetter(ToggleRuleEntryDefinition::target),
            ).apply(instance, ::ToggleRuleEntryDefinition)
        }
    }
}

data class ChoiceRuleEntryDefinition(val text: Component, val description: Component, val targets: List<String>) :
    RuleEntryDefinition {
    init {
        require(targets.isNotEmpty()) { "Choice rule entry must have at least one target" }
    }

    override fun codec(): MapCodec<ChoiceRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) {
        builder.editEntryType(scope, this)
        builder.editText(scope, text, description)
        builder.choice(scope, targets, text, description)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<ChoiceRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ChoiceRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty())
                    .forGetter(ChoiceRuleEntryDefinition::description),
                Codec.STRING.listOf().fieldOf("targets").forGetter(ChoiceRuleEntryDefinition::targets),
            ).apply(instance, ::ChoiceRuleEntryDefinition)
        }
    }
}

data class ModSetGroupRuleEntryDefinition(
    val text: Component,
    val description: Component,
    val targets: List<String>,
    val collapsed: Boolean,
    val showMods: Boolean,
) : RuleEntryDefinition {
    init {
        require(targets.isNotEmpty()) { "Mod set group rule entry must have at least one target" }
    }

    override fun codec(): MapCodec<ModSetGroupRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) {
        builder.editEntryType(scope, this)
        builder.editText(scope, text, description)
        builder.editBoolean(scope.child("collapsed"), "Collapsed", collapsed, Component.empty())
        builder.editBoolean(scope.child("showMods"), "Show mods", showMods, Component.empty())
        builder.modSetGroup(scope, text, description, targets, collapsed, showMods)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<ModSetGroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ModSetGroupRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty())
                    .forGetter(ModSetGroupRuleEntryDefinition::description),
                Codec.STRING.listOf().fieldOf("targets").forGetter(ModSetGroupRuleEntryDefinition::targets),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(ModSetGroupRuleEntryDefinition::collapsed),
                Codec.BOOL.optionalFieldOf("showMods", true).forGetter(ModSetGroupRuleEntryDefinition::showMods),
            ).apply(instance, ::ModSetGroupRuleEntryDefinition)
        }
    }
}

data class GroupRuleEntryDefinition(
    val text: Component,
    val description: Component,
    val entries: List<RuleEntryDefinition>,
    val collapsed: Boolean,
) : RuleEntryDefinition {
    override fun codec(): MapCodec<GroupRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) {
        builder.editEntryType(scope, this)
        builder.editText(scope, text, description)
        builder.editBoolean(scope.child("collapsed"), "Collapsed", collapsed, Component.empty())
        builder.grouped(scope, text, description, collapsed) {
            builder.entries(scope, entries)
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<GroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(GroupRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty())
                    .forGetter(GroupRuleEntryDefinition::description),
                RULE_ENTRY_CODEC.listOf().fieldOf("entries").forGetter(GroupRuleEntryDefinition::entries),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(GroupRuleEntryDefinition::collapsed),
            ).apply(instance, ::GroupRuleEntryDefinition)
        }
    }
}
