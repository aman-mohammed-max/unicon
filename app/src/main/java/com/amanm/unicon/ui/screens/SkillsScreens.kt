package com.amanm.unicon.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amanm.unicon.R
import com.amanm.unicon.data.model.Skill
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.DetailTopBar
import com.amanm.unicon.ui.components.GroupedSettingRow
import com.amanm.unicon.ui.components.GroupedSettings
import com.amanm.unicon.ui.components.PrimaryActionButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.SecondaryTextAction
import com.amanm.unicon.ui.components.SelectionControl
import com.amanm.unicon.ui.components.UniconField
import com.amanm.unicon.ui.components.UniconSwitch
import com.amanm.unicon.ui.components.UnsavedChangesDialog
import com.amanm.unicon.ui.theme.ScallopedShape
import com.amanm.unicon.ui.theme.UniconText

/**
 * Screen 17 — Skill Library (global defaults for future packs)
 */
@Composable
fun SkillLibraryScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onAddSkill: () -> Unit,
    onOpenSkill: (String) -> Unit,
    onToggleDefault: (String, Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val defaultCount = state.skills.count { it.isDefault }
    val toggleDefaultLabel = stringResource(R.string.skills_cd_toggle_default)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_library),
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
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SampleGlyphTile(
                                size = 72.dp,
                                shape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                icon = Icons.Rounded.GridView,
                                iconSize = 34.dp
                            )
                            SampleGlyphTile(
                                size = 58.dp,
                                shape = CircleShape,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                icon = Icons.Rounded.Visibility,
                                iconSize = 27.dp
                            )
                        }
                        Text(
                            text = stringResource(R.string.skills_hero_title),
                            style = UniconText.display46,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = pluralStringResource(
                                R.plurals.skills_defaults_count,
                                defaultCount,
                                defaultCount
                            ),
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.skills.isNotEmpty()) {
                    GroupedSettings {
                        state.skills.forEach { skill ->
                            GroupedSettingRow(
                                title = skill.name,
                                subtitle = skillRowSubtitle(skill),
                                leadingIcon = iconForSkill(skill),
                                leadingTint = scheme.primary,
                                onClick = { onOpenSkill(skill.id) },
                                trailing = {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = scheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                modifier = Modifier.semantics {
                                    customActions = listOf(
                                        CustomAccessibilityAction(toggleDefaultLabel) {
                                            onToggleDefault(skill.id, !skill.isDefault)
                                            true
                                        }
                                    )
                                }
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.skills_empty_library),
                        style = UniconText.body15,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = stringResource(R.string.skills_library_note),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.skills_action_add),
                    onClick = onAddSkill,
                    icon = Icons.Rounded.Add
                )
            }
        }
    }
}

/**
 * Screen 18 — Add a skill (write, pick a Markdown file, or paste a URL)
 */
@Composable
fun AddSkillScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onWriteOwn: () -> Unit,
    onPickMarkdownFile: () -> Unit,
    onUrlChange: (String) -> Unit,
    onReviewLink: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_add),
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
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.skills_add_headline),
                    style = UniconText.display40,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.skills_add_subtitle),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.skills_add_write_title),
                        subtitle = stringResource(R.string.skills_add_write_subtitle),
                        leadingIcon = Icons.Rounded.Edit,
                        leadingTint = scheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onWriteOwn
                    )
                    GroupedSettingRow(
                        title = stringResource(R.string.skills_add_file_title),
                        subtitle = stringResource(R.string.skills_add_file_subtitle),
                        leadingIcon = Icons.Rounded.UploadFile,
                        leadingTint = scheme.primary,
                        trailing = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onPickMarkdownFile
                    )
                }

                UniconField(
                    label = stringResource(R.string.skills_add_link_label),
                    value = state.skillImportUrlInput,
                    onValueChange = onUrlChange,
                    placeholder = stringResource(R.string.skills_add_link_placeholder),
                    placeholderColor = scheme.onSurface,
                    singleLine = true,
                    minHeight = 77.dp,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    supportingText = state.skillImportError
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = if (state.skillImportLoading) {
                        stringResource(R.string.skills_add_fetching)
                    } else {
                        stringResource(R.string.skills_add_review_link)
                    },
                    onClick = onReviewLink,
                    enabled = !state.skillImportLoading && state.skillImportUrlInput.isNotBlank(),
                    icon = Icons.AutoMirrored.Rounded.ArrowForward
                )
                SecondaryTextAction(
                    text = stringResource(R.string.skills_action_cancel),
                    onClick = onBack
                )
            }
        }
    }
}

