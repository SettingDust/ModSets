package settingdust.mod_sets.forge.minecraft

import dev.nyon.klf.MOD_BUS
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.util.Entrypoint

@Mod(ModSets.ID)
object ModSetsForge {
    init {
        requireNotNull(ModSets.ID)
        Entrypoint.construct()

        ModSetsCommonConfig.register()
        ModSetsIngameConfig.load()

        MOD_BUS.apply {
            addListener<FMLCommonSetupEvent> {
                Entrypoint.init()
            }
            addListener<FMLClientSetupEvent> { Entrypoint.clientInit() }
        }
    }
}