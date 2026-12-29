package com.amanm.unicon.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val UniconShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Clustered list/card corner shapes matching the 24dp outer / 6dp inner design spec.
 */
object ClusterShapes {
    val Single = RoundedCornerShape(24.dp)
    val Top = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    val Middle = RoundedCornerShape(6.dp)
    val Bottom = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)

    fun forIndex(index: Int, count: Int): RoundedCornerShape = when {
        count <= 1 -> Single
        index == 0 -> Top
        index == count - 1 -> Bottom
        else -> Middle
    }
}

/**
 * Expressive scalloped emblem shape used in hero badges, adaptive safe-zone previews,
 * and loading indicators.
 */
class ScallopedShape(
    private val lobes: Int = 10,
    private val depthFraction: Float = 0.09f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = minOf(cx, cy)
        val path = Path()
        val steps = lobes * 12
        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val wave = (1.0 + cos(lobes * angle)) * 0.5
            val r = maxR * (1f - depthFraction + depthFraction * wave.toFloat())
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
