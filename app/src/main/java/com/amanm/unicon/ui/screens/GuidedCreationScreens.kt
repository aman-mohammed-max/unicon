package com.amanm.unicon.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amanm.unicon.R
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.PromptDraft
import com.amanm.unicon.data.model.PromptFinish
import com.amanm.unicon.data.model.PromptPalette
import com.amanm.unicon.data.model.PromptShapeOption
import com.amanm.unicon.data.model.PromptSlot
import com.amanm.unicon.data.model.StarterStyle
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.AppTopBar
import com.amanm.unicon.ui.components.DetailTopBar
import com.amanm.unicon.ui.components.GroupedSettingRow
import com.amanm.unicon.ui.components.GroupedSettings
import com.amanm.unicon.ui.components.PrimaryActionButton
import com.amanm.unicon.ui.components.SecondaryTextAction
import com.amanm.unicon.ui.components.SelectionControl
import com.amanm.unicon.ui.components.TopBarChip
import com.amanm.unicon.ui.components.UniconField
import com.amanm.unicon.ui.components.UniconSwitch
import com.amanm.unicon.ui.components.UnsavedChangesDialog
import com.amanm.unicon.ui.theme.LocalUniconColors
import com.amanm.unicon.ui.theme.ScallopedShape
import com.amanm.unicon.ui.theme.UniconText
import com.amanm.unicon.ui.theme.uniconStyle

private const val PROMPT_SLOT_TAG = "SLOT"

private data class StyleArtworkSpec(
    val mainIcon: ImageVector,
    val mainSilhouette: Color,
    val mainGlyph: Color,
    val secondarySilhouette: Color,
    val secondaryGlyph: Color,
    val mainShape: Shape,
    val secondaryShape: Shape,
    val mainRotation: Float,
    val secondaryRotation: Float
)

private fun styleArtworkSpec(style: StarterStyle): StyleArtworkSpec = when (style) {
    StarterStyle.SOFT_CLAY -> StyleArtworkSpec(
        mainIcon = Icons.Rounded.PhotoCamera,
        mainSilhouette = Color(0xFFE6C2FF),
        mainGlyph = Color(0xFF280D3C),
        secondarySilhouette = Color(0xFFE6C2FF),
        secondaryGlyph = Color(0xFF280D3C),
        mainShape = CircleShape,
        secondaryShape = CircleShape,
        mainRotation = 8f,
        secondaryRotation = -8f
    )
    StarterStyle.PAPER_CUT -> StyleArtworkSpec(
        mainIcon = Icons.Rounded.Layers,
        mainSilhouette = Color.White,
        mainGlyph = Color(0xFF280D3C),
        secondarySilhouette = Color.White,
        secondaryGlyph = Color(0xFF280D3C),
        mainShape = RoundedCornerShape(17.dp),
        secondaryShape = CircleShape,
        mainRotation = -12f,
        secondaryRotation = 12f
    )
    StarterStyle.BLOOM -> StyleArtworkSpec(
        mainIcon = Icons.Rounded.LocalFlorist,
        mainSilhouette = Color(0xFF67249B),
        mainGlyph = Color.White,
        secondarySilhouette = Color(0xFF67249B),
        secondaryGlyph = Color.White,
        mainShape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
        secondaryShape = CircleShape,
        mainRotation = 8f,
        secondaryRotation = -8f
    )
    StarterStyle.MONOCHROME -> StyleArtworkSpec(
        mainIcon = Icons.Rounded.Contrast,
        mainSilhouette = Color.White,
        mainGlyph = Color(0xFF280D3C),
        secondarySilhouette = Color.White,
        secondaryGlyph = Color(0xFF280D3C),
        mainShape = CircleShape,
        secondaryShape = CircleShape,
        mainRotation = 0f,
        secondaryRotation = 0f
    )
    StarterStyle.GLASS -> StyleArtworkSpec(
        mainIcon = Icons.Rounded.WaterDrop,
        mainSilhouette = Color(0xFFE6C2FF),
        mainGlyph = Color(0xFF280D3C),
        secondarySilhouette = Color(0xFFE6C2FF),
        secondaryGlyph = Color(0xFF280D3C),
        mainShape = RoundedCornerShape(17.dp),
        secondaryShape = CircleShape,
        mainRotation = 14f,
        secondaryRotation = -14f
    )
    StarterStyle.PLAYFUL -> StyleArtworkSpec(
        mainIcon = Icons.Rounded.Category,
        mainSilhouette = Color(0xFFFFE794),
        mainGlyph = Color(0xFF2C2000),
        secondarySilhouette = Color(0xFFFFE794),
        secondaryGlyph = Color(0xFF2C2000),
        mainShape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
        secondaryShape = CircleShape,
        mainRotation = -14f,
        secondaryRotation = 14f
    )
}

