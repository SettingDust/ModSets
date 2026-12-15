package settingdust.mod_sets.minecraft

import de.keksuccino.fancymenu.customization.screen.ScreenInstanceFactory
import settingdust.mod_sets.ModSets

internal object FancyMenuIntegration {
    fun register(version: String, factory: RuleScreenFactory, scopes: List<String>) {
        val contextual = supportsContext(version)
        for ((identifier, scope) in identifiers(factory.screenIdentifier, scopes)) {
            if (contextual) {
                ContextProviders.register(identifier, scope, factory)
            } else {
                ScreenInstanceFactory.registerScreenProvider(identifier) {
                    RuleTabs.resolve(scope)?.let { factory.create(it) }
                }
            }
        }
    }

    internal fun identifiers(screen: String, scopes: List<String>) = buildMap {
        put(ModSets.ID, ModSets.ID)
        put(screen, ModSets.ID)
        scopes.forEach { put(it, it) }
    }

    // Unknown versions can still use the Supplier API shared by both generations.
    internal fun supportsContext(version: String): Boolean {
        val parts = version.substringBefore('-').substringBefore('+').split('.')
        val major = parts.getOrNull(0)?.toIntOrNull() ?: return false
        val minor = parts.getOrNull(1)?.toIntOrNull() ?: return false
        val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
        return major > 3 || major == 3 && (minor > 9 || minor == 9 && patch >= 7)
    }

    // Keep ScreenConstructionContext out of the class loaded by FancyMenu <= 3.9.6.
    private object ContextProviders {
        fun register(identifier: String, scope: String, factory: RuleScreenFactory) {
            ScreenInstanceFactory.registerContextAwareScreenProvider(identifier) { context ->
                RuleTabs.resolve(scope)?.let { factory.create(it, context.parentScreen()) }
            }
        }
    }
}
