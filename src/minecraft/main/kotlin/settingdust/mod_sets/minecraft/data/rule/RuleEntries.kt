package settingdust.mod_sets.minecraft.data.rule

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.RuleUiBuilder
import settingdust.mod_sets.minecraft.RuleUiScope
import settingdust.mod_sets.minecraft.util.ComponentAdapter

private val COMPONENT: Codec<Component> = ComponentAdapter.get().codec()

data class LabelRuleEntryDefinition(val text: Component, val description: Component) : RuleEntryDefinition {
    override fun codec(): MapCodec<LabelRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) = RENDER.render(builder, scope, this)
    companion object {
        @JvmField val CODEC: MapCodec<LabelRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(LabelRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(LabelRuleEntryDefinition::description),
            ).apply(instance, ::LabelRuleEntryDefinition)
        }
        @JvmField val RENDER = object : RuleEntryDefinition.Render<LabelRuleEntryDefinition>(CODEC) {
            override fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: LabelRuleEntryDefinition) = builder.label(scope, entry.text, entry.description)
        }
    }
}

data class ToggleRuleEntryDefinition(val text: Component, val description: Component, val target: String) : RuleEntryDefinition {
    override fun codec(): MapCodec<ToggleRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) = RENDER.render(builder, scope, this)
    companion object {
        @JvmField val CODEC: MapCodec<ToggleRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ToggleRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ToggleRuleEntryDefinition::description),
                Codec.STRING.fieldOf("target").forGetter(ToggleRuleEntryDefinition::target),
            ).apply(instance, ::ToggleRuleEntryDefinition)
        }
        @JvmField val RENDER = object : RuleEntryDefinition.Render<ToggleRuleEntryDefinition>(CODEC) {
            override fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: ToggleRuleEntryDefinition) = builder.toggle(scope, entry.target, entry.text, entry.description)
        }
    }
}

data class ChoiceRuleEntryDefinition(val text: Component, val description: Component, val targets: List<String>) : RuleEntryDefinition {
    init { require(targets.isNotEmpty()) { "Choice rule entry must have at least one target" } }
    override fun codec(): MapCodec<ChoiceRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) = RENDER.render(builder, scope, this)
    companion object {
        @JvmField val CODEC: MapCodec<ChoiceRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ChoiceRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ChoiceRuleEntryDefinition::description),
                Codec.STRING.listOf().fieldOf("targets").forGetter(ChoiceRuleEntryDefinition::targets),
            ).apply(instance, ::ChoiceRuleEntryDefinition)
        }
        @JvmField val RENDER = object : RuleEntryDefinition.Render<ChoiceRuleEntryDefinition>(CODEC) {
            override fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: ChoiceRuleEntryDefinition) = builder.choice(scope, entry.targets, entry.text, entry.description)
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
    init { require(targets.isNotEmpty()) { "Mod set group rule entry must have at least one target" } }
    override fun codec(): MapCodec<ModSetGroupRuleEntryDefinition> = CODEC
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) = RENDER.render(builder, scope, this)
    companion object {
        @JvmField val CODEC: MapCodec<ModSetGroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(ModSetGroupRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(ModSetGroupRuleEntryDefinition::description),
                Codec.STRING.listOf().fieldOf("targets").forGetter(ModSetGroupRuleEntryDefinition::targets),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(ModSetGroupRuleEntryDefinition::collapsed),
                Codec.BOOL.optionalFieldOf("showMods", true).forGetter(ModSetGroupRuleEntryDefinition::showMods),
            ).apply(instance, ::ModSetGroupRuleEntryDefinition)
        }
        @JvmField val RENDER = object : RuleEntryDefinition.Render<ModSetGroupRuleEntryDefinition>(CODEC) {
            override fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: ModSetGroupRuleEntryDefinition) = builder.modSetGroup(scope, entry.text, entry.description, entry.targets, entry.collapsed, entry.showMods)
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
    override fun render(builder: RuleUiBuilder, scope: RuleUiScope) = RENDER.render(builder, scope, this)
    companion object {
        @JvmField val CODEC: MapCodec<GroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                COMPONENT.fieldOf("text").forGetter(GroupRuleEntryDefinition::text),
                COMPONENT.optionalFieldOf("description", Component.empty()).forGetter(GroupRuleEntryDefinition::description),
                RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(GroupRuleEntryDefinition::entries),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(GroupRuleEntryDefinition::collapsed),
            ).apply(instance, ::GroupRuleEntryDefinition)
        }
        @JvmField val RENDER = object : RuleEntryDefinition.Render<GroupRuleEntryDefinition>(CODEC) {
            override fun render(builder: RuleUiBuilder, scope: RuleUiScope, entry: GroupRuleEntryDefinition) {
                builder.group(scope, entry.text, entry.description, entry.collapsed)
                builder.entries(scope, entry.entries)
            }
        }
    }
}