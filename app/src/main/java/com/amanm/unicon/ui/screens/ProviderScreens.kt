package com.amanm.unicon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.amanm.unicon.R
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.DetailTopBar
import com.amanm.unicon.ui.components.GroupedSettingRow
import com.amanm.unicon.ui.components.GroupedSettings
import com.amanm.unicon.ui.components.PrimaryActionButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.SecondaryTextAction
import com.amanm.unicon.ui.components.SelectionControl
import com.amanm.unicon.ui.components.UniconField
import com.amanm.unicon.ui.theme.UniconText
import com.amanm.unicon.ui.theme.uniconStyle

private class ApiKeyVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val secret = text.text
        val suffixLength = minOf(4, secret.length)
        val hiddenLength = secret.length - suffixLength
        // Leave this empty so UniconField can show the masked-key placeholder
        // without drawing transformed bullets underneath it.
        val prefix = if (secret.isEmpty()) "" else "•••• •••• •••• "
        val display = prefix + secret.takeLast(suffixLength)

        return TransformedText(
            text = AnnotatedString(display),
            offsetMapping = object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    val safeOffset = offset.coerceIn(0, secret.length)
                    return when {
                        safeOffset == 0 -> 0
                        safeOffset <= hiddenLength -> prefix.length
                        else -> (prefix.length + safeOffset - hiddenLength).coerceAtMost(display.length)
                    }
                }

                override fun transformedToOriginal(offset: Int): Int {
                    val safeOffset = offset.coerceIn(0, display.length)
                    return when {
                        safeOffset == 0 -> 0
                        safeOffset <= prefix.length -> hiddenLength
                        else -> (hiddenLength + safeOffset - prefix.length).coerceIn(0, secret.length)
                    }
                }
            }
        )
    }
}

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
        topBar = {
            DetailTopBar(title = "", onBack = onBack)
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
                Text(
                    text = stringResource(R.string.provider_headline_ai),
                    style = UniconText.display42,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScallopedEmblem(
                            icon = Icons.Rounded.AutoAwesome,
                            size = 64.dp,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = active?.let { providerKindName(it.kind) }
                                ?: stringResource(R.string.provider_default_chatgpt),
                            style = UniconText.title28,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (active?.isConnected == true) {
                                stringResource(R.string.provider_status_connected_active)
                            } else {
                                stringResource(R.string.provider_status_setup_needed)
                            },
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_image_model_title),
                        subtitle = stringResource(R.string.provider_row_image_model_subtitle),
                        leadingIcon = Icons.Rounded.PhotoCamera,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = { ProviderChevron() },
                        onClick = onManageProvider
                    )
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_change_provider_title),
                        subtitle = stringResource(R.string.provider_row_change_provider_subtitle),
                        leadingIcon = Icons.Rounded.Sync,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = { ProviderChevron() },
                        onClick = onChooseApiProvider
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProviderPreferenceChip(
                        text = stringResource(R.string.provider_pref_auto_describe),
                        checked = state.settings.autoDescribeEnabled,
                        onCheckedChange = onToggleAutoDescribe
                    )
                    ProviderPreferenceChip(
                        text = stringResource(R.string.provider_pref_wallpaper_colors),
                        checked = state.settings.wallpaperColorsEnabled,
                        onCheckedChange = onToggleWallpaperColors
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.provider_action_continue_chatgpt),
                    onClick = onConnectAccount,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward
                )
                SecondaryTextAction(
                    text = stringResource(R.string.provider_action_manage_connection),
                    onClick = onManageProvider
                )
            }
        }
    }
}

