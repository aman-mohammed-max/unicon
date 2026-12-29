package com.amanm.unicon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amanm.unicon.R
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.ProviderOrigin
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.IconBitmapTile
import com.amanm.unicon.ui.components.PrimaryPillButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.StatusPill
import com.amanm.unicon.ui.theme.LocalUniconColors
import com.amanm.unicon.ui.theme.ScallopedShape
import com.amanm.unicon.ui.theme.UniconDarkOnSurface
import com.amanm.unicon.ui.theme.UniconDarkPrimary
import com.amanm.unicon.ui.theme.UniconDarkSurface

/**
 * Screen 01 — Welcome (Expressive dark hero canvas + light/dark adaptive lower sheet)
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onConnectAiKey: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E0A2B))
    ) {
        // Expressive Hero Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.05f)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Decorative layered scalloped & wave shapes
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .align(Alignment.TopEnd)
                    .clip(ScallopedShape(lobes = 10, depthFraction = 0.08f))
                    .background(Color(0xFF37194E))
            )
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(42.dp))
                    .background(Color(0xFF4E2F66).copy(alpha = 0.7f))
            )
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.Center)
                    .clip(ScallopedShape(lobes = 8, depthFraction = 0.1f))
                    .background(Color(0xFFFFD426)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF2C2000),
                    modifier = Modifier.size(38.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF44215E)
                ) {
                    Text(
                        text = stringResource(R.string.welcome_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = UniconDarkPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.welcome_headline),
                    style = MaterialTheme.typography.displayMedium,
                    color = UniconDarkOnSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFCEB3E0)
                )
            }
        }

        // Bottom Material 3 action sheet
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryPillButton(
                    text = stringResource(R.string.action_get_started),
                    onClick = onGetStarted,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Palette
                )
                OutlinedButton(
                    onClick = onConnectAiKey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_connect_ai_key),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Screen 02 — My Packs
 */
@Composable
fun MyPacksScreen(
    state: UniconUiState,
    onSearchChange: (String) -> Unit,
    onOpenPack: (String) -> Unit,
    onNewPack: () -> Unit,
    onOpenAiKey: () -> Unit,
    onOpenSettings: () -> Unit,
    onImportBackup: () -> Unit
) {
    val query = state.librarySearchQuery.trim()
    val filteredPacks = if (query.isEmpty()) {
        state.packs
    } else {
        state.packs.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.prompt.contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewPack,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.action_new_pack)) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.my_packs_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = onImportBackup, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = stringResource(R.string.cd_import_pack_backup)
                            )
                        }
                        IconButton(onClick = onOpenAiKey, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = stringResource(R.string.cd_ai_connection),
                                tint = if (state.hasImageCapableProvider) {
                                    LocalUniconColors.current.success
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.librarySearchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = CircleShape,
                    placeholder = { Text(stringResource(R.string.search_packs_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.librarySearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear_search))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }

            if (state.draft.activeJobPackId != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNewPack() }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Unfinished draft: ${state.draft.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "${state.draft.pendingAppPackages.size} apps pending · Tap to resume",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            if (filteredPacks.isEmpty() && query.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No packs match \"$query\"",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = { onSearchChange("") }) {
                                Text(stringResource(R.string.action_clear_search))
                            }
                        }
                    }
                }
            } else {
                items(filteredPacks, key = { it.id }) { pack ->
                    PackLibraryCard(pack = pack, onClick = { onOpenPack(pack.id) })
                }
            }
        }
    }
}

@Composable
private fun PackLibraryCard(
    pack: IconPack,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pack.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${pack.readyCount} icons · ${pack.shape.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = pack.activeLauncher ?: if (pack.missingCount > 0) "${pack.missingCount} missing" else "Ready",
                    containerColor = if (pack.activeLauncher != null) {
                        LocalUniconColors.current.successContainer
                    } else if (pack.missingCount > 0) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (pack.activeLauncher != null) {
                        LocalUniconColors.current.onSuccessContainer
                    } else if (pack.missingCount > 0) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
            }

            if (pack.icons.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pack.icons.take(5).forEach { icon ->
                        IconBitmapTile(
                            imagePath = icon.imagePath,
                            label = icon.appLabel,
                            shape = pack.shape,
                            size = 48.dp,
                            isMissing = icon.isMissing
                        )
                    }
                }
            } else {
                Text(
                    text = pack.prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Screen 23 — Empty Library
 */
@Composable
fun EmptyLibraryScreen(
    state: UniconUiState,
    onCreateFirstPack: () -> Unit,
    onImportBackup: () -> Unit,
    onConnectAi: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.my_packs_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onConnectAi, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = stringResource(R.string.cd_ai_connection),
                            tint = if (state.hasImageCapableProvider) {
                                LocalUniconColors.current.success
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ScallopedEmblem(
                        icon = Icons.Rounded.AutoAwesome,
                        size = 76.dp
                    )
                    Text(
                        text = stringResource(R.string.empty_library_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.empty_library_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    PrimaryPillButton(
                        text = stringResource(R.string.action_create_first_pack),
                        onClick = onCreateFirstPack,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Add
                    )
                    OutlinedButton(
                        onClick = onImportBackup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_import_pack_backup))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
