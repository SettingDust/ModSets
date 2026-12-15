package settingdust.mod_sets.util;

import java.lang.module.ModuleDescriptor.Version;
import java.util.List;
import java.util.function.Function;

public enum MinecraftVersion {
    V1201(Range.exact("1.20.1")),
    V1211(Range.between("1.21", "1.22")),
    V261(Range.between("26.1", "26.2")),
    V262(Range.between("26.2", "27"));

    public static final Range V26 = Range.between("26.1", "27");

    private final Range range;

    MinecraftVersion(Range range) {
        this.range = range;
    }

    public Range getRange() {
        return range;
    }

    public String getVersionPrefix() {
        return range.start.toString();
    }

    public boolean matches(String versionName) {
        return range.matches(versionName);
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
        return select(versionName, List.of(values()), v -> v.range);
    }

    private static boolean isRelease(String name) {
        return name != null && name.matches("[0-9]+(?:[.][0-9]+)*");
    }

    private static Version parse(String name) {
        if (!isRelease(name)) {
            throw new IllegalArgumentException("Expected a Minecraft release version: " + name);
        }
        return Version.parse(name);
    }

    public static final class Range {
        private final Version start;
        private final Version endExclusive;
        private final boolean exact;

        private Range(String start, String end, boolean exact) {
            this.start = parse(start);
            this.endExclusive = end == null ? null : parse(end);
            this.exact = exact;
            if (endExclusive != null && this.start.compareTo(endExclusive) >= 0) {
                throw new IllegalArgumentException("Empty Minecraft range: " + this);
            }
        }

        public static Range exact(String version) { return new Range(version, null, true); }
        public static Range since(String start) { return new Range(start, null, false); }
        public static Range between(String start, String endExclusive) {
            return new Range(start, endExclusive, false);
        }

        public boolean matches(String name) {
            return isRelease(name) && contains(Version.parse(name));
        }

        public void requireCurrent() {
            if (!matches(getCurrentVersionName())) {
                throw new IllegalStateException("Expected Minecraft " + this + ", got " + getCurrentVersionName());
            }
        }

        private boolean contains(Version version) {
            int order = version.compareTo(start);
            if (exact) return order == 0;
            return order >= 0 && (endExclusive == null || version.compareTo(endExclusive) < 0);
        }

        private int priorityAgainst(Range other) {
            int order = start.compareTo(other.start);
            return order != 0 ? order : Boolean.compare(exact, other.exact);
        }

        @Override public String toString() {
            if (exact) return start.toString();
            return "[" + start + "," + (endExclusive == null ? "" : endExclusive) + ")";
        }
    }

    /** Choose the latest applicable baseline, independently of service registration order. */
    public static <T> T select(String name, Iterable<T> candidates, Function<T, Range> rangeOf) {
        var ranges = new java.util.ArrayList<java.util.Map.Entry<T, Range>>();
        Version version = parse(name);
        T winner = null;
        Range best = null;
        boolean tied = false;
        for (T candidate : candidates) {
            Range range = rangeOf.apply(candidate);
            ranges.add(java.util.Map.entry(candidate, range));
            if (!range.contains(version)) continue;
            int priority = best == null ? 1 : range.priorityAgainst(best);
            if (priority > 0) {
                winner = candidate;
                best = range;
                tied = false;
            } else if (priority == 0) {
                tied = true;
            }
        }
        if (best == null) throw new IllegalArgumentException("No adapter for Minecraft " + name + ": " + ranges);
        if (tied) throw new IllegalStateException("Ambiguous adapters for Minecraft " + name + ": " + ranges);
        return winner;
    }

    private static final class CurrentHolder {
        static final String VERSION_NAME = MinecraftVersionNameProvider.getInstance().currentVersionName();
        static final MinecraftVersion CURRENT = of(VERSION_NAME);
    }
}
