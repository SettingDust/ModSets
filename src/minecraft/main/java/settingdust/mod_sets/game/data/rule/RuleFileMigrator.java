package settingdust.mod_sets.minecraft.data.rule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import settingdust.mod_sets.ModSets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
public final class RuleFileMigrator {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private RuleFileMigrator() {}
    public static void migrateIfNeeded(final Path path) {
        try {
            var source = Files.readString(path);
            var root = JsonParser.parseString(source).getAsJsonObject();
            if (!containsLegacyController(root)) return;
            var backup = path.resolveSibling(path.getFileName() + ".bak");
            if (!Files.exists(backup)) {
                Files.copy(path, backup, StandardCopyOption.COPY_ATTRIBUTES);
            }
            var migratedJson = migrateRuleSet(root);
            var migrated = RuleSetDefinition.CODEC.parse(JsonOps.INSTANCE, migratedJson)
                .result()
                .orElseThrow(() -> new IllegalStateException("Invalid migrated rule file"));
            var encoded = RuleSetDefinition.CODEC.encodeStart(JsonOps.INSTANCE, migrated)
                .result()
                .orElseThrow(() -> new IllegalStateException("Failed to encode migrated rule file"));
            Files.writeString(path, GSON.toJson(encoded));
            ModSets.LOGGER.info("Migrated rule file {} to new format", path.getFileName());
        } catch (IOException | IllegalStateException e) {
            ModSets.LOGGER.error("Failed to migrate rule file {}", path.getFileName(), e);
        }
    }
    private static boolean containsLegacyController(final JsonObject root) {
        if (root.has("rules") && root.get("rules").isJsonArray()) {
            for (var rule : root.getAsJsonArray("rules")) {
                if (containsLegacyControllerInRule(rule.getAsJsonObject())) return true;
            }
        }
        if (root.has("entries") && root.get("entries").isJsonArray()) {
            for (var entry : root.getAsJsonArray("entries")) {
                if (containsLegacyControllerInRule(entry.getAsJsonObject())) return true;
            }
        }
        return false;
    }
    private static boolean containsLegacyControllerInRule(final JsonObject rule) {
        if (rule.has("controller")) return true;
        if (rule.has("entries") && rule.get("entries").isJsonArray()) {
            for (var entry : rule.getAsJsonArray("entries")) {
                if (containsLegacyControllerInRule(entry.getAsJsonObject())) return true;
            }
        }
        return false;
    }
    private static JsonObject migrateRuleSet(final JsonObject oldRoot) {
        var root = copyDescription(oldRoot);
        var entries = new JsonArray();
        if (oldRoot.has("rules") && oldRoot.get("rules").isJsonArray()) {
            for (var rule : oldRoot.getAsJsonArray("rules")) {
                entries.add(migrateRule(rule.getAsJsonObject()));
            }
        } else if (oldRoot.has("entries") && oldRoot.get("entries").isJsonArray()) {
            for (var entry : oldRoot.getAsJsonArray("entries")) {
                entries.add(migrateRule(entry.getAsJsonObject()));
            }
        }
        root.add("entries", entries);
        return root;
    }
    static JsonObject migrateRuleSetForTest(final JsonObject oldRoot) {
        return migrateRuleSet(oldRoot);
    }
    private static JsonObject migrateRule(final JsonObject oldRule) {
        if (!oldRule.has("controller")) return oldRule;
        var result = copyDescription(oldRule);
        var controller = oldRule.getAsJsonObject("controller");
        var type = controller.get("type").getAsString();
        switch (type) {
            case "label" -> result.addProperty("type", "label");
            case "boolean" -> {
                result.addProperty("type", "toggle");
                result.add("target", controller.get("id"));
            }
            case "cycling" -> {
                result.addProperty("type", "choice");
                result.add("targets", controller.getAsJsonArray("ids"));
            }
            case "mods_group" -> {
                result.addProperty("type", "mod_set_group");
                result.add("targets", controller.getAsJsonArray("ids"));
                if (controller.has("collapsed")) result.add("collapsed", controller.get("collapsed"));
                if (controller.has("show_mods")) result.add("showMods", controller.get("show_mods"));
            }
            case "rules_group" -> {
                result.addProperty("type", "group");
                if (controller.has("collapsed")) result.add("collapsed", controller.get("collapsed"));
                var entries = new JsonArray();
                for (var nested : controller.getAsJsonArray("rules")) {
                    entries.add(migrateRule(nested.getAsJsonObject()));
                }
                result.add("entries", entries);
            }
            default -> throw new IllegalArgumentException("Unsupported legacy controller type " + type);
        }
        return result;
    }
    private static JsonObject copyDescription(final JsonObject source) {
        var result = new JsonObject();
        if (source.has("text")) result.add("text", source.get("text"));
        if (source.has("description")) result.add("description", source.get("description"));
        return result;
    }
}