/**
 * Screen 13 — New Pack (Style gallery)
 */
@Composable
fun NewPackScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onSelectStyle: (StarterStyle) -> Unit,
    onBuildMyPrompt: () -> Unit,
    onWriteMyOwn: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.new_pack_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.new_pack_headline),
                    style = UniconText.display42,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StarterStyle.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { style ->
                                StyleCard(
                                    style = style,
                                    selected = state.draft.starterStyle == style,
                                    onClick = { onSelectStyle(style) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.new_pack_build_prompt),
                    onClick = onBuildMyPrompt,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward
                )
                SecondaryTextAction(
                    text = stringResource(R.string.new_pack_write_my_own),
                    onClick = onWriteMyOwn
                )
            }
        }
    }
}

@Composable
private fun StyleCard(
    style: StarterStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = when (style) {
        StarterStyle.SOFT_CLAY -> scheme.surfaceContainerHigh
        StarterStyle.PAPER_CUT -> scheme.tertiaryContainer
        StarterStyle.BLOOM -> scheme.surfaceContainer
        StarterStyle.MONOCHROME -> scheme.secondaryContainer
        StarterStyle.GLASS -> scheme.surfaceContainer
        StarterStyle.PLAYFUL -> scheme.primaryContainer
    }
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .height(132.dp)
            .clip(shape)
            .background(containerColor)
            .then(if (selected) Modifier.border(4.dp, scheme.primary, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 15.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        StyleStudyArtwork(
            style = style,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = starterStyleTitle(style),
                style = UniconText.title16,
                color = scheme.onSurface,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StyleStudyArtwork(
    style: StarterStyle,
    modifier: Modifier = Modifier
) {
    val spec = styleArtworkSpec(style)
    Row(
        modifier = modifier.height(85.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudyIcon(
            icon = spec.mainIcon,
            glyphColor = spec.mainGlyph,
            silhouetteColor = spec.mainSilhouette,
            shape = spec.mainShape,
            rotation = spec.mainRotation,
            size = 69.dp,
            iconSize = 32.dp
        )
        StudyIcon(
            icon = Icons.Rounded.MusicNote,
            glyphColor = spec.secondaryGlyph,
            silhouetteColor = spec.secondarySilhouette,
            shape = spec.secondaryShape,
            rotation = spec.secondaryRotation,
            size = 38.dp,
            iconSize = 18.dp
        )
    }
}

@Composable
private fun StudyIcon(
    icon: ImageVector,
    glyphColor: Color,
    silhouetteColor: Color,
    shape: Shape,
    rotation: Float,
    size: Dp,
    iconSize: Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .rotate(rotation)
            .clip(shape)
            .background(silhouetteColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = glyphColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Screen 14 — Icon Direction (Guided prompt with underlined tappable slots)
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun IconDirectionScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onTapSlot: (PromptSlot) -> Unit,
    onInspireMe: () -> Unit,
    onOpenPackSkills: () -> Unit,
    onWriteOwn: () -> Unit,
    onPreviewSixIcons: () -> Unit,
    onRestoreDraft: (PromptDraft) -> Unit = {},
    onUnsavedChanges: ((save: (() -> Unit)?, discard: () -> Unit) -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val draft = state.draft
    val initialDraft = remember { state.draft }
    var showUnsavedDialog by remember { mutableStateOf(false) }
    val hasEdits = draft.finish != initialDraft.finish ||
        draft.palette != initialDraft.palette ||
        draft.customPaletteDescription != initialDraft.customPaletteDescription ||
        draft.shapeOption != initialDraft.shapeOption ||
        draft.selectedSkillIds != initialDraft.selectedSkillIds
    val handleBack = {
        when {
            !hasEdits -> onBack()
            onUnsavedChanges != null -> onUnsavedChanges(null) { onRestoreDraft(initialDraft) }
            else -> showUnsavedDialog = true
        }
    }
    BackHandler(enabled = hasEdits && !showUnsavedDialog) {
        handleBack()
    }
    val prefix = stringResource(R.string.icon_direction_prompt_prefix)
    val middle = stringResource(R.string.icon_direction_prompt_middle)
    val andWord = stringResource(R.string.icon_direction_prompt_and)
    val suffix = stringResource(R.string.icon_direction_prompt_suffix)

    val finishWord = finishName(draft.finish).lowercase()
    val paletteWord = if (draft.palette == PromptPalette.CUSTOM) {
        draft.customPaletteDescription.ifBlank {
            stringResource(R.string.icon_direction_custom_palette_fallback)
        }
    } else {
        paletteName(draft.palette).lowercase()
    }
    val shapeWord = when (draft.shapeOption) {
        PromptShapeOption.ROUND -> stringResource(R.string.icon_direction_shape_rounded_slot)
        PromptShapeOption.ROUNDED_SQUARE -> stringResource(R.string.icon_direction_shape_rounded_square_slot)
        PromptShapeOption.SQUIRCLE -> stringResource(R.string.icon_direction_shape_squircle_slot)
    }

    val annotatedPrompt = buildAnnotatedString {
        append(prefix)
        appendPromptSlot(PromptSlot.FINISH, finishWord, scheme.primary)
        append(middle)
        appendPromptSlot(PromptSlot.PALETTE, paletteWord, scheme.primary)
        append(stringResource(R.string.icon_direction_prompt_tones_suffix))
        append(andWord)
        appendPromptSlot(PromptSlot.SHAPE, shapeWord, scheme.primary)
        append(stringResource(R.string.icon_direction_prompt_shapes_suffix))
        append(suffix)
    }

    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.icon_direction_title),
                onBack = handleBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IconFamilyStudy()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(scheme.surfaceContainer)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    @Suppress("DEPRECATION")
                    ClickableText(
                        text = annotatedPrompt,
                        style = uniconStyle(
                            size = 28f,
                            weight = FontWeight.Normal,
                            lineHeightPercent = 1.45f
                        ).copy(color = scheme.onSurface),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { offset ->
                            annotatedPrompt
                                .getStringAnnotations(
                                    tag = PROMPT_SLOT_TAG,
                                    start = offset,
                                    end = offset
                                )
                                .firstOrNull()
                                ?.let { annotation ->
                                    onTapSlot(PromptSlot.valueOf(annotation.item))
                                }
                        }
                    )
                    Text(
                        text = stringResource(R.string.icon_direction_tap_hint),
                        style = uniconStyle(
                            size = 14f,
                            weight = FontWeight.Normal,
                            lineHeightPercent = 1.43f,
                            display = false
                        ),
                        color = scheme.onSurfaceVariant
                    )
                }

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.icon_direction_pack_skills),
                        subtitle = stringResource(
                            R.string.icon_direction_skills_selected,
                            draft.selectedSkillIds.size
                        ),
                        leadingIcon = Icons.Rounded.Tune,
                        leadingTint = scheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onOpenPackSkills
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.icon_direction_preview),
                    onClick = onPreviewSixIcons,
                    icon = Icons.Rounded.AutoAwesome
                )
                SecondaryTextAction(
                    text = stringResource(R.string.icon_direction_inspire),
                    onClick = onInspireMe
                )
            }
        }
    }

    if (showUnsavedDialog) {
        UnsavedChangesDialog(
            onKeepEditing = { showUnsavedDialog = false },
            onDiscard = {
                showUnsavedDialog = false
                onRestoreDraft(initialDraft)
                onBack()
            },
            onSave = {
                showUnsavedDialog = false
                onBack()
            }
        )
    }
}

