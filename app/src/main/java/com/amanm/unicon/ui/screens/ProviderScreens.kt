package com.amanm.unicon.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.ClusterCard
import com.amanm.unicon.ui.components.ClusteredActionRow
import com.amanm.unicon.ui.components.OutlinedPillButton
import com.amanm.unicon.ui.components.PrimaryPillButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.StatusPill
import com.amanm.unicon.ui.components.TonalPillButton
import com.amanm.unicon.ui.components.UniconTopBar
import com.amanm.unicon.ui.theme.LocalUniconColors

/**
 * Screen 03 — AI Connection
 */
@Composable
fun AiConnectionScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onConnectAccount: () -> Unit,
    onChooseApiProvider: () -> Unit,
    onManageProvider: () -> Unit,
    onToggleAutoDescribe: (Boolean) -> Unit,
    onToggleWallpaperColors: (Boolean) -> Unit
) {
    val active = state.activeProvider
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "AI connection", onBack = onBack) }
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
                    shape = RoundedCornerShape(24.dp),
                    color = if (active != null && active.isConnected) {
                        LocalUniconColors.current.successContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = active?.displayName ?: "No AI provider connected",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusPill(
                                text = if (active?.isConnected == true) "Connected" else "Setup needed",
                                containerColor = if (active?.isConnected == true) {
                                    LocalUniconColors.current.success
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = if (active?.isConnected == true) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                        Text(
                            text = if (active?.isConnected == true) {
                                val caps = buildList {
                                    if (active.supportsImages) add("Image generation (${active.imageModel})")
                                    if (active.supportsText) add("Prompt assist")
                                }.joinToString(" · ")
                                caps
                            } else {
                                "Connect an AI provider to preview 6 icons, generate packs, or assist prompts."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (active?.isConnected == true) {
                            TonalPillButton(
                                text = "Manage provider",
                                onClick = onManageProvider,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Connect provider",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Continue with ChatGPT / OpenAI token",
                        subtitle = "Sign in or paste an OpenAI token in the secure setup screen",
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        index = 0,
                        count = 2,
                        onClick = onConnectAccount
                    )
                    ClusteredActionRow(
                        title = "Use another AI provider",
                        subtitle = "OpenAI, Gemini, Anthropic (prompt assist), or custom endpoint",
                        leadingIcon = Icons.Rounded.Key,
                        index = 1,
                        count = 2,
                        onClick = onChooseApiProvider
                    )
                }
            }

            item {
                Text(
                    text = "On-device & prompt helpers",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusterCard(index = 0, count = 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("Auto-Describe style prompts", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Use connected text models or local phrasing assistance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.settings.autoDescribeEnabled,
                                onCheckedChange = onToggleAutoDescribe
                            )
                        }
                    }
                    ClusterCard(index = 1, count = 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("Wallpaper color extraction", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Read Material You WallpaperColors locally on Android",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.settings.wallpaperColorsEnabled,
                                onCheckedChange = onToggleWallpaperColors
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 33 — Choose Provider
 */
@Composable
fun ChooseProviderScreen(
    onBack: () -> Unit,
    onSelectProvider: (AiProviderKind) -> Unit
) {
    val options = listOf(
        AiProviderKind.OPENAI,
        AiProviderKind.GEMINI,
        AiProviderKind.ANTHROPIC,
        AiProviderKind.CUSTOM
    )
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Choose a provider", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Text(
                    text = "Keys are encrypted on-device with AndroidKeyStore and never included in backups.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            items(options.size) { index ->
                val kind = options[index]
                ClusteredActionRow(
                    title = kind.displayName,
                    subtitle = kind.subtitle,
                    leadingIcon = if (kind == AiProviderKind.CUSTOM) Icons.Rounded.Hub else Icons.Rounded.Key,
                    index = index,
                    count = options.size,
                    onClick = { onSelectProvider(kind) }
                )
            }
        }
    }
}

/**
 * Screen 34 — Provider Setup
 */
@Composable
fun ProviderSetupScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onFieldChange: (secret: String, baseUrl: String, textModel: String, imageModel: String) -> Unit,
    onTestConnection: () -> Unit,
    onCancel: () -> Unit
) {
    val kind = state.selectedSetupKind
    var showSecret by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "${kind.displayName} setup", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!kind.supportsImageGeneration) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Anthropic provides text prompt assistance only. Generating icon previews requires an image-capable provider such as OpenAI, Gemini, or a compatible endpoint.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.setupSecretInput,
                    onValueChange = {
                        onFieldChange(it, state.setupBaseUrlInput, state.setupTextModelInput, state.setupImageModelInput)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (kind == AiProviderKind.CHATGPT) "Access token or API key" else "API key") },
                    singleLine = true,
                    visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showSecret = !showSecret }) {
                            Icon(
                                imageVector = if (showSecret) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showSecret) "Hide key" else "Show key"
                            )
                        }
                    }
                )
            }

            if (kind == AiProviderKind.CUSTOM) {
                item {
                    OutlinedTextField(
                        value = state.setupBaseUrlInput,
                        onValueChange = {
                            onFieldChange(state.setupSecretInput, it, state.setupTextModelInput, state.setupImageModelInput)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Endpoint URL") },
                        singleLine = true
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = state.setupTextModelInput,
                    onValueChange = {
                        onFieldChange(state.setupSecretInput, state.setupBaseUrlInput, it, state.setupImageModelInput)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Prompt assist model") },
                    singleLine = true
                )
            }

            if (kind.supportsImageGeneration) {
                item {
                    OutlinedTextField(
                        value = state.setupImageModelInput,
                        onValueChange = {
                            onFieldChange(state.setupSecretInput, state.setupBaseUrlInput, state.setupTextModelInput, it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Image model") },
                        singleLine = true
                    )
                }
            }

            if (!state.setupError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = state.setupError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryPillButton(
                        text = if (state.setupTesting) "Testing connection..." else "Test connection",
                        onClick = onTestConnection,
                        enabled = !state.setupTesting,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.setupTesting) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                    OutlinedPillButton(
                        text = "Cancel",
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Screen 35 — Connection Verified
 */
@Composable
fun ConnectionVerifiedScreen(
    state: UniconUiState,
    onContinue: () -> Unit,
    onChangeProvider: () -> Unit
) {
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
                    icon = Icons.Rounded.CloudDone,
                    size = 84.dp,
                    containerColor = LocalUniconColors.current.successContainer,
                    contentColor = LocalUniconColors.current.onSuccessContainer
                )
                Text(
                    text = "Connection verified",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = state.verifiedMessage.ifBlank { "${state.selectedSetupKind.displayName} is ready." },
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CapabilityRow("Provider", state.selectedSetupKind.displayName)
                        CapabilityRow(
                            "Image generation",
                            if (state.verifiedSupportsImages) state.setupImageModelInput.ifBlank { "Supported" } else "Unavailable (text-only)"
                        )
                        CapabilityRow(
                            "Prompt assistance",
                            if (state.verifiedSupportsText) state.setupTextModelInput.ifBlank { "Supported" } else "Unavailable"
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryPillButton(
                    text = "Continue",
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.CheckCircle
                )
                TextButton(
                    onClick = onChangeProvider,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Change provider")
                }
            }
        }
    }
}

@Composable
private fun CapabilityRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * Screen 36 — Manage Provider
 */
@Composable
fun ManageProviderScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onSwitchProvider: () -> Unit,
    onEditSetup: (AiProviderKind) -> Unit,
    onDisconnect: () -> Unit
) {
    val active = state.activeProvider
    var confirmDisconnect by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Manage provider", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (active != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(active.displayName, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Endpoint: ${active.baseUrl}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (active.imageModel.isNotBlank()) {
                            Text(
                                text = "Image model: ${active.imageModel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (active.textModel.isNotBlank()) {
                            Text(
                                text = "Text model: ${active.textModel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                ClusteredActionRow(
                    title = "Update key or model",
                    subtitle = "Re-test connection settings",
                    leadingIcon = Icons.Rounded.Key,
                    index = 0,
                    count = 2,
                    onClick = { onEditSetup(active.kind) }
                )
                ClusteredActionRow(
                    title = "Switch AI provider",
                    subtitle = "Choose OpenAI, Gemini, Anthropic, or custom",
                    leadingIcon = Icons.Rounded.Hub,
                    index = 1,
                    count = 2,
                    onClick = onSwitchProvider
                )

                Spacer(Modifier.height(8.dp))
                OutlinedPillButton(
                    text = "Disconnect ${active.displayName}",
                    onClick = { confirmDisconnect = true },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.LinkOff
                )
            } else {
                Text("No active provider.", style = MaterialTheme.typography.bodyLarge)
                PrimaryPillButton(
                    text = "Connect provider",
                    onClick = onSwitchProvider,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (confirmDisconnect && active != null) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect ${active.displayName}?") },
            text = { Text("Your encrypted API key will be removed from this device. Existing icon packs remain untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDisconnect = false
                        onDisconnect()
                    }
                ) {
                    Text("Disconnect", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Screen 24 — Connection Paused
 */
@Composable
fun ConnectionPausedScreen(
    state: UniconUiState,
    onReconnect: () -> Unit,
    onEditPrompt: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Connection paused", onBack = onBack) }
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
                    icon = Icons.Rounded.ErrorOutline,
                    size = 76.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Preview paused — your prompt is safe",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = state.previewFailureReason ?: "Your AI connection couldn't complete this request.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Preserved draft", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(state.draft.prompt, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryPillButton(
                    text = "Reconnect AI",
                    onClick = onReconnect,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Key
                )
                OutlinedPillButton(
                    text = "Edit prompt",
                    onClick = onEditPrompt,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
