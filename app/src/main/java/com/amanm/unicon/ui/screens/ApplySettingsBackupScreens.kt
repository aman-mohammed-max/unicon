package com.amanm.unicon.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.amanm.unicon.BuildConfig
import com.amanm.unicon.data.model.BackupConflictStrategy
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.LauncherOptionInfo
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Apply & save", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Detected launchers",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.launchers.forEachIndexed { index, launcher ->
                        ClusteredActionRow(
                            title = launcher.displayName,
                            subtitle = launcher.description,
                            leadingIcon = Icons.Rounded.Apps,
                            index = index,
                            count = state.launchers.size,
                            trailing = {
                                if (launcher.isActive) {
                                    StatusPill(text = "Active")
                                } else if (!launcher.supportsDirectApply) {
                                    StatusPill(
                                        text = "Shortcuts",
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            },
                            onClick = { onApplyLauncher(launcher) }
                        )
                    }
                }
            }

            item {
                TonalPillButton(
                    text = "Pin single-app shortcuts (Pixel & others)",
                    onClick = onOpenLauncherOptions,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.PushPin
                )
            }

            item {
                Text(
                    text = "Export files",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Save pack images (.zip)",
                        subtitle = "Exports ${pack?.readyCount ?: 0} transparent PNG icons + pack metadata",
                        leadingIcon = Icons.Rounded.FolderZip,
                        index = 0,
                        count = 2,
                        onClick = onSaveZipImages
                    )
                    ClusterCard(index = 1, count = 2) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Android,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Installable icon pack (.apk)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Unavailable on-device: building a signed APK requires an Android compiler toolchain. Export .zip PNGs or pin shortcuts instead.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (!state.exportError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.exportError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 30 — Launcher Options (Single-app pinned shortcuts for Pixel Launcher & unsupported launchers)
 */
@Composable
fun LauncherOptionsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onPinShortcut: (GeneratedIcon) -> Unit
) {
    val pack = state.currentPack
    val readyIcons = pack?.icons?.filter { !it.isMissing }.orEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Launcher options", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pixel Launcher and some stock launchers do not allow third-party icon packs. Android's ShortcutManager lets you pin individual custom app shortcuts to your home screen instead.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (readyIcons.isEmpty()) {
                item {
                    Text("No ready icons in this pack yet.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                items(readyIcons.size) { index ->
                    val icon = readyIcons[index]
                    ClusterCard(
                        index = index,
                        count = readyIcons.size,
                        onClick = { onPinShortcut(icon) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBitmapTile(
                                imagePath = icon.imagePath,
                                label = icon.appLabel,
                                shape = pack?.shape ?: com.amanm.unicon.data.model.IconShape.CIRCLE,
                                size = 46.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(icon.appLabel, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    icon.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                text = "Pin",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ScallopedEmblem(
                    icon = Icons.Rounded.CheckCircle,
                    size = 84.dp,
                    containerColor = LocalUniconColors.current.successContainer,
                    contentColor = LocalUniconColors.current.onSuccessContainer
                )
                Text(
                    text = "Export complete",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = if (info != null) {
                        "Saved ${info.fileName} (${info.iconCount} icons) to ${info.locationLabel}."
                    } else {
                        "Your pack archive was saved."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryPillButton(
                    text = "Share",
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Share
                )
                OutlinedPillButton(
                    text = "Done",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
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
    val cacheLabel = remember(state.cacheBytes) {
        val mb = state.cacheBytes / (1024f * 1024f)
        if (mb < 0.1f) "${state.cacheBytes / 1024} KB" else String.format(java.util.Locale.getDefault(), "%.1f MB", mb)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Settings", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("AI & Style", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "AI connection",
                        subtitle = state.activeProvider?.let { "${it.displayName} · Connected" } ?: "No provider configured",
                        leadingIcon = Icons.Rounded.Key,
                        index = 0,
                        count = 2,
                        onClick = onOpenAiConnection
                    )
                    ClusteredActionRow(
                        title = "My skills",
                        subtitle = "${state.skills.size} saved style skills",
                        leadingIcon = Icons.Rounded.Tune,
                        index = 1,
                        count = 2,
                        onClick = onOpenSkills
                    )
                }
            }

            item {
                Text("Appearance & Output", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusterCard(index = 0, count = 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Follow System Dynamic Color", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Use Android 12+ Material You wallpaper palette",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = state.settings.followDynamicColor,
                                onCheckedChange = onToggleDynamicColor
                            )
                        }
                    }
                    ClusteredActionRow(
                        title = "Output icon size",
                        subtitle = "${state.settings.outputSizePx} × ${state.settings.outputSizePx} px PNG",
                        leadingIcon = Icons.Rounded.Apps,
                        index = 1,
                        count = 3,
                        onClick = onCycleOutputSize
                    )
                    ClusterCard(index = 2, count = 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("Watch newly installed apps", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Highlight unthemed apps when you open Unicon",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.settings.autoWatchNewInstalls,
                                onCheckedChange = onToggleAutoWatch
                            )
                        }
                    }
                }
            }

            item {
                Text("Storage & Backup", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Clear generated icon cache",
                        subtitle = "Currently using $cacheLabel (preserves saved packs)",
                        leadingIcon = Icons.Rounded.CleaningServices,
                        index = 0,
                        count = 2,
                        onClick = onClearCache
                    )
                    ClusteredActionRow(
                        title = "Backup & open source",
                        subtitle = "Export/import packs & skills · MIT License",
                        leadingIcon = Icons.Rounded.Backup,
                        index = 1,
                        count = 2,
                        onClick = onOpenBackupOpenSource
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
            CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Backup & open source", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Backups include your icon packs, PNGs, drafts, and skills. API keys and OAuth tokens are strictly excluded for security.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Export all packs (.zip)",
                        subtitle = "${state.packs.size} packs · ${state.skills.size} skills",
                        leadingIcon = Icons.Rounded.Download,
                        index = 0,
                        count = 2,
                        onClick = onExportAllPacks
                    )
                    ClusteredActionRow(
                        title = "Import backup (.zip)",
                        subtitle = "Restore packs and skills from an archive",
                        leadingIcon = Icons.Rounded.Backup,
                        index = 1,
                        count = 2,
                        onClick = onImportBackupFile
                    )
                }
            }

            item {
                Text("Open source", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Unicon v${BuildConfig.VERSION_NAME}",
                        subtitle = "MIT License · Local-first Android AI icon studio",
                        leadingIcon = Icons.Rounded.Code,
                        index = 0,
                        count = 2,
                        trailing = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null) },
                        onClick = { openUrl("https://github.com/amanm/unicon") }
                    )
                    ClusteredActionRow(
                        title = "Material 3 & AndroidX",
                        subtitle = "Built with Jetpack Compose Material 3",
                        leadingIcon = Icons.Rounded.Android,
                        index = 1,
                        count = 2,
                        trailing = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null) },
                        onClick = { openUrl("https://m3.material.io") }
                    )
                }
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
        topBar = { UniconTopBar(title = "Import backup", onBack = onCancel) }
    ) { innerPadding ->
        if (inspection == null) {
            Column(modifier = Modifier.padding(innerPadding).padding(24.dp)) {
                Text("No backup selected.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(inspection.fileName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${inspection.manifest.packs.size} packs · ${inspection.totalIconCount} icons · ${inspection.manifest.skills.size} skills",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Your existing API credentials remain untouched.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (inspection.conflictingPackNames.isNotEmpty()) {
                        Text(
                            text = "Matching pack names found (${inspection.conflictingPackNames.joinToString(", ")})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ClusterCard(
                                index = 0,
                                count = 2,
                                onClick = { onSelectStrategy(BackupConflictStrategy.KEEP_BOTH) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = state.backupConflictStrategy == BackupConflictStrategy.KEEP_BOTH,
                                        onClick = { onSelectStrategy(BackupConflictStrategy.KEEP_BOTH) }
                                    )
                                    Column {
                                        Text("Keep both", style = MaterialTheme.typography.titleMedium)
                                        Text("Import as separate copies", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            ClusterCard(
                                index = 1,
                                count = 2,
                                onClick = { onSelectStrategy(BackupConflictStrategy.REPLACE_EXISTING) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = state.backupConflictStrategy == BackupConflictStrategy.REPLACE_EXISTING,
                                        onClick = { onSelectStrategy(BackupConflictStrategy.REPLACE_EXISTING) }
                                    )
                                    Column {
                                        Text("Replace existing", style = MaterialTheme.typography.titleMedium)
                                        Text("Overwrite matching pack names", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    OutlinedPillButton(text = "Cancel", onClick = onCancel, modifier = Modifier.weight(1f))
                    PrimaryPillButton(
                        text = if (state.isBackupBusy) "Importing..." else "Import",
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
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (confirmReplace) {
        AlertDialog(
            onDismissRequest = { confirmReplace = false },
            title = { Text("Replace existing packs?") },
            text = { Text("Existing packs with matching names will be overwritten by this backup.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReplace = false
                        onCommitImport()
                    }
                ) {
                    Text("Replace", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReplace = false }) { Text("Cancel") }
            }
        )
    }
}