private fun AnnotatedString.Builder.appendPromptSlot(
    slot: PromptSlot,
    text: String,
    color: Color
) {
    pushStringAnnotation(tag = PROMPT_SLOT_TAG, annotation = slot.name)
    withStyle(
        SpanStyle(
            color = color,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline
        )
    ) {
        append(text)
    }
    pop()
}

@Composable
private fun IconFamilyStudy() {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(214.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(scheme.surfaceContainerHigh)
    ) {
        val scale = (maxWidth.value / 380f).coerceIn(0.72f, 1f)
        IconFamilyArtwork(
            icon = Icons.Rounded.PhotoCamera,
            iconSize = 68.dp,
            silhouetteColor = scheme.tertiaryContainer,
            glyphColor = scheme.onTertiaryContainer,
            silhouetteShape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
            rotation = 9f,
            modifier = Modifier
                .offset(x = (22f * scale).dp, y = (16f * scale).dp)
                .size((144f * scale).dp)
        )
        IconFamilyArtwork(
            icon = Icons.Rounded.Call,
            iconSize = 45.dp,
            silhouetteColor = scheme.primary,
            glyphColor = scheme.onPrimary,
            silhouetteShape = CircleShape,
            rotation = -9f,
            modifier = Modifier
                .offset(x = (197f * scale).dp, y = (12f * scale).dp)
                .size((95f * scale).dp)
        )
        IconFamilyArtwork(
            icon = Icons.Rounded.Chat,
            iconSize = 47.dp,
            silhouetteColor = scheme.secondaryContainer,
            glyphColor = scheme.onSecondaryContainer,
            silhouetteShape = RoundedCornerShape(25.dp),
            rotation = 12f,
            modifier = Modifier
                .offset(x = (244f * scale).dp, y = (98f * scale).dp)
                .size((100f * scale).dp)
        )
        IconFamilyArtwork(
            icon = Icons.Rounded.LocalFlorist,
            iconSize = 29.dp,
            silhouetteColor = scheme.onPrimary,
            glyphColor = scheme.primary,
            silhouetteShape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
            rotation = -8f,
            modifier = Modifier
                .offset(x = (119f * scale).dp, y = (137f * scale).dp)
                .size((62f * scale).dp)
        )
    }
}