/**
 * Screen 19 — Skill details
 */
@Composable
fun SkillDetailsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onRemove: () -> Unit,
    onToggleDefault: ((String, Boolean) -> Unit)? = null
) {
    val skill = state.selectedSkill

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_details),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (skill == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.skills_not_found),
                    style = UniconText.body16,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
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
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScallopedEmblem(
                        icon = Icons.Rounded.Palette,
                        size = 86.dp,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        iconScale = 40f / 86f
                    )
                    Text(
                        text = skill.name,
                        style = UniconText.display36,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = skill.sourceLabel,
                        style = UniconText.body15,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = skill.instructions,
                        style = UniconText.body19,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    GroupedSettings {
                        GroupedSettingRow(
                            title = stringResource(R.string.skills_default_row_title),
                            subtitle = stringResource(
                                if (skill.isDefault) R.string.skills_state_on else R.string.skills_state_off
                            ),
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            leadingTint = MaterialTheme.colorScheme.primary,
                            onClick = if (onToggleDefault != null) {
                                { onToggleDefault(skill.id, !skill.isDefault) }
                            } else {
                                null
                            },
                            trailing = {
                                UniconSwitch(
                                    checked = skill.isDefault,
                                    onCheckedChange = { checked ->
                                        onToggleDefault?.invoke(skill.id, checked)
                                    }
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
                        text = stringResource(R.string.skills_action_edit),
                        onClick = { onEdit(skill.id) },
                        icon = Icons.Rounded.Edit
                    )
                    SecondaryTextAction(
                        text = stringResource(R.string.skills_action_remove),
                        onClick = onRemove
                    )
                }
            }
        }
    }
}

/**
 * Screen 20 — Edit / create skill (guarded by the unsaved-changes flow)
 */
