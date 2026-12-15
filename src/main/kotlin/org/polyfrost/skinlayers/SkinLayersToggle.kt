package org.polyfrost.skinlayers

import org.polyfrost.oneconfig.api.toggle.v1.ModToggle
import org.polyfrost.oneconfig.api.ui.v1.ModToggles

class SkinLayersToggle : ModToggle by ModToggles.handle(LayersToggle.SHARED_KEY)
