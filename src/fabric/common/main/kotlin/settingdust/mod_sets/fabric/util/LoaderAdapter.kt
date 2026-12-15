package settingdust.mod_sets.fabric.util

import java.nio.file.Path
import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import settingdust.mod_sets.util.LoaderAdapter

class LoaderAdapter : LoaderAdapter {
    init {
        requireNotNull(FabricLoader::class)
    }

    override fun isClient() = FabricLoader.getInstance().environmentType === EnvType.CLIENT

    override fun gameDir(): Path = FabricLoader.getInstance().gameDir

    override fun isModLoaded(modId: String) = FabricLoader.getInstance().isModLoaded(modId)

    override fun modVersion(modId: String): String? = FabricLoader.getInstance().getModContainer(modId)
        .map { it.metadata.version.friendlyString }.orElse(null)
}
