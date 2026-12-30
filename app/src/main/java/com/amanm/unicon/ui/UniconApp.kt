package com.amanm.unicon.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.data.model.ProviderOrigin
import com.amanm.unicon.data.model.SkillsOrigin
import com.amanm.unicon.ui.screens.AddSkillScreen
import com.amanm.unicon.ui.screens.AiConnectionScreen
import com.amanm.unicon.ui.screens.ApplyAndSaveScreen
import com.amanm.unicon.ui.screens.BackupAndOpenSourceScreen
import com.amanm.unicon.ui.screens.BatchStyleScreen
import com.amanm.unicon.ui.screens.ChooseProviderScreen
import com.amanm.unicon.ui.screens.ChooseVariationScreen
import com.amanm.unicon.ui.screens.ConnectionPausedScreen
import com.amanm.unicon.ui.screens.ConnectionVerifiedScreen
import com.amanm.unicon.ui.screens.DescribePackScreen
import com.amanm.unicon.ui.screens.EditSkillScreen
import com.amanm.unicon.ui.screens.EmptyLibraryScreen
import com.amanm.unicon.ui.screens.ExportCompleteScreen
import com.amanm.unicon.ui.screens.GeneratingPackScreen
import com.amanm.unicon.ui.screens.GenerationPausedScreen
import com.amanm.unicon.ui.screens.IconDirectionScreen
import com.amanm.unicon.ui.screens.ImportBackupScreen
import com.amanm.unicon.ui.screens.InstalledAppsScreen
import com.amanm.unicon.ui.screens.LauncherOptionsScreen
import com.amanm.unicon.ui.screens.ManageProviderScreen
import com.amanm.unicon.ui.screens.MyPacksScreen
import com.amanm.unicon.ui.screens.NewPackScreen
import com.amanm.unicon.ui.screens.OptionPickerScreen
import com.amanm.unicon.ui.screens.PackOptionsScreen
import com.amanm.unicon.ui.screens.PackSkillsScreen
import com.amanm.unicon.ui.screens.PackStudioScreen
import com.amanm.unicon.ui.screens.ProviderSetupScreen
import com.amanm.unicon.ui.screens.RedesignIconScreen
import com.amanm.unicon.ui.screens.RemoveSkillScreen
import com.amanm.unicon.ui.screens.ReviewImportScreen
import com.amanm.unicon.ui.screens.SamplePreviewScreen
import com.amanm.unicon.ui.screens.SettingsScreen
import com.amanm.unicon.ui.screens.SkillDetailsScreen
import com.amanm.unicon.ui.screens.SkillLibraryScreen
import com.amanm.unicon.ui.screens.UnsavedChangesScreen
import com.amanm.unicon.ui.screens.providerKindName
import com.amanm.unicon.ui.screens.WelcomeScreen
import com.amanm.unicon.ui.theme.UniconTheme

private data class PendingUnsaved(
    val onSave: (() -> Unit)?,
    val onDiscard: () -> Unit,
    val saveHandlesPop: Boolean
)

