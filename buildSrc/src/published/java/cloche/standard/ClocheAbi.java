package cloche.standard;

import earth.terrarium.cloche.ClocheExtension;
import earth.terrarium.cloche.api.target.MinecraftTarget;
import earth.terrarium.cloche.target.compilation.TargetCompilation;
import org.gradle.api.Action;

final class ClocheAbi {
    static void observe(ClocheExtension extension, Action<MinecraftTarget> action) {
        extension.whenTargetConfigured$cloche(target -> { action.execute(target); return kotlin.Unit.INSTANCE; });
    }

    static void disableMetadata(TargetCompilation<?> nativeCompilation) {
        if (nativeCompilation instanceof earth.terrarium.cloche.target.fabric.FabricCompilationImpl fabric) {
            fabric.getGenerateModJson$cloche().configure(task -> task.setEnabled(false));
        } else if (nativeCompilation instanceof earth.terrarium.cloche.target.forge.ForgeCompilationImpl forge) {
            forge.getGenerateModsToml$cloche().configure(task -> task.setEnabled(false));
        }
    }

    static void packagingAttributes(org.gradle.api.attributes.AttributeContainer attributes, boolean dev, boolean complete) {
        attributes.attribute(earth.terrarium.cloche.AttributesKt.REMAPPED_ATTRIBUTE, dev);
        if (complete) attributes.attribute(earth.terrarium.cloche.AttributesKt.INCLUDE_TRANSFORMED_OUTPUT_ATTRIBUTE, false);
        if (dev) attributes.attribute(earth.terrarium.cloche.api.attributes.DependencyNamespaceAttribute.ARTIFACT, earth.terrarium.cloche.api.attributes.DependencyNamespaceAttribute.NAMED);
    }
}
