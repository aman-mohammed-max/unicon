package com.amanm.unicon.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class UniconExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val surfaceLow: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color
)

val LocalUniconColors = staticCompositionLocalOf {
    UniconExtendedColors(
        success = UniconLightSuccess,
        successContainer = UniconLightSuccessContainer,
        onSuccessContainer = UniconLightOnSuccessContainer,
        surfaceLow = UniconLightSurfaceLow,
        surfaceHigh = UniconLightSurfaceHigh,
        surfaceHighest = UniconLightSurfaceHighest
    )
}

private val LightColorScheme = lightColorScheme(
    primary = UniconLightPrimary,
    onPrimary = UniconLightOnPrimary,
    primaryContainer = UniconLightPrimaryContainer,
    onPrimaryContainer = UniconLightOnPrimaryContainer,
    secondary = UniconLightSecondary,
    onSecondary = UniconLightOnSecondary,
    secondaryContainer = UniconLightSecondaryContainer,
    onSecondaryContainer = UniconLightOnSecondaryContainer,
    tertiary = UniconLightTertiary,
    onTertiary = UniconLightOnTertiary,
    tertiaryContainer = UniconLightTertiaryContainer,
    onTertiaryContainer = UniconLightOnTertiaryContainer,
    background = UniconLightSurface,
    onBackground = UniconLightOnSurface,
    surface = UniconLightSurface,
    onSurface = UniconLightOnSurface,
    surfaceVariant = UniconLightSurfaceContainer,
    onSurfaceVariant = UniconLightOnSurfaceVariant,
    surfaceContainerLowest = UniconLightSurface,
    surfaceContainerLow = UniconLightSurfaceLow,
    surfaceContainer = UniconLightSurfaceContainer,
    surfaceContainerHigh = UniconLightSurfaceHigh,
    surfaceContainerHighest = UniconLightSurfaceHighest,
    outline = UniconLightOutline,
    outlineVariant = UniconLightOutlineVariant,
    inverseSurface = UniconLightInverseSurface,
    inverseOnSurface = UniconLightInverseOnSurface,
    inversePrimary = UniconLightInversePrimary,
    error = UniconLightError,
    errorContainer = UniconLightErrorContainer,
    onErrorContainer = UniconLightOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = UniconDarkPrimary,
    onPrimary = UniconDarkOnPrimary,
    primaryContainer = UniconDarkPrimaryContainer,
    onPrimaryContainer = UniconDarkOnPrimaryContainer,
    secondary = UniconDarkSecondary,
    onSecondary = UniconDarkOnSecondary,
    secondaryContainer = UniconDarkSecondaryContainer,
    onSecondaryContainer = UniconDarkOnSecondaryContainer,
    tertiary = UniconDarkTertiary,
    onTertiary = UniconDarkOnTertiary,
    tertiaryContainer = UniconDarkTertiaryContainer,
    onTertiaryContainer = UniconDarkOnTertiaryContainer,
    background = UniconDarkSurface,
    onBackground = UniconDarkOnSurface,
    surface = UniconDarkSurface,
    onSurface = UniconDarkOnSurface,
    surfaceVariant = UniconDarkSurfaceContainer,
    onSurfaceVariant = UniconDarkOnSurfaceVariant,
    surfaceContainerLowest = UniconDarkSurface,
    surfaceContainerLow = UniconDarkSurfaceLow,
    surfaceContainer = UniconDarkSurfaceContainer,
    surfaceContainerHigh = UniconDarkSurfaceHigh,
    surfaceContainerHighest = UniconDarkSurfaceHighest,
    outline = UniconDarkOutline,
    outlineVariant = UniconDarkOutlineVariant,
    inverseSurface = UniconDarkInverseSurface,
    inverseOnSurface = UniconDarkInverseOnSurface,
    inversePrimary = UniconDarkInversePrimary,
    error = UniconDarkError,
    errorContainer = UniconDarkErrorContainer,
    onErrorContainer = UniconDarkOnErrorContainer
)

@Composable
fun UniconTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic && darkTheme -> dynamicDarkColorScheme(context)
        useDynamic && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extended = if (darkTheme) {
        UniconExtendedColors(
            success = UniconDarkSuccess,
            successContainer = UniconDarkSuccessContainer,
            onSuccessContainer = UniconDarkOnSuccessContainer,
            surfaceLow = colorScheme.surfaceContainerLow,
            surfaceHigh = colorScheme.surfaceContainerHigh,
            surfaceHighest = colorScheme.surfaceContainerHighest
        )
    } else {
        UniconExtendedColors(
            success = UniconLightSuccess,
            successContainer = UniconLightSuccessContainer,
            onSuccessContainer = UniconLightOnSuccessContainer,
            surfaceLow = colorScheme.surfaceContainerLow,
            surfaceHigh = colorScheme.surfaceContainerHigh,
            surfaceHighest = colorScheme.surfaceContainerHighest
        )
    }

    CompositionLocalProvider(LocalUniconColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UniconTypography,
            shapes = UniconShapes,
            content = content
        )
    }
}
