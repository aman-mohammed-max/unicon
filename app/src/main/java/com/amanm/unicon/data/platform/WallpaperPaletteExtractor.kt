package com.amanm.unicon.data.platform

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import com.amanm.unicon.data.model.PromptPalette

class WallpaperPaletteExtractor(private val context: Context) {

    fun extractPaletteHexes(): List<String> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            val colors = runCatching {
                WallpaperManager.getInstance(context)
                    .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            }.getOrNull()

            if (colors != null) {
                val extracted = buildList {
                    add(toHex(colors.primaryColor.toArgb()))
                    colors.secondaryColor?.let { add(toHex(it.toArgb())) }
                    colors.tertiaryColor?.let { add(toHex(it.toArgb())) }
                }.distinct()
                if (extracted.isNotEmpty()) {
                    return (extracted + PromptPalette.LAVENDER.hexes).distinct().take(6)
                }
            }
        }
        return PromptPalette.LAVENDER.hexes
    }

    private fun toHex(argb: Int): String {
        return String.format("#%06X", 0xFFFFFF and argb)
    }
}