@Composable
private fun IconFamilyArtwork(
    icon: ImageVector,
    iconSize: Dp,
    silhouetteColor: Color?,
    glyphColor: Color,
    silhouetteShape: Shape = RoundedCornerShape(24.dp),
    rotation: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(rotation)
            .then(
            if (silhouetteColor != null) {
                Modifier
                    .clip(silhouetteShape)
                    .background(silhouetteColor)
            } else {
                Modifier
            }
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = glyphColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Screen 15 — Option Picker (Reusable slot picker for Finish, Palette, Shape)
 */
@Composable
fun OptionPickerScreen(
    state: UniconUiState,
    onCancel: () -> Unit,
    onCommitFinish: (PromptFinish) -> Unit,
    onCommitPalette: (PromptPalette, String) -> Unit,
    onCommitShape: (PromptShapeOption) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val slot = state.activeSlotBeingEdited
    var chosenFinish by remember(state.draft.finish) { mutableStateOf(state.draft.finish) }
    var chosenPalette by remember(state.draft.palette) { mutableStateOf(state.draft.palette) }
    var customPaletteText by remember(state.draft.customPaletteDescription) {
        mutableStateOf(state.draft.customPaletteDescription)
    }
    var chosenShape by remember(state.draft.shapeOption) { mutableStateOf(state.draft.shapeOption) }

    val title = when (slot) {
        PromptSlot.FINISH -> stringResource(R.string.option_title_finish)
        PromptSlot.PALETTE -> stringResource(R.string.option_title_palette)
        PromptSlot.SHAPE -> stringResource(R.string.option_title_shape)
    }
    val headline = when (slot) {
        PromptSlot.FINISH -> stringResource(R.string.option_headline_finish)
        PromptSlot.PALETTE -> stringResource(R.string.option_headline_palette)
        PromptSlot.SHAPE -> stringResource(R.string.option_headline_shape)
    }
    val shapeName = shapeTitle(state.draft.shapeOption)
    val draftFinishName = finishName(state.draft.finish)
    val draftPaletteName = paletteName(state.draft.palette)
    val subtitle = when (slot) {
        PromptSlot.FINISH -> stringResource(
            R.string.option_subtitle_finish,
            draftPaletteName,
            shapeName
        )
        PromptSlot.PALETTE -> stringResource(
            R.string.option_subtitle_palette,
            draftFinishName,
            shapeName
        )
        PromptSlot.SHAPE -> stringResource(
            R.string.option_subtitle_shape,
            draftFinishName,
            draftPaletteName
        )
    }
    val chosenFinishName = finishName(chosenFinish)
    val chosenPaletteName = paletteName(chosenPalette)
    val actionText = when (slot) {
        PromptSlot.FINISH -> stringResource(
            R.string.option_use_finish,
            chosenFinishName.lowercase()
        )
        PromptSlot.PALETTE -> stringResource(
            R.string.option_use_palette,
            chosenPaletteName.lowercase()
        )
        PromptSlot.SHAPE -> stringResource(
            R.string.option_use_shape,
            shapeOptionName(chosenShape).lowercase()
        )
    }

    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            DetailTopBar(
                title = title,
                onBack = onCancel
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = subtitle,
                    style = UniconText.body15,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = headline,
                    style = UniconText.display40,
                    color = scheme.onSurface
                )
                when (slot) {
                    PromptSlot.FINISH -> {
                        GroupedSettings {
                            PromptFinish.entries.forEach { item ->
                                GroupedSettingRow(
                                    title = finishName(item),
                                    subtitle = stringResource(finishSubtitleRes(item)),
                                    leadingIcon = finishIcon(item),
                                    leadingTint = scheme.primary,
                                    onClick = { chosenFinish = item },
                                    trailing = {
                                        SelectionControl(
                                            selected = chosenFinish == item,
                                            onClick = { chosenFinish = item },
                                            unselectedTint = scheme.outline
                                        )
                                    }
                                )
                            }
                        }
                    }
                    PromptSlot.PALETTE -> {
                        GroupedSettings {
                            PromptPalette.entries.forEach { item ->
                                GroupedSettingRow(
                                    title = paletteName(item),
                                    subtitle = stringResource(paletteSubtitleRes(item)),
                                    leadingIcon = paletteIcon(item),
                                    leadingTint = scheme.primary,
                                    onClick = { chosenPalette = item },
                                    trailing = {
                                        SelectionControl(
                                            selected = chosenPalette == item,
                                            onClick = { chosenPalette = item },
                                            unselectedTint = scheme.outline
                                        )
                                    }
                                )
                            }
                        }
                        if (chosenPalette == PromptPalette.CUSTOM) {
                            UniconField(
                                label = stringResource(R.string.option_custom_palette_label),
                                value = customPaletteText,
                                onValueChange = { customPaletteText = it },
                                singleLine = true
                            )
                        }
                    }
                    PromptSlot.SHAPE -> {
                        GroupedSettings {
                            PromptShapeOption.entries.forEach { item ->
                                GroupedSettingRow(
                                    title = shapeOptionName(item),
                                    subtitle = stringResource(shapeOptionSubtitleRes(item)),
                                    leadingIcon = shapeIcon(item),
                                    leadingTint = scheme.primary,
                                    onClick = { chosenShape = item },
                                    trailing = {
                                        SelectionControl(
                                            selected = chosenShape == item,
                                            onClick = { chosenShape = item },
                                            unselectedTint = scheme.outline
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = actionText,
                    onClick = {
                        when (slot) {
                            PromptSlot.FINISH -> onCommitFinish(chosenFinish)
                            PromptSlot.PALETTE -> onCommitPalette(chosenPalette, customPaletteText)
                            PromptSlot.SHAPE -> onCommitShape(chosenShape)
                        }
                    }
                )
                SecondaryTextAction(
                    text = stringResource(R.string.option_cancel),
                    onClick = onCancel
                )
            }
        }
    }
}

private fun finishIcon(finish: PromptFinish): ImageVector = when (finish) {
    PromptFinish.SOFT_CLAY -> Icons.Rounded.PhotoCamera
    PromptFinish.PAPER_CUT -> Icons.Rounded.Layers
    PromptFinish.BLOOM -> Icons.Rounded.LocalFlorist
    PromptFinish.MONOCHROME -> Icons.Rounded.Contrast
    PromptFinish.GLASS -> Icons.Rounded.WaterDrop
    PromptFinish.PLAYFUL -> Icons.Rounded.Category
}

private fun paletteIcon(palette: PromptPalette): ImageVector = when (palette) {
    PromptPalette.LAVENDER -> Icons.Rounded.LocalFlorist
    PromptPalette.CREAM -> Icons.Rounded.LightMode
    PromptPalette.SAGE -> Icons.Rounded.Eco
    PromptPalette.CHARCOAL -> Icons.Rounded.DarkMode
    PromptPalette.CUSTOM -> Icons.Rounded.Colorize
}

private fun shapeIcon(shape: PromptShapeOption): ImageVector = when (shape) {
    PromptShapeOption.ROUND -> Icons.Rounded.Circle
    PromptShapeOption.ROUNDED_SQUARE -> Icons.Rounded.CropSquare
    PromptShapeOption.SQUIRCLE -> Icons.Rounded.RoundedCorner
}

@Composable
private fun shapeTitle(shape: PromptShapeOption): String = when (shape) {
    PromptShapeOption.ROUND -> stringResource(R.string.option_shape_title_round)
    PromptShapeOption.ROUNDED_SQUARE -> stringResource(R.string.option_shape_title_rounded_square)
    PromptShapeOption.SQUIRCLE -> stringResource(R.string.option_shape_title_squircle)
}

/**
 * Screen 16 — Sample Preview (6 icons)
 */
@Composable
fun SamplePreviewScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onEditPrompt: () -> Unit,
    onOpenPackSkills: () -> Unit,
    onTryAnotherPreview: () -> Unit,
    onChooseApps: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val draft = state.draft
    val sampleLabels = listOf(
        stringResource(R.string.sample_icon_phone),
        stringResource(R.string.sample_icon_camera),
        stringResource(R.string.sample_icon_messages),
        stringResource(R.string.sample_icon_maps),
        stringResource(R.string.sample_icon_photos),
        stringResource(R.string.sample_icon_music)
    )
    val paths = draft.samplePreviewPaths
    val skillCount = draft.selectedSkillIds.size

    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.sample_preview_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = draft.name,
                    style = UniconText.display40,
                    color = scheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.sample_preview_subtitle,
                        finishName(draft.finish),
                        paletteName(draft.palette),
                        shapeTitle(draft.shapeOption)
                    ),
                    style = UniconText.body15,
                    color = scheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(scheme.surfaceContainerHigh)
                ) {
                    if (state.isPreviewLoading) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(246.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.sample_preview_loading),
                                style = UniconText.body15,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    } else {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            val tileSize = minOf(98.dp, (maxWidth - 16.dp) / 3f)
                            val sampleIcons = listOf(
                                Icons.Rounded.Call,
                                Icons.Rounded.PhotoCamera,
                                Icons.Rounded.Chat,
                                Icons.Rounded.NearMe,
                                Icons.Rounded.PhotoLibrary,
                                Icons.Rounded.MusicNote
                            )
                            val sampleShapes = listOf(
                                CircleShape,
                                ScallopedShape(lobes = 10, depthFraction = 0.14f),
                                RoundedCornerShape(24.dp),
                                RoundedCornerShape(24.dp),
                                ScallopedShape(lobes = 10, depthFraction = 0.14f),
                                CircleShape
                            )
                            val sampleContainers = listOf(
                                scheme.primaryContainer,
                                scheme.tertiaryContainer,
                                scheme.primaryContainer,
                                scheme.primaryContainer,
                                scheme.primaryContainer,
                                scheme.tertiaryContainer
                            )
                            val sampleContent = listOf(
                                scheme.onPrimaryContainer,
                                scheme.onTertiaryContainer,
                                scheme.onPrimaryContainer,
                                scheme.onPrimaryContainer,
                                scheme.onPrimaryContainer,
                                scheme.onTertiaryContainer
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                for (row in 0..1) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        for (col in 0..2) {
                                            val index = row * 3 + col
                                            val label = sampleLabels[index]
                                            IconSampleArtwork(
                                                size = tileSize,
                                                shape = sampleShapes[index],
                                                containerColor = sampleContainers[index],
                                                fallbackIcon = sampleIcons[index],
                                                iconSize = 46.dp,
                                                imagePath = paths.getOrNull(index).orEmpty(),
                                                label = label,
                                                contentColor = sampleContent[index]
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChoiceChip(
                        text = stringResource(R.string.sample_preview_edit_prompt),
                        onClick = onEditPrompt
                    )
                    ChoiceChip(
                        text = pluralStringResource(
                            R.plurals.sample_preview_skills_count,
                            skillCount,
                            skillCount
                        ),
                        onClick = onOpenPackSkills
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.sample_preview_choose_apps),
                    onClick = onChooseApps,
                    enabled = !state.isPreviewLoading,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward
                )
                SecondaryTextAction(
                    text = stringResource(R.string.sample_preview_try_another),
                    onClick = onTryAnotherPreview,
                    enabled = !state.isPreviewLoading
                )
            }
        }
    }
}

@Composable
private fun ChoiceChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(scheme.surface)
            .border(1.dp, scheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = uniconStyle(
                size = 14f,
                weight = FontWeight.Medium,
                lineHeightPercent = 1.15f,
                display = false
            ),
            color = scheme.onSurfaceVariant
        )
    }
}

