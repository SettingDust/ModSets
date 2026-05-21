package settingdust.mod_sets.minecraft.util

import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import settingdust.mod_sets.util.ServiceLoaderUtil

interface TextureProviderFactory {
    fun create(provider: (Boolean) -> CommonIdentifier): TextureProvider

    companion object : TextureProviderFactory by ServiceLoaderUtil.findService(TextureProviderFactory::class.java)
}