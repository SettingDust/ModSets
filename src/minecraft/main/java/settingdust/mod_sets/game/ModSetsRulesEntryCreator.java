package settingdust.mod_sets.game;
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup;
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator;
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient;
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget;
import me.fzzyhmstrs.fzzy_config.util.Translatable;
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.data.ModSetsDisabledMods;
import settingdust.mod_sets.game.data.rule.ChoiceRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.GroupRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.LabelRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.ModSetGroupRuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.RuleEntryDefinition;
import settingdust.mod_sets.game.data.rule.ToggleRuleEntryDefinition;
import settingdust.mod_sets.game.util.ExtraCollectors;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
public class ModSetsRulesEntryCreator implements EntryCreator, EntryTransient {
    @Override
    public @NotNull List<Creator> createEntry(@NotNull CreatorContext context) {
        var result = new ArrayList<Creator>();
        var common = ModSetsCommonConfig.data();
        if (common.developerMode()) {
            var scope = context.getScope() + ".common";
            addGroup(result, context, scope, Component.literal("Common"), Component.literal("ModSets developer settings"), false);
            addCommonBoolean(result, context, scope, "developerMode", Component.literal("Developer Mode"), Component.literal("Shows ModSets developer settings. If disabled, re-enable it from the common config file."));
            addCommonBoolean(result, context, scope, "editMode", Component.literal("Edit Mode"), Component.literal("Shows rule diagnostics and editing affordances in rule groups."));
            addCommonBoolean(result, context, scope, "badgeInModMenu", Component.literal("Badge in Mod Menu"), Component.literal("Shows mod set badges in Mod Menu when supported."));
            addCommonBoolean(result, context, scope, "showInternalIds", Component.literal("Show Internal Ids"), Component.literal("Shows target ids in edit mode."));
            addCommonBoolean(result, context, scope, "showMissingTargets", Component.literal("Show Missing Targets"), Component.literal("Shows missing target diagnostics in edit mode."));
            addCommonBoolean(result, context, scope, "backupRulesBeforeSave", Component.literal("Backup Rules Before Save"), Component.literal("Creates backups before rule editor saves rule files."));
        }
        ModSetsIngameConfig.rules().forEach((id, ruleSet) -> {
            var scope = context.getScope() + "." + sanitize(id);
            addGroup(result, context, scope, ruleSet.text(), ruleSet.description(), false);
            if (isEditMode()) {
                createLabel(Component.literal("Rule file: " + id + ".json"), Component.literal("This group is generated from a rule definition file."))
                    .createEntry(withText(context, scope + ".file", Component.literal("Rule file: " + id + ".json"), Component.literal("This group is generated from a rule definition file.")))
                    .forEach(result::add);
            }
            addEntries(result, context, scope, ruleSet.entries());
        });
        return result;
    }
    private static void addCommonBoolean(
        final List<Creator> result,
        final CreatorContext context,
        final String parentScope,
        final String field,
        final Component text,
        final @Nullable Component description
    ) {
        addEntry(result, context, parentScope + "." + field, new CommonBooleanEntry(field, text, description), text, description);
    }
    private static void addGroup(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final Component name,
        final @Nullable Component description,
        final boolean collapsed
    ) {
        var group = sanitize(scope.substring(scope.lastIndexOf('.') + 1));
        addEntry(result, context, scope, new ConfigGroup(group, collapsed), name, description);
    }
    private static void addEntries(
        final List<Creator> result,
        final CreatorContext parentContext,
        final String parentScope,
        final List<RuleEntryDefinition> entries
    ) {
        for (var index = 0; index < entries.size(); index++) {
            addEntry(result, parentContext, parentScope + ".entry_" + index, entries.get(index));
        }
    }
    private static void addEntry(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final RuleEntryDefinition entry
    ) {
        if (entry instanceof LabelRuleEntryDefinition label) {
            addLabel(result, context, scope, label.text(), label.description());
        } else if (entry instanceof ToggleRuleEntryDefinition toggle) {
            addToggle(result, context, scope, toggle);
        } else if (entry instanceof ChoiceRuleEntryDefinition choice) {
            addChoice(result, context, scope, choice);
        } else if (entry instanceof ModSetGroupRuleEntryDefinition group) {
            addModSetGroup(result, context, scope, group);
        } else if (entry instanceof GroupRuleEntryDefinition group) {
            addGroup(result, context, scope, group.text(), group.description(), group.collapsed());
            addEntries(result, context, scope, group.entries());
        } else {
            ModSets.LOGGER.warn("Unsupported rule entry {}", entry.getClass().getName());
        }
    }
    private static void addToggle(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final ToggleRuleEntryDefinition toggle
    ) {
        addEntry(result, context, scope, new BooleanRuleEntry(toggle.target(), toggle.text(), toggle.description()), toggle.text(), toggle.description());
        addEditTarget(result, context, scope, toggle.target());
    }
    private static void addChoice(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final ChoiceRuleEntryDefinition choice
    ) {
        addEntry(result, context, scope, new CyclingRuleEntry(choice.targets(), choice.text(), choice.description()), choice.text(), choice.description());
        addEditTargets(result, context, scope, choice.targets());
    }
    private static void addModSetGroup(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final ModSetGroupRuleEntryDefinition group
    ) {
        addGroup(result, context, scope, group.text(), group.description(), group.collapsed());
        group.targets().forEach(target -> addModSetGroupTarget(result, context, scope, target, group.showMods()));
        addEditTargets(result, context, scope, group.targets());
    }
    private static void addModSetGroupTarget(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final String target,
        final boolean showMods
    ) {
        addModSetToggle(result, context, scope, target);
        if (!showMods) return;
        var modSet = ModSetsIngameConfig.modSets().get(target);
        if (modSet == null) return;
        modSet.mods().stream()
            .filter(nestedTarget -> !nestedTarget.equals(target))
            .forEach(nestedTarget -> addModSetToggle(result, context, scope, nestedTarget));
    }
    private static void addModSetToggle(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final String target
    ) {
        var modSet = ModSetsIngameConfig.modSets().get(target);
        if (modSet == null) return;
        addEntry(result, context, scope + "." + sanitize(target), new BooleanRuleEntry(target, modSet.text(), modSet.description()), modSet.text(), modSet.description());
    }
    private static void addEditTarget(final List<Creator> result, final CreatorContext context, final String scope, final String target) {
        if (!isEditMode() || !ModSetsCommonConfig.data().showInternalIds()) return;
        addLabel(result, context, scope + ".target", Component.literal("Target: " + target), missingTargetDescription(target));
    }
    private static void addEditTargets(final List<Creator> result, final CreatorContext context, final String scope, final List<String> targets) {
        if (!isEditMode() || !ModSetsCommonConfig.data().showInternalIds()) return;
        addLabel(result, context, scope + ".targets", Component.literal("Targets: " + String.join(", ", targets)), Component.empty());
        if (ModSetsCommonConfig.data().showMissingTargets()) {
            targets.stream().filter(target -> !ModSetsIngameConfig.modSets().containsKey(target)).forEach(target ->
                addLabel(result, context, scope + ".missing." + sanitize(target), Component.literal("Missing target: " + target), Component.literal("No mod set with this id is loaded.")));
        }
    }
    private static void addLabel(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final Component text,
        final @Nullable Component description
    ) {
        addEntry(result, context, scope, createLabel(text, description), text, description);
    }
    private static void addEntry(
        final List<Creator> result,
        final CreatorContext context,
        final String scope,
        final EntryCreator entry,
        final Component text,
        final @Nullable Component description
    ) {
        entry.createEntry(withText(context, scope, text, description)).forEach(result::add);
    }
    private static @Nullable Component missingTargetDescription(final String target) {
        if (ModSetsCommonConfig.data().showMissingTargets() && !ModSetsIngameConfig.modSets().containsKey(target)) {
            return Component.literal("No mod set with this id is loaded.");
        }
        return null;
    }
    private static boolean isEditMode() {
        return ModSetsCommonConfig.data().editMode();
    }
    private static LabelRuleEntry createLabel(final Component text, final @Nullable Component description) {
        return new LabelRuleEntry(text, description);
    }
    private static CreatorContext withText(
        final CreatorContext context,
        final String scope,
        final Component name,
        final @Nullable Component description
    ) {
        return new CreatorContext(
            scope,
            new LinkedList<>(context.getGroups()),
            context.getClient(),
            Translatable.createResult(name, description),
            List.<Annotation>of(),
            Set.of(),
            context.getMisc()
        );
    }
    private static String sanitize(final String value) {
        return value.replaceAll("[^A-Za-z0-9_\\-]", "_");
    }
    private static class LabelRuleEntry extends ValidatedString {
        private final Component text;
        private final @Nullable Component description;
        private LabelRuleEntry(final Component text, final @Nullable Component description) {
            super(text.getString());
            this.text = text;
            this.description = description;
        }
        @Override
        public @NotNull MutableComponent provideTranslation(@Nullable String fallback) {
            return text.copy();
        }
        @Override
        public @NotNull MutableComponent provideDescription(@Nullable String fallback) {
            return description == null ? Component.empty() : description.copy();
        }
        @Override
        public @NotNull AbstractWidget widgetEntry(@NotNull ChoiceValidator<String> choicePredicate) {
            return CustomButtonWidget.builder(Component.empty(), button -> {})
                .width(110)
                .active(false)
                .build();
        }
    }
    private static class CommonBooleanEntry extends ValidatedBoolean {
        private final String field;
        private final Component text;
        private final @Nullable Component description;
        private CommonBooleanEntry(final String field, final Component text, final @Nullable Component description) {
            super(getCommon(field));
            this.field = field;
            this.text = text;
            this.description = description;
        }
        @Override
        public @NotNull Boolean get() {
            return getCommon(field);
        }
        @Override
        public void setAndUpdate(@NotNull Boolean input) {
            var common = ModSetsCommonConfig.data();
            switch (field) {
                case "developerMode" -> common.developerMode(input);
                case "editMode" -> common.editMode(input);
                case "showInternalIds" -> common.showInternalIds(input);
                case "showMissingTargets" -> common.showMissingTargets(input);
                case "backupRulesBeforeSave" -> common.backupRulesBeforeSave(input);
                case "badgeInModMenu" -> common.badgeInModMenu(input);
                default -> throw new IllegalArgumentException("Unknown common boolean field " + field);
            }
            common.save();
        }
        @Override
        public @NotNull MutableComponent provideTranslation(@Nullable String fallback) {
            return text.copy();
        }
        @Override
        public @NotNull MutableComponent provideDescription(@Nullable String fallback) {
            return description == null ? Component.empty() : description.copy();
        }
    }
    private static boolean getCommon(final String field) {
        var common = ModSetsCommonConfig.data();
        return switch (field) {
            case "developerMode" -> common.developerMode();
            case "editMode" -> common.editMode();
            case "showInternalIds" -> common.showInternalIds();
            case "showMissingTargets" -> common.showMissingTargets();
            case "backupRulesBeforeSave" -> common.backupRulesBeforeSave();
            case "badgeInModMenu" -> common.badgeInModMenu();
            default -> throw new IllegalArgumentException("Unknown common boolean field " + field);
        };
    }
    private static class BooleanRuleEntry extends ValidatedBoolean {
        private final String id;
        private final Component text;
        private final @Nullable Component description;
        private BooleanRuleEntry(final String id, final Component text, final @Nullable Component description) {
            super(isEnabled(id));
            this.id = id;
            this.text = text;
            this.description = description;
        }
        @Override
        public @NotNull Boolean get() {
            return isEnabled(id);
        }
        @Override
        public void setAndUpdate(@NotNull Boolean input) {
            setEnabled(id, input);
            ModSetsDisabledMods.save();
        }
        @Override
        public @NotNull MutableComponent provideTranslation(@Nullable String fallback) {
            return text.copy();
        }
        @Override
        public @NotNull MutableComponent provideDescription(@Nullable String fallback) {
            return description == null ? Component.empty() : description.copy();
        }
    }
    private static class CyclingRuleEntry extends ValidatedChoice<String> {
        private final List<String> targets;
        private final Component text;
        private final @Nullable Component description;
        private CyclingRuleEntry(final List<String> targets, final Component text, final @Nullable Component description) {
            super(getSelected(targets), targets, new ValidatedString(), (value, key) -> Component.literal(value), (value, key) -> Component.empty(), WidgetType.CYCLING);
            this.targets = targets;
            this.text = text;
            this.description = description;
        }
        @Override
        public @NotNull String get() {
            return getSelected(targets);
        }
        @Override
        public void setAndUpdate(@NotNull String input) {
            if (targets.contains(input)) {
                setEnabled(input, true);
                targets.stream().filter(target -> !target.equals(input)).forEach(target -> setEnabled(target, false));
                ModSetsDisabledMods.save();
            }
        }
        @Override
        public @NotNull MutableComponent provideTranslation(@Nullable String fallback) {
            return text.copy();
        }
        @Override
        public @NotNull MutableComponent provideDescription(@Nullable String fallback) {
            return description == null ? Component.empty() : description.copy();
        }
    }
    private static boolean isEnabled(final String id) {
        var modSet = ModSetsIngameConfig.modSets().get(id);
        if (modSet == null) return false;
        return modSet.mods().stream().anyMatch(mod -> !ModSetsDisabledMods.disabledMods().contains(mod));
    }
    private static void setEnabled(final String id, final boolean enabled) {
        var modSet = ModSetsIngameConfig.modSets().get(id);
        if (modSet == null) return;
        if (enabled) {
            ModSetsDisabledMods.disabledMods().removeAll(modSet.mods());
        } else {
            ModSetsDisabledMods.disabledMods().addAll(modSet.mods());
        }
    }
    private static String getSelected(final List<String> targets) {
        var enabledTargets = targets.stream().filter(ModSetsRulesEntryCreator::isEnabled).toList();
        if (enabledTargets.size() > 1) {
            ModSets.LOGGER.warn(
                "More than one mod set is enabled in choice rule: {}. Will take the first and disable the others",
                String.join(", ", enabledTargets)
            );
            enabledTargets.subList(1, enabledTargets.size()).forEach(target -> setEnabled(target, false));
        } else if (enabledTargets.isEmpty()) {
            ModSets.LOGGER.warn("No mod set is enabled in choice rule: {}. Will take the first", String.join(", ", targets));
        }
        var firstNonEmptyTarget = targets.stream()
            .filter(target -> {
                var modSet = ModSetsIngameConfig.modSets().get(target);
                return modSet != null && !modSet.mods().isEmpty();
            })
            .findFirst().orElse(null);
        var enabledTarget = enabledTargets.stream()
            .filter(target -> {
                var modSet = ModSetsIngameConfig.modSets().get(target);
                return modSet != null && !modSet.isDisabled();
            })
            .collect(ExtraCollectors.singleOrNull());
        var selected = enabledTarget != null ? enabledTarget : firstNonEmptyTarget != null ? firstNonEmptyTarget : targets.get(0);
        setEnabled(selected, true);
        return selected;
    }
}
