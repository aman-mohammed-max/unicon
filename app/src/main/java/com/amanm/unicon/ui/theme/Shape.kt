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

private const val OpenPencilScallopPath = """
M99.4 50L98.8 52.6L97.1 54.9L94.7 57.1L92.3 59L90.3 60.8L89.2 62.7L89 65L89.5 67.6L90.4 70.6L91 73.7L91 76.6L90 79L88 80.7L85.2 81.7L82 82L78.9 82.1L76.3 82.4L74.2 83.3L72.7 85L71.6 87.5L70.6 90.4L69.3 93.3L67.5 95.6L65.3 97L62.6 97.2L59.8 96.3L57.1 94.7L54.5 93L52.2 91.7L50 91.2L47.8 91.7L45.5 93L42.9 94.7L40.2 96.3L37.4 97.2L34.7 97L32.5 95.6L30.7 93.3L29.4 90.4L28.4 87.5L27.3 85L25.8 83.3L23.7 82.4L21.1 82.1L18 82L14.8 81.7L12 80.7L10 79L9 76.6L9 73.7L9.6 70.6L10.5 67.6L11 65L10.8 62.7L9.7 60.8L7.7 59L5.3 57.1L2.9 54.9L1.2 52.6L0.6 50L1.2 47.4L2.9 45.1L5.3 42.9L7.7 41L9.7 39.2L10.8 37.3L11 35L10.5 32.4L9.6 29.4L9 26.3L9 23.4L10 21L12 19.3L14.8 18.3L18 18L21.1 17.9L23.7 17.6L25.8 16.7L27.3 15L28.4 12.5L29.4 9.6L30.7 6.7L32.5 4.4L34.7 3L37.4 2.8L40.2 3.7L42.9 5.3L45.5 7L47.8 8.3L50 8.8L52.2 8.3L54.5 7L57.1 5.3L59.8 3.7L62.6 2.8L65.3 3L67.5 4.4L69.3 6.7L70.6 9.6L71.6 12.5L72.7 15L74.2 16.7L76.3 17.6L78.9 17.9L82 18L85.2 18.3L88 19.3L90 21L91 23.4L91 26.3L90.4 29.4L89.5 32.4L89 35L89.2 37.3L90.3 39.2L92.3 41L94.7 42.9L97.1 45.1L98.8 47.4L99.4 50Z
"""

private val OpenPencilScallopPoints: List<Pair<Float, Float>> =
    Regex("""\d+(?:\.\d+)?""")
        .findAll(OpenPencilScallopPath)
        .map { it.value.toFloat() }
        .toList()
        .chunked(2)
        .map { it[0] to it[1] }

val UniconShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Clustered action rows: 24dp outer corners and 6dp inner corners.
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
 * Pack library cards use 28dp outer corners and 8dp inner corners.
 */
object PackShapes {
    val Single = RoundedCornerShape(28.dp)
    val Top = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
    val Middle = RoundedCornerShape(8.dp)
    val Bottom = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 28.dp, bottomEnd = 28.dp)

    fun forIndex(index: Int, count: Int): RoundedCornerShape = when {
        count <= 1 -> Single
        index == 0 -> Top
        index == count - 1 -> Bottom
        else -> Middle
    }
}

/**
 * Uses the canonical OpenPencil silhouette for the 10-lobe design; other lobe counts
 * retain the regular radial scallop generated from [depthFraction].
 */
class ScallopedShape(
    private val lobes: Int = 10,
    private val depthFraction: Float = 0.17f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (lobes == 10) {
            val path = Path()
            val scaleX = size.width / 100f
            val scaleY = size.height / 100f
            OpenPencilScallopPoints.forEachIndexed { index, (x, y) ->
                val scaledX = x * scaleX
                val scaledY = y * scaleY
                if (index == 0) path.moveTo(scaledX, scaledY) else path.lineTo(scaledX, scaledY)
            }
            path.close()
            return Outline.Generic(path)
        }

        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = minOf(cx, cy)
        val inner = outer * (1f - depthFraction).coerceIn(0.5f, 0.98f)
        val path = Path()
        val totalPoints = lobes * 2
        for (i in 0 until totalPoints) {
            val angle = -PI / 2.0 + (2.0 * PI * i) / totalPoints
            val radius = if (i % 2 == 0) outer else inner
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