/**
 * Screen 04 — Describe Pack (Free-form prompt editor + Auto-Describe + Wallpaper colors + Shape)
 */
@Composable
fun DescribePackScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onPromptChange: (String) -> Unit,
    onShapeChange: (IconShape) -> Unit,
    onToggleWallpaperColors: (Boolean) -> Unit,
    onPaletteDescChange: (String) -> Unit,
    onAutoDescribe: () -> Unit,
    onApplyPreset: (String, String, List<String>) -> Unit,
    onOpenGuidedPrompt: () -> Unit,
    onOpenPackSkills: () -> Unit,
    onChooseApps: () -> Unit,
    onUnsavedChanges: ((save: (() -> Unit)?, discard: () -> Unit) -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val initialPrompt = remember { state.draft.prompt }
    val initialName = remember { state.draft.name }
    var showUnsavedDialog by remember { mutableStateOf(false) }

    val hasEdits = state.draft.prompt != initialPrompt || state.draft.name != initialName
    val discardEdits = {
        onNameChange(initialName)
        onPromptChange(initialPrompt)
    }
    val handleBack = {
        when {
            !hasEdits -> onBack()
            onUnsavedChanges != null -> onUnsavedChanges(null, discardEdits)
            else -> showUnsavedDialog = true
        }
    }
    val presetName = stringResource(R.string.describe_pack_preset_name)
    val presetPrompt = stringResource(R.string.describe_pack_preset_prompt)
    val providerName = state.activeProvider?.let { providerKindName(it.kind) }
        ?: stringResource(R.string.describe_pack_provider_chatgpt)
    val success = LocalUniconColors.current

    BackHandler(enabled = !showUnsavedDialog) {
        handleBack()
    }

    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.describe_pack_title),
                onBack = handleBack,
                titleStyle = UniconText.title24,
                trailing = {
                    TopBarChip(
                        text = providerName,
                        containerColor = success.successContainer,
                        contentColor = success.success,
                        showDot = true,
                        dotColor = success.success,
                        dotSize = 8.dp,
                        textStyle = uniconStyle(
                            size = 12f,
                            weight = FontWeight.Medium,
                            lineHeightPercent = 1.25f
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PackNameField(
                    value = state.draft.name,
                    onValueChange = onNameChange
                )
                PromptCard(
                    value = state.draft.prompt,
                    onValueChange = onPromptChange,
                    onAutoDescribe = onAutoDescribe,
                    onApplyPreset = {
                        onApplyPreset(presetName, presetPrompt, PromptPalette.LAVENDER.hexes)
                    },
                    onClear = { onPromptChange("") }
                )
                AutoColorCard(
                    useWallpaperColors = state.draft.useWallpaperColors,
                    onToggleWallpaperColors = onToggleWallpaperColors,
                    paletteHexes = state.draft.paletteHexes,
                    customPaletteText = state.draft.customPaletteDescription,
                    onCustomPaletteTextChange = onPaletteDescChange
                )
                ShapeCard(
                    selectedShape = state.draft.iconShape,
                    onShapeChange = onShapeChange
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedActionPill(
                    text = stringResource(R.string.describe_pack_guided_prompt),
                    onClick = onOpenGuidedPrompt,
                    modifier = Modifier.weight(1f)
                )
                OutlinedActionPill(
                    text = stringResource(
                        R.string.describe_pack_skills_count,
                        state.draft.selectedSkillIds.size
                    ),
                    onClick = onOpenPackSkills,
                    modifier = Modifier.weight(1f)
                )
            }

            ChooseAppsButton(
                text = stringResource(R.string.describe_pack_choose_apps),
                onClick = onChooseApps
            )
        }
    }

    if (showUnsavedDialog) {
        UnsavedChangesDialog(
            onKeepEditing = { showUnsavedDialog = false },
            onDiscard = {
                showUnsavedDialog = false
                discardEdits()
                onBack()
            }
        )
    }
}

