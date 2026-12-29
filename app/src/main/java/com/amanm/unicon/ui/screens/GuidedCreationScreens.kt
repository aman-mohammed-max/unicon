package com.amanm.unicon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.PromptFinish
import com.amanm.unicon.data.model.PromptPalette
import com.amanm.unicon.data.model.PromptShapeOption
import com.amanm.unicon.data.model.PromptSlot
import com.amanm.unicon.data.model.StarterStyle
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.ClusterCard
import com.amanm.unicon.ui.components.IconBitmapTile
import com.amanm.unicon.ui.components.OutlinedPillButton
import com.amanm.unicon.ui.components.PaletteSwatchRow
import com.amanm.unicon.ui.components.PrimaryPillButton
import com.amanm.unicon.ui.components.StyleStudyThumb
import com.amanm.unicon.ui.components.TonalPillButton
import com.amanm.unicon.ui.components.UniconTopBar
import com.amanm.unicon.ui.components.UnsavedChangesDialog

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
    val styles = StarterStyle.entries
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "New pack", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Choose a style",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pick a starting look, then customize every detail.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(styles.chunked(2).size) { rowIndex ->
                    val pair = styles.chunked(2)[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { style ->
                            val selected = state.draft.starterStyle == style
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectStyle(style) },
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = if (selected) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else null
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StyleStudyThumb(style = style)
                                    Text(
                                        text = style.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = style.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryPillButton(
                        text = "Build my prompt",
                        onClick = onBuildMyPrompt,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.AutoAwesome
                    )
                    TextButton(
                        onClick = onWriteMyOwn,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Write my own")
                    }
                }
            }
        }
    }
}

/**
 * Screen 14 — Icon Direction (Guided prompt with underlined tappable slots)
 */
