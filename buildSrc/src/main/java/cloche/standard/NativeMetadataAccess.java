package cloche.standard;

import earth.terrarium.cloche.tasks.GenerateForgeModsToml;
import earth.terrarium.cloche.tasks.data.MetadataFileProvider;
import org.gradle.api.Action;

/** Cloche does not export its TOML element type on the compile classpath. */
final class NativeMetadataAccess {
    @SuppressWarnings({"rawtypes", "unchecked"})
    static void withToml(GenerateForgeModsToml task, Action<MetadataFileProvider<?>> action) {
        task.withToml((Action) action);
    }
}
