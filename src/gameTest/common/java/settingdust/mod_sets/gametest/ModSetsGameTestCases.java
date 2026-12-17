package settingdust.mod_sets.gametest;

import net.minecraft.network.chat.Component;
import settingdust.mod_sets.data.ModSetsDisabledMods;
import settingdust.mod_sets.minecraft.ModSetsIngameConfig;
import settingdust.mod_sets.minecraft.RuleUiState;
import settingdust.mod_sets.minecraft.data.ModSet;
import settingdust.mod_sets.minecraft.data.rule.ChoiceRuleEntryDefinition;
import settingdust.mod_sets.minecraft.data.rule.RuleFileMigrator;
import settingdust.mod_sets.minecraft.data.rule.RuleSetDefinition;
import settingdust.mod_sets.minecraft.util.CommonIdentifier;
import settingdust.mod_sets.util.LoaderAdapter;
import settingdust.mod_sets.util.MinecraftVersion;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Runtime checks shared by loader-specific GameTest entrypoints. */
public final class ModSetsGameTestCases {
    private ModSetsGameTestCases() {}

    private static void check(boolean passed, String message) {
        if (!passed) throw new IllegalStateException(message);
    }

    public static void checkModernVersionAdapter() {
        String version = System.getProperty("modsets.gametest.minecraft");
        var expected = switch (version) {
            case "26.1.2" -> MinecraftVersion.V261;
            case "26.3", "26.4" -> MinecraftVersion.V262;
            default -> throw new AssertionError("Unexpected modern test target " + version);
        };
        versionAdapterCreatesMinecraftIdentifiers(version, expected);
    }

    public static void versionAdapterCreatesMinecraftIdentifiers(String expectedVersion, MinecraftVersion expectedAdapter) {
        var version = MinecraftVersion.getCurrentVersionName();
        check(expectedVersion.equals(version), "Expected Minecraft " + expectedVersion + ", got " + version);
        var adapter = MinecraftVersion.getCurrent();
        check(adapter == expectedAdapter, "Expected adapter " + expectedAdapter + " for " + version + ", got " + adapter);
        checkVersionSelection();
        var id = CommonIdentifier.of("mod_sets", "tests/adapter");
        check("mod_sets".equals(id.namespace()) && "tests/adapter".equals(id.path()),
            "Identifier factory or Minecraft identifier mixin lost the namespace/path");
        check(id.equals(CommonIdentifier.parse("mod_sets:tests/adapter")), "Parsing must round-trip");
    }

    private static void checkVersionSelection() {
        var base = MinecraftVersion.Range.between("26.1", "27");
        var newer = MinecraftVersion.Range.since("26.2");
        var patch = MinecraftVersion.Range.exact("26.2");
        for (var ranges : List.of(List.of(base, newer, patch), List.of(patch, newer, base))) {
            check(MinecraftVersion.select("26.1.2", ranges, r -> r) == base, "Selected a future implementation");
            check(MinecraftVersion.select("26.2", ranges, r -> r) == patch, "Exact override lost");
            check(MinecraftVersion.select("26.2.1", ranges, r -> r) == newer, "Exact override leaked");
            check(MinecraftVersion.select("26.10", ranges, r -> r) == newer, "Numeric ordering failed");
        }
        check(MinecraftVersion.of("26.1.2") == MinecraftVersion.V261, "Old screen baseline lost");
        for (String release : List.of("26.2", "26.2.0", "26.3", "26.4", "26.10")) {
            check(MinecraftVersion.of(release) == MinecraftVersion.V262, "Wrong screen baseline for " + release);
            check(MinecraftVersion.V26.matches(release) && !MinecraftVersion.V261.matches(release),
                "Overlapping screen baselines for " + release);
        }
        check(!MinecraftVersion.V26.matches("27") && !MinecraftVersion.V262.matches("27"), "Exclusive upper bound ignored");
        check(!MinecraftVersion.V262.matches("26.3-pre1"), "Pre-release treated as stable");
    }