@Composable
private fun PackNameField(
    value: String,
    onValueChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(43.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainer)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = uniconStyle(16f, lineHeightPercent = 1.2f).copy(color = scheme.onSurface),
            cursorBrush = SolidColor(scheme.primary)
        )
        Text(
            text = stringResource(R.string.describe_pack_name_hint),
            style = uniconStyle(12f, lineHeightPercent = 1.17f, display = false),
            color = scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PromptCard(
    value: String,
    onValueChange: (String) -> Unit,
    onAutoDescribe: () -> Unit,
    onApplyPreset: () -> Unit,
    onClear: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.describe_pack_style_prompt),
                style = uniconStyle(
                    size = 14f,
                    weight = FontWeight.Bold,
                    lineHeightPercent = 1.28f
                ),
                color = scheme.onSurface
            )
            Text(
                text = stringResource(R.string.describe_pack_auto_described),
                style = uniconStyle(
                    size = 12f,
                    weight = FontWeight.Medium,
                    lineHeightPercent = 1.17f,
                    display = false
                ),
                color = scheme.primary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, scheme.outline, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 2,
                textStyle = uniconStyle(
                    size = 14f,
                    lineHeightPercent = 1.43f,
                    display = false
                ).copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AutoDescribeChip(onClick = onAutoDescribe)
            PresetChip(onClick = onApplyPreset)
            ClearChip(onClick = onClear)
        }
    }
}

