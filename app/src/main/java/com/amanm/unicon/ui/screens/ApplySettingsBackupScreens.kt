package com.amanm.unicon.ui.screens

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amanm.unicon.BuildConfig
import com.amanm.unicon.R
import com.amanm.unicon.data.model.BackupConflictStrategy
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.LauncherOptionInfo
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.AppTopBar
import com.amanm.unicon.ui.components.DetailTopBar
import com.amanm.unicon.ui.components.GroupedSettingRow
import com.amanm.unicon.ui.components.GroupedSettings
import com.amanm.unicon.ui.components.IconBitmapTile
import com.amanm.unicon.ui.components.PrimaryActionButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.SecondaryTextAction
import com.amanm.unicon.ui.components.SelectionControl
import com.amanm.unicon.ui.components.TopBarChip
import com.amanm.unicon.ui.components.UniconChevron
import com.amanm.unicon.ui.components.UniconSwitch
import com.amanm.unicon.ui.theme.ClusterShapes
import com.amanm.unicon.ui.theme.LocalUniconColors
import com.amanm.unicon.ui.theme.UniconText

private const val UNICON_GITHUB_URL = "https://github.com/aman-mohammed-max/unicon"

private val PillLabelStyle = UniconText.body13.copy(fontWeight = FontWeight.Bold)
private val SectionHeadingStyle = UniconText.body13.copy(fontWeight = FontWeight.Bold)
private val SettingsTitle14Style = UniconText.title15.copy(fontSize = 14.sp, lineHeight = 18.sp)
private val SettingsBody12Style = UniconText.body12.copy(lineHeight = 14.sp)

@Composable
private fun fallbackLaunchers(): List<LauncherOptionInfo> = listOf(
    LauncherOptionInfo(
        packageName = "com.google.android.apps.nexuslauncher",
        displayName = stringResource(R.string.launcher_pixel_name),
        description = stringResource(R.string.launcher_subtitle_adaptive_ready),
        isInstalled = false,
        supportsDirectApply = false,
        isActive = false
    ),
    LauncherOptionInfo(
        packageName = "com.teslacoilsw.launcher",
        displayName = stringResource(R.string.launcher_nova_name),
        description = stringResource(R.string.launcher_subtitle_direct),
        isInstalled = true,
        supportsDirectApply = true,
        isActive = false
    ),
    LauncherOptionInfo(
        packageName = "app.lawnchair",
        displayName = stringResource(R.string.launcher_lawnchair_name),
        description = stringResource(R.string.launcher_subtitle_active),
        isInstalled = true,
        supportsDirectApply = true,
        isActive = true
    ),
    LauncherOptionInfo(
        packageName = "bitpit.launcher",
        displayName = stringResource(R.string.launcher_niagara_name),
        description = stringResource(R.string.launcher_subtitle_minimal_ready),
        isInstalled = false,
        supportsDirectApply = true,
        isActive = false
    )
)

/**
 * Screen 10 — Apply & Save
 */
@Composable
fun ApplyAndSaveScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onApplyLauncher: (LauncherOptionInfo) -> Unit,
    onOpenLauncherOptions: () -> Unit,
    onSaveZipImages: () -> Unit
) {
    val pack = state.currentPack
    val launchers = if (state.launchers.isEmpty()) fallbackLaunchers() else state.launchers
    val iconCount = pack?.readyCount ?: state.packs.sumOf { it.readyCount }
    val activeLauncher = launchers.firstOrNull { it.isActive }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.apply_pack_title),
                onBack = onBack,
                trailing = {
                    TopBarChip(
                        text = stringResource(R.string.apply_pack_icon_count, iconCount),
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
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.apply_choose_launcher),
                        style = SectionHeadingStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        launchers.forEachIndexed { index, launcher ->
                            LauncherApplyRow(
                                launcher = launcher,
                                subtitle = launcherSubtitleText(launcher),
                                index = index,
                                count = launchers.size,
                                onClick = { onApplyLauncher(launcher) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.apply_save_on_device),
                        style = SectionHeadingStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SavePackRow(
                            title = stringResource(R.string.save_apk_title),
                            subtitle = stringResource(R.string.save_apk_subtitle),
                            index = 0,
                            count = 2,
                            onClick = onOpenLauncherOptions
                        )
                        SavePackRow(
                            title = stringResource(R.string.save_zip_title),
                            subtitle = stringResource(R.string.save_zip_subtitle, iconCount),
                            index = 1,
                            count = 2,
                            onClick = onSaveZipImages
                        )
                    }
                }
            }

            if (activeLauncher != null && pack != null) {
                AppliedSnackbar(
                    packName = pack.name,
                    launcherName = activeLauncher.displayName,
                    onOpen = onOpenLauncherOptions
                )
            }
        }
    }
}