@Composable
fun EditSkillScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onSave: (name: String, description: String, instructions: String, isDefault: Boolean) -> Unit,
    onUnsavedChanges: ((save: (() -> Unit)?, discard: () -> Unit) -> Unit)? = null
) {
    val existing = state.skills.firstOrNull { it.id == state.editingSkillId }
    val initName = existing?.name.orEmpty()
    val initDescription = existing?.description.orEmpty()
    val initInstructions = existing?.instructions.orEmpty()
    val initDefault = existing?.isDefault ?: true

    var name by rememberSaveable(existing?.id) { mutableStateOf(initName) }
    var description by rememberSaveable(existing?.id) { mutableStateOf(initDescription) }
    var instructions by rememberSaveable(existing?.id) { mutableStateOf(initInstructions) }
    var isDefault by rememberSaveable(existing?.id) { mutableStateOf(initDefault) }
    var showUnsaved by remember { mutableStateOf(false) }

    val hasChanges = name != initName ||
        description != initDescription ||
        instructions != initInstructions ||
        isDefault != initDefault
    val canSave = name.isNotBlank() && instructions.isNotBlank()

    val requestBack = {
        when {
            !hasChanges -> onBack()
            onUnsavedChanges != null -> onUnsavedChanges(
                if (canSave) {
                    { onSave(name, description, instructions, isDefault) }
                } else {
                    null
                }
            ) {}
            else -> showUnsaved = true
        }
    }

    BackHandler(enabled = hasChanges && !showUnsaved) {
        if (onUnsavedChanges != null) {
            requestBack()
        } else {
            showUnsaved = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_edit),
                onBack = requestBack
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
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UniconField(
                    label = stringResource(R.string.skills_field_name),
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    minHeight = 77.dp
                )
                UniconField(
                    label = stringResource(R.string.skills_field_description),
                    value = description,
                    onValueChange = { description = it },
                    singleLine = true,
                    minHeight = 77.dp
                )
                UniconField(
                    label = stringResource(R.string.skills_field_instructions),
                    value = instructions,
                    onValueChange = { instructions = it },
                    singleLine = false,
                    minHeight = 121.dp
                )

                GroupedSettings {
                    GroupedSettingRow(
                        title = stringResource(R.string.skills_default_row_title),
                        subtitle = stringResource(
                            if (isDefault) R.string.skills_state_on else R.string.skills_state_off
                        ),
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        onClick = { isDefault = !isDefault },
                        trailing = {
                            UniconSwitch(
                                checked = isDefault,
                                onCheckedChange = { isDefault = it }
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
                    text = stringResource(R.string.skills_action_save),
                    onClick = { onSave(name, description, instructions, isDefault) },
                    enabled = canSave,
                    icon = Icons.Rounded.Check
                )
                SecondaryTextAction(
                    text = stringResource(R.string.skills_action_cancel),
                    onClick = requestBack
                )
            }
        }
    }

    if (showUnsaved) {
        UnsavedChangesDialog(
            onKeepEditing = { showUnsaved = false },
            onDiscard = {
                showUnsaved = false
                onBack()
            },
            onSave = if (canSave) {
                {
                    showUnsaved = false
                    onSave(name, description, instructions, isDefault)
                }
            } else {
                null
            }
        )
    }
}

/**
 * Screen 21 — Review import (default starts off)
 */
@Composable
fun ReviewImportScreen(
    state: UniconUiState,
    onCancel: () -> Unit,
    onAddToSkills: (defaultForNewPacks: Boolean) -> Unit
) {
    val pending = state.pendingSkillImport
    var defaultForNewPacks by remember { mutableStateOf(false) }
    val importPrefix = stringResource(R.string.skills_source_prefix)
    val pendingSource = pending?.sourceLabel.orEmpty().let { label ->
        label.removePrefix("$importPrefix ").ifBlank { label }
    }
    val pendingSize = when {
        pending == null -> ""
        pending.sizeBytes >= 1024 ->
            stringResource(R.string.skills_size_kb, (pending.sizeBytes + 1023) / 1024)
        else -> stringResource(R.string.skills_size_bytes, pending.sizeBytes)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_review),
                onBack = onCancel
            )
        }
    ) { innerPadding ->
        if (pending == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.skills_no_pending_import),
                    style = UniconText.body16,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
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
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScallopedEmblem(
                        icon = Icons.Rounded.Palette,
                        size = 86.dp,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        iconScale = 40f / 86f
                    )
                    Text(
                        text = pending.name,
                        style = UniconText.display36,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.skills_meta,
                            pendingSource,
                            pendingSize
                        ),
                        style = UniconText.body15,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.skills_field_instructions),
                        style = UniconText.title16,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = pending.instructions,
                        style = UniconText.body20,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    GroupedSettings {
                        GroupedSettingRow(
                            title = stringResource(R.string.skills_default_row_title),
                            subtitle = stringResource(
                                if (defaultForNewPacks) R.string.skills_state_on else R.string.skills_state_off
                            ),
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            leadingTint = MaterialTheme.colorScheme.primary,
                            onClick = { defaultForNewPacks = !defaultForNewPacks },
                            trailing = {
                                UniconSwitch(
                                    checked = defaultForNewPacks,
                                    onCheckedChange = { defaultForNewPacks = it }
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
                        text = stringResource(R.string.skills_action_add_to_my_skills),
                        onClick = { onAddToSkills(defaultForNewPacks) },
                        icon = Icons.Rounded.Add
                    )
                    SecondaryTextAction(
                        text = stringResource(R.string.skills_action_cancel),
                        onClick = onCancel
                    )
                }
            }
        }
    }
}