@Composable
private fun ProviderPreferenceChip(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val containerColor = if (checked) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val contentColor = if (checked) {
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
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = if (checked) contentColor else Color.Transparent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = uniconStyle(
                size = 14f,
                weight = FontWeight.Medium,
                lineHeightPercent = 1.2f,
                display = false
            ),
            color = contentColor
        )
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
        AiProviderKind.CHATGPT,
        AiProviderKind.OPENAI,
        AiProviderKind.GEMINI,
        AiProviderKind.ANTHROPIC,
        AiProviderKind.CUSTOM
    )
    var selected by remember { mutableStateOf(AiProviderKind.OPENAI) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.provider_choose_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.provider_choose_headline),
                    style = UniconText.display38,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.provider_choose_subtitle),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GroupedSettings {
                    options.forEach { kind ->
                        val isSelected = kind == selected
                        GroupedSettingRow(
                            title = providerKindName(kind),
                            subtitle = providerOptionSubtitle(kind),
                            leadingIcon = if (kind == AiProviderKind.CUSTOM) {
                                null
                            } else {
                                providerOptionIcon(kind)
                            },
                            leadingTint = MaterialTheme.colorScheme.primary,
                            leadingContent = if (kind == AiProviderKind.CUSTOM) {
                                {
                                    Box(
                                        modifier = Modifier.size(48.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                            onClick = { selected = kind },
                            trailing = {
                                if (isSelected) {
                                    SelectionControl(selected = true)
                                } else {
                                    ProviderChevron()
                                }
                            }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.provider_action_continue),
                    onClick = { onSelectProvider(selected) },
                    icon = Icons.AutoMirrored.Rounded.ArrowForward
                )
                SecondaryTextAction(
                    text = stringResource(R.string.provider_action_cancel),
                    onClick = onBack
                )
            }
        }
    }
}

@Composable
private fun providerOptionSubtitle(kind: AiProviderKind): String =
    if (kind == AiProviderKind.CHATGPT) {
        stringResource(R.string.provider_chatgpt_subtitle)
    } else {
        providerKindSubtitle(kind)
    }

private fun providerOptionIcon(kind: AiProviderKind): ImageVector = when (kind) {
    AiProviderKind.CHATGPT -> Icons.AutoMirrored.Rounded.Chat
    AiProviderKind.OPENAI -> Icons.Rounded.AutoAwesome
    AiProviderKind.GEMINI -> Icons.Rounded.Category
    AiProviderKind.ANTHROPIC -> Icons.Rounded.Edit
    AiProviderKind.CUSTOM -> Icons.Rounded.Settings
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
    val connectionTestSubtitle = when {
        state.setupTesting -> stringResource(R.string.provider_row_connection_test_testing)
        !state.setupError.isNullOrBlank() -> stringResource(R.string.provider_row_connection_test_failed)
        else -> stringResource(R.string.provider_row_connection_test_ready)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.provider_setup_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.provider_setup_headline, providerKindName(kind)),
                    style = UniconText.display38,
                    color = MaterialTheme.colorScheme.onSurface
                )

                UniconField(
                    label = stringResource(R.string.provider_field_api_key),
                    value = state.setupSecretInput,
                    onValueChange = {
                        onFieldChange(
                            it,
                            state.setupBaseUrlInput,
                            state.setupTextModelInput,
                            state.setupImageModelInput
                        )
                    },
                    placeholder = stringResource(R.string.provider_field_api_key_placeholder),
                    placeholderColor = MaterialTheme.colorScheme.onSurface,
                    visualTransformation = ApiKeyVisualTransformation()
                )

                if (kind == AiProviderKind.CUSTOM) {
                    UniconField(
                        label = stringResource(R.string.provider_field_endpoint),
                        value = state.setupBaseUrlInput,
                        onValueChange = {
                            onFieldChange(
                                state.setupSecretInput,
                                it,
                                state.setupTextModelInput,
                                state.setupImageModelInput
                            )
                        },
                        placeholder = stringResource(R.string.provider_field_endpoint_placeholder)
                    )
                }

                if (kind.supportsImageGeneration) {
                    UniconField(
                        label = stringResource(R.string.provider_field_image_model),
                        value = state.setupImageModelInput,
                        onValueChange = {
                            onFieldChange(
                                state.setupSecretInput,
                                state.setupBaseUrlInput,
                                state.setupTextModelInput,
                                it
                            )
                        },
                        placeholder = stringResource(R.string.provider_field_image_model_placeholder),
                        placeholderColor = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    UniconField(
                        label = stringResource(R.string.provider_field_text_model),
                        value = state.setupTextModelInput,
                        onValueChange = {
                            onFieldChange(
                                state.setupSecretInput,
                                state.setupBaseUrlInput,
                                it,
                                state.setupImageModelInput
                            )
                        },
                        placeholder = stringResource(R.string.provider_field_text_model_placeholder)
                    )
                }

                Text(
                    text = stringResource(R.string.provider_setup_body),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!kind.supportsImageGeneration) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.provider_setup_anthropic_note),
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_connection_test_title),
                        subtitle = connectionTestSubtitle,
                        leadingIcon = Icons.Rounded.Sync,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = { if (!state.setupTesting) ProviderChevron() },
                        onClick = if (state.setupTesting) null else onTestConnection
                    )
                }

                if (!state.setupError.isNullOrBlank()) {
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
                                style = UniconText.body15,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = if (state.setupTesting) {
                        stringResource(R.string.provider_action_testing_connection)
                    } else {
                        stringResource(R.string.provider_action_test_connection)
                    },
                    onClick = onTestConnection,
                    enabled = !state.setupTesting,
                    icon = Icons.Rounded.Check
                )
                SecondaryTextAction(
                    text = stringResource(R.string.provider_action_cancel),
                    onClick = onCancel
                )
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
    val kind = state.selectedSetupKind
    val verifiedBody = state.verifiedMessage
        .takeIf { it.isNotBlank() }
        ?: stringResource(R.string.provider_verified_default_body)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.provider_verified_title),
                onBack = onChangeProvider
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScallopedEmblem(
                    icon = Icons.Rounded.Check,
                    size = 100.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.provider_verified_headline, providerKindName(kind)),
                    style = UniconText.display38,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = verifiedBody,
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_image_generation_title),
                        subtitle = if (state.verifiedSupportsImages) {
                            stringResource(R.string.provider_state_available)
                        } else {
                            stringResource(R.string.provider_state_unavailable_text_only)
                        },
                        leadingIcon = Icons.Rounded.PhotoCamera,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = {
                            if (state.verifiedSupportsImages) {
                                ProviderVerifiedCheck()
                            }
                        }
                    )
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_prompt_assistance_title),
                        subtitle = if (state.verifiedSupportsText) {
                            stringResource(R.string.provider_state_available)
                        } else {
                            stringResource(R.string.provider_state_unavailable)
                        },
                        leadingIcon = Icons.Rounded.Edit,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = {
                            if (state.verifiedSupportsText) {
                                ProviderVerifiedCheck()
                            }
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.provider_action_use_provider),
                    onClick = onContinue,
                    icon = Icons.Rounded.Check
                )
                SecondaryTextAction(
                    text = stringResource(R.string.provider_action_back_to_setup),
                    onClick = onChangeProvider
                )
            }
        }
    }
}

