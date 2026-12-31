package com.amanm.unicon.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amanm.unicon.R
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.InstalledAppInfo
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.AppTopBar
import com.amanm.unicon.ui.components.CircleIconButton
import com.amanm.unicon.ui.components.DetailTopBar
import com.amanm.unicon.ui.components.GroupedSettingRow
import com.amanm.unicon.ui.components.GroupedSettings
import com.amanm.unicon.ui.components.IconBitmapTile
import com.amanm.unicon.ui.components.OutlinedPillButton
import com.amanm.unicon.ui.components.PrimaryActionButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.SelectionControl
import com.amanm.unicon.ui.components.SecondaryTextAction
import com.amanm.unicon.ui.components.TopBarChip
import com.amanm.unicon.ui.components.UniconField
import com.amanm.unicon.ui.theme.LocalUniconColors
import com.amanm.unicon.ui.theme.ScallopedShape
import com.amanm.unicon.ui.theme.UniconText
import com.amanm.unicon.ui.theme.uniconStyle
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val PastelGlyph = Color(0xFF1E0A2B)
private val DarkWallpaperColor = Color(0xFF1E0A2B)
private val DarkWallpaperContent = Color(0xFFF6EAFF)

private val ProgressLoadingStar = GenericShape { size, _ ->
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val outerRadius = minOf(centerX, centerY)
    val innerRadius = outerRadius * 0.83f
    val path = Path()
    for (point in 0 until 20) {
        val angle = -PI / 2.0 + (2.0 * PI * point) / 20.0
        val radius = if (point % 2 == 0) outerRadius else innerRadius
        val x = centerX + (radius * cos(angle)).toFloat()
        val y = centerY + (radius * sin(angle)).toFloat()
        if (point == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    path
}

private val StreamTileColors = listOf(
    Color(0xFFE6C2FF),
    Color(0xFFFFE794),
    Color(0xFFEEDBF8),
    Color(0xFFD7E3FF),
    Color(0xFFC6F4D6),
    Color(0xFFFFD6E7),
    Color(0xFFE9D4F5),
    Color(0xFFE9D4F5)
)

private val StreamGlyphColors = listOf(
    Color(0xFF210538),
    Color(0xFF2C2000),
    Color(0xFF280D3C),
    Color(0xFF0A165E),
    Color(0xFF0B3D20),
    Color(0xFF310B1F),
    Color(0xFF836897),
    Color(0xFF836897)
)

private data class StudioGridPalette(
    val backgrounds: List<Color>,
    val glyphs: List<Color>
)

private val LightStudioGridPalette = StudioGridPalette(
    backgrounds = listOf(
        Color(0xFFE6C2FF), Color(0xFFFFE794), Color(0xFFEEDBF8), Color(0xFFD7E3FF),
        Color(0xFFC6F4D6), Color(0xFFFFD6E7), Color(0xFFFFDAD6), Color(0xFFD7E3FF),
        Color(0xFFE6C2FF), Color(0xFFEEDBF8), Color(0xFFC6F4D6), Color(0xFFFFE794),
        Color(0xFFFFD6E7), Color(0xFFD7E3FF), Color(0xFFE6C2FF), Color(0xFFEEDBF8)
    ),
    glyphs = listOf(
        Color(0xFF210538), Color(0xFF2C2000), Color(0xFF280D3C), Color(0xFF0A165E),
        Color(0xFF0B3D20), Color(0xFF310B1F), Color(0xFF410002), Color(0xFF0A165E),
        Color(0xFF210538), Color(0xFF280D3C), Color(0xFF0B3D20), Color(0xFF2C2000),
        Color(0xFF310B1F), Color(0xFF0A165E), Color(0xFF210538), Color(0xFF280D3C)
    )
)

private val DarkStudioGridPalette = StudioGridPalette(
    backgrounds = listOf(
        Color(0xFF432459), Color(0xFF523E00), Color(0xFF432459), Color(0xFF263B5C),
        Color(0xFF16452E), Color(0xFF542344), Color(0xFF572830), Color(0xFF263B5C),
        Color(0xFF432459), Color(0xFF432459), Color(0xFF16452E), Color(0xFF523E00),
        Color(0xFF432459), Color(0xFF263B5C), Color(0xFF542344), Color(0xFF572830)
    ),
    glyphs = listOf(
        Color(0xFFDDA8FF), Color(0xFFFFE57F), Color(0xFFF2DEFF), Color(0xFFC4DCFF),
        Color(0xFF7CE2A6), Color(0xFFFFD6E7), Color(0xFFFFDAD6), Color(0xFFC4DCFF),
        Color(0xFFDDA8FF), Color(0xFFF2DEFF), Color(0xFF7CE2A6), Color(0xFFFFE57F),
        Color(0xFFDDA8FF), Color(0xFFC4DCFF), Color(0xFFFFD6E7), Color(0xFFFFDAD6)
    )
)

private val RedesignColorOptions = listOf(
    Color(0xFFFFE794),
    Color(0xFFE6C2FF),
    Color(0xFFC6F4D6),
    Color(0xFFFFD6E7),
    Color(0xFFD7E3FF)
)

private val RedesignGlyphOptions = listOf(
    Color(0xFF2C2000),
    Color(0xFF210538),
    Color(0xFF0B3D20),
    Color(0xFF310B1F),
    Color(0xFF0A165E)
)

private data class StudioGridEntry(
    val key: String,
    val label: String,
    val category: String,
    val backgroundColor: Color,
    val glyphColor: Color = PastelGlyph,
    val icon: ImageVector? = null,
    val imagePath: String? = null,
    val isMissing: Boolean = false,
    val packageName: String? = null
)

@Composable
internal fun IconSampleArtwork(
    size: Dp,
    shape: Shape,
    containerColor: Color,
    fallbackIcon: ImageVector,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    imagePath: String? = null,
    label: String = "",
    contentColor: Color = PastelGlyph
) {
    val bitmap = remember(imagePath) {
        if (imagePath != null && imagePath.isNotBlank() && File(imagePath).exists()) {
            BitmapFactory.decodeFile(imagePath)?.asImageBitmap()
        } else {
            null
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = label.ifBlank { null },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun BoldPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconSize: Dp = 20.dp,
    iconGap: Dp = 10.dp,
    textStyle: TextStyle = UniconText.title15
) {
    val bg = if (enabled) containerColor else containerColor.copy(alpha = 0.38f)
    val fg = if (enabled) contentColor else contentColor.copy(alpha = 0.6f)
    Row(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(bg)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(iconSize)
            )
            Spacer(Modifier.width(iconGap))
        }
        Text(text = text, style = textStyle, color = fg)
    }
}

@Composable
private fun PromptPill(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean = true
) {
    val bg = if (enabled) containerColor else containerColor.copy(alpha = 0.38f)
    val fg = if (enabled) contentColor else contentColor.copy(alpha = 0.6f)
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bg)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = uniconStyle(
                size = 13f,
                weight = FontWeight.Bold,
                lineHeightPercent = 16f / 13f
            ),
            color = fg
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    height: Dp = 30.dp
) {
    Row(
        modifier = Modifier
            .height(height)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainer
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = uniconStyle(
                size = 13f,
                weight = if (selected) FontWeight.Bold else FontWeight.Medium,
                lineHeightPercent = 16f / 13f
            ),
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1
        )
    }
}

