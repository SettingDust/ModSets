package settingdust.mod_sets.util;

import java.util.Arrays;

public enum MinecraftVersion {
    V1201("1.20.1"),
    V1211("1.21"),
    V261("26.1", "26.2", "26.3", "26.4");

    private final String[] versionPrefixes;

    MinecraftVersion(String... versionPrefixes) {
        this.versionPrefixes = versionPrefixes;
    }

    public String getVersionPrefix() {
        return versionPrefixes[0];
    }

    public boolean matches(String versionName) {
        for (String prefix : versionPrefixes) {
            if (versionName.equals(prefix) || versionName.startsWith(prefix + '.')) return true;
        }
        return false;
    }

    public boolean isCurrent() {
        return getCurrent() == this;
    }

    public void requireCurrent() {
        if (!isCurrent()) {
            throw new IllegalStateException(
                "Expected Minecraft version " + this + ", got " + getCurrent() + " (" + getCurrentVersionName() + ")"
            );
        }
    }

    public static String getCurrentVersionName() {
        return CurrentHolder.VERSION_NAME;
    }

    public static MinecraftVersion getCurrent() {
        return CurrentHolder.CURRENT;
    }

    public static MinecraftVersion of(String versionName) {
        return Arrays.stream(values())
            .filter(v -> v.matches(versionName))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unsupported Minecraft version: " + versionName));
    }

    private static final class CurrentHolder {
        static final String VERSION_NAME = MinecraftVersionNameProvider.getInstance().currentVersionName();
        static final MinecraftVersion CURRENT = of(VERSION_NAME);
    }
}