@Composable
fun UniconApp(
    viewModel: UniconViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingUnsaved by remember { mutableStateOf<PendingUnsaved?>(null) }

    // SAF launchers
    val skillFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importSkillFromFileUri(uri)
    }

    val backupImportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.inspectBackupArchive(uri)
    }

    val packZipExportCreator = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) viewModel.exportPackZipToUri(uri)
    }

    val fullBackupCreator = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) viewModel.exportAllPacksBackupToUri(uri)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = event.actionLabel,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.onActionId == "undo_remove_skill") {
                        viewModel.undoRemoveSkill()
                    }
                }
                is UiEvent.Navigate -> {
                    navController.navigate(event.route) {
                        if (event.popUpToRoute != null) {
                            popUpTo(event.popUpToRoute) {
                                inclusive = event.inclusive
                            }
                        }
                        launchSingleTop = true
                    }
                }
                is UiEvent.PopBack -> {
                    navController.popBackStack()
                }
            }
        }
    }

    UniconTheme(dynamicColor = state.settings.followDynamicColor) {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val rootBackground = if (backStackEntry?.destination?.route == Routes.WELCOME) {
            Color(0xFF1E0A2B)
        } else {
            MaterialTheme.colorScheme.surface
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(rootBackground)
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .imePadding()
                    )
                }
            ) { _ ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.WELCOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    // 01 Welcome
                    composable(Routes.WELCOME) {
                        val connectedProvider = state.activeProvider?.takeIf { it.isConnected }
                        WelcomeScreen(
                            onGetStarted = {
                                navController.navigate(viewModel.libraryEntryRoute())
                            },
                            onConnectAiKey = { viewModel.openAiConnection(ProviderOrigin.WELCOME) },
                            activeProviderName = if (connectedProvider != null) {
                                providerKindName(connectedProvider.kind)
                            } else {
                                null
                            }
                        )
                    }

                    // 02 My Packs
                    composable(Routes.MY_PACKS) {
                        MyPacksScreen(
                            state = state,
                            onSearchChange = viewModel::updateLibrarySearch,
                            onOpenPack = viewModel::openPack,
                            onNewPack = viewModel::startNewPackFlow,
                            onOpenAiKey = { viewModel.openAiConnection(ProviderOrigin.LIBRARY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onImportBackup = {
                                backupImportPicker.launch(arrayOf("application/zip", "application/octet-stream"))
                            }
                        )
                    }

                    // 23 Empty Library
                    composable(Routes.EMPTY_LIBRARY) {
                        EmptyLibraryScreen(
                            state = state,
                            onCreateFirstPack = viewModel::startNewPackFlow,
                            onImportBackup = {
                                backupImportPicker.launch(arrayOf("application/zip", "application/octet-stream"))
                            },
                            onConnectAi = { viewModel.openAiConnection(ProviderOrigin.LIBRARY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 03 AI Connection
                    composable(Routes.AI_CONNECTION) {
                        AiConnectionScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onConnectAccount = { viewModel.beginProviderSetup(AiProviderKind.CHATGPT) },
                            onChooseApiProvider = { navController.navigate(Routes.CHOOSE_PROVIDER) },
                            onManageProvider = { navController.navigate(Routes.MANAGE_PROVIDER) },
                            onToggleAutoDescribe = viewModel::toggleAutoDescribePreference,
                            onToggleWallpaperColors = viewModel::toggleWallpaperColorsPreference
                        )
                    }

                    // 33 Choose Provider
                    composable(Routes.CHOOSE_PROVIDER) {
                        ChooseProviderScreen(
                            onBack = { navController.popBackStack() },
                            onSelectProvider = viewModel::beginProviderSetup
                        )
                    }

                    // 34 Provider Setup
                    composable(Routes.PROVIDER_SETUP) {
                        ProviderSetupScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onFieldChange = viewModel::updateSetupFields,
                            onTestConnection = viewModel::testProviderConnection,
                            onCancel = { navController.popBackStack() }
                        )
                    }

                    // 35 Connection Verified
                    composable(Routes.CONNECTION_VERIFIED) {
                        ConnectionVerifiedScreen(
                            state = state,
                            onContinue = viewModel::commitVerifiedProvider,
                            onChangeProvider = {
                                navController.popBackStack(Routes.CHOOSE_PROVIDER, inclusive = false)
                            }
                        )
                    }

                    // 36 Manage Provider
                    composable(Routes.MANAGE_PROVIDER) {
                        ManageProviderScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSwitchProvider = { navController.navigate(Routes.CHOOSE_PROVIDER) },
                            onEditSetup = viewModel::beginProviderSetup,
                            onDisconnect = viewModel::disconnectActiveProvider
                        )
                    }

                    // 24 Connection Paused
                    composable(Routes.CONNECTION_PAUSED) {
                        ConnectionPausedScreen(
                            state = state,
                            onReconnect = { viewModel.openAiConnection(ProviderOrigin.CONNECTION_PAUSED) },
                            onEditPrompt = { navController.navigate(Routes.ICON_DIRECTION) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // 13 New Pack
                    composable(Routes.NEW_PACK) {
                        NewPackScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSelectStyle = viewModel::selectStarterStyle,
                            onBuildMyPrompt = { navController.navigate(Routes.ICON_DIRECTION) },
                            onWriteMyOwn = { navController.navigate(Routes.DESCRIBE_PACK) }
                        )
                    }

                    // 14 Icon Direction
                    composable(Routes.ICON_DIRECTION) {
                        IconDirectionScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onTapSlot = viewModel::openSlotPicker,
                            onInspireMe = viewModel::inspireMeLocally,
                            onOpenPackSkills = { viewModel.openPackSkills(SkillsOrigin.GUIDED) },
                            onWriteOwn = { navController.navigate(Routes.DESCRIBE_PACK) },
                            onPreviewSixIcons = { viewModel.requestSamplePreview(ProviderOrigin.GUIDED) },
                            onRestoreDraft = viewModel::restoreDraft,
                            onUnsavedChanges = { save, discard ->
                                pendingUnsaved = PendingUnsaved(
                                    onSave = save,
                                    onDiscard = discard,
                                    saveHandlesPop = false
                                )
                                navController.navigate(Routes.UNSAVED_CHANGES)
                            }
                        )
                    }

                    // 15 Option Picker
                    composable(Routes.PROMPT_OPTIONS) {
                        OptionPickerScreen(
                            state = state,
                            onCancel = { navController.popBackStack() },
                            onCommitFinish = { finish -> viewModel.commitSlotChoice(finish = finish) },
                            onCommitPalette = { palette, custom ->
                                viewModel.commitSlotChoice(palette = palette, customPaletteText = custom)
                            },
                            onCommitShape = { shape -> viewModel.commitSlotChoice(shapeOption = shape) }
                        )
                    }

                    // 16 Sample Preview
                    composable(Routes.SAMPLE_PREVIEW) {
                        SamplePreviewScreen(
                            state = state,
                            onBack = {
                                viewModel.cancelPreviewGeneration()
                                navController.popBackStack()
                            },
                            onEditPrompt = { navController.popBackStack() },
                            onOpenPackSkills = { viewModel.openPackSkills(SkillsOrigin.GUIDED) },
                            onTryAnotherPreview = viewModel::runSamplePreviewGeneration,
                            onChooseApps = { viewModel.openInstalledAppsPicker(forPackId = null) }
                        )
                    }

                    // 04 Describe Pack
                    composable(Routes.DESCRIBE_PACK) {
                        DescribePackScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onNameChange = viewModel::updateDraftName,
                            onPromptChange = viewModel::updateDraftPrompt,
                            onShapeChange = viewModel::updateDraftShape,
                            onToggleWallpaperColors = viewModel::toggleDraftAutoColoring,
                            onPaletteDescChange = viewModel::updateDraftPaletteDescription,
                            onAutoDescribe = viewModel::autoDescribeDraftPrompt,
                            onApplyPreset = viewModel::applyPresetToDraft,
                            onOpenGuidedPrompt = { navController.navigate(Routes.ICON_DIRECTION) },
                            onOpenPackSkills = { viewModel.openPackSkills(SkillsOrigin.DESCRIBE) },
                            onPreviewOrChooseApps = { viewModel.requestSamplePreview(ProviderOrigin.DESCRIBE) },
                            onUnsavedChanges = { save, discard ->
                                pendingUnsaved = PendingUnsaved(
                                    onSave = save,
                                    onDiscard = discard,
                                    saveHandlesPop = false
                                )
                                navController.navigate(Routes.UNSAVED_CHANGES)
                            }
                        )
                    }

                    // 09 Installed Apps
                    composable(Routes.INSTALLED_APPS) {
                        InstalledAppsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSearchChange = viewModel::updateAppsSearch,
                            onToggleApp = viewModel::toggleAppSelection,
                            onGenerateSelected = viewModel::startPackGenerationFromSelection
                        )
                    }

                    // 05 Generating Pack
                    composable(Routes.GENERATING) {
                        GeneratingPackScreen(
                            state = state,
                            onConfirmStopAndKeep = viewModel::stopGenerationAndKeepReady
                        )
                    }

                    // 25 Generation Paused
                    composable(Routes.GENERATION_PAUSED) {
                        GenerationPausedScreen(
                            state = state,
                            onRetryMissing = viewModel::retryFailedGenerationIcons,
                            onOpenReadyIcons = {
                                navController.navigate(Routes.PACK_STUDIO) {
                                    popUpTo(Routes.MY_PACKS) { inclusive = false }
                                }
                            }
                        )
                    }

                    // 06 Pack Studio
                    composable(Routes.PACK_STUDIO) {
                        PackStudioScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onOpenOptions = { navController.navigate(Routes.PACK_OPTIONS) },
                            onApplyPack = {
                                viewModel.refreshLaunchers()
                                navController.navigate(Routes.APPLY_SAVE)
                            },
                            onOpenBatchStyle = { navController.navigate(Routes.BATCH_STYLE) },
                            onOpenAddApps = {
                                viewModel.openInstalledAppsPicker(forPackId = state.currentPackId)
                            },
                            onRetryMissing = viewModel::retryFailedGenerationIcons,
                            onOpenIcon = viewModel::openRedesignIcon
                        )
                    }

                    // 07 Redesign Icon
                    composable(Routes.REDESIGN_ICON) {
                        RedesignIconScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onPromptChange = viewModel::updateRedesignPrompt,
                            onAutoDescribe = viewModel::autoDescribeRedesign,
                            onGenerateVariants = { viewModel.generateIconVariants(navigateToChooser = true) },
                            onCommitIcon = viewModel::commitRedesignIcon
                        )
                    }

                    // 26 Choose Variation
                    composable(Routes.CHOOSE_VARIATION) {
                        ChooseVariationScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSelectIndex = viewModel::selectRedesignVariant,
                            onGenerateMore = { viewModel.generateIconVariants(navigateToChooser = false) },
                            onApplySelected = viewModel::commitRedesignIcon
                        )
                    }

                    // 08 Batch Style & Contrast
                    composable(Routes.BATCH_STYLE) {
                        BatchStyleScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onApplyToAll = viewModel::applyBatchStyle
                        )
                    }

                    // 32 Pack Options
                    composable(Routes.PACK_OPTIONS) {
                        PackOptionsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onRename = viewModel::renameCurrentPack,
                            onDuplicate = viewModel::duplicateCurrentPack,
                            onExport = {
                                viewModel.refreshLaunchers()
                                navController.navigate(Routes.APPLY_SAVE)
                            },
                            onDelete = viewModel::deleteCurrentPack
                        )
                    }

                    // 10 Apply & Save
                    composable(Routes.APPLY_SAVE) {
                        ApplyAndSaveScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onApplyLauncher = viewModel::applyPackToLauncher,
                            onOpenLauncherOptions = { navController.navigate(Routes.LAUNCHER_OPTIONS) },
                            onSaveZipImages = {
                                val fileName = "${state.currentPack?.name ?: "unicon-pack"}.zip"
                                packZipExportCreator.launch(fileName)
                            }
                        )
                    }

                    // 30 Launcher Options
                    composable(Routes.LAUNCHER_OPTIONS) {
                        LauncherOptionsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onPinShortcut = viewModel::pinSingleAppShortcut
                        )
                    }

                    // 27 Export Complete
                    composable(Routes.EXPORT_COMPLETE) {
                        ExportCompleteScreen(
                            state = state,
                            onShare = viewModel::shareExportedFile,
                            onDone = {
                                navController.popBackStack(Routes.PACK_STUDIO, inclusive = false)
                            }
                        )
                    }

                    // 11 Settings
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onOpenAiConnection = { viewModel.openAiConnection(ProviderOrigin.SETTINGS) },
                            onOpenSkills = { viewModel.openSkillLibrary(SkillsOrigin.SETTINGS) },
                            onToggleDynamicColor = viewModel::toggleDynamicColor,
                            onCycleOutputSize = viewModel::cycleOutputSize,
                            onToggleAutoWatch = viewModel::toggleAutoWatchInstalls,
                            onClearCache = viewModel::clearTransientCache,
                            onOpenBackupOpenSource = { navController.navigate(Routes.BACKUP_OPEN_SOURCE) }
                        )
                    }

                    // 12 Backup & Open Source
                    composable(Routes.BACKUP_OPEN_SOURCE) {
                        BackupAndOpenSourceScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onExportAllPacks = {
                                fullBackupCreator.launch("Unicon-backup.zip")
                            },
                            onImportBackupFile = {
                                backupImportPicker.launch(arrayOf("application/zip", "application/octet-stream"))
                            }
                        )
                    }

                    // 28 Import Backup
                    composable(Routes.IMPORT_BACKUP) {
                        ImportBackupScreen(
                            state = state,
                            onCancel = { navController.popBackStack() },
                            onSelectStrategy = viewModel::setBackupConflictStrategy,
                            onCommitImport = viewModel::commitBackupImport
                        )
                    }

                    // 17 Skill Library
                    composable(Routes.SKILL_LIBRARY) {
                        SkillLibraryScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onAddSkill = { navController.navigate(Routes.ADD_SKILL) },
                            onOpenSkill = viewModel::openSkillDetails,
                            onToggleDefault = viewModel::toggleSkillDefault
                        )
                    }

                    // 18 Add Skill
                    composable(Routes.ADD_SKILL) {
                        AddSkillScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onWriteOwn = { viewModel.openEditSkill(null) },
                            onPickMarkdownFile = {
                                skillFilePicker.launch(arrayOf("text/markdown", "text/plain", "*/*"))
                            },
                            onUrlChange = viewModel::updateSkillImportUrl,
                            onReviewLink = viewModel::reviewSkillFromUrl
                        )
                    }

                    // 19 Skill Details
                    composable(Routes.SKILL_DETAILS) {
                        SkillDetailsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onEdit = { id -> viewModel.openEditSkill(id) },
                            onRemove = { navController.navigate(Routes.REMOVE_SKILL) }
                        )
                    }

                    // 20 Edit / Create Skill
                    composable(Routes.EDIT_SKILL) {
                        EditSkillScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSave = viewModel::saveSkill,
                            onUnsavedChanges = { save, discard ->
                                pendingUnsaved = PendingUnsaved(
                                    onSave = save,
                                    onDiscard = discard,
                                    saveHandlesPop = true
                                )
                                navController.navigate(Routes.UNSAVED_CHANGES)
                            }
                        )
                    }

                    // 21 Review Import
                    composable(Routes.REVIEW_IMPORT) {
                        ReviewImportScreen(
                            state = state,
                            onCancel = { navController.popBackStack() },
                            onAddToSkills = viewModel::commitPendingSkillImport
                        )
                    }

                    // 22 Remove Skill
                    composable(Routes.REMOVE_SKILL) {
                        RemoveSkillScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onConfirmRemove = viewModel::removeSkill
                        )
                    }

                    // 31 Unsaved Changes
                    composable(Routes.UNSAVED_CHANGES) {
                        val currentPending = pendingUnsaved
                        val canSave = currentPending != null && (
                            if (currentPending.saveHandlesPop) {
                                currentPending.onSave != null
                            } else {
                                true
                            }
                        )
                        UnsavedChangesScreen(
                            onKeepEditing = { navController.popBackStack() },
                            onDiscard = {
                                val action = pendingUnsaved
                                pendingUnsaved = null
                                navController.popBackStack()
                                action?.onDiscard?.invoke()
                                navController.popBackStack()
                            },
                            onSave = if (canSave) {
                                {
                                    val action = pendingUnsaved
                                    pendingUnsaved = null
                                    navController.popBackStack()
                                    val save = action?.onSave
                                    if (save != null) {
                                        save()
                                    } else if (action != null && !action.saveHandlesPop) {
                                        navController.popBackStack()
                                    }
                                }
                            } else {
                                null
                            }
                        )
                    }

                    // 29 Pack Skills
                    composable(Routes.PACK_SKILLS) {
                        PackSkillsScreen(
                            state = state,
                            onDone = { navController.popBackStack() },
                            onTogglePackSkill = viewModel::togglePackSkillSelection,
                            onManageGlobalSkills = { viewModel.openSkillLibrary(SkillsOrigin.PACK_SKILLS) }
                        )
                    }
                }
            }
        }
    }
}
