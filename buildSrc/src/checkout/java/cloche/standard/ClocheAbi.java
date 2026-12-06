package cloche.standard;

import earth.terrarium.cloche.ClocheExtension;
import earth.terrarium.cloche.api.target.MinecraftTarget;
import earth.terrarium.cloche.target.compilation.TargetCompilation;
import org.gradle.api.Action;

final class ClocheAbi {
    static void observe(ClocheExtension extension, Action<MinecraftTarget> action) {
        extension.getTargets().configureEach(action);
    }

    static void disableMetadata(TargetCompilation<?> nativeCompilation) {
        nativeCompilation.getGenerateMetadataTask().configure(task -> task.setEnabled(false));
    }

    static void packagingAttributes(org.gradle.api.attributes.AttributeContainer attributes, boolean dev, boolean complete) {
        attributes.attribute(earth.terrarium.cloche.AttributesKt.REMAPPED_ATTRIBUTE, dev);
    }
}