@Composable
private fun LauncherApplyRow(
    launcher: LauncherOptionInfo,
    subtitle: String,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    val active = launcher.isActive
    val shape = ClusterShapes.forIndex(index, count)
    val containerColor = if (active) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val contentColor = if (active) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val iconContainer = if (active) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val iconTint = if (active) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = launcherIcon(launcher.packageName),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = launcher.displayName,
                    style = UniconText.title15,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = UniconText.body12,
                    color = if (active) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ClusterActionPill(
                text = stringResource(if (active) R.string.action_applied else R.string.action_apply),
                containerColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SavePackRow(
    title: String,
    subtitle: String,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    val shape = ClusterShapes.forIndex(index, count)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = UniconText.title15,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = UniconText.body12,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ClusterActionPill(
                text = stringResource(R.string.action_save),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun AppliedSnackbar(
    packName: String,
    launcherName: String,
    onOpen: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.inverseSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.applied_snackbar, packName, launcherName),
                style = UniconText.body13,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_open),
                style = PillLabelStyle,
                color = MaterialTheme.colorScheme.inversePrimary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpen)
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ClusterActionPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    horizontalPadding: Dp = 16.dp
) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = PillLabelStyle,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun launcherSubtitleText(launcher: LauncherOptionInfo): String {
    return when (launcher.packageName) {
        "com.google.android.apps.nexuslauncher" -> stringResource(R.string.launcher_subtitle_adaptive_ready)
        "com.teslacoilsw.launcher" -> stringResource(R.string.launcher_subtitle_direct)
        "app.lawnchair" -> if (launcher.isActive) {
            stringResource(R.string.launcher_subtitle_active)
        } else {
            stringResource(R.string.launcher_subtitle_material_ready)
        }
        "bitpit.launcher" -> stringResource(R.string.launcher_subtitle_minimal_ready)
        else -> when {
            launcher.isActive -> stringResource(R.string.launcher_subtitle_active)
            !launcher.supportsDirectApply -> stringResource(R.string.launcher_subtitle_adaptive_ready)
            else -> launcher.description.ifBlank { stringResource(R.string.launcher_subtitle_direct) }
        }
    }
}

private fun launcherIcon(packageName: String): ImageVector {
    return when (packageName) {
        "com.google.android.apps.nexuslauncher" -> Icons.Rounded.Smartphone
        "app.lawnchair" -> Icons.Rounded.Widgets
        "bitpit.launcher" -> Icons.Rounded.Bolt
        else -> Icons.Rounded.Apps
    }
}

/**
 * Screen 11 — Settings
 */
@Composable
fun SettingsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onOpenAiConnection: () -> Unit,
    onOpenSkills: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onCycleOutputSize: () -> Unit,
    onToggleAutoWatch: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onOpenBackupOpenSource: () -> Unit
) {
    val context = LocalContext.current
    val cacheLabel = remember(state.cacheBytes, context) {
        Formatter.formatShortFileSize(context, state.cacheBytes)
    }
    val provider = state.activeProvider
    val aiSubtitle = if (provider?.isConnected == true) {
        stringResource(R.string.settings_ai_connected, providerKindName(provider.kind))
    } else {
        stringResource(R.string.settings_ai_disconnected)
    }
    val outputSize = state.settings.outputSizePx
    val densityLabel = stringResource(
        if (outputSize <= 144) R.string.density_xxhdpi else R.string.density_xxxhdpi
    )
    val aiCircleColor = MaterialTheme.colorScheme.surface

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val aiShape = ClusterShapes.forIndex(0, 2)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(aiShape)
                        .clickable(onClick = onOpenAiConnection),
                    shape = aiShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(aiCircleColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_ai_title),
                                style = UniconText.title15,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = aiSubtitle,
                                style = SettingsBody12Style,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                val dynamicShape = ClusterShapes.forIndex(1, 2)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = dynamicShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_dynamic_title),
                                style = SettingsTitle14Style,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_dynamic_subtitle),
                                style = SettingsBody12Style,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        UniconSwitch(
                            checked = state.settings.followDynamicColor,
                            onCheckedChange = onToggleDynamicColor
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenSkills),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_my_skills_title),
                            style = UniconText.title16,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.settings_my_skills_subtitle),
                            style = UniconText.body13,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val outputShape = ClusterShapes.forIndex(0, 3)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(outputShape)
                        .clickable(onClick = onCycleOutputSize),
                    shape = outputShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_output_size_title),
                                style = SettingsTitle14Style,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(
                                    R.string.settings_output_size_subtitle,
                                    outputSize,
                                    outputSize,
                                    densityLabel
                                ),
                                style = SettingsBody12Style,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                val autoWatchShape = ClusterShapes.forIndex(1, 3)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = autoWatchShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_auto_watch_title),
                                style = SettingsTitle14Style,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_auto_watch_subtitle),
                                style = SettingsBody12Style,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        UniconSwitch(
                            checked = state.settings.autoWatchNewInstalls,
                            onCheckedChange = onToggleAutoWatch
                        )
                    }
                }

                val cacheShape = ClusterShapes.forIndex(2, 3)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cacheShape)
                        .clickable(onClick = onClearCache),
                    shape = cacheShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_cache_title),
                                style = SettingsTitle14Style,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_cache_subtitle, cacheLabel),
                                style = SettingsBody12Style,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenBackupOpenSource),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderZip,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_backup_title),
                            style = UniconText.title15,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_subtitle),
                            style = SettingsBody12Style,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Screen 12 — Backup & Open Source
 */
