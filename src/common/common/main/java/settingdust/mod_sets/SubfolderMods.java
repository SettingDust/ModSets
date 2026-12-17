package settingdust.mod_sets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.module.ModuleDescriptor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.jar.JarFile;
import java.util.zip.ZipException;

record SubfolderMods(List<Path> candidates, List<Path> services) {
    private static final String TRANSFORMATION_SERVICE = "cpw.mods.modlauncher.api.ITransformationService";
    static final List<String> FORGE = List.of(
        "net.minecraftforge.forgespi.locating.IModLocator",
        "net.minecraftforge.forgespi.locating.IDependencyLocator",
        TRANSFORMATION_SERVICE
    );
    static final List<String> NEOFORGE = List.of(
        "net.neoforged.neoforgespi.locating.IModFileCandidateLocator",
        "net.neoforged.neoforgespi.locating.IModFileReader",
        "net.neoforged.neoforgespi.locating.IDependencyLocator"
    );
    static final List<String> NEOFORGE_MODLAUNCHER = java.util.stream.Stream.concat(
        NEOFORGE.stream(), java.util.stream.Stream.of(
            TRANSFORMATION_SERVICE,
            "net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper"
        )).toList();

    @FunctionalInterface
    interface ModuleNameResolver {
        String resolve(Path file) throws IOException;
    }

    static SubfolderMods scan(Path root, List<String> spis, Set<String> disabled,
                              ModuleNameResolver moduleName, BiConsumer<Path, String> report) {
        var candidates = new ArrayList<Path>();
        var services = new ArrayList<Path>();
        if (Files.notExists(root)) return new SubfolderMods(List.of(), List.of());
        try (var directories = Files.newDirectoryStream(root)) {
            for (var directory : directories) {
                if (directory.getFileName().toString().startsWith(".") || !Files.isDirectory(directory)) continue;
                try (var files = Files.newDirectoryStream(directory, "*.jar")) {
                    for (var file : files) {
                        if (!Files.isRegularFile(file)) continue;
                        var service = spis.isEmpty() ? null : inspect(file, spis, moduleName);
                        if (service != null) {
                            var target = "module:" + service;
                            report.accept(file, target);
                            if (!disabled.contains(target)) services.add(file);
                        } else {
                            candidates.add(file);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Scanning mod subfolders under " + root, e);
        }
        return new SubfolderMods(List.copyOf(candidates), List.copyOf(services));
    }

    private static String inspect(Path file, List<String> spis, ModuleNameResolver fallback) throws IOException {
        try (var jar = new JarFile(file.toFile(), false, JarFile.OPEN_READ, Runtime.version())) {
            return serviceModule(jar, spis, fallback);
        } catch (ZipException | java.lang.module.InvalidModuleDescriptorException ignored) {
            // Leave malformed archives to the normal loader diagnostics.
            return null;
        }
    }

    private static String serviceModule(JarFile jar, List<String> spis, ModuleNameResolver fallback) throws IOException {
        String explicitName = null;
        var info = jar.getJarEntry("module-info.class");
        if (info != null) {
            try (var stream = jar.getInputStream(info)) {
                var descriptor = ModuleDescriptor.read(stream);
                explicitName = descriptor.name();
                if (descriptor.provides().stream().anyMatch(p -> spis.contains(p.service()))) return explicitName;
            }
        }
        for (var spi : spis) {
            var entry = jar.getJarEntry("META-INF/services/" + spi);
            if (entry == null) continue;
            try (var reader = new BufferedReader(new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8))) {
                if (reader.lines().map(String::strip).noneMatch(line -> !line.isEmpty() && !line.startsWith("#"))) continue;
            }
            if (explicitName != null) return explicitName;
            var manifest = jar.getManifest();
            var name = manifest == null ? null : manifest.getMainAttributes().getValue("Automatic-Module-Name");
            if (name != null && !name.isBlank()) return name;
            return fallback.resolve(Path.of(jar.getName()));
        }
        return null;
    }
}
