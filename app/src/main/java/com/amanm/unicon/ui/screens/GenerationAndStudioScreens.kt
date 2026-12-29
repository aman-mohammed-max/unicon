package com.amanm.unicon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.ClusterCard
import com.amanm.unicon.ui.components.ClusteredActionRow
import com.amanm.unicon.ui.components.IconBitmapTile
import com.amanm.unicon.ui.components.OutlinedPillButton
import com.amanm.unicon.ui.components.PrimaryPillButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.StatusPill
import com.amanm.unicon.ui.components.TonalPillButton
import com.amanm.unicon.ui.components.UniconTopBar
import com.amanm.unicon.ui.theme.LocalUniconColors
import kotlin.math.roundToInt

/**
 * Screen 05 — Generating Pack
 */
@Composable
fun GeneratingPackScreen(
    state: UniconUiState,
    onConfirmStopAndKeep: () -> Unit
) {
    val gen = state.generation
    val progress = if (gen.totalCount > 0) {
        gen.completedCount.toFloat() / gen.totalCount.toFloat()
    } else 0f
    var confirmStop by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Generating ${gen.packName}",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = gen.currentStage.ifBlank { "Preparing generation queue..." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${gen.completedCount} of ${gen.totalCount} icons",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${(progress * 100).roundToInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                        )
                        if (gen.failedPackages.isNotEmpty()) {
                            Text(
                                text = "${gen.failedPackages.size} failed so far (can retry after batch)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                if (gen.liveIconPaths.isNotEmpty()) {
                    Text(
                        text = "Live icon stream",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(gen.liveIconPaths.takeLast(10).reversed()) { path ->
                            IconBitmapTile(
                                imagePath = path,
                                label = "Generated",
                                size = 60.dp
                            )
                        }
                    }
                }
            }

            OutlinedPillButton(
                text = "Stop",
                onClick = { confirmStop = true },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Stop
            )
        }
    }

    if (confirmStop) {
        AlertDialog(
            onDismissRequest = { confirmStop = false },
            title = { Text("Stop generation?") },
            text = { Text("Icons generated so far will be saved, and unfinished apps will remain in your draft.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmStop = false
                        onConfirmStopAndKeep()
                    }
                ) {
                    Text("Stop & keep ready")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmStop = false }) { Text("Continue generating") }
            }
        )
    }
}

/**
 * Screen 25 — Generation Paused (Partial failure recovery)
 */
