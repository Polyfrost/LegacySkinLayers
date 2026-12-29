package org.polyfrost.skinlayers.skin

/**
 * Injected into `HttpTexture`, whose mixin implements it.
 */
interface SkinHost {
    fun `legacy_skin_layers$skin`(): SkinLookup = throw UnsupportedOperationException()
}
