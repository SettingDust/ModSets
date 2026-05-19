package settingdust.mod_sets.minecraft.data.rule

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.ComponentAdapter

data class LabelRuleEntryDefinition(val text: Component, val description: Component) : RuleEntryDefinition {
    override fun codec(): MapCodec<LabelRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<LabelRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(LabelRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(LabelRuleEntryDefinition::description),
            ).apply(instance, ::LabelRuleEntryDefinition)
        }
    }
}

data class ToggleRuleEntryDefinition(val text: Component, val description: Component, val target: String) :
    RuleEntryDefinition {
    override fun codec(): MapCodec<ToggleRuleEntryDefinition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<ToggleRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(ToggleRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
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

    companion object {
        @JvmField
        val CODEC: MapCodec<ChoiceRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(ChoiceRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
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

    companion object {
        @JvmField
        val CODEC: MapCodec<ModSetGroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(ModSetGroupRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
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

    companion object {
        @JvmField
        val CODEC: MapCodec<GroupRuleEntryDefinition> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ComponentAdapter.codec.fieldOf("text").forGetter(GroupRuleEntryDefinition::text),
                ComponentAdapter.codec.optionalFieldOf("description", Component.empty())
                    .forGetter(GroupRuleEntryDefinition::description),
                RuleEntryDefinition.CODEC.listOf().fieldOf("entries").forGetter(GroupRuleEntryDefinition::entries),
                Codec.BOOL.optionalFieldOf("collapsed", true).forGetter(GroupRuleEntryDefinition::collapsed),
            ).apply(instance, ::GroupRuleEntryDefinition)
        }
    }
}
