package com.amanm.unicon.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.ClusterCard
import com.amanm.unicon.ui.components.ClusteredActionRow
import com.amanm.unicon.ui.components.OutlinedPillButton
import com.amanm.unicon.ui.components.PrimaryPillButton
import com.amanm.unicon.ui.components.ScallopedEmblem
import com.amanm.unicon.ui.components.StatusPill
import com.amanm.unicon.ui.components.TonalPillButton
import com.amanm.unicon.ui.components.UniconTopBar
import com.amanm.unicon.ui.components.UnsavedChangesDialog

/**
 * Screen 17 — Skill Library (Global defaults for future packs)
 */
@Composable
fun SkillLibraryScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onAddSkill: () -> Unit,
    onOpenSkill: (String) -> Unit,
    onToggleDefault: (String, Boolean) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            UniconTopBar(
                title = "My skills",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onAddSkill, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add skill")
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Skills are saved style notes you can apply across packs. Toggling Default affects future packs only.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (state.skills.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("No skills saved yet", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Create a style note or import a Markdown skill file.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PrimaryPillButton(
                                text = "Add skill",
                                onClick = onAddSkill,
                                icon = Icons.Rounded.Add
                            )
                        }
                    }
                }
            } else {
                items(state.skills.size) { index ->
                    val skill = state.skills[index]
                    ClusterCard(
                        index = index,
                        count = state.skills.size,
                        onClick = { onOpenSkill(skill.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(skill.name, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = skill.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Switch(
                                    checked = skill.isDefault,
                                    onCheckedChange = { onToggleDefault(skill.id, it) }
                                )
                                Text(
                                    text = if (skill.isDefault) "Default" else "Manual",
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
}

/**
 * Screen 18 — Add Skill (Write new, Import Markdown file, or Link URL)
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Add skill", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClusteredActionRow(
                        title = "Write a skill",
                        subtitle = "Create reusable visual style rules inside Unicon",
                        leadingIcon = Icons.Rounded.Edit,
                        index = 0,
                        count = 2,
                        onClick = onWriteOwn
                    )
                    ClusteredActionRow(
                        title = "Import a Markdown file",
                        subtitle = "Pick a .md or .txt skill file from device storage",
                        leadingIcon = Icons.Rounded.FolderOpen,
                        index = 1,
                        count = 2,
                        onClick = onPickMarkdownFile
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Link a skill URL", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Fetches plain-text Markdown on request only. You will review the full text before adding.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = state.skillImportUrlInput,
                            onValueChange = onUrlChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Markdown URL (https://...)") },
                            singleLine = true
                        )
                        if (!state.skillImportError.isNullOrBlank()) {
                            Text(
                                text = state.skillImportError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        TonalPillButton(
                            text = if (state.skillImportLoading) "Fetching..." else "Review linked skill",
                            onClick = onReviewLink,
                            enabled = !state.skillImportLoading && state.skillImportUrlInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (state.skillImportLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 19 — Skill Details
 */
@Composable
fun SkillDetailsScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onRemove: () -> Unit
) {
    val skill = state.selectedSkill
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            UniconTopBar(
                title = skill?.name ?: "Skill details",
                onBack = onBack,
                actions = {
                    if (skill != null) {
                        IconButton(onClick = { onEdit(skill.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit skill")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (skill == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp)
            ) {
                Text("Skill not found.")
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            text = if (skill.isDefault) "Default for new packs" else "Optional skill",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        StatusPill(
                            text = skill.sourceLabel,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Style instructions", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = skill.instructions,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryPillButton(
                        text = "Edit skill",
                        onClick = { onEdit(skill.id) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Edit
                    )
                    OutlinedPillButton(
                        text = "Remove skill",
                        onClick = onRemove,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.DeleteOutline
                    )
                }
            }
        }
    }
}

/**
 * Screen 20 — Edit / Create Skill (Guarded by Screen 31 Unsaved Changes)
 */
@Composable
fun EditSkillScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onSave: (name: String, description: String, instructions: String, isDefault: Boolean) -> Unit
) {
    val existing = state.skills.firstOrNull { it.id == state.editingSkillId }
    val initName = existing?.name.orEmpty()
    val initDesc = existing?.description.orEmpty()
    val initInstructions = existing?.instructions.orEmpty()
    val initDefault = existing?.isDefault ?: true

    var name by remember(existing?.id) { mutableStateOf(initName) }
    var description by remember(existing?.id) { mutableStateOf(initDesc) }
    var instructions by remember(existing?.id) { mutableStateOf(initInstructions) }
    var isDefault by remember(existing?.id) { mutableStateOf(initDefault) }
    var showUnsaved by remember { mutableStateOf(false) }

    val hasChanges = name != initName || description != initDesc || instructions != initInstructions || isDefault != initDefault
    val canSave = name.isNotBlank() && instructions.isNotBlank()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            UniconTopBar(
                title = if (existing == null) "New skill" else "Edit skill",
                onBack = { if (hasChanges) showUnsaved = true else onBack() }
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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Skill name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Short summary") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Style instructions (Markdown / plain text)") },
                    minLines = 5,
                    maxLines = 10
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Default for new packs", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = isDefault, onCheckedChange = { isDefault = it })
                    }
                }
            }

            PrimaryPillButton(
                text = "Save skill",
                onClick = { onSave(name, description, instructions, isDefault) },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth()
            )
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
            } else null
        )
    }
}