@Composable
fun GenerationPausedScreen(
    state: UniconUiState,
    onRetryMissing: () -> Unit,
    onOpenReadyIcons: () -> Unit
) {
    val pack = state.currentPack
    val readyCount = pack?.readyCount ?: 0
    val missingCount = pack?.missingCount ?: 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Generation paused") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ScallopedEmblem(
                    icon = Icons.Rounded.WarningAmber,
                    size = 76.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "$readyCount icons ready · $missingCount missing",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Your ready icons are safely saved in ${pack?.name ?: "this pack"}. Retry only the missing apps or open the studio now.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryPillButton(
                    text = "Retry $missingCount missing",
                    onClick = onRetryMissing,
                    enabled = missingCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Refresh
                )
                OutlinedPillButton(
                    text = "Open ready icons",
                    onClick = onOpenReadyIcons,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Screen 06 — Pack Studio
 */
@Composable
fun PackStudioScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onOpenOptions: () -> Unit,
    onApplyPack: () -> Unit,
    onOpenBatchStyle: () -> Unit,
    onOpenAddApps: () -> Unit,
    onRetryMissing: () -> Unit,
    onOpenIcon: (String) -> Unit
) {
    val pack = state.currentPack
    var selectedCategory by remember { mutableStateOf("All") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            UniconTopBar(
                title = pack?.name ?: "Pack studio",
                onBack = onBack,
                actions = {
                    TextButton(onClick = onOpenOptions) { Text("Edit") }
                }
            )
        }
    ) { innerPadding ->
        if (pack == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Select a pack from My Packs.")
            }
        } else {
            val categories = listOf("All") + pack.icons.map { it.category }.distinct().sorted() +
                if (pack.missingCount > 0) listOf("Missing") else emptyList()

            val visibleIcons = pack.icons.filter { icon ->
                when (selectedCategory) {
                    "All" -> true
                    "Missing" -> icon.isMissing
                    else -> icon.category == selectedCategory
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header summary + Apply CTA
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${pack.readyCount} ready · ${pack.shape.label}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (pack.missingCount > 0) "${pack.missingCount} missing icons" else "All selected apps themed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                PrimaryPillButton(
                                    text = "Apply pack",
                                    onClick = onApplyPack,
                                    icon = Icons.Rounded.PlayArrow
                                )
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 84.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(visibleIcons, key = { it.packageName }) { icon ->
                            StudioIconGridCell(
                                icon = icon,
                                shape = pack.shape,
                                onClick = { onOpenIcon(icon.packageName) }
                            )
                        }
                    }
                }

                // Bottom Expressive Floating Toolbar
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onOpenBatchStyle, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Batch style & contrast")
                        }
                        IconButton(onClick = onOpenAddApps, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add apps")
                        }
                        if (pack.missingCount > 0) {
                            IconButton(onClick = onRetryMissing, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate missing")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioIconGridCell(
    icon: GeneratedIcon,
    shape: IconShape,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        IconBitmapTile(
            imagePath = icon.imagePath,
            label = icon.appLabel,
            shape = shape,
            size = 62.dp,
            isMissing = icon.isMissing
        )
        Text(
            text = icon.appLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Screen 07 — Redesign Icon (with press-and-hold compare)
 */
@Composable
fun RedesignIconScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onAutoDescribe: () -> Unit,
    onGenerateVariants: () -> Unit,
    onCommitIcon: () -> Unit
) {
    val pack = state.currentPack
    val icon = state.currentIcon
    var holdCompareOriginal by remember { mutableStateOf(false) }

    val previewPath = if (holdCompareOriginal) {
        icon?.imagePath.orEmpty()
    } else {
        state.redesignCandidatePaths.getOrNull(state.redesignSelectedIndex) ?: icon?.imagePath.orEmpty()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Redesign ${icon?.appLabel ?: "icon"}", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.pointerInput(icon?.imagePath) {
                                detectTapGestures(
                                    onPress = {
                                        holdCompareOriginal = true
                                        tryAwaitRelease()
                                        holdCompareOriginal = false
                                    }
                                )
                            }
                        ) {
                            IconBitmapTile(
                                imagePath = previewPath,
                                label = icon?.appLabel ?: "App",
                                shape = pack?.shape ?: IconShape.CIRCLE,
                                size = 104.dp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (holdCompareOriginal) "Showing original" else "Press & hold icon to compare original",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.redesignPrompt,
                    onValueChange = onPromptChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("What should change?") },
                    minLines = 2,
                    maxLines = 4
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TonalPillButton(
                        text = if (state.redesignAutoDescribing) "Describing..." else "Auto-Describe",
                        onClick = onAutoDescribe,
                        enabled = !state.redesignAutoDescribing,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.AutoAwesome
                    )
                    OutlinedPillButton(
                        text = if (state.redesignGenerating) "Generating..." else "Variants",
                        onClick = onGenerateVariants,
                        enabled = !state.redesignGenerating,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Refresh
                    )
                }

                if (state.redesignGenerating) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }

            PrimaryPillButton(
                text = "Save icon",
                onClick = onCommitIcon,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Check
            )
        }
    }
}

/**
 * Screen 26 — Choose Variation
 */
@Composable
fun ChooseVariationScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onGenerateMore: () -> Unit,
    onApplySelected: () -> Unit
) {
    val pack = state.currentPack
    val icon = state.currentIcon

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Choose variation", onBack = onBack) }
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
                    text = "Keep candidates until you tap Apply selected.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(state.redesignCandidatePaths.size) { index ->
                        val path = state.redesignCandidatePaths[index]
                        val selected = index == state.redesignSelectedIndex
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.clickable { onSelectIndex(index) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconBitmapTile(
                                    imagePath = path,
                                    label = icon?.appLabel ?: "Variant",
                                    shape = pack?.shape ?: IconShape.CIRCLE,
                                    size = 76.dp
                                )
                                Text(
                                    text = if (index == 0) "Current" else "Variant $index",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                TonalPillButton(
                    text = if (state.redesignGenerating) "Generating more..." else "Generate more",
                    onClick = onGenerateMore,
                    enabled = !state.redesignGenerating,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Refresh
                )
            }

            PrimaryPillButton(
                text = "Apply selected",
                onClick = onApplySelected,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Check
            )
        }
    }
}

/**
 * Screen 08 — Batch Style & Contrast
 */
