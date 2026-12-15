package org.polyfrost.skinlayers

import net.fabricmc.loader.api.FabricLoader
import org.polyfrost.oneconfig.api.ui.v1.ModToggles

object LayersToggle {
    const val SHARED_KEY = "skinlayers3d"

    private val oneConfig = FabricLoader.getInstance().isModLoaded("oneconfig")

    @JvmStatic
    fun isEnabled(): Boolean = !oneConfig || ModToggles.isEnabled(SHARED_KEY)
}