@Composable
fun BackupAndOpenSourceScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onExportAllPacks: () -> Unit,
    onImportBackupFile: () -> Unit
) {
    val context = LocalContext.current
    fun openUrl(url: String) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
    val totalIcons = state.packs.sumOf { it.readyCount }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.backup_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BackupStackRow(
                    index = 0,
                    count = 2,
                    icon = Icons.Rounded.Save,
                    circleColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    title = stringResource(R.string.backup_export_title),
                    subtitle = stringResource(R.string.backup_export_subtitle, totalIcons),
                    pillText = stringResource(R.string.action_export),
                    pillContainer = MaterialTheme.colorScheme.primary,
                    pillContent = MaterialTheme.colorScheme.onPrimary,
                    onClick = onExportAllPacks
                )
                BackupStackRow(
                    index = 1,
                    count = 2,
                    icon = Icons.Rounded.UploadFile,
                    circleColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    title = stringResource(R.string.backup_import_title),
                    subtitle = stringResource(R.string.backup_import_subtitle),
                    pillText = stringResource(R.string.action_import),
                    pillContainer = MaterialTheme.colorScheme.surfaceContainerHigh,
                    pillContent = MaterialTheme.colorScheme.onSurface,
                    onClick = onImportBackupFile
                )
            }

            val success = LocalUniconColors.current.success
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = LocalUniconColors.current.successContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = success,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.backup_privacy_title),
                            style = UniconText.title15,
                            color = success
                        )
                    }
                    Text(
                        text = stringResource(R.string.backup_privacy_body),
                        style = UniconText.body13.copy(lineHeight = 19.sp),
                        color = success
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OpenSourceRow(
                    index = 0,
                    count = 2,
                    icon = Icons.Rounded.Code,
                    title = stringResource(R.string.backup_github_title),
                    subtitle = stringResource(R.string.backup_github_subtitle),
                    showChevron = true,
                    onClick = { openUrl(UNICON_GITHUB_URL) }
                )
                OpenSourceRow(
                    index = 1,
                    count = 2,
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.backup_version_title, BuildConfig.VERSION_NAME),
                    subtitle = stringResource(R.string.backup_version_subtitle),
                    showChevron = false,
                    onClick = null
                )
            }
        }
    }
}

@Composable
private fun BackupStackRow(
    index: Int,
    count: Int,
    icon: ImageVector,
    circleColor: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    pillText: String,
    pillContainer: Color,
    pillContent: Color,
    onClick: () -> Unit
) {
    val shape = ClusterShapes.forIndex(index, count)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = UniconText.title15,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = UniconText.body12,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ClusterActionPill(
                text = pillText,
                containerColor = pillContainer,
                contentColor = pillContent,
                horizontalPadding = 14.dp
            )
        }
    }
}