/**
 * Screen 22 — Remove skill confirmation
 */
@Composable
fun RemoveSkillScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onConfirmRemove: (String) -> Unit
) {
    val skill = state.selectedSkill
    val fallbackName = stringResource(R.string.skills_remove_fallback_name)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_remove),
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
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScallopedEmblem(
                    icon = Icons.Rounded.Palette,
                    size = 110.dp,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    iconScale = 52f / 110f
                )
                Text(
                    text = stringResource(
                        R.string.skills_remove_title,
                        skill?.name ?: fallbackName
                    ),
                    style = UniconText.display38,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.skills_remove_body),
                    style = UniconText.body18,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.skills_action_remove),
                    onClick = { skill?.let { onConfirmRemove(it.id) } },
                    enabled = skill != null,
                    icon = Icons.Rounded.Delete
                )
                SecondaryTextAction(
                    text = stringResource(R.string.skills_action_keep),
                    onClick = onBack
                )
            }
        }
    }
}

/**
 * Screen 29 — Pack skills (per-pack selection without mutating global defaults)
 */
@Composable
fun PackSkillsScreen(
    state: UniconUiState,
    onDone: () -> Unit,
    onTogglePackSkill: (String) -> Unit,
    onManageGlobalSkills: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val packName = state.currentPack?.name?.takeIf { it.isNotBlank() }
        ?: state.draft.name.ifBlank { stringResource(R.string.skills_pack_fallback_title) }
    val selectedCount = state.skills.count { it.id in state.draft.selectedSkillIds }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DetailTopBar(
                title = stringResource(R.string.skills_title_pack),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = packName,
                    style = UniconText.display38,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.skills_pack_subtitle),
                    style = UniconText.body15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (state.skills.isNotEmpty()) {
                    GroupedSettings {
                        state.skills.forEach { skill ->
                            val selected = skill.id in state.draft.selectedSkillIds
                            GroupedSettingRow(
                                title = skill.name,
                                subtitle = skill.description,
                                leadingIcon = iconForSkill(skill),
                                leadingTint = scheme.primary,
                                onClick = { onTogglePackSkill(skill.id) },
                                trailing = {
                                    SelectionControl(
                                        selected = selected,
                                        tint = scheme.primary,
                                        unselectedTint = scheme.outline
                                    )
                                }
                            )
                        }
                    }
                }

                GroupedSettingRow(
                    title = stringResource(R.string.skills_pack_manage_title),
                    subtitle = stringResource(R.string.skills_pack_manage_subtitle),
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
                    onClick = onManageGlobalSkills
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PrimaryActionButton(
                    text = pluralStringResource(
                        R.plurals.skills_pack_use_action,
                        selectedCount,
                        selectedCount
                    ),
                    onClick = onDone,
                    icon = Icons.Rounded.Check
                )
            }
        }
    }
}

@Composable
private fun SampleGlyphTile(
    size: Dp,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector,
    iconSize: Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun skillRowSubtitle(skill: Skill): String {
    val fallbackDescription = stringResource(R.string.skills_default_description)
    return when {
        skill.isDefault -> stringResource(
            R.string.skills_row_default,
            skill.description.ifBlank { fallbackDescription }
        )
        skill.sourceLabel.startsWith(stringResource(R.string.skills_source_prefix), ignoreCase = true) ->
            stringResource(R.string.skills_row_imported_off)
        skill.isBuiltIn -> stringResource(R.string.skills_row_builtin_off)
        else -> stringResource(R.string.skills_row_custom_off)
    }
}

private fun iconForSkill(skill: Skill): ImageVector = when {
    skill.id.contains("consistent", ignoreCase = true) ||
        skill.name.contains("family", ignoreCase = true) -> Icons.Rounded.GridView
    skill.id.contains("readable", ignoreCase = true) ||
        skill.name.contains("readable", ignoreCase = true) ||
        skill.name.contains("small", ignoreCase = true) -> Icons.Rounded.Visibility
    else -> Icons.Rounded.Palette
}
