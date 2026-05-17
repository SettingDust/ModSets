package settingdust.mod_sets.minecraft.v20_1.util

import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.minecraft.util.CommonIdentifier
import settingdust.mod_sets.minecraft.util.IdentifierFactory
import settingdust.mod_sets.util.MinecraftVersion

class IdentifierFactory : IdentifierFactory {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    @Suppress("USELESS_CAST")
    override fun create(namespace: String, path: String): CommonIdentifier =
        ResourceLocation(namespace, path) as CommonIdentifier

    @Suppress("USELESS_CAST")
    override fun parse(value: String): CommonIdentifier =
        ResourceLocation(value) as CommonIdentifier
}
