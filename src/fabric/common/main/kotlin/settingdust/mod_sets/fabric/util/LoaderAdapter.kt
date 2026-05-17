package settingdust.mod_sets.fabric.util

import java.nio.file.Path
import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import settingdust.mod_sets.util.LoaderAdapter

class LoaderAdapter : LoaderAdapter {
    override fun isClient() = FabricLoader.getInstance().environmentType === EnvType.CLIENT

    override fun gameDir(): Path = FabricLoader.getInstance().gameDir

    override fun isModLoaded(modId: String) = FabricLoader.getInstance().isModLoaded(modId)
}