@Composable
private fun AutoDescribeChip(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoFixHigh,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = stringResource(R.string.describe_pack_auto_describe),
            style = uniconStyle(
                size = 14f,
                weight = FontWeight.Medium,
                lineHeightPercent = 1.15f,
                display = false
            ),
            color = scheme.primary
        )
    }
}

@Composable
private fun PresetChip(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(scheme.surface)
            .border(1.dp, scheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.describe_pack_preset_name),
            style = uniconStyle(
                size = 12f,
                weight = FontWeight.Medium,
                lineHeightPercent = 1.33f,
                display = false
            ),
            color = scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ClearChip(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.describe_pack_clear),
            style = uniconStyle(
                size = 12f,
                weight = FontWeight.Medium,
                lineHeightPercent = 1.33f,
                display = false
            ),
            color = scheme.primary
        )
    }
}

@Composable
private fun AutoColorCard(
    useWallpaperColors: Boolean,
    onToggleWallpaperColors: (Boolean) -> Unit,
    paletteHexes: List<String>,
    customPaletteText: String,
    onCustomPaletteTextChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.describe_pack_auto_coloring),
                    style = uniconStyle(
                        size = 16f,
                        weight = FontWeight.Medium,
                        lineHeightPercent = 1.2f,
                        display = false
                    ),
                    color = scheme.onSurface
                )
                Text(
                    text = stringResource(R.string.describe_pack_auto_coloring_subtitle),
                    style = uniconStyle(12f, lineHeightPercent = 1.17f, display = false),
                    color = scheme.onSurfaceVariant
                )
            }
            UniconSwitch(
                checked = useWallpaperColors,
                onCheckedChange = onToggleWallpaperColors
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(CircleShape)
                .border(1.dp, scheme.outlineVariant, CircleShape)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.describe_pack_colors_prefix),
                    style = uniconStyle(13f, lineHeightPercent = 15f / 13f, display = false),
                    color = scheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                ) {
                    BasicTextField(
                        value = customPaletteText,
                        onValueChange = onCustomPaletteTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = uniconStyle(13f, lineHeightPercent = 15f / 13f, display = false)
                            .copy(color = scheme.onSurface),
                        cursorBrush = SolidColor(scheme.primary)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            paletteHexes.take(6).forEach { hex ->
                MonetSwatch(hex = hex)
            }
        }
    }
}

