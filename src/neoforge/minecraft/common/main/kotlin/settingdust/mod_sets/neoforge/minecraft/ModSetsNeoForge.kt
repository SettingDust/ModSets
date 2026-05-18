package settingdust.mod_sets.neoforge.minecraft

import dev.nyon.klf.MOD_BUS
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.util.Entrypoint

@Mod(ModSets.ID)
object ModSetsNeoForge {
    init {
        requireNotNull(ModSets.ID)
        Entrypoint.construct()

        requireNotNull(ModSetsCommonConfig)
        ModSetsIngameConfig.load()

        MOD_BUS.apply {
            addListener<FMLCommonSetupEvent> {
                Entrypoint.init()
            }
            addListener<FMLClientSetupEvent> { Entrypoint.clientInit() }
        }
    }
}
