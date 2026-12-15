package cloche.standard

import java.lang.classfile.Attributes
import java.lang.classfile.ClassFile
import org.gradle.api.file.CopySpec
import org.gradle.api.file.FileTreeElement
import org.gradle.api.specs.Spec
import org.gradle.api.tasks.SourceSet

/** Omit only classes compiled from a shared source already supplied by an older member. */
fun CopySpec.excludeClassesFrom(vararg owners: SourceSet, compiledIn: SourceSet? = null) {
    val sharedFiles = buildSet {
        owners.forEach { owner ->
            owner.allSource.matching { include("**/*.java", "**/*.kt") }.visit {
                if (!isDirectory) add(relativePath.pathString)
            }
        }
    }
    if (sharedFiles.isEmpty()) return
    // zipTree extracts entries on demand; sibling classes need not exist beside entry.file.
    val classDirs = compiledIn?.output?.classesDirs?.files.orEmpty()
    exclude(Spec<FileTreeElement> { entry ->
        if (!entry.path.endsWith(".class")) return@Spec false
        val reader = ClassFile.of()
        var model = reader.parse(entry.file.toPath())
        // Inline classes may name the library source (e.g. Comparisons.kt), not the call site.
        if (classDirs.isNotEmpty()) {
            val visited = mutableSetOf<String>()
            while (true) {
                val owner = model.findAttribute(Attributes.enclosingMethod()).orElse(null)
                    ?.enclosingClass()?.asInternalName() ?: break
                if (!visited.add(owner)) return@Spec false
                val file = classDirs.asSequence().map { it.resolve("$owner.class") }
                    .firstOrNull { it.isFile } ?: return@Spec false
                model = reader.parse(file.toPath())
            }
        }
        val source = model.findAttribute(Attributes.sourceFile()).orElse(null)
            ?.sourceFile()?.stringValue() ?: return@Spec false
        val packagePath = model.thisClass().asInternalName().substringBeforeLast('/', "")
        (if (packagePath.isEmpty()) source else "$packagePath/$source") in sharedFiles
    })
}