@Composable
private fun OpenSourceRow(
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    subtitle: String,
    showChevron: Boolean,
    onClick: (() -> Unit)?
) {
    val shape = ClusterShapes.forIndex(index, count)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = UniconText.title15,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = UniconText.body12,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showChevron) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Screen 27 — Export Complete (Only opened after verified write)
 */
@Composable
fun ExportCompleteScreen(
    state: UniconUiState,
    onShare: () -> Unit,
    onDone: () -> Unit
) {
    val info = state.exportResult
    val fallbackName = (state.currentPack?.name ?: state.draft.name)
        .replace(Regex("[^a-zA-Z0-9._-]"), "-")
    val fileName = info?.fileName ?: stringResource(R.string.default_export_file_name, fallbackName)
    val iconCount = info?.iconCount ?: state.currentPack?.readyCount ?: 0
    val locationLabel = info?.locationLabel ?: stringResource(R.string.default_export_location)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.export_complete_title),
                onBack = onDone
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
                ScallopedEmblem(
                    icon = Icons.Rounded.FolderZip,
                    size = 128.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.export_saved_title),
                    style = UniconText.display44,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = fileName,
                    style = UniconText.title23,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.export_summary, iconCount, locationLabel),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.action_back_to_packs),
                    onClick = onDone,
                    icon = Icons.Rounded.Check
                )
                SecondaryTextAction(
                    text = stringResource(R.string.action_share_file),
                    onClick = onShare
                )
            }
        }
    }
}

/**
 * Screen 28 — Import Backup
 */
