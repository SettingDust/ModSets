package settingdust.mod_sets.minecraft.v26_1.util

import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import net.minecraft.resources.Identifier
import settingdust.mod_sets.minecraft.util.CommonIdentifier
import settingdust.mod_sets.minecraft.util.TextureProviderFactory
import settingdust.mod_sets.util.MinecraftVersion

class TextureProviderFactory : TextureProviderFactory {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    override fun create(provider: (Boolean) -> CommonIdentifier): TextureProvider =
        TextureProvider { _, isFocused -> provider(isFocused) as Identifier }
}