@Composable
private fun MonetSwatch(hex: String) {
    val swatch = remember(hex) {
        runCatching { Color(android.graphics.Color.parseColor(hex)) }
            .getOrDefault(Color(0xFF67249B))
    }
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(swatch)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.35f))
        )
    }
}

@Composable
private fun ShapeCard(
    selectedShape: IconShape,
    onShapeChange: (IconShape) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.describe_pack_icon_shape),
            style = uniconStyle(
                size = 14f,
                weight = FontWeight.Bold,
                lineHeightPercent = 1.3f,
            ),
            color = scheme.onSurface
        )
        val shapes = IconShape.entries
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, scheme.outline, RoundedCornerShape(20.dp))
        ) {
            shapes.forEach { shape ->
                val selected = selectedShape == shape
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .then(
                            if (selected) {
                                Modifier.background(scheme.secondaryContainer)
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onShapeChange(shape) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        4.dp,
                        Alignment.CenterHorizontally
                    )
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = scheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = iconShapeName(shape),
                        style = uniconStyle(
                            size = 13f,
                            weight = FontWeight.Medium,
                            lineHeightPercent = 1.15f,
                            display = false
                        ),
                        color = if (selected) {
                            scheme.onSecondaryContainer
                        } else {
                            scheme.onSurface
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun OutlinedActionPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(CircleShape)
            .background(scheme.surface)
            .border(1.dp, scheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = UniconText.body16Medium,
            color = scheme.primary
        )
    }
}

@Composable
private fun ChooseAppsButton(
    text: String,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary
        )
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = uniconStyle(
                size = 16f,
                weight = FontWeight.Bold,
                lineHeightPercent = 1.25f
            )
        )
    }
}
