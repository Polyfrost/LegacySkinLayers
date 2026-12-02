package org.polyfrost.skinlayers

import net.ornithemc.osl.config.api.ConfigManager
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle
import org.polyfrost.skinlayers.config.SkinLayersConfig

class SkinLayersToggle : ModToggle {
    override fun isEnabled(): Boolean = SkinLayersConfig.enabled.get()

    override fun setEnabled(enabled: Boolean) {
        SkinLayersConfig.enabled.set(enabled)
        ConfigManager.save(SkinLayersConfig)
    }
}