@Composable
private fun InstalledAppsFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = label,
            style = uniconStyle(
                size = 14f,
                weight = FontWeight.Medium,
                lineHeightPercent = 16f / 14f,
                display = false
            ),
            color = contentColor
        )
    }
}

@Composable
private fun GenStepRow(
    text: String,
    icon: ImageVector,
    shape: RoundedCornerShape,
    contentColor: Color,
    iconTint: Color,
    emphasized: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = if (emphasized) {
                UniconText.body13Medium.copy(lineHeight = 15.sp)
            } else {
                UniconText.body13.copy(lineHeight = 15.sp)
            },
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Screen 05 — Generating Pack
 */
@Composable
fun GeneratingPackScreen(
    state: UniconUiState,
    onConfirmStopAndKeep: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val gen = state.generation
    val total = if (gen.totalCount > 0) gen.totalCount else state.draft.selectedPackages.size
    val completed = gen.completedCount.coerceIn(0, total.coerceAtLeast(0))
    val progress = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    val percent = (progress * 100f).roundToInt()
    val fallbackPackName = stringResource(R.string.gen_pack_fallback)
    val packName = gen.packName.ifBlank {
        state.currentPack?.name ?: state.draft.name.ifBlank { fallbackPackName }
    }
    val shapePhrase = stringResource(iconShapePromptRes(state.currentPack?.shape ?: state.draft.iconShape))
    val livePaths = remember(gen.liveIconPaths) { gen.liveIconPaths.takeLast(8).reversed() }
    val streamIcons = listOf(
        Icons.Rounded.Call,
        Icons.Rounded.PhotoCamera,
        Icons.Rounded.ChatBubble,
        Icons.Rounded.Map,
        Icons.Rounded.MusicNote,
        Icons.Rounded.PhotoLibrary,
        Icons.Rounded.Mail,
        Icons.Rounded.Settings
    )
    var confirmStop by remember { mutableStateOf(false) }

    BackHandler(enabled = !confirmStop) {
        confirmStop = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.gen_title),
                onBack = { confirmStop = true },
                backIcon = Icons.Rounded.Close,
                backIconSize = 22.dp,
                backDescription = stringResource(R.string.cd_close_generation),
                trailing = {
                    TopBarChip(
                        text = stringResource(R.string.gen_apps_chip, total),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = completed.toString(),
                                        style = uniconStyle(48f, FontWeight.Bold, 1f),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.alignByBaseline()
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.gen_progress_of, total),
                                        style = uniconStyle(20f, FontWeight.Medium, 1.25f),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.alignByBaseline()
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.gen_designing_pack, packName),
                                    style = UniconText.body13Medium.copy(lineHeight = 15.sp),
                                    color = scheme.onPrimaryContainer
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(ProgressLoadingStar)
                                    .background(scheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = scheme.onPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(scheme.surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(scheme.primary)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GenStepRow(
                        text = stringResource(R.string.gen_scanned_step, total),
                        icon = Icons.Rounded.CheckCircle,
                        shape = RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = 6.dp,
                            bottomEnd = 6.dp
                        ),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconTint = LocalUniconColors.current.success
                    )
                    GenStepRow(
                        text = stringResource(R.string.gen_generating_step, shapePhrase, completed, total),
                        icon = Icons.Rounded.AutoAwesome,
                        shape = RoundedCornerShape(6.dp),
                        contentColor = MaterialTheme.colorScheme.primary,
                        iconTint = MaterialTheme.colorScheme.primary,
                        emphasized = true
                    )
                    GenStepRow(
                        text = stringResource(R.string.gen_applying_step),
                        icon = Icons.Rounded.Palette,
                        shape = RoundedCornerShape(
                            topStart = 6.dp,
                            topEnd = 6.dp,
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        ),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconTint = MaterialTheme.colorScheme.outline
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.gen_live_icons),
                                style = UniconText.title15.copy(fontSize = 14.sp, lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.gen_percent, percent),
                                style = uniconStyle(24f, FontWeight.Bold, 1.25f),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            for (row in 0 until 2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (col in 0 until 4) {
                                        val index = row * 4 + col
                                        val livePath = livePaths.getOrNull(index)
                                        if (livePath != null && livePath.isNotBlank()) {
                                            IconBitmapTile(
                                                imagePath = livePath,
                                                label = stringResource(R.string.gen_generated_icon),
                                                shape = IconShape.CIRCLE,
                                                size = 72.dp
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(StreamTileColors[index]),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = streamIcons[index],
                                                    contentDescription = null,
                                                    tint = StreamGlyphColors[index],
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedPillButton(
                text = stringResource(R.string.gen_stop),
                onClick = { confirmStop = true },
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp
            )
        }
    }

    if (confirmStop) {
        AlertDialog(
            onDismissRequest = { confirmStop = false },
            title = { Text(stringResource(R.string.gen_stop_dialog_title)) },
            text = { Text(stringResource(R.string.gen_stop_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmStop = false
                        onConfirmStopAndKeep()
                    }
                ) {
                    Text(stringResource(R.string.gen_stop_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmStop = false }) {
                    Text(stringResource(R.string.gen_stop_dialog_continue))
                }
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
    val scheme = MaterialTheme.colorScheme
    val readyCount = pack?.readyCount ?: 0
    val missingIcons = pack?.icons.orEmpty().filter { it.isMissing || it.imagePath.isBlank() }
    val missingCount = pack?.missingCount ?: missingIcons.size
    val totalCount = pack?.icons?.size?.takeIf { it > 0 } ?: (readyCount + missingCount)
    val missingLabels = missingIcons.map { it.appLabel }
    val separator = stringResource(R.string.paused_list_separator)
    val missingSubtitle = when {
        missingLabels.isEmpty() -> stringResource(R.string.paused_missing_none)
        missingLabels.size == 1 -> missingLabels[0]
        missingLabels.size == 2 -> stringResource(
            R.string.paused_list_two,
            missingLabels[0],
            missingLabels[1]
        )
        missingLabels.size == 3 -> stringResource(
            R.string.paused_list_three,
            missingLabels[0],
            missingLabels[1],
            missingLabels[2]
        )
        else -> stringResource(
            R.string.paused_list_more,
            missingLabels.take(3).joinToString(separator),
            missingLabels.size - 3
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.paused_title),
                onBack = onOpenReadyIcons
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
                    text = stringResource(R.string.paused_count, readyCount, totalCount),
                    style = UniconText.display68,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.paused_ready),
                    style = UniconText.display36,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconSampleArtwork(
                        size = 98.dp,
                        shape = CircleShape,
                        containerColor = scheme.primaryContainer,
                        fallbackIcon = Icons.Rounded.Call,
                        iconSize = 46.dp,
                        contentColor = scheme.onPrimaryContainer
                    )
                    IconSampleArtwork(
                        size = 98.dp,
                        shape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
                        containerColor = scheme.tertiaryContainer,
                        fallbackIcon = Icons.Rounded.PhotoCamera,
                        iconSize = 46.dp,
                        contentColor = scheme.onTertiaryContainer
                    )
                    IconSampleArtwork(
                        size = 98.dp,
                        shape = RoundedCornerShape(24.dp),
                        containerColor = scheme.primaryContainer,
                        fallbackIcon = Icons.AutoMirrored.Rounded.Chat,
                        iconSize = 46.dp,
                        contentColor = scheme.onPrimaryContainer
                    )
                }
                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.paused_unfinished, missingCount),
                        subtitle = missingSubtitle,
                        leadingIcon = Icons.Rounded.Refresh,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onRetryMissing
                    )
                }
                Text(
                    text = stringResource(R.string.paused_note, readyCount),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                PrimaryActionButton(
                    text = stringResource(R.string.paused_retry, missingCount),
                    onClick = onRetryMissing,
                    enabled = missingCount > 0,
                    icon = Icons.Rounded.Refresh
                )
                SecondaryTextAction(
                    text = stringResource(R.string.paused_open_ready),
                    onClick = onOpenReadyIcons
                )
            }
        }
    }
}

@Composable
private fun StudioTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    onOpenOptions: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_navigate_back),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = uniconStyle(20f, FontWeight.Bold, 1.25f),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = UniconText.body12.copy(lineHeight = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        CircleIconButton(
            icon = Icons.Rounded.Edit,
            onClick = onOpenOptions,
            contentDescription = stringResource(R.string.cd_edit_pack),
            size = 40.dp,
            iconSize = 20.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StudioGridCell(
    entry: StudioGridEntry,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(if (entry.packageName != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
            if (entry.imagePath != null) {
                IconBitmapTile(
                    imagePath = entry.imagePath,
                    label = entry.label,
                    shape = IconShape.CIRCLE,
                    size = 68.dp,
                    isMissing = entry.isMissing
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(entry.backgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    entry.icon?.let { icon ->
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = entry.glyphColor,
                                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Text(
            text = entry.label,
            style = uniconStyle(
                size = 12f,
                weight = if (selected) FontWeight.Bold else FontWeight.Medium,
                lineHeightPercent = 15f / 12f
            ),
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudioToolbarButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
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
    val gridPalette = if (isSystemInDarkTheme()) DarkStudioGridPalette else LightStudioGridPalette
    var selectedCategory by remember { mutableStateOf("All") }

    val placeholderEntries = listOf(
        StudioGridEntry(
            key = "phone",
            label = stringResource(R.string.studio_placeholder_phone),
            category = "System",
            backgroundColor = gridPalette.backgrounds[0],
            glyphColor = gridPalette.glyphs[0],
            icon = Icons.Rounded.Call
        ),
        StudioGridEntry(
            key = "camera",
            label = stringResource(R.string.studio_placeholder_camera),
            category = "System",
            backgroundColor = gridPalette.backgrounds[1],
            glyphColor = gridPalette.glyphs[1],
            icon = Icons.Rounded.PhotoCamera
        ),
        StudioGridEntry(
            key = "messages",
            label = stringResource(R.string.studio_placeholder_messages),
            category = "Social",
            backgroundColor = gridPalette.backgrounds[2],
            glyphColor = gridPalette.glyphs[2],
            icon = Icons.Rounded.ChatBubble
        ),
        StudioGridEntry(
            key = "maps",
            label = stringResource(R.string.studio_placeholder_maps),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[3],
            glyphColor = gridPalette.glyphs[3],
            icon = Icons.Rounded.Map
        ),
        StudioGridEntry(
            key = "music",
            label = stringResource(R.string.studio_placeholder_music),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[4],
            glyphColor = gridPalette.glyphs[4],
            icon = Icons.Rounded.MusicNote
        ),
        StudioGridEntry(
            key = "photos",
            label = stringResource(R.string.studio_placeholder_photos),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[5],
            glyphColor = gridPalette.glyphs[5],
            icon = Icons.Rounded.PhotoLibrary
        ),
        StudioGridEntry(
            key = "gmail",
            label = stringResource(R.string.studio_placeholder_gmail),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[6],
            glyphColor = gridPalette.glyphs[6],
            icon = Icons.Rounded.Mail
        ),
        StudioGridEntry(
            key = "chrome",
            label = stringResource(R.string.studio_placeholder_chrome),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[7],
            glyphColor = gridPalette.glyphs[7],
            icon = Icons.Rounded.Language
        ),
        StudioGridEntry(
            key = "calendar",
            label = stringResource(R.string.studio_placeholder_calendar),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[8],
            glyphColor = gridPalette.glyphs[8],
            icon = Icons.Rounded.CalendarToday
        ),
        StudioGridEntry(
            key = "clock",
            label = stringResource(R.string.studio_placeholder_clock),
            category = "System",
            backgroundColor = gridPalette.backgrounds[9],
            glyphColor = gridPalette.glyphs[9],
            icon = Icons.Rounded.Schedule
        ),
        StudioGridEntry(
            key = "calc",
            label = stringResource(R.string.studio_placeholder_calc),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[10],
            glyphColor = gridPalette.glyphs[10],
            icon = Icons.Rounded.Calculate
        ),
        StudioGridEntry(
            key = "wallet",
            label = stringResource(R.string.studio_placeholder_wallet),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[11],
            glyphColor = gridPalette.glyphs[11],
            icon = Icons.Rounded.AccountBalanceWallet
        ),
        StudioGridEntry(
            key = "notes",
            label = stringResource(R.string.studio_placeholder_notes),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[12],
            glyphColor = gridPalette.glyphs[12],
            icon = Icons.Rounded.Description
        ),
        StudioGridEntry(
            key = "weather",
            label = stringResource(R.string.studio_placeholder_weather),
            category = "Google",
            backgroundColor = gridPalette.backgrounds[13],
            glyphColor = gridPalette.glyphs[13],
            icon = Icons.Rounded.WbSunny
        ),
        StudioGridEntry(
            key = "files",
            label = stringResource(R.string.studio_placeholder_files),
            category = "System",
            backgroundColor = gridPalette.backgrounds[14],
            glyphColor = gridPalette.glyphs[14],
            icon = Icons.Rounded.Folder
        ),
        StudioGridEntry(
            key = "settings",
            label = stringResource(R.string.studio_placeholder_settings),
            category = "System",
            backgroundColor = gridPalette.backgrounds[15],
            glyphColor = gridPalette.glyphs[15],
            icon = Icons.Rounded.Settings
        )
    )

    val realEntries = pack?.icons.orEmpty().mapIndexed { index, icon ->
        StudioGridEntry(
            key = icon.packageName,
            label = icon.appLabel,
            category = icon.category,
            backgroundColor = gridPalette.backgrounds[index % gridPalette.backgrounds.size],
            glyphColor = gridPalette.glyphs[index % gridPalette.glyphs.size],
            imagePath = icon.imagePath,
            isMissing = icon.isMissing || icon.imagePath.isBlank(),
            packageName = icon.packageName
        )
    }
    val usingPlaceholders = realEntries.isEmpty()
    val allEntries = if (usingPlaceholders) placeholderEntries else realEntries
    val defaultPackTitle = stringResource(R.string.studio_default_pack)
    val packTitle = pack?.name?.takeIf { it.isNotBlank() } ?: defaultPackTitle
    val subtitle = stringResource(R.string.studio_subtitle, allEntries.size)
    val highlightedKey = when {
        state.currentIconPackage != null && allEntries.any { it.key == state.currentIconPackage } ->
            state.currentIconPackage
        usingPlaceholders -> "camera"
        else -> allEntries.firstOrNull()?.key
    }
    val categoryChips = listOf(
        "All" to stringResource(R.string.studio_filter_all, allEntries.size),
        "Google" to stringResource(R.string.studio_filter_google),
        "Social" to stringResource(R.string.studio_filter_social),
        "System" to stringResource(R.string.studio_filter_system)
    )
    val filteredEntries = if (selectedCategory == "All") {
        allEntries
    } else {
        allEntries.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            StudioTopBar(
                title = packTitle,
                subtitle = subtitle,
                onBack = onBack,
                onOpenOptions = onOpenOptions
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                categoryChips.forEach { (key, label) ->
                    FilterPill(
                        label = label,
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        height = 30.dp
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.FixedSize(78.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(filteredEntries, key = { it.key }) { entry ->
                    StudioGridCell(
                        entry = entry,
                        selected = entry.key == highlightedKey,
                        onClick = { entry.packageName?.let(onOpenIcon) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Row(
                    modifier = Modifier
                        .height(62.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StudioToolbarButton(
                        icon = Icons.Rounded.FormatPaint,
                        contentDescription = stringResource(R.string.cd_batch_style),
                        onClick = onOpenBatchStyle
                    )
                    StudioToolbarButton(
                        icon = Icons.Rounded.Apps,
                        contentDescription = stringResource(R.string.cd_installed_apps),
                        onClick = onOpenAddApps
                    )
                    StudioToolbarButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_regenerate_all),
                        onClick = onRetryMissing
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onApplyPack),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.studio_apply_pack),
                        style = UniconText.title15.copy(lineHeight = 19.sp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

/**
 * Screen 07 — Redesign Icon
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
    var promptHistory by remember(icon?.packageName) { mutableStateOf<List<String>>(emptyList()) }
    var selectedColorIndex by remember(icon?.packageName) { mutableIntStateOf(0) }

    val selectedPath = state.redesignCandidatePaths
        .getOrNull(state.redesignSelectedIndex)
        ?.takeIf { it.isNotBlank() }
        ?: icon?.imagePath.orEmpty()
    val previewPath = if (holdCompareOriginal) icon?.imagePath.orEmpty() else selectedPath
    val previewColorIndex = selectedColorIndex.coerceIn(0, RedesignColorOptions.lastIndex)
    val previewColor = RedesignColorOptions[previewColorIndex]
    val previewGlyph = RedesignGlyphOptions[previewColorIndex]
    val fallbackName = stringResource(R.string.redesign_fallback_name)
    val iconName = icon?.appLabel?.takeIf { it.isNotBlank() } ?: fallbackName
    val autoDescribeText = if (state.redesignAutoDescribing) {
        stringResource(R.string.redesign_auto_describing)
    } else {
        stringResource(R.string.redesign_auto_describe)
    }
    val regenerateText = if (state.redesignGenerating) {
        stringResource(R.string.redesign_regenerating)
    } else {
        stringResource(R.string.redesign_regenerate)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.redesign_title, iconName),
                onBack = onBack,
                trailing = {
                    CircleIconButton(
                        icon = Icons.Rounded.Undo,
                        onClick = {
                            val previous = promptHistory.lastOrNull()
                            if (previous != null) {
                                promptHistory = promptHistory.dropLast(1)
                                onPromptChange(previous)
                            }
                        },
                        contentDescription = stringResource(R.string.cd_undo_prompt),
                        size = 40.dp,
                        iconSize = 20.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        tint = if (promptHistory.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            IconSampleArtwork(
                                size = 144.dp,
                                shape = ProgressLoadingStar,
                                containerColor = previewColor,
                                contentColor = previewGlyph,
                                fallbackIcon = Icons.Rounded.PhotoCamera,
                                iconSize = 64.dp,
                                imagePath = previewPath,
                                label = iconName
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.redesign_safe_zone_caption),
                                style = uniconStyle(12f, FontWeight.Medium, 1.25f),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.redesign_prompt_label),
                                style = UniconText.body12Medium.copy(lineHeight = 14.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            BasicTextField(
                                value = state.redesignPrompt,
                                onValueChange = { newValue ->
                                    if (newValue != state.redesignPrompt) {
                                        promptHistory = promptHistory + state.redesignPrompt
                                    }
                                    onPromptChange(newValue)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 40.dp),
                                textStyle = UniconText.body16.copy(
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PromptPill(
                                text = autoDescribeText,
                                icon = Icons.Rounded.AutoFixHigh,
                                onClick = {
                                    promptHistory = promptHistory + state.redesignPrompt
                                    onAutoDescribe()
                                },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                enabled = !state.redesignAutoDescribing
                            )
                            PromptPill(
                                text = regenerateText,
                                icon = Icons.Rounded.Refresh,
                                onClick = onGenerateVariants,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                enabled = !state.redesignGenerating
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.redesign_colors_title),
                                style = UniconText.title15.copy(fontSize = 14.sp, lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.redesign_colors_auto),
                                style = UniconText.body12Medium.copy(lineHeight = 14.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RedesignColorOptions.forEachIndexed { index, color ->
                                val selected = selectedColorIndex == index
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .then(
                                            if (selected) {
                                                Modifier.border(
                                                    3.dp,
                                                    MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { selectedColorIndex = index },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = null,
                                        tint = RedesignGlyphOptions[index],
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BoldPillButton(
                    text = stringResource(R.string.redesign_cancel),
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    height = 56.dp,
                    textStyle = UniconText.title15.copy(lineHeight = 19.sp)
                )
                BoldPillButton(
                    text = stringResource(R.string.redesign_use_icon),
                    onClick = onCommitIcon,
                    modifier = Modifier.weight(1f),
                    height = 56.dp,
                    textStyle = UniconText.title15.copy(lineHeight = 19.sp)
                )
            }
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
    val scheme = MaterialTheme.colorScheme
    val pack = state.currentPack
    val icon = state.currentIcon
    val candidatePaths = state.redesignCandidatePaths
    val startIndex = (candidatePaths.size - 3).coerceAtLeast(0)
    val alternativeIndices = (startIndex until candidatePaths.size).take(3).toList()
    val selectedPath = candidatePaths
        .getOrNull(state.redesignSelectedIndex)
        ?.takeIf { it.isNotBlank() }
        ?: icon?.imagePath.orEmpty()
    val fallbackName = stringResource(R.string.variation_app_fallback)
    val appName = icon?.appLabel?.takeIf { it.isNotBlank() } ?: fallbackName
    val defaultStyleName = stringResource(R.string.variation_style_default)
    val styleName = pack?.starterStyle?.let { starterStyleTitle(it) }?.takeIf { it.isNotBlank() } ?: defaultStyleName
    val selectedAltPos = alternativeIndices.indexOf(state.redesignSelectedIndex)
    val variationNumber = (if (selectedAltPos >= 0) {
        selectedAltPos
    } else {
        state.redesignSelectedIndex.coerceAtLeast(0)
    }).plus(1).coerceIn(1, 3)
    val generateMoreText = if (state.redesignGenerating) {
        stringResource(R.string.variation_generating_more)
    } else {
        stringResource(R.string.variation_generate_more)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.variation_title),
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
                    text = appName,
                    style = UniconText.display42,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(238.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.rotate(-5f)) {
                        IconSampleArtwork(
                            size = 178.dp,
                            shape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
                            containerColor = scheme.tertiaryContainer,
                            contentColor = scheme.onTertiaryContainer,
                            fallbackIcon = Icons.Rounded.PhotoCamera,
                            iconSize = 84.dp,
                            imagePath = selectedPath,
                            label = appName
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (slot in 0 until 3) {
                        val index = alternativeIndices.getOrNull(slot)
                        val path = index?.let { candidatePaths.getOrNull(it) }.orEmpty()
                        val slotShape: Shape = when (slot) {
                            0 -> CircleShape
                            1 -> ScallopedShape(lobes = 10, depthFraction = 0.14f)
                            else -> RoundedCornerShape(17.dp)
                        }
                        val slotColor = if (slot == 1) {
                            scheme.tertiaryContainer
                        } else {
                            scheme.primaryContainer
                        }
                        val slotContentColor = if (slot == 1) {
                            scheme.onTertiaryContainer
                        } else {
                            scheme.onPrimaryContainer
                        }
                        IconSampleArtwork(
                            size = 68.dp,
                            shape = slotShape,
                            containerColor = slotColor,
                            contentColor = slotContentColor,
                            fallbackIcon = Icons.Rounded.PhotoCamera,
                            iconSize = 32.dp,
                            imagePath = path,
                            label = appName,
                            modifier = Modifier.clickable(enabled = index != null) {
                                if (index != null) onSelectIndex(index)
                            }
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.variation_caption, variationNumber, 3, styleName),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                PrimaryActionButton(
                    text = stringResource(R.string.variation_use_icon),
                    onClick = onApplySelected,
                    icon = Icons.Rounded.Check
                )
                SecondaryTextAction(
                    text = generateMoreText,
                    onClick = onGenerateMore,
                    enabled = !state.redesignGenerating
                )
            }
        }
    }
}

private fun previewClipShape(shape: IconShape, size: Dp, cornerSoftness: Float): Shape {
    return when (shape) {
        IconShape.CIRCLE -> CircleShape
        IconShape.SQUIRCLE -> RoundedCornerShape(size * (0.24f * (0.6f + 0.4f * cornerSoftness)))
        IconShape.ROUNDED -> RoundedCornerShape(size * (0.20f * (0.6f + 0.4f * cornerSoftness)))
        IconShape.CLOVER -> ScallopedShape(lobes = 4, depthFraction = 0.14f)
    }
}

private fun shapeLabelRes(shape: IconShape): Int = when (shape) {
    IconShape.CIRCLE -> R.string.batch_shape_circle
    IconShape.SQUIRCLE -> R.string.batch_shape_squircle
    IconShape.ROUNDED -> R.string.batch_shape_rounded
    IconShape.CLOVER -> R.string.batch_shape_clover
}

@Composable
private fun WallpaperPreviewCard(
    dark: Boolean,
    shape: IconShape,
    glyphScale: Float,
    cornerSoftness: Float,
    label: String,
    modifier: Modifier = Modifier
) {
    val cardColor = if (dark) {
        if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else DarkWallpaperColor
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val textColor = if (dark) DarkWallpaperContent else MaterialTheme.colorScheme.onSurface
    val glyphSize = (72f * glyphScale * 0.95f).coerceIn(20f, 52f).dp
    Surface(
        modifier = modifier.height(136.dp),
        shape = RoundedCornerShape(28.dp),
        color = cardColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IconSampleArtwork(
                size = 72.dp,
                shape = previewClipShape(shape, 72.dp, cornerSoftness),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                fallbackIcon = Icons.Rounded.PhotoCamera,
                iconSize = glyphSize,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = UniconText.title15.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StyleSliderCard(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(91.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(31.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = UniconText.title17,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = valueText,
                    style = uniconStyle(22f, FontWeight.Bold, 1.4f),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                thumb = { Spacer(Modifier.size(0.dp)) },
                track = { sliderState ->
                    val activeColor = MaterialTheme.colorScheme.primary
                    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    Canvas(Modifier.fillMaxSize()) {
                        val trackHeight = 14.dp.toPx()
                        val thumbWidth = 5.dp.toPx()
                        val thumbHeight = 34.dp.toPx()
                        val thumbGap = 4.dp.toPx()
                        val range = valueRange.endInclusive - valueRange.start
                        val fraction = if (range == 0f) {
                            0f
                        } else {
                            ((sliderState.value - valueRange.start) / range).coerceIn(0f, 1f)
                        }
                        val thumbStart = fraction * (size.width - thumbWidth).coerceAtLeast(0f)
                        val activeEnd = (thumbStart - thumbGap).coerceAtLeast(0f)
                        val inactiveStart = (thumbStart + thumbWidth + thumbGap).coerceAtMost(size.width)
                        val trackTop = (size.height - trackHeight) / 2f
                        val thumbTop = (size.height - thumbHeight) / 2f

                        drawRoundRect(
                            color = activeColor,
                            topLeft = Offset(0f, trackTop),
                            size = Size(activeEnd, trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2f)
                        )
                        drawRoundRect(
                            color = inactiveColor,
                            topLeft = Offset(inactiveStart, trackTop),
                            size = Size((size.width - inactiveStart).coerceAtLeast(0f), trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2f)
                        )
                        drawRoundRect(
                            color = activeColor,
                            topLeft = Offset(thumbStart, thumbTop),
                            size = Size(thumbWidth, thumbHeight),
                            cornerRadius = CornerRadius(3.dp.toPx())
                        )
                    }
                }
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
    val iconCount = pack?.readyCount ?: 0
    val shapeChoices = listOf(IconShape.CIRCLE, IconShape.SQUIRCLE, IconShape.ROUNDED)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.batch_title),
                onBack = onBack,
                trailing = {
                    TopBarChip(
                        text = stringResource(R.string.batch_icons_chip, iconCount),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WallpaperPreviewCard(
                        dark = false,
                        shape = shape,
                        glyphScale = glyphScale,
                        cornerSoftness = cornerSoftness,
                        label = stringResource(R.string.batch_light_wallpaper),
                        modifier = Modifier.weight(1f)
                    )
                    WallpaperPreviewCard(
                        dark = true,
                        shape = shape,
                        glyphScale = glyphScale,
                        cornerSoftness = cornerSoftness,
                        label = stringResource(R.string.batch_dark_wallpaper),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.batch_wallpaper_colors),
                            style = UniconText.title17,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.batch_wallpaper_colors_subtitle),
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { useWallpaperColors = !useWallpaperColors },
                        contentAlignment = Alignment.Center
                    ) {
                        if (useWallpaperColors) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.batch_icon_shape),
                    style = UniconText.title17,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    shapeChoices.forEach { option ->
                        val selected = shape == option
                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                                .clickable { shape = option }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = stringResource(shapeLabelRes(option)),
                                style = uniconStyle(
                                    size = 13f,
                                    weight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    lineHeightPercent = 1.2f
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }
                }

                StyleSliderCard(
                    label = stringResource(R.string.batch_glyph_size),
                    valueText = stringResource(R.string.batch_percent, (glyphScale * 100f).roundToInt()),
                    value = glyphScale,
                    onValueChange = { glyphScale = it },
                    valueRange = 0f..1f
                )
                StyleSliderCard(
                    label = stringResource(R.string.batch_corner_softness),
                    valueText = stringResource(R.string.batch_percent, (cornerSoftness * 100f).roundToInt()),
                    value = cornerSoftness,
                    onValueChange = { cornerSoftness = it },
                    valueRange = 0f..1f
                )
            }

            PrimaryActionButton(
                text = stringResource(R.string.batch_apply_to, iconCount),
                onClick = { onApplyToAll(shape, glyphScale, cornerSoftness, useWallpaperColors) },
                icon = Icons.Rounded.Check
            )
        }
    }
}

private fun appGlyph(app: InstalledAppInfo): ImageVector {
    val pkg = app.packageName.lowercase()
    return when {
        pkg.contains("notion") -> Icons.Rounded.Edit
        pkg.contains("discord") -> Icons.Rounded.ChatBubble
        pkg.contains("amazon") || pkg.contains("shop") -> Icons.Rounded.Category
        pkg.contains("spotify") -> Icons.Rounded.MusicNote
        pkg.contains("whatsapp") -> Icons.Rounded.Call
        pkg.contains("messag") || pkg.contains("telegram") || pkg.contains("instagram") ->
            Icons.Rounded.ChatBubble
        pkg.contains("camera") -> Icons.Rounded.PhotoCamera
        pkg.contains("dialer") || pkg.contains("phone") -> Icons.Rounded.Call
        pkg.contains("maps") -> Icons.Rounded.Map
        pkg.contains("gmail") || pkg.contains("mail") -> Icons.Rounded.Mail
        pkg.contains("chrome") || pkg.contains("browser") -> Icons.Rounded.Language
        pkg.contains("music") -> Icons.Rounded.MusicNote
        pkg.contains("photo") -> Icons.Rounded.PhotoLibrary
        app.category == "Google" -> Icons.Rounded.Language
        app.category == "Social" -> Icons.Rounded.ChatBubble
        app.category == "System" -> Icons.Rounded.Settings
        else -> Icons.Rounded.Description
    }
}

@Composable
private fun InstalledAppRow(
    app: InstalledAppInfo,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(if (!app.isThemed) Modifier.clickable(onClick = onToggle) else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = appGlyph(app),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = app.label,
                style = UniconText.title17,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    if (app.isThemed) R.string.apps_status_already_in_pack
                    else R.string.apps_status_unthemed
                ),
                style = UniconText.body15,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (app.isThemed) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        } else {
            SelectionControl(selected = checked)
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
    onGenerateSelected: () -> Unit,
    onRefresh: () -> Unit = {}
) {
    var filterTab by remember { mutableStateOf("All") }
    val unthemedCount = state.installedApps.count { !it.isThemed }
    val themedCount = state.installedApps.count { it.isThemed }
    val allCount = state.installedApps.size
    val selectedCount = state.draft.selectedPackages.size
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
    val filterChips = listOf(
        "All" to stringResource(R.string.apps_filter_all, allCount),
        "Unthemed" to stringResource(R.string.apps_filter_unthemed, unthemedCount),
        "Themed" to stringResource(R.string.apps_filter_themed, themedCount)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.apps_title),
                onBack = onBack,
                trailing = {
                    CircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        onClick = onRefresh,
                        contentDescription = stringResource(R.string.cd_refresh_apps),
                        size = 40.dp,
                        iconSize = 20.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                UniconField(
                    label = stringResource(R.string.apps_search_label),
                    value = state.appsSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = stringResource(R.string.apps_search_placeholder),
                    placeholderColor = MaterialTheme.colorScheme.onSurface,
                    minHeight = 77.dp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filterChips.forEach { (key, label) ->
                        InstalledAppsFilterPill(
                            label = label,
                            selected = filterTab == key,
                            onClick = { filterTab = key }
                        )
                    }
                }

                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.apps_empty),
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp)),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            InstalledAppRow(
                                app = app,
                                checked = app.packageName in state.draft.selectedPackages,
                                onToggle = { onToggleApp(app.packageName) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            BoldPillButton(
                text = stringResource(R.string.apps_generate_selected, selectedCount),
                onClick = onGenerateSelected,
                modifier = Modifier.fillMaxWidth(),
                height = 56.dp,
                enabled = selectedCount > 0,
                icon = Icons.Rounded.AutoAwesome,
                iconSize = 22.dp,
                iconGap = 10.dp,
                textStyle = UniconText.body16Medium.copy(lineHeight = 19.sp)
            )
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
    val scheme = MaterialTheme.colorScheme
    val pack = state.currentPack
    var nameText by remember(pack?.name) { mutableStateOf(pack?.name.orEmpty()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val defaultPackName = stringResource(R.string.options_default_pack)
    val displayPackName = pack?.name?.takeIf { it.isNotBlank() } ?: defaultPackName

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.options_title),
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconSampleArtwork(
                        size = 82.dp,
                        shape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
                        containerColor = scheme.tertiaryContainer,
                        contentColor = scheme.onTertiaryContainer,
                        fallbackIcon = Icons.Rounded.PhotoCamera,
                        iconSize = 39.dp
                    )
                    IconSampleArtwork(
                        size = 70.dp,
                        shape = CircleShape,
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        fallbackIcon = Icons.Rounded.Call,
                        iconSize = 33.dp
                    )
                }

                UniconField(
                    label = stringResource(R.string.options_name_label),
                    value = nameText,
                    onValueChange = { nameText = it },
                    minHeight = 77.dp
                )

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.options_duplicate_title),
                        subtitle = stringResource(R.string.options_duplicate_subtitle),
                        leadingIcon = Icons.Rounded.ContentCopy,
                        leadingTint = scheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onDuplicate
                    )
                    GroupedSettingRow(
                        title = stringResource(R.string.options_export_title),
                        subtitle = stringResource(R.string.options_export_subtitle),
                        leadingIcon = Icons.Rounded.IosShare,
                        leadingTint = scheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onExport
                    )
                    GroupedSettingRow(
                        title = stringResource(R.string.options_delete_title),
                        subtitle = stringResource(R.string.options_delete_subtitle),
                        leadingIcon = Icons.Rounded.Delete,
                        leadingTint = scheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { showDeleteDialog = true }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                PrimaryActionButton(
                    text = stringResource(R.string.options_save_name),
                    onClick = {
                        if (onRename(nameText)) onBack()
                    },
                    enabled = nameText.isNotBlank(),
                    icon = Icons.Rounded.Check
                )
                SecondaryTextAction(
                    text = stringResource(R.string.options_cancel),
                    onClick = onBack
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(stringResource(R.string.options_delete_dialog_title, displayPackName))
            },
            text = {
                Text(
                    stringResource(
                        R.string.options_delete_dialog_body,
                        pack?.icons?.size ?: 0
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.options_delete_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.options_cancel))
                }
            }
        )
    }
}
