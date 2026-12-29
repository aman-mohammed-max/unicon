package com.amanm.unicon.data.local

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.StarterStyle
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders adaptive shaped icon PNGs and applies batch shape/scale/corner-softness transforms
 * to AI-generated or locally stylized icon bitmaps.
 */
object IconRenderer {

    fun shapeMaskBitmap(
        source: Bitmap,
        outputSizePx: Int,
        shape: IconShape,
        glyphScale: Float,
        cornerSoftness: Float,
        backgroundHex: String? = null
    ): Bitmap {
        val size = outputSizePx.coerceIn(96, 512)
        val result = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val maskPath = createShapePath(size.toFloat(), shape, cornerSoftness)

        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.clipPath(maskPath)

        if (!backgroundHex.isNullOrBlank()) {
            canvas.drawColor(parseColorOrDefault(backgroundHex, Color.parseColor("#E6C2FF")))
        }

        val scale = glyphScale.coerceIn(0.30f, 1.0f)
        // Map 0.50 -> ~0.82 full bleed, 1.0 -> 1.0 full bleed for adaptive icons
        val drawFactor = (0.52f + scale * 0.48f).coerceIn(0.55f, 1.0f)
        val targetSize = size * drawFactor
        val offset = (size - targetSize) / 2f
        val destRect = RectF(offset, offset, offset + targetSize, offset + targetSize)
        canvas.drawBitmap(source, null, destRect, maskPaint)
        canvas.restore()
        return result
    }

    fun renderStyledGlyphIcon(
        appLabel: String,
        packageName: String,
        style: StarterStyle,
        shape: IconShape,
        paletteHexes: List<String>,
        outputSizePx: Int = 192,
        glyphScale: Float = 0.55f,
        cornerSoftness: Float = 1.0f,
        variantSeed: Int = 0
    ): Bitmap {
        val size = outputSizePx.coerceIn(96, 512)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val colors = paletteHexes.ifEmpty { listOf("#67249B", "#E6C2FF", "#FFD426", "#C6F4D6") }
        val hash = abs((packageName + variantSeed).hashCode())
        val bgHex1 = colors[hash % colors.size]
        val bgHex2 = colors[(hash + 1) % colors.size]
        val accentHex = colors[(hash + 2) % colors.size]

        val c1 = parseColorOrDefault(bgHex1, Color.parseColor("#67249B"))
        val c2 = parseColorOrDefault(bgHex2, Color.parseColor("#E6C2FF"))
        val accent = parseColorOrDefault(accentHex, Color.parseColor("#FFD426"))

        val shapePath = createShapePath(size.toFloat(), shape, cornerSoftness)
        canvas.save()
        canvas.clipPath(shapePath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (style) {
            StarterStyle.MONOCHROME -> {
                bgPaint.color = Color.parseColor("#2E1442")
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
            }
            StarterStyle.GLASS -> {
                bgPaint.shader = LinearGradient(
                    0f, 0f, size.toFloat(), size.toFloat(),
                    adjustAlpha(c1, 215), adjustAlpha(c2, 235), Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(65, 255, 255, 255)
                }
                canvas.drawCircle(size * 0.25f, size * 0.22f, size * 0.42f, sheen)
            }
            StarterStyle.PAPER_CUT -> {
                bgPaint.color = c2
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
                val layerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c1 }
                canvas.drawCircle(size * 0.65f, size * 0.72f, size * 0.48f, layerPaint)
            }
            else -> {
                bgPaint.shader = LinearGradient(
                    0f, 0f, size.toFloat(), size.toFloat(),
                    c1, c2, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
            }
        }

        // Inner badge + crisp monogram/geometric glyph
        val scale = (0.40f + glyphScale.coerceIn(0.30f, 1.0f) * 0.35f)
        val glyphRadius = size * scale * 0.55f
        val cx = size / 2f
        val cy = size / 2f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(48, 20, 7, 31)
        }
        canvas.drawCircle(cx + size * 0.02f, cy + size * 0.03f, glyphRadius, shadowPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (style == StarterStyle.MONOCHROME) Color.parseColor("#F6EAFF") else accent
        }
        canvas.drawCircle(cx, cy, glyphRadius, badgePaint)

        val initial = appLabel.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = contrastInkFor(badgePaint.color)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = glyphRadius * 1.15f
        }
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(initial, cx, textY, textPaint)

        canvas.restore()
        return bitmap
    }

    fun savePng(bitmap: Bitmap, targetFile: File): File {
        targetFile.parentFile?.mkdirs()
        FileOutputStream(targetFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return targetFile
    }

    fun createShapePath(size: Float, shape: IconShape, cornerSoftness: Float): Path {
        val path = Path()
        val rect = RectF(0f, 0f, size, size)
        val softness = cornerSoftness.coerceIn(0f, 1f)
        when (shape) {
            IconShape.CIRCLE -> {
                path.addOval(rect, Path.Direction.CW)
            }
            IconShape.ROUNDED -> {
                val radius = size * (0.14f + 0.24f * softness)
                path.addRoundRect(rect, radius, radius, Path.Direction.CW)
            }
            IconShape.SQUIRCLE -> {
                val radius = size * (0.28f + 0.14f * softness)
                path.addRoundRect(rect, radius, radius, Path.Direction.CW)
            }
            IconShape.CLOVER -> {
                val cx = size / 2f
                val cy = size / 2f
                val r = min(cx, cy)
                val lobes = 4
                val depth = 0.12f + 0.08f * softness
                val steps = 96
                for (i in 0..steps) {
                    val angle = (2.0 * PI * i) / steps + (PI / 4.0)
                    val wave = (1.0 + cos(lobes * angle)) * 0.5
                    val curR = r * (1f - depth + depth * wave.toFloat())
                    val x = cx + curR * cos(angle).toFloat()
                    val y = cy + curR * sin(angle).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
        }
        return path
    }

    private fun parseColorOrDefault(hex: String, fallback: Int): Int {
        return runCatching { Color.parseColor(hex) }.getOrDefault(fallback)
    }

    private fun adjustAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun contrastInkFor(bgColor: Int): Int {
        val luminance = (0.299 * Color.red(bgColor) +
            0.587 * Color.green(bgColor) +
            0.114 * Color.blue(bgColor)) / 255.0
        return if (luminance > 0.55) Color.parseColor("#1E0A2B") else Color.parseColor("#FFFFFF")
    }
}
