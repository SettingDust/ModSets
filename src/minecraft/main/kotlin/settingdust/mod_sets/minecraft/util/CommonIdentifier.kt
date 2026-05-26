package settingdust.mod_sets.minecraft.util

interface CommonIdentifier {
    fun namespace(): String
    fun path(): String

    companion object {
        @JvmStatic fun of(namespace: String, path: String): CommonIdentifier = IdentifierFactory.create(namespace, path)
        @JvmStatic fun parse(value: String): CommonIdentifier = IdentifierFactory.parse(value)
    }
}