/**
 * Screen 21 — Review Import (Full text inspection; Default starts OFF)
 */
@Composable
fun ReviewImportScreen(
    state: UniconUiState,
    onCancel: () -> Unit,
    onAddToSkills: (defaultForNewPacks: Boolean) -> Unit
) {
    val pending = state.pendingSkillImport
    var defaultForNewPacks by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Review import", onBack = onCancel) }
    ) { innerPadding ->
        if (pending == null) {
            Column(modifier = Modifier.padding(innerPadding).padding(24.dp)) {
                Text("No pending skill import.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Skills are treated strictly as visual style instructions. Inspect the full text below before adding.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(pending.name, style = MaterialTheme.typography.titleLarge)
                                }
                                Text(
                                    text = "${pending.sourceLabel} · ${pending.sizeBytes} bytes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = pending.instructions,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                    Text("Use as default for future packs", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Starts off until you choose to enable it",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(checked = defaultForNewPacks, onCheckedChange = { defaultForNewPacks = it })
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedPillButton(text = "Cancel", onClick = onCancel, modifier = Modifier.weight(1f))
                    PrimaryPillButton(
                        text = "Add to skills",
                        onClick = { onAddToSkills(defaultForNewPacks) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Screen 22 — Remove Skill (Confirmation)
 */
@Composable
fun RemoveSkillScreen(
    state: UniconUiState,
    onBack: () -> Unit,
    onConfirmRemove: (String) -> Unit
) {
    val skill = state.selectedSkill
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Remove skill", onBack = onBack) }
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
                    icon = Icons.Rounded.DeleteOutline,
                    size = 76.dp,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Remove \"${skill?.name ?: "skill"}\"?",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Past generated packs keep their saved icons and snapshots. Only your saved skill library changes.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (skill != null) {
                    PrimaryPillButton(
                        text = "Remove skill",
                        onClick = { onConfirmRemove(skill.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedPillButton(
                    text = "Keep skill",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Screen 29 — Pack Skills (Per-pack overrides without mutating global defaults)
 */
@Composable
fun PackSkillsScreen(
    state: UniconUiState,
    onDone: () -> Unit,
    onTogglePackSkill: (String) -> Unit,
    onManageGlobalSkills: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { UniconTopBar(title = "Skills for this pack", onBack = onDone) }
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
                item {
                    Text(
                        text = "Changes here apply to this pack only. Global defaults remain unchanged.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(state.skills.size) { index ->
                    val skill = state.skills[index]
                    val checked = skill.id in state.draft.selectedSkillIds
                    ClusterCard(
                        index = index,
                        count = state.skills.size,
                        onClick = { onTogglePackSkill(skill.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onTogglePackSkill(skill.id) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(skill.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    skill.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (skill.isDefault) {
                                StatusPill(
                                    text = "Default",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedPillButton(
                    text = "Manage global skills",
                    onClick = onManageGlobalSkills,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Tune
                )
                PrimaryPillButton(
                    text = "Done",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