@Composable
fun IconDirectionScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onTapSlot: (PromptSlot) -> Unit,
    onInspireMe: () -> Unit,
    onOpenPackSkills: () -> Unit,
    onWriteOwn: () -> Unit,
    onPreviewSixIcons: () -> Unit
) {
    val draft = state.draft
    val annotatedPrompt = buildAnnotatedString {
        append("An icon pack in ")
        pushStringAnnotation(tag = "SLOT", annotation = PromptSlot.FINISH.name)
        withStyle(
            SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append(draft.finish.displayName.lowercase())
        }
        pop()
        append(", with ")
        pushStringAnnotation(tag = "SLOT", annotation = PromptSlot.PALETTE.name)
        withStyle(
            SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append(
                if (draft.palette == PromptPalette.CUSTOM) {
                    draft.customPaletteDescription.ifBlank { "custom tones" }
                } else {
                    "${draft.palette.displayName.lowercase()} tones"
                }
            )
        }
        pop()
        append(" and ")
        pushStringAnnotation(tag = "SLOT", annotation = PromptSlot.SHAPE.name)
        withStyle(
            SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append(draft.shapeOption.displayName.lowercase() + " shapes")
        }
        pop()
        append(".")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Icon direction", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Tap any underlined word to change it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    @Suppress("DEPRECATION")
                    ClickableText(
                        text = annotatedPrompt,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(20.dp),
                        onClick = { offset ->
                            annotatedPrompt.getStringAnnotations(tag = "SLOT", start = offset, end = offset)
                                .firstOrNull()?.let { ann ->
                                    onTapSlot(PromptSlot.valueOf(ann.item))
                                }
                        }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TonalPillButton(
                        text = "Inspire me",
                        onClick = onInspireMe,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Refresh
                    )
                    OutlinedPillButton(
                        text = "Pack skills (${draft.selectedSkillIds.size})",
                        onClick = onOpenPackSkills,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Tune
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Palette preview", style = MaterialTheme.typography.labelLarge)
                        PaletteSwatchRow(hexes = draft.paletteHexes)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryPillButton(
                    text = "Preview 6 icons",
                    onClick = onPreviewSixIcons,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.AutoAwesome
                )
                TextButton(
                    onClick = onWriteOwn,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Write my own instead")
                }
            }
        }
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
    val slot = state.activeSlotBeingEdited
    var chosenFinish by remember(state.draft.finish) { mutableStateOf(state.draft.finish) }
    var chosenPalette by remember(state.draft.palette) { mutableStateOf(state.draft.palette) }
    var customPaletteText by remember(state.draft.customPaletteDescription) {
        mutableStateOf(state.draft.customPaletteDescription)
    }
    var chosenShape by remember(state.draft.shapeOption) { mutableStateOf(state.draft.shapeOption) }

    val title = when (slot) {
        PromptSlot.FINISH -> "Choose finish"
        PromptSlot.PALETTE -> "Choose palette"
        PromptSlot.SHAPE -> "Choose shape"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = title, onBack = onCancel) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (slot) {
                    PromptSlot.FINISH -> {
                        val entries = PromptFinish.entries
                        items(entries.size) { index ->
                            val item = entries[index]
                            ClusterCard(
                                index = index,
                                count = entries.size,
                                onClick = { chosenFinish = item }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = chosenFinish == item, onClick = { chosenFinish = item })
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(item.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    PromptSlot.PALETTE -> {
                        val entries = PromptPalette.entries
                        items(entries.size) { index ->
                            val item = entries[index]
                            ClusterCard(
                                index = index,
                                count = entries.size,
                                onClick = { chosenPalette = item }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = chosenPalette == item, onClick = { chosenPalette = item })
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    PaletteSwatchRow(hexes = item.hexes, swatchSize = 16.dp)
                                }
                                if (item == PromptPalette.CUSTOM && chosenPalette == PromptPalette.CUSTOM) {
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = customPaletteText,
                                        onValueChange = { customPaletteText = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Custom palette description") },
                                        singleLine = true
                                    )
                                }
                            }
                        }
                    }
                    PromptSlot.SHAPE -> {
                        val entries = PromptShapeOption.entries
                        items(entries.size) { index ->
                            val item = entries[index]
                            ClusterCard(
                                index = index,
                                count = entries.size,
                                onClick = { chosenShape = item }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = chosenShape == item, onClick = { chosenShape = item })
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(item.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedPillButton(
                    text = "Cancel",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )
                PrimaryPillButton(
                    text = "Done",
                    onClick = {
                        when (slot) {
                            PromptSlot.FINISH -> onCommitFinish(chosenFinish)
                            PromptSlot.PALETTE -> onCommitPalette(chosenPalette, customPaletteText)
                            PromptSlot.SHAPE -> onCommitShape(chosenShape)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Check
                )
            }
        }
    }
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
    val sampleLabels = listOf("Phone", "Camera", "Messages", "Maps", "Photos", "Music")
    val paths = state.draft.samplePreviewPaths

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Sample preview", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = if (state.isPreviewLoading) {
                        "Generating 6 sample icons with ${state.activeProvider?.displayName ?: "AI"}..."
                    } else {
                        "Six sample icons matching your style"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isPreviewLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Creating sample previews...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            for (row in 0..1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    for (col in 0..2) {
                                        val idx = row * 3 + col
                                        val label = sampleLabels[idx]
                                        val path = paths.getOrNull(idx).orEmpty()
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            IconBitmapTile(
                                                imagePath = path,
                                                label = label,
                                                shape = state.draft.iconShape,
                                                size = 64.dp
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedPillButton(
                        text = "Edit prompt",
                        onClick = onEditPrompt,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Edit
                    )
                    OutlinedPillButton(
                        text = "Skills (${state.draft.selectedSkillIds.size})",
                        onClick = onOpenPackSkills,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Tune
                    )
                }

                TonalPillButton(
                    text = "Try another preview",
                    onClick = onTryAnotherPreview,
                    enabled = !state.isPreviewLoading,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Refresh
                )
            }

            PrimaryPillButton(
                text = "Choose apps",
                onClick = onChooseApps,
                enabled = !state.isPreviewLoading,
                modifier = Modifier.fillMaxWidth()
            )
        }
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
    onPreviewOrChooseApps: () -> Unit
) {
    val initialPrompt = remember { state.draft.prompt }
    val initialName = remember { state.draft.name }
    var showUnsavedDialog by remember { mutableStateOf(false) }

    val hasEdits = state.draft.prompt != initialPrompt || state.draft.name != initialName

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            UniconTopBar(
                title = "Describe pack",
                onBack = {
                    if (hasEdits) showUnsavedDialog = true else onBack()
                },
                actions = {
                    TextButton(onClick = onOpenGuidedPrompt) {
                        Text("Guided")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = state.draft.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Pack name") },
                    singleLine = true
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.draft.prompt,
                        onValueChange = onPromptChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Style prompt") },
                        minLines = 3,
                        maxLines = 6
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TonalPillButton(
                            text = "Auto-Describe",
                            onClick = onAutoDescribe,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.AutoAwesome
                        )
                        OutlinedPillButton(
                            text = "Skills (${state.draft.selectedSkillIds.size})",
                            onClick = onOpenPackSkills,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.Tune
                        )
                    }
                }
            }

            item {
                Text("Starter presets", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            onApplyPreset(
                                "Sage Lavender",
                                "Minimal circular icons with bold rounded two-tone glyphs, soft sage & lavender pastel surfaces.",
                                PromptPalette.LAVENDER.hexes
                            )
                        },
                        label = { Text("Sage Lavender") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            onApplyPreset(
                                "Obsidian Amber",
                                "Deep charcoal squircle icons with warm amber gold glyphs and subtle matte edge highlights.",
                                PromptPalette.CHARCOAL.hexes
                            )
                        },
                        label = { Text("Obsidian Amber") }
                    )
                }
            }

            item {
                Text("Icon shape", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                val shapes = IconShape.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    shapes.forEachIndexed { idx, shape ->
                        SegmentedButton(
                            selected = state.draft.iconShape == shape,
                            onClick = { onShapeChange(shape) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = shapes.size)
                        ) {
                            Text(shape.label, maxLines = 1)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Use WallpaperColors", style = MaterialTheme.typography.titleMedium)
                            }
                            Switch(
                                checked = state.draft.useWallpaperColors,
                                onCheckedChange = onToggleWallpaperColors
                            )
                        }
                        PaletteSwatchRow(hexes = state.draft.paletteHexes)
                        OutlinedTextField(
                            value = state.draft.customPaletteDescription,
                            onValueChange = onPaletteDescChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Color palette note") },
                            singleLine = true
                        )
                    }
                }
            }

            item {
                PrimaryPillButton(
                    text = "Preview 6 icons",
                    onClick = onPreviewOrChooseApps,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.AutoAwesome
                )
            }
        }
    }

    if (showUnsavedDialog) {
        UnsavedChangesDialog(
            onKeepEditing = { showUnsavedDialog = false },
            onDiscard = {
                showUnsavedDialog = false
                onNameChange(initialName)
                onPromptChange(initialPrompt)
                onBack()
            }
        )
    }
}
