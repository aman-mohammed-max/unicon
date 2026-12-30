package com.amanm.unicon.ui.screens

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.amanm.unicon.R
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.PromptFinish
import com.amanm.unicon.data.model.PromptPalette
import com.amanm.unicon.data.model.PromptShapeOption
import com.amanm.unicon.data.model.StarterStyle

@StringRes
fun starterStyleTitleRes(style: StarterStyle): Int = when (style) {
    StarterStyle.SOFT_CLAY -> R.string.label_style_soft_clay
    StarterStyle.PAPER_CUT -> R.string.label_style_paper_cut
    StarterStyle.BLOOM -> R.string.label_style_bloom
    StarterStyle.MONOCHROME -> R.string.label_style_monochrome
    StarterStyle.GLASS -> R.string.label_style_glass
    StarterStyle.PLAYFUL -> R.string.label_style_playful
}

@StringRes
fun starterStyleSubtitleRes(style: StarterStyle): Int = when (style) {
    StarterStyle.SOFT_CLAY -> R.string.label_subtitle_soft_clay
    StarterStyle.PAPER_CUT -> R.string.label_subtitle_paper_cut
    StarterStyle.BLOOM -> R.string.label_subtitle_bloom
    StarterStyle.MONOCHROME -> R.string.label_subtitle_monochrome
    StarterStyle.GLASS -> R.string.label_subtitle_glass
    StarterStyle.PLAYFUL -> R.string.label_subtitle_playful
}

@StringRes
fun finishNameRes(finish: PromptFinish): Int = when (finish) {
    PromptFinish.SOFT_CLAY -> R.string.label_style_soft_clay
    PromptFinish.PAPER_CUT -> R.string.label_style_paper_cut
    PromptFinish.BLOOM -> R.string.label_style_bloom
    PromptFinish.MONOCHROME -> R.string.label_style_monochrome
    PromptFinish.GLASS -> R.string.label_style_glass
    PromptFinish.PLAYFUL -> R.string.label_style_playful
}

@StringRes
fun finishSubtitleRes(finish: PromptFinish): Int = when (finish) {
    PromptFinish.SOFT_CLAY -> R.string.label_subtitle_soft_clay
    PromptFinish.PAPER_CUT -> R.string.label_subtitle_paper_cut
    PromptFinish.BLOOM -> R.string.label_subtitle_bloom
    PromptFinish.MONOCHROME -> R.string.label_subtitle_monochrome
    PromptFinish.GLASS -> R.string.label_subtitle_glass
    PromptFinish.PLAYFUL -> R.string.label_subtitle_playful
}

@StringRes
fun paletteNameRes(palette: PromptPalette): Int = when (palette) {
    PromptPalette.LAVENDER -> R.string.label_palette_lavender
    PromptPalette.CREAM -> R.string.label_palette_cream
    PromptPalette.SAGE -> R.string.label_palette_sage
    PromptPalette.CHARCOAL -> R.string.label_palette_charcoal
    PromptPalette.CUSTOM -> R.string.label_palette_custom
}

@StringRes
fun paletteSubtitleRes(palette: PromptPalette): Int = when (palette) {
    PromptPalette.LAVENDER -> R.string.label_palette_subtitle_lavender
    PromptPalette.CREAM -> R.string.label_palette_subtitle_cream
    PromptPalette.SAGE -> R.string.label_palette_subtitle_sage
    PromptPalette.CHARCOAL -> R.string.label_palette_subtitle_charcoal
    PromptPalette.CUSTOM -> R.string.label_palette_subtitle_custom
}

@StringRes
fun shapeOptionNameRes(shape: PromptShapeOption): Int = when (shape) {
    PromptShapeOption.ROUND -> R.string.label_shape_round
    PromptShapeOption.ROUNDED_SQUARE -> R.string.label_shape_rounded_square
    PromptShapeOption.SQUIRCLE -> R.string.label_shape_squircle
}

@StringRes
fun shapeOptionSubtitleRes(shape: PromptShapeOption): Int = when (shape) {
    PromptShapeOption.ROUND -> R.string.label_shape_subtitle_round
    PromptShapeOption.ROUNDED_SQUARE -> R.string.label_shape_subtitle_rounded_square
    PromptShapeOption.SQUIRCLE -> R.string.label_shape_subtitle_squircle
}

@StringRes
fun iconShapeNameRes(shape: IconShape): Int = when (shape) {
    IconShape.CIRCLE -> R.string.label_icon_shape_circle
    IconShape.SQUIRCLE -> R.string.label_icon_shape_squircle
    IconShape.CLOVER -> R.string.label_icon_shape_clover
    IconShape.ROUNDED -> R.string.label_icon_shape_rounded
}

@StringRes
fun iconShapePromptRes(shape: IconShape): Int = when (shape) {
    IconShape.CIRCLE -> R.string.label_icon_shape_prompt_circle
    IconShape.SQUIRCLE -> R.string.label_icon_shape_prompt_squircle
    IconShape.CLOVER -> R.string.label_icon_shape_prompt_clover
    IconShape.ROUNDED -> R.string.label_icon_shape_prompt_rounded
}

@StringRes
fun providerKindNameRes(kind: AiProviderKind): Int = when (kind) {
    AiProviderKind.CHATGPT -> R.string.label_provider_chatgpt
    AiProviderKind.OPENAI -> R.string.label_provider_openai
    AiProviderKind.GEMINI -> R.string.label_provider_gemini
    AiProviderKind.ANTHROPIC -> R.string.label_provider_anthropic
    AiProviderKind.CUSTOM -> R.string.label_provider_custom
}

@StringRes
fun providerKindSubtitleRes(kind: AiProviderKind): Int = when (kind) {
    AiProviderKind.CHATGPT -> R.string.label_provider_subtitle_chatgpt
    AiProviderKind.OPENAI -> R.string.label_provider_subtitle_openai
    AiProviderKind.GEMINI -> R.string.label_provider_subtitle_gemini
    AiProviderKind.ANTHROPIC -> R.string.label_provider_subtitle_anthropic
    AiProviderKind.CUSTOM -> R.string.label_provider_subtitle_custom
}

@Composable
fun starterStyleTitle(style: StarterStyle): String = stringResource(starterStyleTitleRes(style))

@Composable
fun finishName(finish: PromptFinish): String = stringResource(finishNameRes(finish))

@Composable
fun paletteName(palette: PromptPalette): String = stringResource(paletteNameRes(palette))

@Composable
fun shapeOptionName(shape: PromptShapeOption): String = stringResource(shapeOptionNameRes(shape))

@Composable
fun iconShapeName(shape: IconShape): String = stringResource(iconShapeNameRes(shape))

@Composable
fun providerKindName(kind: AiProviderKind): String = stringResource(providerKindNameRes(kind))

@Composable
fun providerKindSubtitle(kind: AiProviderKind): String = stringResource(providerKindSubtitleRes(kind))