    public static void legacyRuleMigrationPreservesFirstBackup() {
        try {
            checkLegacyMigration();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void checkLegacyMigration() throws IOException {
        Path dir = Files.createTempDirectory("modsets-gametest-");
        Path rule = dir.resolve("legacy.json");
        Path backup = dir.resolve("legacy.json.bak");
        String legacy = """
            {"text":"Legacy rules","rules":[{"text":"Mode","controller":{"type":"cycling","ids":["left","right"]}}]}
            """;
        try {
            Files.writeString(rule, legacy);
            RuleFileMigrator.migrateIfNeeded(rule);
            var entries = RuleSetDefinition.readJson(rule).getEntries();
            check(entries.size() == 1 && entries.get(0) instanceof ChoiceRuleEntryDefinition choice
                && choice.getTargets().equals(List.of("left", "right")), "Migrated choice lost its type or target order");
            check(legacy.equals(Files.readString(backup)), "Backup must preserve the original file");

            Files.writeString(rule, legacy.replace("right", "third"));
            RuleFileMigrator.migrateIfNeeded(rule);
            var updated = (ChoiceRuleEntryDefinition) RuleSetDefinition.readJson(rule).getEntries().get(0);
            check(updated.getTargets().equals(List.of("left", "third")), "Second legacy input was not migrated");
            check(legacy.equals(Files.readString(backup)), "Second migration overwrote the first backup");
        } finally {
            Files.deleteIfExists(backup);
            Files.deleteIfExists(rule);
            Files.delete(dir);
        }
    }

    public static void choiceSupportsOverlappingPresets() {
        try {
            checkChoiceState();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void checkChoiceState() throws IOException {
        String left = "modsets_test_left", right = "modsets_test_right", shared = "modsets_test_shared";
        var targets = List.of(left, right);
        var sets = ModSetsIngameConfig.modSets();
        var originalSets = Map.copyOf(sets);
        var disabled = ModSetsDisabledMods.disabledMods();
        check(disabled != null, "Expected the game to have loaded disabled mods before testing choices");
        var originalDisabled = Set.copyOf(disabled);
        Path file = LoaderAdapter.get().getConfigDirectory().resolve("disabled_mods.json");
        byte[] originalFile = bytesIfPresent(file);
        try {
            sets.put(left, modSet(left, shared));
            sets.put(right, modSet(shared, left));
            disabled.clear();
            disabled.add("modsets_test_unrelated");
            var before = Set.copyOf(disabled);
            var state = RuleUiState.INSTANCE;
            check(state.selectedTarget(targets) == null, "Identical options must not have a selection");
            state.selectedTarget(targets, right);
            check(disabled.equals(before) && Arrays.equals(bytesIfPresent(file), originalFile),
                "Reading or selecting identical options changed the disabled list");

            sets.put(right, modSet(right, shared));
            state.selectedTarget(targets, left);
            check(disabled.equals(Set.of("modsets_test_unrelated", right)) && left.equals(state.selectedTarget(targets)),
                "A later alternative disabled the selected shared member");
            state.selectedTarget(targets, right);
            check(disabled.equals(Set.of("modsets_test_unrelated", left)) && right.equals(state.selectedTarget(targets)),
                "Shared members must not make the first option appear selected");

            sets.put(right, modSet(right));
            state.selectedTarget(targets, right);
            var expected = Set.of("modsets_test_unrelated", left, shared);
            check(right.equals(state.selectedTarget(targets)) && disabled.equals(expected),
                "Selecting a disjoint target must disable only its alternatives and preserve unrelated IDs");

            String direct = "fzzy_config";
            check(state.targetEnabled(direct), "A loaded mod ID should not require a named set");
            state.targetEnabled(direct, false);
            check(disabled.contains(direct) && !state.targetEnabled(direct), "Direct toggle did not disable");
            state.targetEnabled(direct, true);
            check(disabled.equals(expected) && state.targetEnabled(direct), "Direct toggle did not restore state");

            String module = "module:example.Bootstrap";
            check(state.targetEnabled(module), "A module target must not require a loaded mod ID");
            state.targetEnabled(module, false);
            check(!state.targetEnabled(module) && disabled.contains(module) && Files.readString(file).contains(module),
                "The module target must be saved with its prefix and case intact");
            state.targetEnabled(module, true);
            check(state.targetEnabled(module) && disabled.equals(expected), "Module toggle did not restore state");

            String absent = "modsets_test_disabled_at_startup";
            disabled.add(absent);
            state.targetEnabled(absent, true);
            check(state.targetEnabled(absent) && disabled.equals(expected), "Disabled mod cannot be re-enabled");
            sets.put(direct, modSet(left));
            check(!state.targetEnabled(direct), "A named set must override a matching mod ID");

            String both = "modsets_test_both";
            sets.put(left, modSet(left));
            sets.put(both, modSet(left, right));
            var presets = List.of(left, right, both);
            for (String option : List.of(both, left, right, both)) {
                state.selectedTarget(presets, option);
                var remaining = new java.util.HashSet<>(expected);
                remaining.add(right);
                remaining.removeAll(sets.get(option).getMods());
                check(disabled.equals(remaining) && option.equals(state.selectedTarget(presets)),
                    "Failed to round-trip preset " + option);
            }
        } finally {
            sets.clear();
            sets.putAll(originalSets);
            disabled.clear();
            disabled.addAll(originalDisabled);
            if (originalFile == null) Files.deleteIfExists(file);
            else Files.write(file, originalFile);
        }
    }

    private static ModSet modSet(String... ids) {
        return new ModSet(Component.empty(), Component.empty(), Set.of(ids));
    }

    private static byte[] bytesIfPresent(Path file) throws IOException {
        return Files.exists(file) ? Files.readAllBytes(file) : null;
    }
}
