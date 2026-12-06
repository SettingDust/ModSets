package cloche.standard;

import earth.terrarium.cloche.ClocheExtension;
import earth.terrarium.cloche.api.target.MinecraftTarget;
import earth.terrarium.cloche.target.MinecraftTargetInternal;
import earth.terrarium.cloche.target.compilation.TargetCompilation;
import earth.terrarium.cloche.target.fabric.FabricTargetImpl;
import kotlin.Unit;
import net.msrandom.minecraftcodev.includes.IncludesJar;
import org.gradle.api.Action;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.jvm.tasks.Jar;

/** Shared producer operations across supported Cloche ABIs. */
final class NativeProducerAccess {
    static void observe(ClocheExtension extension, Action<MinecraftTarget> action) {
        ClocheAbi.observe(extension, action);
    }

    static void discover(ClocheExtension extension, Action<MinecraftTarget> action) {
        extension.getTargets().forEach(action::execute);
        MinecraftTarget single = extension.getSingleTargetConfigurator$cloche().getTarget$cloche();
        if (single != null) action.execute(single);
    }

    static MinecraftTarget single(ClocheExtension extension) {
        return extension.getSingleTargetConfigurator$cloche().getTarget$cloche();
    }

    static boolean hasSingle(ClocheExtension extension) {
        return single(extension) != null;
    }

    static Project project(MinecraftTarget target) {
        return ((MinecraftTargetInternal) target).getProject();
    }

    static void production(MinecraftTarget target, Action<Compilation> action) {
        MinecraftTargetInternal nativeTarget = (MinecraftTargetInternal) target;
        action.execute(new Compilation(nativeTarget.getMain()));
        if (target instanceof FabricTargetImpl fabric) {
            fabric.getClient().onConfigured(client -> {
                action.execute(new Compilation(client));
                return Unit.INSTANCE;
            });
        }
    }

    static Compilation runtime(MinecraftTarget target) {
        MinecraftTargetInternal nativeTarget = (MinecraftTargetInternal) target;
        if (target instanceof FabricTargetImpl fabric && fabric.getClient().getValue().isPresent()) {
            return new Compilation(fabric.getClient().getValue().get());
        }
        return new Compilation(nativeTarget.getMain());
    }

    static void configureRuns(MinecraftTarget target, Action<net.msrandom.minecraftcodev.runs.MinecraftRunConfiguration> action) {
        var runs = ((MinecraftTargetInternal) target).getRuns();
        for (var run : java.util.List.of(runs.getClient(), runs.getServer(), runs.getData(), runs.getClientData(), runs.getTest(), runs.getClientTest())) {
            ((earth.terrarium.cloche.target.LazyConfigurableInternal<net.msrandom.minecraftcodev.runs.MinecraftRunConfiguration>) run).onConfigured(value -> { action.execute(value); return Unit.INSTANCE; });
        }
    }

    static final class Compilation {
        private final TargetCompilation<?> nativeCompilation;

        Compilation(TargetCompilation<?> nativeCompilation) { this.nativeCompilation = nativeCompilation; }
        SourceSet sourceSet() { return nativeCompilation.getSourceSet(); }
        earth.terrarium.cloche.api.attributes.ModDistribution side() { return nativeCompilation.getInfo().getSide().get(); }
        void runtime(org.gradle.api.artifacts.ModuleDependency dependency) {
            nativeCompilation.getDependencyHandler().getRuntimeOnly().add(dependency);
        }
        void disableRelease() {
            ClocheAbi.disableMetadata(nativeCompilation);
            raw().configure(task -> task.setEnabled(false));
            String remap = sourceSet().getName().equals(SourceSet.MAIN_SOURCE_SET_NAME) ? "remapJar" : sourceSet().getName() + "RemapJar";
            // Unobfuscated native targets have no remap task.
            nativeCompilation.getTarget().getProject().getTasks().matching(task -> task.getName().equals(remap))
                .configureEach(task -> task.setEnabled(false));
            packaged().configure(task -> task.setEnabled(false));
        }
        TaskProvider<Jar> raw() {
            return nativeCompilation.getTarget().getProject().getTasks().named(sourceSet().getJarTaskName(), Jar.class);
        }
        TaskProvider<? extends IncludesJar> packaged() { return nativeCompilation.getIncludeJarTask(); }
        Configuration includes() {
            // This private native configuration owns attributes, constraints and inherited include declarations.
            return nativeCompilation.getTarget().getProject().getConfigurations()
                .getByName(nativeCompilation.getIncludeBucketConfiguration().get().getName() + "Files");
        }
    }
}