@Composable
private fun ProviderVerifiedCheck() {
    Icon(
        imageVector = Icons.Rounded.Check,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp)
    )
}

@Composable
private fun ProviderChevron() {
    Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp)
    )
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
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.provider_manage_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = active?.let { providerKindName(it.kind) }
                        ?: stringResource(R.string.provider_manage_no_active_headline),
                    style = UniconText.display40,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (active != null) {
                        stringResource(R.string.provider_manage_connected_account)
                    } else {
                        stringResource(R.string.provider_manage_no_active_subtitle)
                    },
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GroupedSettings {
                    if (active != null) {
                        GroupedSettingRow(
                            title = stringResource(R.string.provider_row_image_model_title),
                            subtitle = stringResource(R.string.provider_row_image_model_manage_subtitle),
                            leadingIcon = Icons.Rounded.PhotoCamera,
                            leadingTint = MaterialTheme.colorScheme.primary,
                            trailing = { ProviderChevron() },
                            onClick = { onEditSetup(active.kind) }
                        )
                    }
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_switch_provider_title),
                        subtitle = stringResource(R.string.provider_row_switch_provider_subtitle),
                        leadingIcon = Icons.Rounded.Sync,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = { ProviderChevron() },
                        onClick = onSwitchProvider
                    )
                    if (active != null) {
                        GroupedSettingRow(
                            title = stringResource(R.string.provider_row_disconnect_title),
                            subtitle = stringResource(R.string.provider_row_disconnect_subtitle),
                            leadingIcon = Icons.Rounded.CloudOff,
                            leadingTint = MaterialTheme.colorScheme.primary,
                            trailing = { ProviderChevron() },
                            onClick = { confirmDisconnect = true }
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.provider_manage_footnote),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.provider_action_done),
                    onClick = onBack,
                    icon = Icons.Rounded.Check
                )
            }
        }
    }

    if (confirmDisconnect && active != null) {
        val displayName = providerKindName(active.kind)
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = {
                Text(stringResource(R.string.provider_disconnect_confirm_title, displayName))
            },
            text = {
                Text(stringResource(R.string.provider_disconnect_confirm_body))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDisconnect = false
                        onDisconnect()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.provider_action_disconnect),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) {
                    Text(stringResource(R.string.provider_action_cancel))
                }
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
    val pausedBody = state.previewFailureReason
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.provider_paused_body)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.provider_paused_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScallopedEmblem(
                    icon = Icons.Rounded.CloudOff,
                    size = 108.dp,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.provider_paused_headline),
                    style = UniconText.display40,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = pausedBody,
                    style = UniconText.body18,
                    color = MaterialTheme.colorScheme.onSurface
                )
                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.provider_row_ai_provider_title),
                        subtitle = stringResource(R.string.provider_row_ai_provider_subtitle),
                        leadingIcon = Icons.Rounded.Settings,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        trailing = { ProviderChevron() },
                        onClick = onReconnect
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.provider_action_try_preview_again),
                    onClick = onReconnect,
                    icon = Icons.Rounded.Refresh
                )
                SecondaryTextAction(
                    text = stringResource(R.string.provider_action_return_to_draft),
                    onClick = onEditPrompt
                )
            }
        }
    }
}
