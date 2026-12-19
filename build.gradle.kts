plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

val flkVersion = polyfrost.prop("deps.fabric_language_kotlin")

polyfrost {
    modJson {
        property("flk_version", flkVersion)
    }
    publishing {
        displayName = "{version}"
        versionNumber = "v{version}"
    }
}

dependencies {
    // the plugin drops Minecraft's LWJGL 2, and OneClient runs 1.8.9 on Pylon's LWJGL 3
    modImplementation("pl.tomgirl:pylon:${polyfrost.prop("deps.pylon")}")
    // OneConfig is optional at runtime: the mod checks for it before touching its API
    compileOnly("org.polyfrost.oneconfig:mod-toggles:${polyfrost.prop("deps.oneconfig_mod_toggles")}")
    compileOnly("org.polyfrost.oneconfig:ui:${polyfrost.prop("deps.oneconfig")}") { isTransitive = false }
    compileOnly("org.quiltmc.parsers:json:${polyfrost.prop("deps.quilt_parsers")}")
    modLocalRuntime("net.fabricmc:fabric-language-kotlin:$flkVersion")
}