@Composable
fun BatchStyleScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onApplyToAll: (IconShape, Float, Float, Boolean) -> Unit
) {
    val pack = state.currentPack
    var shape by remember(pack?.id) { mutableStateOf(pack?.shape ?: IconShape.CIRCLE) }
    var glyphScale by remember(pack?.id) { mutableFloatStateOf(pack?.glyphScale ?: 0.50f) }
    var cornerSoftness by remember(pack?.id) { mutableFloatStateOf(pack?.cornerSoftness ?: 1.0f) }
    var useWallpaperColors by remember(pack?.id) { mutableStateOf(pack?.useWallpaperColors ?: true) }
    var darkBackdrop by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Batch style & contrast", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (darkBackdrop) Color(0xFF190826) else Color(0xFFFCF6FF),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (darkBackdrop) "Dark wallpaper contrast" else "Light wallpaper contrast",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (darkBackdrop) Color(0xFFF6EAFF) else Color(0xFF1E0A2B)
                            )
                            TextButton(onClick = { darkBackdrop = !darkBackdrop }) {
                                Text(if (darkBackdrop) "Switch to light" else "Switch to dark")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            (pack?.icons?.take(4) ?: emptyList()).forEach { icon ->
                                IconBitmapTile(
                                    imagePath = icon.imagePath,
                                    label = icon.appLabel,
                                    shape = shape,
                                    size = 58.dp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("Shape mask", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                val shapes = IconShape.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    shapes.forEachIndexed { idx, s ->
                        SegmentedButton(
                            selected = shape == s,
                            onClick = { shape = s },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = shapes.size)
                        ) {
                            Text(s.label, maxLines = 1)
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Glyph size (${(glyphScale * 100).roundToInt()}%)", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = glyphScale,
                            onValueChange = { glyphScale = it },
                            valueRange = 0.35f..0.95f
                        )
                        Text("Corner softness (${(cornerSoftness * 100).roundToInt()}%)", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = cornerSoftness,
                            onValueChange = { cornerSoftness = it },
                            valueRange = 0f..1f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tint with WallpaperColors", style = MaterialTheme.typography.titleSmall)
                            Switch(checked = useWallpaperColors, onCheckedChange = { useWallpaperColors = it })
                        }
                    }
                }
            }

            item {
                PrimaryPillButton(
                    text = "Apply to all ${pack?.readyCount ?: 0} icons",
                    onClick = { onApplyToAll(shape, glyphScale, cornerSoftness, useWallpaperColors) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Check
                )
            }
        }
    }
}

/**
 * Screen 09 — Installed Apps (PackageManager launcher query + filters)
 */
@Composable
fun InstalledAppsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleApp: (String) -> Unit,
    onGenerateSelected: () -> Unit
) {
    var filterTab by remember { mutableStateOf("All") }
    val tabs = listOf("Unthemed", "All", "Themed")
    val query = state.appsSearchQuery.trim()
    val filteredApps = state.installedApps.filter { app ->
        val matchesTab = when (filterTab) {
            "Unthemed" -> !app.isThemed
            "Themed" -> app.isThemed
            else -> true
        }
        val matchesQuery = query.isEmpty() ||
            app.label.contains(query, ignoreCase = true) ||
            app.packageName.contains(query, ignoreCase = true)
        matchesTab && matchesQuery
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Installed apps", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state.appsSearchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = CircleShape,
                    placeholder = { Text("Search installed apps") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.appsSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tabs.forEach { tab ->
                        FilterChip(
                            selected = filterTab == tab,
                            onClick = { filterTab = tab },
                            label = { Text(tab) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filteredApps.size) { index ->
                    val app = filteredApps[index]
                    val checked = app.packageName in state.draft.selectedPackages
                    ClusterCard(
                        index = index,
                        count = filteredApps.size,
                        onClick = { onToggleApp(app.packageName) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { onToggleApp(app.packageName) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${app.category} · ${app.packageName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (app.isThemed) {
                                StatusPill(
                                    text = "Themed",
                                    containerColor = LocalUniconColors.current.successContainer,
                                    contentColor = LocalUniconColors.current.onSuccessContainer
                                )
                            }
                        }
                    }
                }
            }

            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    PrimaryPillButton(
                        text = "Generate ${state.draft.selectedPackages.size} icons",
                        onClick = onGenerateSelected,
                        enabled = state.draft.selectedPackages.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.AutoAwesome
                    )
                }
            }
        }
    }
}

/**
 * Screen 32 — Pack Options (Rename, Duplicate, Export, Delete)
 */
@Composable
fun PackOptionsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onRename: (String) -> Boolean,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val pack = state.currentPack
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var renameText by remember(pack?.name) { mutableStateOf(pack?.name.orEmpty()) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Pack options", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (pack != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(pack.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${pack.readyCount} icons · ${pack.shape.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Rename pack",
                        subtitle = pack.name,
                        leadingIcon = Icons.Rounded.Edit,
                        index = 0,
                        count = 3,
                        onClick = {
                            renameText = pack.name
                            showRenameDialog = true
                        }
                    )
                    ClusteredActionRow(
                        title = "Duplicate pack",
                        subtitle = "Create a local copy with all icons",
                        leadingIcon = Icons.Rounded.ContentCopy,
                        index = 1,
                        count = 3,
                        onClick = onDuplicate
                    )
                    ClusteredActionRow(
                        title = "Export or apply pack",
                        subtitle = "Launchers, pinned shortcuts, or .zip archive",
                        leadingIcon = Icons.Rounded.Download,
                        index = 2,
                        count = 3,
                        onClick = onExport
                    )
                }

                Spacer(Modifier.height(8.dp))
                OutlinedPillButton(
                    text = "Delete pack",
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.DeleteOutline
                )
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename pack") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Pack name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (onRename(renameText)) showRenameDialog = false
                    },
                    enabled = renameText.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteDialog && pack != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete ${pack.name}?") },
            text = { Text("This permanently deletes all ${pack.readyCount} icons in this pack from your device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
