package settingdust.mod_sets.minecraft.v26_1.util

import net.minecraft.resources.Identifier
import settingdust.mod_sets.minecraft.util.CommonIdentifier
import settingdust.mod_sets.minecraft.util.IdentifierFactory
import settingdust.mod_sets.util.MinecraftVersion

class IdentifierFactory : IdentifierFactory {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    @Suppress("USELESS_CAST")
    override fun create(namespace: String, path: String): CommonIdentifier =
        Identifier.fromNamespaceAndPath(namespace, path) as CommonIdentifier

    @Suppress("USELESS_CAST")
    override fun parse(value: String): CommonIdentifier =
        Identifier.parse(value) as CommonIdentifier
}
