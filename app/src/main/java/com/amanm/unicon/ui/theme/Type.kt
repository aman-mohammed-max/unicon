package com.amanm.unicon.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DisplayFont = FontFamily.SansSerif
private val BodyFont = FontFamily.SansSerif

private fun style(
    size: Float,
    lineHeight: Float,
    weight: FontWeight = FontWeight.Normal,
    letterSpacing: Float = 0f,
    display: Boolean = true
) = TextStyle(
    fontFamily = if (display) DisplayFont else BodyFont,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp
)

/** Exact Unicon design text styles from the OpenPencil source. */
object UniconText {
    val display68 = style(68f, 72f, FontWeight.Bold)
    val display46 = style(46f, 49f, FontWeight.Bold, -1.3f)
    val display44 = style(44f, 47f, FontWeight.Bold, -1.3f)
    val display42 = style(42f, 45f, FontWeight.Bold, -1.3f)
    val display40 = style(40f, 43f, FontWeight.Bold, -1.3f)
    val display38 = style(38f, 41f, FontWeight.Bold, -1.3f)
    val display36 = style(36f, 39f, FontWeight.Bold, -1.3f)

    val title28 = style(28f, 39f, FontWeight.Bold)
    val title24 = style(24f, 34f, FontWeight.Bold)
    val title23 = style(23f, 32f, FontWeight.Bold)
    val title22 = style(22f, 28f, FontWeight.Bold)
    val title20 = style(20f, 28f, FontWeight.Bold)
    val title17 = style(17f, 24f, FontWeight.Bold)
    val title16 = style(16f, 22f, FontWeight.Bold)
    val title15 = style(15f, 21f, FontWeight.Bold)

    val body20 = style(20f, 28f, FontWeight.Normal, display = false)
    val body19 = style(19f, 27f, FontWeight.Normal, display = false)
    val body18 = style(18f, 25f, FontWeight.Normal, display = false)
    val body16 = style(16f, 22f, FontWeight.Normal, display = false)
    val body16Medium = style(16f, 22f, FontWeight.Medium, display = false)
    val body15 = style(15f, 21f, FontWeight.Normal, display = false)
    val body15Medium = style(15f, 21f, FontWeight.Medium, display = false)
    val body13 = style(13f, 18f, FontWeight.Normal, display = false)
    val body13Medium = style(13f, 18f, FontWeight.Medium, display = false)
    val body12 = style(12f, 15f, FontWeight.Normal, display = false)
    val body12Medium = style(12f, 15f, FontWeight.Medium, display = false)
    val body12Bold = style(12f, 15f, FontWeight.Bold, display = true)
    val body11Medium = style(11f, 16f, FontWeight.Medium, display = false)
}

fun uniconStyle(
    size: Float,
    weight: FontWeight = FontWeight.Normal,
    lineHeightPercent: Float = 1.4f,
    letterSpacing: Float = 0f,
    display: Boolean = true
) = style(
    size = size,
    lineHeight = size * lineHeightPercent,
    weight = weight,
    letterSpacing = letterSpacing,
    display = display
)

val UniconTypography = Typography(
    displayLarge = UniconText.display68,
    displayMedium = UniconText.display46,
    displaySmall = UniconText.display44,
    headlineLarge = UniconText.display42,
    headlineMedium = UniconText.display40,
    headlineSmall = UniconText.display38,
    titleLarge = UniconText.display36,
    titleMedium = UniconText.title28,
    titleSmall = UniconText.title24,
    bodyLarge = UniconText.body20,
    bodyMedium = UniconText.body18,
    bodySmall = UniconText.body15,
    labelLarge = UniconText.body16Medium,
    labelMedium = UniconText.body13Medium,
    labelSmall = UniconText.body12Medium
)
