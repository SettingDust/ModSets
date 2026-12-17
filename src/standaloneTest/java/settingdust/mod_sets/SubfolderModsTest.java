package settingdust.mod_sets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

/** Standalone discovery regression test; no Minecraft or loader classpath required. */
public final class SubfolderModsTest {
    public static void main(String[] args) throws IOException {
        var root = Files.createTempDirectory("modsets-discovery");
        try {
            var folder = root.resolve("rendering");
            var forge = jar(folder.resolve("Forge-Loader-1.0.jar"), null, SubfolderMods.FORGE.get(0));
            var neo = jar(folder.resolve("neo.jar"), "Example.Boot", SubfolderMods.NEOFORGE.get(1));
            var other = jar(folder.resolve("ordinary.jar"), null, "cpw.mods.modlauncher.api.ITransformationService");
            jar(root.resolve("root.jar"), null, SubfolderMods.FORGE.get(0));
            jar(root.resolve(".hidden/hidden.jar"), null, SubfolderMods.FORGE.get(0));
            jar(folder.resolve("nested/nested.jar"), null, SubfolderMods.FORGE.get(0));
            var names = new HashMap<Path, String>();
            var enabled = SubfolderMods.scan(root, SubfolderMods.FORGE, Set.of(), SubfolderModsTest::fixtureName, names::put);
            check(Set.copyOf(enabled.services()).equals(Set.of(forge, other)));
            check(names.get(forge).equals("module:Forge.Loader"));
            check(enabled.candidates().equals(List.of(neo)));
            var legacy = SubfolderMods.scan(root, SubfolderMods.NEOFORGE_MODLAUNCHER, Set.of(), SubfolderModsTest::fixtureName, names::put);
            check(Set.copyOf(legacy.services()).equals(Set.of(neo, other)));
            check(legacy.candidates().equals(List.of(forge)));
            var blocked = SubfolderMods.scan(root, SubfolderMods.NEOFORGE_MODLAUNCHER, Set.of("module:ordinary"), SubfolderModsTest::fixtureName, names::put);
            check(blocked.services().equals(List.of(neo)) && blocked.candidates().equals(List.of(forge)));
            var mixed = SubfolderMods.scan(root, SubfolderMods.NEOFORGE, Set.of("module:example.boot"), SubfolderModsTest::fixtureName, names::put);
            check(mixed.services().equals(List.of(neo)) && !mixed.candidates().contains(neo));
            var disabled = SubfolderMods.scan(root, SubfolderMods.NEOFORGE, Set.of("module:Example.Boot"), SubfolderModsTest::fixtureName, names::put);
            check(disabled.services().isEmpty() && names.get(neo).equals("module:Example.Boot"));
            check(Set.copyOf(disabled.candidates()).equals(Set.of(forge, other)));
            var fabric = SubfolderMods.scan(root, List.of(), Set.copyOf(names.values()), SubfolderModsTest::fixtureName, names::put);
            check(fabric.services().isEmpty() && Set.copyOf(fabric.candidates()).equals(Set.of(neo, forge, other)));
            graphicsOnly(root.resolve("graphics-only"));
            declarations(root.resolve("declarations"));
        } finally {
            try (var files = Files.walk(root)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }

    // The loader supplies the filename fallback. Explicit module names must bypass it.
    private static String fixtureName(Path file) {
        return switch (file.getFileName().toString()) {
            case "Forge-Loader-1.0.jar" -> "Forge.Loader";
            case "ordinary.jar" -> "ordinary";
            case "graphics.jar" -> "graphics";
            case "class-2fast-1.0-beta.jar" -> "_class._2fast";
            default -> throw new AssertionError(file);
        };
    }

    private static void declarations(Path root) throws IOException {
        var folder = Files.createDirectories(root.resolve("services"));
        var spi = SubfolderMods.NEOFORGE.get(0);
        var file = folder.resolve("class-2fast-1.0-beta.jar");
        try (var jar = new JarOutputStream(Files.newOutputStream(file))) {
            for (var service : SubfolderMods.NEOFORGE) {
                jar.putNextEntry(new JarEntry("META-INF/services/" + service));
                jar.write("example.Provider".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        }
        var empty = folder.resolve("empty.jar");
        try (var jar = new JarOutputStream(Files.newOutputStream(empty))) {
            jar.putNextEntry(new JarEntry("META-INF/services/" + spi));
            jar.putNextEntry(new JarEntry("META-INF/services/" + SubfolderMods.NEOFORGE.get(1)));
            jar.write("  # comment only\n  ".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        var source = Files.writeString(root.resolve("module-info.java"),
            "module Example.Descriptor { uses " + spi + "; provides " + spi + " with example.Provider; }");
        var service = Files.writeString(root.resolve("IModFileCandidateLocator.java"),
            "package net.neoforged.neoforgespi.locating; public interface IModFileCandidateLocator {}");
        var provider = Files.writeString(root.resolve("Provider.java"),
            "package example; public class Provider implements " + spi + " {}");
        check(javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null,
            "-d", root.toString(), source.toString(), service.toString(), provider.toString()) == 0);
        var explicit = folder.resolve("descriptor.jar");
        try (var jar = new JarOutputStream(Files.newOutputStream(explicit))) {
            jar.putNextEntry(new JarEntry("module-info.class"));
            Files.copy(root.resolve("module-info.class"), jar);
        }

        var names = new HashMap<Path, String>();
        var mods = SubfolderMods.scan(root, SubfolderMods.NEOFORGE, Set.of(), SubfolderModsTest::fixtureName,
            (path, target) -> check(names.put(path, target) == null));
        check(names.equals(java.util.Map.of(file, "module:_class._2fast", explicit, "module:Example.Descriptor")));
        check(mods.services().size() == 2 && mods.candidates().equals(List.of(empty)));
    }

    private static void graphicsOnly(Path root) throws IOException {
        var graphics = jar(root.resolve("rendering/graphics.jar"), null,
            "net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper");
        var names = new HashMap<Path, String>();
        var legacy = SubfolderMods.scan(root, SubfolderMods.NEOFORGE_MODLAUNCHER, Set.of(), SubfolderModsTest::fixtureName, names::put);
        check(legacy.services().equals(List.of(graphics)) && legacy.candidates().isEmpty());
        check("module:graphics".equals(names.get(graphics)));
        var blocked = SubfolderMods.scan(root, SubfolderMods.NEOFORGE_MODLAUNCHER, Set.of("module:graphics"), SubfolderModsTest::fixtureName, names::put);
        check(blocked.services().isEmpty() && blocked.candidates().isEmpty());
        for (var spis : List.of(SubfolderMods.FORGE, SubfolderMods.NEOFORGE)) {
            var other = SubfolderMods.scan(root, spis, Set.of(), SubfolderModsTest::fixtureName, names::put);
            check(other.services().isEmpty() && other.candidates().equals(List.of(graphics)));
        }
    }

    private static Path jar(Path path, String module, String spi) throws IOException {
        Files.createDirectories(path.getParent());
        var manifest = new Manifest();
        manifest.getMainAttributes().putValue("Manifest-Version", "1.0");
        if (module != null) manifest.getMainAttributes().putValue("Automatic-Module-Name", module);
        try (var jar = new JarOutputStream(Files.newOutputStream(path), manifest)) {
            if (spi.equals(SubfolderMods.NEOFORGE.get(1))) jar.putNextEntry(new JarEntry("META-INF/neoforge.mods.toml"));
            jar.putNextEntry(new JarEntry("META-INF/services/" + spi));
            jar.write("# no provider classes need to be loaded\nexample.Provider\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        return path;
    }

    private static void check(boolean passed) {
        if (!passed) throw new AssertionError();
    }
}