@Composable
fun ImportBackupScreen(
    state: UniconUiState,
    onCancel: () -> Unit,
    onSelectStrategy: (BackupConflictStrategy) -> Unit,
    onCommitImport: () -> Unit
) {
    val inspection = state.pendingBackupInspection
    var confirmReplace by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.import_backup_title),
                onBack = onCancel
            )
        }
    ) { innerPadding ->
        if (inspection == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.import_restore_title),
                    style = UniconText.display40,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.no_backup_selected_body),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val packCount = inspection.manifest.packs.size
            val skillCount = inspection.manifest.skills.size
            val draftCount = if (inspection.manifest.draft != null) 1 else 0
            val conflictTitle = inspection.conflictingPackNames.firstOrNull()?.let { name ->
                stringResource(R.string.import_conflict_exists, name)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.import_restore_title),
                        style = UniconText.display40,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = inspection.fileName,
                        style = UniconText.body15,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(
                            R.string.import_counts,
                            packCount,
                            inspection.totalIconCount
                        ),
                        style = UniconText.title24,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.import_details, skillCount, draftCount),
                        style = UniconText.body15,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (conflictTitle != null) {
                        Text(
                            text = conflictTitle,
                            style = UniconText.title20,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    GroupedSettings {
                        GroupedSettingRow(
                            title = stringResource(R.string.import_keep_both_title),
                            subtitle = stringResource(R.string.import_keep_both_subtitle),
                            leadingIcon = Icons.Rounded.ContentCopy,
                            onClick = { onSelectStrategy(BackupConflictStrategy.KEEP_BOTH) },
                            trailing = {
                                SelectionControl(
                                    selected = state.backupConflictStrategy == BackupConflictStrategy.KEEP_BOTH,
                                    onClick = { onSelectStrategy(BackupConflictStrategy.KEEP_BOTH) }
                                )
                            }
                        )
                        GroupedSettingRow(
                            title = stringResource(R.string.import_replace_title),
                            subtitle = stringResource(R.string.import_replace_subtitle),
                            leadingIcon = Icons.Rounded.Sync,
                            onClick = { onSelectStrategy(BackupConflictStrategy.REPLACE_EXISTING) },
                            trailing = {
                                SelectionControl(
                                    selected = state.backupConflictStrategy == BackupConflictStrategy.REPLACE_EXISTING,
                                    onClick = { onSelectStrategy(BackupConflictStrategy.REPLACE_EXISTING) }
                                )
                            }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    PrimaryActionButton(
                        text = if (state.isBackupBusy) {
                            stringResource(R.string.action_importing)
                        } else {
                            stringResource(R.string.import_n_packs, packCount)
                        },
                        onClick = {
                            if (inspection.conflictingPackNames.isNotEmpty() &&
                                state.backupConflictStrategy == BackupConflictStrategy.REPLACE_EXISTING
                            ) {
                                confirmReplace = true
                            } else {
                                onCommitImport()
                            }
                        },
                        enabled = !state.isBackupBusy,
                        icon = Icons.Rounded.Upload
                    )
                    SecondaryTextAction(
                        text = stringResource(R.string.action_cancel),
                        onClick = onCancel
                    )
                }
            }
        }
    }

    if (confirmReplace) {
        AlertDialog(
            onDismissRequest = { confirmReplace = false },
            title = { Text(stringResource(R.string.replace_packs_title)) },
            text = { Text(stringResource(R.string.replace_packs_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReplace = false
                        onCommitImport()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_replace),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReplace = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

/**
 * Screen 30 — Launcher Options (Single-app pinned shortcuts & launcher guidance)
 */
@Composable
fun LauncherOptionsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onPinShortcut: (GeneratedIcon) -> Unit
) {
    val pack = state.currentPack
    val readyIcons = pack?.icons?.filter { !it.isMissing && it.imagePath.isNotBlank() }.orEmpty()
    var showLaunchers by remember { mutableStateOf(false) }
    var showIcons by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.launcher_options_title),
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScallopedEmblem(
                    icon = Icons.Rounded.Home,
                    size = 100.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.launcher_options_heading),
                    style = UniconText.display38,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.launcher_options_body),
                    style = UniconText.body18,
                    color = MaterialTheme.colorScheme.onSurface
                )

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.launcher_supported_title),
                        subtitle = stringResource(R.string.launcher_supported_subtitle),
                        leadingIcon = Icons.Rounded.Apps,
                        onClick = { showLaunchers = !showLaunchers },
                        trailing = { UniconChevron() }
                    )
                    GroupedSettingRow(
                        title = stringResource(R.string.launcher_add_shortcut_title),
                        subtitle = stringResource(R.string.launcher_add_shortcut_subtitle),
                        leadingIcon = Icons.Rounded.AddToHomeScreen,
                        onClick = { showIcons = !showIcons },
                        trailing = { UniconChevron() }
                    )
                }

                if (showLaunchers) {
                    if (state.launchers.isEmpty()) {
                        Text(
                            text = stringResource(R.string.launcher_options_no_launchers),
                            style = UniconText.body13,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.launchers.forEachIndexed { index, launcher ->
                                val shape = ClusterShapes.forIndex(index, state.launchers.size)
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = shape,
                                    color = MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = launcherIcon(launcher.packageName),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = launcher.displayName,
                                                style = UniconText.title15,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = launcherSubtitleText(launcher),
                                                style = UniconText.body12,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showIcons) {
                    if (readyIcons.isEmpty()) {
                        Text(
                            text = stringResource(R.string.launcher_options_no_icons),
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            readyIcons.forEachIndexed { index, icon ->
                                val shape = ClusterShapes.forIndex(index, readyIcons.size)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape)
                                        .clickable { onPinShortcut(icon) },
                                    shape = shape,
                                    color = MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        IconBitmapTile(
                                            imagePath = icon.imagePath,
                                            label = icon.appLabel,
                                            shape = pack?.shape ?: IconShape.CIRCLE,
                                            size = 40.dp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = icon.appLabel,
                                                style = UniconText.title15,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = icon.packageName,
                                                style = UniconText.body12,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.AddToHomeScreen,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.action_back_to_pack),
                    onClick = onBack
                )
            }
        }
    }
}

/**
 * Screen 31 — Unsaved Changes
 */
@Composable
fun UnsavedChangesScreen(
    onKeepEditing: () -> Unit,
    onDiscard: () -> Unit,
    onSave: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.unsaved_changes_title),
                onBack = onKeepEditing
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
                ScallopedEmblem(
                    icon = Icons.Rounded.Edit,
                    size = 100.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.unsaved_title),
                    style = UniconText.display42,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.unsaved_body),
                    style = UniconText.body19,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SecondaryTextAction(
                    text = stringResource(R.string.action_discard_changes),
                    onClick = onDiscard
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.action_save_draft),
                    onClick = { onSave?.invoke() },
                    enabled = onSave != null,
                    icon = Icons.Rounded.Save
                )
                SecondaryTextAction(
                    text = stringResource(R.string.action_keep_editing),
                    onClick = onKeepEditing
                )
            }
        }
    }
}
