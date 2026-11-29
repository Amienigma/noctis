package com.amienigma.noctis.features.launcher

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

/**
 * IconPackEngine - Manages icon packs, theming, adaptive icons,
 * and custom icon assignments for Noctis launcher.
 */
class IconPackEngine {
    private val packs = mutableMapOf<String, IconPack>()
    var currentPack = mutableStateOf("default")
    var iconScale = mutableStateOf(1.0f)
    var iconShape = mutableStateOf("squircle")

    data class IconPack(
        val id: String,
        val name: String,
        val icons: Map<String, String>, // packageName to icon resource
        val accentColor: Color = Color.Unspecified,
        val isAdaptive: Boolean = true
    )

    fun registerPack(pack: IconPack) {
        packs[pack.id] = pack
    }

    fun setCurrentPack(packId: String) {
        if (packs.containsKey(packId)) {
            currentPack.value = packId
        }
    }

    fun getIconForApp(packageName: String): String? {
        val pack = packs[currentPack.value]
        return pack?.icons?.get(packageName)
    }

    fun listPacks(): List<IconPack> = packs.values.toList()

    fun applyTheme(themeName: String) {
        when (themeName) {
            "cyber" -> {
                iconShape.value = "hexagon"
                iconScale.value = 1.1f
            }
            "minimal" -> {
                iconShape.value = "circle"
                iconScale.value = 0.9f
            }
            else -> {
                iconShape.value = "squircle"
                iconScale.value = 1.0f
            }
        }
    }

    fun generateAdaptiveIcon(baseColor: Color, foreground: String): Map<String, Any> {
        return mapOf(
            "background" to baseColor,
            "foreground" to foreground,
            "shape" to iconShape.value
        )
    }

    fun exportPack(packId: String): String? {
        val pack = packs[packId] ?: return null
        return "IconPack(id=\"${pack.id}\", name=\"${pack.name}\", icons=${pack.icons.size})"
    }
}
