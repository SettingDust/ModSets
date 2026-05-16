package settingdust.mod_sets.game;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import org.apache.commons.io.FilenameUtils;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.game.data.ModSet;
import settingdust.mod_sets.game.data.rule.RuleFileMigrator;
import settingdust.mod_sets.game.data.rule.RuleSetDefinition;
import settingdust.mod_sets.game.util.ModSetLoadCallback;
import settingdust.mod_sets.util.LoaderAdapter;
import settingdust.mod_sets.util.SavingData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ModSetsIngameConfig implements SavingData {
    private static final Codec<Map<String, ModSet>> MOD_SETS_CODEC = Codec.unboundedMap(Codec.STRING, ModSet.CODEC);

    private static final Path modSetsPath = LoaderAdapter.get().getConfigDirectory().resolve("modsets.json");
    private static final Path rulesPath = LoaderAdapter.get().getConfigDirectory().resolve("rules");
    private static Map<String, ModSet> modSets = new HashMap<>();
    private static Multimap<String, ModSet> modSetsByMod = HashMultimap.create();
    private static Map<String, ModSet> definedModSets = new HashMap<>();
    private static Map<String, RuleSetDefinition> rules = new HashMap<>();
    private static ModSetsRulesConfig rulesConfig = null;

    public static Map<String, ModSet> modSets() {
        return modSets;
    }

    public static Map<String, RuleSetDefinition> rules() {
        return rules;
    }

    public static Multimap<String, ModSet> modSetsByMod() {
        return modSetsByMod;
    }

    public static ModSet getModSetOrThrow(String name) {
        var result = modSets.get(name);
        if (result == null) {
            throw new IllegalArgumentException("No mod set named " + name);
        }
        return result;
    }

    @Override
    public void load() {
        try {Files.createDirectories(modSetsPath.getParent());} catch (IOException ignored) {}
        try {
            Files.createFile(modSetsPath);
            Files.writeString(modSetsPath, "{}");
        } catch (IOException ignored) {}
        try {
            var modSetsJson = JsonParser.parseReader(Files.newBufferedReader(modSetsPath));
            definedModSets = MOD_SETS_CODEC.parse(JsonOps.INSTANCE, modSetsJson)
                .getOrThrow(message -> new IllegalStateException("Failed to parse mod sets: " + message));
        } catch (IOException | IllegalStateException e) {
            ModSets.LOGGER.error("Fail to load mod sets", e);
        }
        modSets.clear();
        modSets.putAll(definedModSets);
        ModSetLoadCallback.EVENT.getInvoker().onLoad();
        modSetsByMod.clear();
        for (var entry : modSets.entrySet()) {
            var modSet = entry.getValue();
            for (final var mod : modSet.mods()) {
                modSetsByMod.put(mod, modSet);
            }
        }

        rules.clear();
        try {Files.createDirectories(rulesPath);} catch (IOException ignored) {}
        try {
            for (final var rulePath : Files.newDirectoryStream(rulesPath, "*.json")) {
                try {
                    RuleFileMigrator.migrateIfNeeded(rulePath);
                    var ruleJson = JsonParser.parseReader(Files.newBufferedReader(rulePath));
                    var rule = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, ruleJson)
                        .getOrThrow(message -> new IllegalStateException(
                            "Failed to parse rule file " + rulePath.getFileName() + ": " + message));
                    rules.put(FilenameUtils.getBaseName(rulePath.getFileName().toString()), rule);
                } catch (IOException | IllegalStateException e) {
                    ModSets.LOGGER.error("Fail to load rule {}", rulePath.getFileName(), e);
                }
            }
        } catch (IOException e) {
            ModSets.LOGGER.error("Fail to load rules", e);
        }

        if (rulesConfig == null) {
            rulesConfig = ConfigApiJava.registerAndLoadConfig(ModSetsRulesConfig::new, RegisterType.CLIENT);
        }
    }

    @Override
    public void save() {}

    @Override
    public boolean shouldLoad() {
        return LoaderAdapter.get().isInGame();
    }
}
