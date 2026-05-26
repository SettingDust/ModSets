package settingdust.mod_sets.minecraft.util

import settingdust.mod_sets.util.ServiceLoaderUtil

interface IdentifierFactory {
    fun create(namespace: String, path: String): CommonIdentifier
    fun parse(value: String): CommonIdentifier

    companion object : IdentifierFactory by ServiceLoaderUtil.findService(IdentifierFactory::class.java)
}