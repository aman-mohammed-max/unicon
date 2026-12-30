package com.amanm.unicon.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.amanm.unicon.R
import com.amanm.unicon.data.ai.AiProviderClient
import com.amanm.unicon.data.crypto.AndroidKeystoreCredentialStore
import com.amanm.unicon.data.local.IconRenderer
import com.amanm.unicon.data.local.ParsedSkillImport
import com.amanm.unicon.data.local.SkillMarkdownParser
import com.amanm.unicon.data.local.UniconStorage
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.data.model.AppSettings
import com.amanm.unicon.data.model.BackupConflictStrategy
import com.amanm.unicon.data.model.BackupInspection
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.GenerationProgressState
import com.amanm.unicon.data.model.GenerationRecord
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.InstalledAppInfo
import com.amanm.unicon.data.model.LauncherOptionInfo
import com.amanm.unicon.data.model.PromptDraft
import com.amanm.unicon.data.model.PromptFinish
import com.amanm.unicon.data.model.PromptPalette
import com.amanm.unicon.data.model.PromptShapeOption
import com.amanm.unicon.data.model.PromptSlot
import com.amanm.unicon.data.model.ProviderConfig
import com.amanm.unicon.data.model.ProviderOrigin
import com.amanm.unicon.data.model.Skill
import com.amanm.unicon.data.model.SkillSnapshot
import com.amanm.unicon.data.model.SkillsOrigin
import com.amanm.unicon.data.model.StarterStyle
import com.amanm.unicon.data.platform.BackupZipManager
import com.amanm.unicon.data.platform.ExportWriteResult
import com.amanm.unicon.data.platform.InstalledAppsRepository
import com.amanm.unicon.data.platform.LauncherIntegrationManager
import com.amanm.unicon.data.platform.WallpaperPaletteExtractor
import com.amanm.unicon.ui.screens.finishNameRes
import com.amanm.unicon.ui.screens.iconShapePromptRes
import com.amanm.unicon.ui.screens.providerKindNameRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

sealed interface UiEvent {
    data class Snackbar(val message: String, val actionLabel: String? = null, val onActionId: String? = null) : UiEvent
    data class Navigate(val route: String, val popUpToRoute: String? = null, val inclusive: Boolean = false) : UiEvent
    data object PopBack : UiEvent
}

data class UniconUiState(
    val settings: AppSettings = AppSettings(),
    val providers: List<ProviderConfig> = emptyList(),
    val packs: List<IconPack> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val draft: PromptDraft = PromptDraft(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val launchers: List<LauncherOptionInfo> = emptyList(),
    val cacheBytes: Long = 0L,

    // Navigation context / explicit origins
    val providerOrigin: ProviderOrigin = ProviderOrigin.LIBRARY,
    val skillsOrigin: SkillsOrigin = SkillsOrigin.SETTINGS,
    val activeSlotBeingEdited: PromptSlot = PromptSlot.FINISH,
    val currentPackId: String? = null,
    val currentIconPackage: String? = null,
    val appsPickerModeForPackId: String? = null, // null -> creation from 16; packId -> add apps from 06

    // Provider setup (33-36)
    val selectedSetupKind: AiProviderKind = AiProviderKind.OPENAI,
    val setupSecretInput: String = "",
    val setupBaseUrlInput: String = "",
    val setupTextModelInput: String = "",
    val setupImageModelInput: String = "",
    val setupTesting: Boolean = false,
    val setupError: String? = null,
    val verifiedSupportsImages: Boolean = false,
    val verifiedSupportsText: Boolean = false,
    val verifiedMessage: String = "",

    // Sample preview (16) & Generation (05 / 25)
    val isPreviewLoading: Boolean = false,
    val previewFailureReason: String? = null,
    val generation: GenerationProgressState = GenerationProgressState(),

    // Single icon redesign (07 / 26)
    val redesignPrompt: String = "",
    val redesignAutoDescribing: Boolean = false,
    val redesignGenerating: Boolean = false,
    val redesignCandidatePaths: List<String> = emptyList(),
    val redesignSelectedIndex: Int = 0,

    // Skills UI state (17-22)
    val selectedSkillId: String? = null,
    val editingSkillId: String? = null,
    val skillImportUrlInput: String = "",
    val skillImportError: String? = null,
    val skillImportLoading: Boolean = false,
    val pendingSkillImport: ParsedSkillImport? = null,
    val lastRemovedSkill: Skill? = null,

    // Backup & Export (10 / 12 / 27 / 28)
    val pendingBackupUri: Uri? = null,
    val pendingBackupInspection: BackupInspection? = null,
    val backupConflictStrategy: BackupConflictStrategy = BackupConflictStrategy.KEEP_BOTH,
    val exportResult: ExportWriteResult? = null,
    val exportError: String? = null,
    val isBackupBusy: Boolean = false,

    // Library search
    val librarySearchQuery: String = "",
    val appsSearchQuery: String = ""
) {
    val activeProvider: ProviderConfig?
        get() = providers.firstOrNull { it.id == settings.activeProviderId }
            ?: providers.firstOrNull { it.isConnected }

    val hasImageCapableProvider: Boolean
        get() = activeProvider?.let { it.isConnected && it.supportsImages } == true

    val currentPack: IconPack?
        get() = packs.firstOrNull { it.id == currentPackId }

    val currentIcon: GeneratedIcon?
        get() = currentPack?.icons?.firstOrNull { it.packageName == currentIconPackage }

    val selectedSkill: Skill?
        get() = skills.firstOrNull { it.id == selectedSkillId }
}

class UniconViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val storage = UniconStorage(appContext)
    private val credentialStore = AndroidKeystoreCredentialStore(appContext)
    private val installedAppsRepo = InstalledAppsRepository(appContext)
    private val wallpaperExtractor = WallpaperPaletteExtractor(appContext)
    private val launcherManager = LauncherIntegrationManager(appContext)
    private val backupManager = BackupZipManager(appContext, storage)
    private val aiClient = AiProviderClient()

    private val _uiState = MutableStateFlow(UniconUiState())
    val uiState: StateFlow<UniconUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var generationJob: Job? = null
    private var previewJob: Job? = null

    private fun str(resId: Int, vararg args: Any): String = appContext.getString(resId, *args)

    init {
        loadInitialState()
    }

    private fun loadInitialState() {
        viewModelScope.launch(Dispatchers.IO) {
            val settings = storage.loadSettings()
            val skills = storage.loadSkills()
            val defaultSkillIds = skills.filter { it.isDefault }.map { it.id }
            val draft = storage.loadDraft(defaultSkillIds)
            val providers = storage.loadProviders().map { p ->
                val hasSecret = credentialStore.hasSecret(p.id)
                p.copy(isConnected = p.isConnected && hasSecret)
            }
            val packs = storage.loadPacks()
            val apps = installedAppsRepo.queryLaunchableApps()
            val palette = if (settings.wallpaperColorsEnabled) {
                wallpaperExtractor.extractPaletteHexes()
            } else {
                draft.paletteHexes
            }
            val updatedDraft = if (draft.selectedPackages.isEmpty() && apps.isNotEmpty()) {
                draft.copy(selectedPackages = apps.map { it.packageName }, paletteHexes = palette)
            } else {
                draft.copy(paletteHexes = palette)
            }
            val activeLauncher = packs.firstOrNull { !it.activeLauncher.isNullOrBlank() }?.activeLauncher
            val launchers = launcherManager.getAvailableLaunchers(activeLauncher)
            val cacheBytes = storage.calculateCacheBytes()

            _uiState.update {
                it.copy(
                    settings = settings,
                    providers = providers,
                    packs = packs,
                    skills = skills,
                    draft = updatedDraft,
                    installedApps = apps,
                    launchers = launchers,
                    cacheBytes = cacheBytes
                )
            }
        }
    }

    private fun emitEvent(event: UiEvent) {
        _events.tryEmit(event)
    }

    fun refreshInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pack = _uiState.value.currentPack
            val themed = pack?.icons?.filter { !it.isMissing }?.map { it.packageName }?.toSet().orEmpty()
            val apps = installedAppsRepo.queryLaunchableApps(themed)
            _uiState.update { it.copy(installedApps = apps) }
        }
    }

    fun refreshLaunchers() {
        viewModelScope.launch(Dispatchers.IO) {
            val active = _uiState.value.currentPack?.activeLauncher
            val launchers = launcherManager.getAvailableLaunchers(active)
            _uiState.update { it.copy(launchers = launchers) }
        }
    }

    // --- Library & Navigation ---

    fun libraryEntryRoute(): String {
        return if (_uiState.value.packs.isEmpty()) Routes.EMPTY_LIBRARY else Routes.MY_PACKS
    }

    fun updateLibrarySearch(query: String) {
        _uiState.update { it.copy(librarySearchQuery = query) }
    }

    fun openPack(packId: String) {
        val pack = _uiState.value.packs.firstOrNull { it.id == packId } ?: return
        _uiState.update { it.copy(currentPackId = pack.id) }
        emitEvent(UiEvent.Navigate(Routes.PACK_STUDIO))
    }

    fun startNewPackFlow() {
        val defaults = _uiState.value.skills.filter { it.isDefault }.map { it.id }
        val freshDraft = _uiState.value.draft.let { cur ->
            if (cur.activeJobPackId != null) cur else PromptDraft(
                name = uniquePackName(str(R.string.vm_default_pack_name)),
                selectedSkillIds = defaults,
                selectedPackages = _uiState.value.installedApps.map { it.packageName },
                paletteHexes = wallpaperExtractor.extractPaletteHexes(),
                useWallpaperColors = _uiState.value.settings.wallpaperColorsEnabled
            )
        }
        storage.saveDraft(freshDraft)
        _uiState.update { it.copy(draft = freshDraft) }
        emitEvent(UiEvent.Navigate(Routes.NEW_PACK))
    }

    // --- Guided & Describe Creation (13, 14, 15, 16, 04) ---

    fun selectStarterStyle(style: StarterStyle) {
        _uiState.update { state ->
            val nextDraft = state.draft.copy(
                starterStyle = style,
                finish = style.defaultFinish,
                prompt = style.defaultPrompt,
                updatedAtEpochMs = System.currentTimeMillis()
            )
            storage.saveDraft(nextDraft)
            state.copy(draft = nextDraft)
        }
    }

    fun openSlotPicker(slot: PromptSlot) {
        _uiState.update { it.copy(activeSlotBeingEdited = slot) }
        emitEvent(UiEvent.Navigate(Routes.PROMPT_OPTIONS))
    }

    fun commitSlotChoice(
        finish: PromptFinish? = null,
        palette: PromptPalette? = null,
        customPaletteText: String? = null,
        shapeOption: PromptShapeOption? = null
    ) {
        _uiState.update { state ->
            val cur = state.draft
            val nextFinish = finish ?: cur.finish
            val nextPalette = palette ?: cur.palette
            val nextCustom = customPaletteText ?: cur.customPaletteDescription
            val nextShape = shapeOption ?: cur.shapeOption
            val nextHexes = if (palette != null && palette != PromptPalette.CUSTOM) {
                palette.hexes
            } else {
                cur.paletteHexes
            }
            val nextDraft = cur.copy(
                finish = nextFinish,
                palette = nextPalette,
                customPaletteDescription = nextCustom,
                shapeOption = nextShape,
                iconShape = nextShape.toIconShape,
                paletteHexes = nextHexes,
                updatedAtEpochMs = System.currentTimeMillis()
            ).let { updated ->
                updated.copy(prompt = updated.buildGuidedSentence())
            }
            storage.saveDraft(nextDraft)
            state.copy(draft = nextDraft)
        }
        emitEvent(UiEvent.PopBack)
    }

    fun inspireMeLocally() {
        _uiState.update { state ->
            val finishes = PromptFinish.entries
            val palettes = listOf(PromptPalette.LAVENDER, PromptPalette.CREAM, PromptPalette.SAGE, PromptPalette.CHARCOAL)
            val shapes = PromptShapeOption.entries
            val cur = state.draft
            val nextFinish = finishes[(finishes.indexOf(cur.finish) + 1) % finishes.size]
            val nextPalette = palettes[(palettes.indexOf(cur.palette).coerceAtLeast(0) + 1) % palettes.size]
            val nextShape = shapes[(shapes.indexOf(cur.shapeOption) + 1) % shapes.size]
            val nextDraft = cur.copy(
                finish = nextFinish,
                palette = nextPalette,
                shapeOption = nextShape,
                iconShape = nextShape.toIconShape,
                paletteHexes = nextPalette.hexes,
                updatedAtEpochMs = System.currentTimeMillis()
            ).let { it.copy(prompt = it.buildGuidedSentence()) }
            storage.saveDraft(nextDraft)
            state.copy(draft = nextDraft)
        }
    }

    fun restoreDraft(snapshot: PromptDraft) {
        storage.saveDraft(snapshot)
        _uiState.update { it.copy(draft = snapshot) }
    }

    fun updateDraftName(name: String) {
        _uiState.update { state ->
            val next = state.draft.copy(name = name, updatedAtEpochMs = System.currentTimeMillis())
            storage.saveDraft(next)
            state.copy(draft = next)
        }
    }

    fun updateDraftPrompt(prompt: String) {
        _uiState.update { state ->
            val next = state.draft.copy(prompt = prompt, updatedAtEpochMs = System.currentTimeMillis())
            storage.saveDraft(next)
            state.copy(draft = next)
        }
    }

    fun updateDraftShape(shape: IconShape) {
        _uiState.update { state ->
            val next = state.draft.copy(iconShape = shape, updatedAtEpochMs = System.currentTimeMillis())
            storage.saveDraft(next)
            state.copy(draft = next)
        }
    }

    fun toggleDraftAutoColoring(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val hexes = if (enabled) wallpaperExtractor.extractPaletteHexes() else _uiState.value.draft.paletteHexes
            _uiState.update { state ->
                val next = state.draft.copy(
                    useWallpaperColors = enabled,
                    paletteHexes = hexes,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
                storage.saveDraft(next)
                state.copy(draft = next)
            }
        }
    }

    fun updateDraftPaletteDescription(desc: String) {
        _uiState.update { state ->
            val next = state.draft.copy(customPaletteDescription = desc, updatedAtEpochMs = System.currentTimeMillis())
            storage.saveDraft(next)
            state.copy(draft = next)
        }
    }

    fun applyPresetToDraft(presetName: String, presetPrompt: String, hexes: List<String>) {
        _uiState.update { state ->
            val next = state.draft.copy(
                name = presetName,
                prompt = presetPrompt,
                paletteHexes = hexes,
                updatedAtEpochMs = System.currentTimeMillis()
            )
            storage.saveDraft(next)
            state.copy(draft = next)
        }
    }

    fun autoDescribeDraftPrompt() {
        val state = _uiState.value
        val provider = state.activeProvider
        val secret = provider?.let { credentialStore.getSecret(it.id) }
        val selectedSkills = state.skills.filter { it.id in state.draft.selectedSkillIds }

        viewModelScope.launch {
            val result = aiClient.autoDescribeStyle(
                config = provider,
                secret = secret,
                packName = state.draft.name,
                currentPrompt = state.draft.prompt,
                paletteHexes = state.draft.paletteHexes,
                shape = state.draft.iconShape,
                skills = selectedSkills
            )
            result.onSuccess { expanded ->
                updateDraftPrompt(expanded)
                emitEvent(UiEvent.Snackbar(str(R.string.vm_auto_describe_updated)))
            }.onFailure {
                // Local smart expansion fallback when offline or text-assist unavailable
                val paletteHint = state.draft.customPaletteDescription.ifBlank {
                    str(R.string.vm_auto_describe_fallback_palette)
                }
                val fallback = str(
                    R.string.vm_auto_describe_fallback,
                    str(iconShapePromptRes(state.draft.iconShape)),
                    str(finishNameRes(state.draft.finish)).lowercase(),
                    paletteHint
                )
                updateDraftPrompt(fallback)
                emitEvent(UiEvent.Snackbar(str(R.string.vm_auto_describe_refined)))
            }
        }
    }

    fun requestSamplePreview(origin: ProviderOrigin = ProviderOrigin.GUIDED) {
        val state = _uiState.value
        if (!state.hasImageCapableProvider) {
            _uiState.update { it.copy(providerOrigin = origin) }
            emitEvent(UiEvent.Navigate(Routes.AI_CONNECTION))
            return
        }
        emitEvent(UiEvent.Navigate(Routes.SAMPLE_PREVIEW))
        runSamplePreviewGeneration()
    }

    fun runSamplePreviewGeneration() {
        previewJob?.cancel()
        val state = _uiState.value
        val provider = state.activeProvider
        val secret = provider?.let { credentialStore.getSecret(it.id) }

        if (provider == null || !provider.isConnected || !provider.supportsImages || secret.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isPreviewLoading = false,
                    previewFailureReason = str(R.string.vm_preview_requires_provider)
                )
            }
            emitEvent(UiEvent.Navigate(Routes.CONNECTION_PAUSED))
            return
        }

        _uiState.update { it.copy(isPreviewLoading = true, previewFailureReason = null) }
        previewJob = viewModelScope.launch {
            val sampleApps = listOf(
                "com.android.dialer" to str(R.string.vm_sample_app_phone),
                "com.android.camera2" to str(R.string.vm_sample_app_camera),
                "com.google.android.apps.messaging" to str(R.string.vm_sample_app_messages),
                "com.google.android.apps.maps" to str(R.string.vm_sample_app_maps),
                "com.google.android.apps.photos" to str(R.string.vm_sample_app_photos),
                "com.google.android.music" to str(R.string.vm_sample_app_music)
            )
            val draft = _uiState.value.draft
            val skills = _uiState.value.skills.filter { it.id in draft.selectedSkillIds }
            val seed = System.currentTimeMillis()
            val paths = mutableListOf<String>()

            for ((idx, pair) in sampleApps.withIndex()) {
                val (pkg, label) = pair
                val res = aiClient.generateAppIconBitmap(
                    config = provider,
                    secret = secret,
                    appLabel = label,
                    packageName = pkg,
                    prompt = draft.prompt.ifBlank { draft.buildGuidedSentence() },
                    style = draft.starterStyle,
                    shape = draft.iconShape,
                    paletteHexes = draft.paletteHexes,
                    skills = skills,
                    outputSizePx = _uiState.value.settings.outputSizePx,
                    glyphScale = 0.55f,
                    cornerSoftness = 1.0f
                )
                if (res.isFailure) {
                    val reason = res.exceptionOrNull()?.message ?: str(R.string.vm_provider_request_failed)
                    _uiState.update {
                        it.copy(
                            isPreviewLoading = false,
                            previewFailureReason = reason
                        )
                    }
                    emitEvent(UiEvent.Navigate(Routes.CONNECTION_PAUSED))
                    return@launch
                }
                val bmp = res.getOrThrow()
                val file = withContext(Dispatchers.IO) {
                    IconRenderer.savePng(bmp, storage.previewFile(idx, seed))
                }
                paths += file.absolutePath
            }

            _uiState.update { cur ->
                val nextDraft = cur.draft.copy(
                    samplePreviewPaths = paths,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
                storage.saveDraft(nextDraft)
                cur.copy(draft = nextDraft, isPreviewLoading = false, previewFailureReason = null)
            }
        }
    }

    fun cancelPreviewGeneration() {
        previewJob?.cancel()
        _uiState.update { it.copy(isPreviewLoading = false) }
    }

    // --- Provider Setup & Verification (03, 33, 34, 35, 36, 24) ---

    fun openAiConnection(origin: ProviderOrigin) {
        _uiState.update { it.copy(providerOrigin = origin) }
        emitEvent(UiEvent.Navigate(Routes.AI_CONNECTION))
    }

    fun beginProviderSetup(kind: AiProviderKind) {
        val existing = _uiState.value.providers.firstOrNull { it.kind == kind }
        val existingSecret = existing?.let { credentialStore.getSecret(it.id) }.orEmpty()
        _uiState.update {
            it.copy(
                selectedSetupKind = kind,
                setupSecretInput = existingSecret,
                setupBaseUrlInput = existing?.baseUrl ?: kind.defaultBaseUrl,
                setupTextModelInput = existing?.textModel ?: kind.defaultTextModel,
                setupImageModelInput = existing?.imageModel ?: kind.defaultImageModel,
                setupError = null,
                setupTesting = false
            )
        }
        emitEvent(UiEvent.Navigate(Routes.PROVIDER_SETUP))
    }

    fun updateSetupFields(
        secret: String = _uiState.value.setupSecretInput,
        baseUrl: String = _uiState.value.setupBaseUrlInput,
        textModel: String = _uiState.value.setupTextModelInput,
        imageModel: String = _uiState.value.setupImageModelInput
    ) {
        _uiState.update {
            it.copy(
                setupSecretInput = secret,
                setupBaseUrlInput = baseUrl,
                setupTextModelInput = textModel,
                setupImageModelInput = imageModel,
                setupError = null
            )
        }
    }

    fun testProviderConnection() {
        val state = _uiState.value
        val kind = state.selectedSetupKind
        val candidate = ProviderConfig(
            id = kind.name.lowercase(),
            kind = kind,
            displayName = str(providerKindNameRes(kind)),
            baseUrl = state.setupBaseUrlInput.trim().ifBlank { kind.defaultBaseUrl },
            textModel = state.setupTextModelInput.trim(),
            imageModel = state.setupImageModelInput.trim(),
            supportsImages = kind.supportsImageGeneration && state.setupImageModelInput.isNotBlank(),
            supportsText = true
        )
        _uiState.update { it.copy(setupTesting = true, setupError = null) }
        viewModelScope.launch {
            val result = aiClient.testConnection(candidate, state.setupSecretInput)
            result.onSuccess { verified ->
                _uiState.update {
                    it.copy(
                        setupTesting = false,
                        setupError = null,
                        verifiedSupportsImages = verified.supportsImages,
                        verifiedSupportsText = verified.supportsText,
                        verifiedMessage = verified.message
                    )
                }
                emitEvent(UiEvent.Navigate(Routes.CONNECTION_VERIFIED))
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        setupTesting = false,
                        setupError = err.message ?: str(R.string.vm_connection_failed)
                    )
                }
            }
        }
    }

    fun commitVerifiedProvider() {
        val state = _uiState.value
        val kind = state.selectedSetupKind
        val providerId = kind.name.lowercase()
        val updatedConfig = ProviderConfig(
            id = providerId,
            kind = kind,
            displayName = str(providerKindNameRes(kind)),
            baseUrl = state.setupBaseUrlInput.trim().ifBlank { kind.defaultBaseUrl },
            textModel = state.setupTextModelInput.trim(),
            imageModel = state.setupImageModelInput.trim(),
            supportsImages = state.verifiedSupportsImages,
            supportsText = state.verifiedSupportsText,
            isConnected = true,
            verifiedAtEpochMs = System.currentTimeMillis()
        )
        credentialStore.saveSecret(providerId, state.setupSecretInput)

        val nextProviders = state.providers.map {
            if (it.id == providerId) updatedConfig else it
        }
        val nextSettings = state.settings.copy(activeProviderId = providerId)
        storage.saveProviders(nextProviders)
        storage.saveSettings(nextSettings)

        _uiState.update {
            it.copy(
                providers = nextProviders,
                settings = nextSettings,
                setupSecretInput = ""
            )
        }

        // Resume caller destination cleanly
        val destination = when (state.providerOrigin) {
            ProviderOrigin.WELCOME -> Routes.AI_CONNECTION
            ProviderOrigin.LIBRARY -> Routes.MY_PACKS
            ProviderOrigin.SETTINGS -> Routes.SETTINGS
            ProviderOrigin.DESCRIBE -> Routes.DESCRIBE_PACK
            ProviderOrigin.GUIDED -> Routes.SAMPLE_PREVIEW
            ProviderOrigin.CONNECTION_PAUSED -> Routes.SAMPLE_PREVIEW
        }
        emitEvent(UiEvent.Navigate(destination, popUpToRoute = Routes.AI_CONNECTION, inclusive = true))
        if (destination == Routes.SAMPLE_PREVIEW && updatedConfig.supportsImages) {
            runSamplePreviewGeneration()
        }
    }

    fun disconnectActiveProvider() {
        val state = _uiState.value
        val active = state.activeProvider ?: return
        credentialStore.removeSecret(active.id)
        val nextProviders = state.providers.map {
            if (it.id == active.id) it.copy(isConnected = false, verifiedAtEpochMs = 0L) else it
        }
        val fallbackId = nextProviders.firstOrNull { it.isConnected }?.id
        val nextSettings = state.settings.copy(activeProviderId = fallbackId)
        storage.saveProviders(nextProviders)
        storage.saveSettings(nextSettings)
        _uiState.update { it.copy(providers = nextProviders, settings = nextSettings) }
        emitEvent(UiEvent.Snackbar(str(R.string.vm_disconnected_provider, str(providerKindNameRes(active.kind)))))
        emitEvent(UiEvent.PopBack)
    }

    fun toggleAutoDescribePreference(enabled: Boolean) {
        val next = _uiState.value.settings.copy(autoDescribeEnabled = enabled)
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleWallpaperColorsPreference(enabled: Boolean) {
        val next = _uiState.value.settings.copy(wallpaperColorsEnabled = enabled)
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
        toggleDraftAutoColoring(enabled)
    }

    // --- Apps Picker & Full / Partial Pack Generation (09, 05, 25) ---

    fun openInstalledAppsPicker(forPackId: String?) {
        refreshInstalledApps()
        val state = _uiState.value
        val preselected = if (forPackId == null) {
            state.installedApps.map { it.packageName }
        } else {
            val pack = state.packs.firstOrNull { it.id == forPackId }
            val themed = pack?.icons?.filter { !it.isMissing }?.map { it.packageName }?.toSet().orEmpty()
            state.installedApps.filter { it.packageName !in themed }.map { it.packageName }
        }
        _uiState.update {
            val nextDraft = it.draft.copy(selectedPackages = preselected)
            it.copy(
                appsPickerModeForPackId = forPackId,
                appsSearchQuery = "",
                draft = nextDraft
            )
        }
        emitEvent(UiEvent.Navigate(Routes.INSTALLED_APPS))
    }

    fun updateAppsSearch(query: String) {
        _uiState.update { it.copy(appsSearchQuery = query) }
    }

    fun toggleAppSelection(packageName: String) {
        _uiState.update { state ->
            val current = state.draft.selectedPackages.toMutableList()
            if (packageName in current) current.remove(packageName) else current.add(packageName)
            val nextDraft = state.draft.copy(selectedPackages = current)
            storage.saveDraft(nextDraft)
            state.copy(draft = nextDraft)
        }
    }

    fun startPackGenerationFromSelection() {
        val state = _uiState.value
        val selectedPkgs = state.draft.selectedPackages
        if (selectedPkgs.isEmpty()) {
            emitEvent(UiEvent.Snackbar(str(R.string.vm_select_at_least_one_app)))
            return
        }
        val targetPackId = state.appsPickerModeForPackId
        if (!state.hasImageCapableProvider) {
            _uiState.update { it.copy(providerOrigin = ProviderOrigin.DESCRIBE) }
            emitEvent(UiEvent.Navigate(Routes.AI_CONNECTION))
            return
        }

        val packId = targetPackId ?: storage.newPackId()
        val existingPack = targetPackId?.let { id -> state.packs.firstOrNull { it.id == id } }
        val packName = existingPack?.name ?: uniquePackName(
            state.draft.name.ifBlank { str(R.string.vm_new_pack_default) }
        )

        val basePack = existingPack ?: IconPack(
            id = packId,
            name = packName,
            prompt = state.draft.prompt.ifBlank { state.draft.buildGuidedSentence() },
            starterStyle = state.draft.starterStyle,
            shape = state.draft.iconShape,
            useWallpaperColors = state.draft.useWallpaperColors,
            paletteHexes = state.draft.paletteHexes,
            selectedSkillIds = state.draft.selectedSkillIds
        )

        emitEvent(UiEvent.Navigate(Routes.GENERATING))
        runGenerationJob(basePack, selectedPkgs)
    }

    fun retryFailedGenerationIcons() {
        val state = _uiState.value
        val pack = state.currentPack ?: return
        val failed = pack.icons.filter { it.isMissing }.map { it.packageName }
        if (failed.isEmpty()) return
        if (!state.hasImageCapableProvider) {
            _uiState.update { it.copy(providerOrigin = ProviderOrigin.CONNECTION_PAUSED) }
            emitEvent(UiEvent.Navigate(Routes.AI_CONNECTION))
            return
        }
        emitEvent(UiEvent.Navigate(Routes.GENERATING))
        runGenerationJob(pack, failed)
    }

    private fun runGenerationJob(pack: IconPack, targetPackages: List<String>) {
        generationJob?.cancel()
        val state = _uiState.value
        val provider = state.activeProvider
        val secret = provider?.let { credentialStore.getSecret(it.id) }

        if (provider == null || !provider.isConnected || !provider.supportsImages || secret.isNullOrBlank()) {
            _uiState.update { it.copy(providerOrigin = ProviderOrigin.CONNECTION_PAUSED) }
            emitEvent(UiEvent.Navigate(Routes.CONNECTION_PAUSED))
            return
        }

        val appsByPkg = state.installedApps.associateBy { it.packageName }
        val selectedSkills = state.skills.filter { it.id in pack.selectedSkillIds }
        val skillSnapshots = selectedSkills.map {
            SkillSnapshot(it.id, it.name, it.instructions, it.updatedAtEpochMs)
        }

        _uiState.update {
            it.copy(
                currentPackId = pack.id,
                generation = GenerationProgressState(
                    packId = pack.id,
                    packName = pack.name,
                    totalCount = targetPackages.size,
                    completedCount = 0,
                    currentStage = str(R.string.vm_generation_stage_scanned, targetPackages.size),
                    isRunning = true
                )
            )
        }

        generationJob = viewModelScope.launch {
            val iconMap = pack.icons.associateBy { it.packageName }.toMutableMap()
            val failed = mutableListOf<String>()
            val livePaths = mutableListOf<String>()

            try {
                for ((index, pkg) in targetPackages.withIndex()) {
                    val app = appsByPkg[pkg]
                    val label = app?.label ?: pkg.substringAfterLast('.')
                    val category = app?.category ?: "Other"

                    _uiState.update {
                        it.copy(
                            generation = it.generation.copy(
                                completedCount = index,
                                currentStage = str(
                                    R.string.vm_generation_stage_generating,
                                    str(iconShapePromptRes(pack.shape)),
                                    index + 1,
                                    targetPackages.size,
                                    label
                                )
                            )
                        )
                    }

                    val res = aiClient.generateAppIconBitmap(
                        config = provider,
                        secret = secret,
                        appLabel = label,
                        packageName = pkg,
                        prompt = pack.prompt,
                        style = pack.starterStyle,
                        shape = pack.shape,
                        paletteHexes = pack.paletteHexes,
                        skills = selectedSkills,
                        outputSizePx = _uiState.value.settings.outputSizePx,
                        glyphScale = pack.glyphScale,
                        cornerSoftness = pack.cornerSoftness
                    )

                    if (res.isSuccess) {
                        val file = withContext(Dispatchers.IO) {
                            IconRenderer.savePng(res.getOrThrow(), storage.iconFile(pack.id, pkg))
                        }
                        iconMap[pkg] = GeneratedIcon(
                            packageName = pkg,
                            appLabel = label,
                            category = category,
                            imagePath = file.absolutePath,
                            isMissing = false
                        )
                        livePaths += file.absolutePath
                    } else {
                        failed += pkg
                        if (pkg !in iconMap) {
                            iconMap[pkg] = GeneratedIcon(
                                packageName = pkg,
                                appLabel = label,
                                category = category,
                                isMissing = true
                            )
                        }
                    }

                    _uiState.update {
                        it.copy(
                            generation = it.generation.copy(
                                completedCount = index + 1,
                                failedPackages = failed.toList(),
                                liveIconPaths = livePaths.toList()
                            )
                        )
                    }
                }

                val record = GenerationRecord(
                    id = "gen_${UUID.randomUUID().toString().take(8)}",
                    timestampEpochMs = System.currentTimeMillis(),
                    providerId = provider.id,
                    model = provider.imageModel,
                    prompt = pack.prompt,
                    skillSnapshots = skillSnapshots,
                    requestedPackages = targetPackages,
                    failedPackages = failed.toList()
                )

                val savedPack = pack.copy(
                    icons = iconMap.values.sortedBy { it.appLabel.lowercase() },
                    generationHistory = pack.generationHistory + record,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
                persistPack(savedPack)

                _uiState.update {
                    it.copy(
                        currentPackId = savedPack.id,
                        generation = it.generation.copy(isRunning = false)
                    )
                }

                if (failed.isEmpty()) {
                    emitEvent(UiEvent.Navigate(Routes.PACK_STUDIO, popUpToRoute = Routes.MY_PACKS, inclusive = false))
                } else {
                    emitEvent(UiEvent.Navigate(Routes.GENERATION_PAUSED, popUpToRoute = Routes.MY_PACKS, inclusive = false))
                }
            } catch (_: CancellationException) {
                // Save ready icons + unfinished draft when user confirms stop
                val partialPack = pack.copy(
                    icons = iconMap.values.sortedBy { it.appLabel.lowercase() },
                    updatedAtEpochMs = System.currentTimeMillis()
                )
                if (partialPack.readyCount > 0) {
                    persistPack(partialPack)
                }
                _uiState.update {
                    val nextDraft = it.draft.copy(
                        activeJobPackId = partialPack.id,
                        pendingAppPackages = targetPackages.filter { pkg -> iconMap[pkg]?.isMissing != false }
                    )
                    storage.saveDraft(nextDraft)
                    it.copy(draft = nextDraft, generation = it.generation.copy(isRunning = false))
                }
            }
        }
    }

    fun stopGenerationAndKeepReady() {
        generationJob?.cancel()
        emitEvent(UiEvent.Snackbar(str(R.string.vm_generation_saved_progress)))
        emitEvent(UiEvent.PopBack)
    }

    // --- Pack Studio, Redesign, Variants & Batch Style (06, 07, 26, 08, 32) ---

    fun openRedesignIcon(packageName: String) {
        val pack = _uiState.value.currentPack ?: return
        val icon = pack.icons.firstOrNull { it.packageName == packageName } ?: return
        _uiState.update {
            it.copy(
                currentIconPackage = packageName,
                redesignPrompt = icon.styleNote.ifBlank {
                    str(R.string.vm_redesign_default_prompt, str(iconShapePromptRes(pack.shape)))
                },
                redesignCandidatePaths = listOfNotNull(icon.imagePath.takeIf { p -> p.isNotBlank() }),
                redesignSelectedIndex = 0
            )
        }
        emitEvent(UiEvent.Navigate(Routes.REDESIGN_ICON))
    }

    fun updateRedesignPrompt(text: String) {
        _uiState.update { it.copy(redesignPrompt = text) }
    }

    fun autoDescribeRedesign() {
        val state = _uiState.value
        val pack = state.currentPack ?: return
        val icon = state.currentIcon ?: return
        _uiState.update { it.copy(redesignAutoDescribing = true) }
        viewModelScope.launch {
            val res = aiClient.autoDescribeStyle(
                config = state.activeProvider,
                secret = state.activeProvider?.let { credentialStore.getSecret(it.id) },
                packName = "${pack.name} (${icon.appLabel})",
                currentPrompt = state.redesignPrompt,
                paletteHexes = pack.paletteHexes,
                shape = pack.shape,
                skills = emptyList()
            )
            val suggestion = res.getOrElse {
                str(
                    R.string.vm_redesign_fallback_prompt,
                    icon.appLabel,
                    str(iconShapePromptRes(pack.shape))
                )
            }
            _uiState.update { it.copy(redesignAutoDescribing = false, redesignPrompt = suggestion) }
        }
    }

    fun generateIconVariants(navigateToChooser: Boolean) {
        val state = _uiState.value
        val pack = state.currentPack ?: return
        val icon = state.currentIcon ?: return
        val provider = state.activeProvider
        val secret = provider?.let { credentialStore.getSecret(it.id) }

        if (provider == null || !provider.isConnected || !provider.supportsImages || secret.isNullOrBlank()) {
            _uiState.update { it.copy(providerOrigin = ProviderOrigin.CONNECTION_PAUSED) }
            emitEvent(UiEvent.Navigate(Routes.AI_CONNECTION))
            return
        }

        _uiState.update { it.copy(redesignGenerating = true) }
        viewModelScope.launch {
            val newVariants = mutableListOf<String>()
            val existing = state.redesignCandidatePaths.toMutableList()
            val selectedSkills = state.skills.filter { it.id in pack.selectedSkillIds }

            for (i in 0 until 3) {
                val res = aiClient.generateAppIconBitmap(
                    config = provider,
                    secret = secret,
                    appLabel = icon.appLabel,
                    packageName = icon.packageName,
                    prompt = pack.prompt,
                    style = pack.starterStyle,
                    shape = pack.shape,
                    paletteHexes = pack.paletteHexes,
                    skills = selectedSkills,
                    outputSizePx = state.settings.outputSizePx,
                    glyphScale = pack.glyphScale,
                    cornerSoftness = pack.cornerSoftness,
                    redesignNote = "${state.redesignPrompt} (variation ${existing.size + i + 1})"
                )
                if (res.isSuccess) {
                    val file = withContext(Dispatchers.IO) {
                        IconRenderer.savePng(
                            res.getOrThrow(),
                            storage.iconFile(pack.id, icon.packageName, "var_${System.currentTimeMillis()}_$i")
                        )
                    }
                    newVariants += file.absolutePath
                }
            }

            if (newVariants.isEmpty()) {
                _uiState.update { it.copy(redesignGenerating = false) }
                emitEvent(UiEvent.Navigate(Routes.CONNECTION_PAUSED))
                return@launch
            }

            val combined = (existing + newVariants).distinct()
            _uiState.update {
                it.copy(
                    redesignGenerating = false,
                    redesignCandidatePaths = combined,
                    redesignSelectedIndex = (combined.size - newVariants.size).coerceAtLeast(0)
                )
            }
            if (navigateToChooser) {
                emitEvent(UiEvent.Navigate(Routes.CHOOSE_VARIATION))
            }
        }
    }

    fun selectRedesignVariant(index: Int) {
        _uiState.update { state ->
            state.copy(redesignSelectedIndex = index.coerceIn(0, (state.redesignCandidatePaths.size - 1).coerceAtLeast(0)))
        }
    }

    fun commitRedesignIcon() {
        val state = _uiState.value
        val pack = state.currentPack ?: return
        val icon = state.currentIcon ?: return
        val chosenPath = state.redesignCandidatePaths.getOrNull(state.redesignSelectedIndex) ?: icon.imagePath

        val updatedPack = pack.copy(
            icons = pack.icons.map {
                if (it.packageName == icon.packageName) {
                    it.copy(
                        imagePath = chosenPath,
                        variantPaths = state.redesignCandidatePaths,
                        styleNote = state.redesignPrompt,
                        isMissing = false,
                        isRedesigned = true
                    )
                } else it
            },
            updatedAtEpochMs = System.currentTimeMillis()
        )
        persistPack(updatedPack)
        emitEvent(UiEvent.Snackbar(str(R.string.vm_icon_updated, icon.appLabel)))
        emitEvent(UiEvent.Navigate(Routes.PACK_STUDIO, popUpToRoute = Routes.PACK_STUDIO, inclusive = true))
    }

    fun applyBatchStyle(
        shape: IconShape,
        glyphScale: Float,
        cornerSoftness: Float,
        useWallpaperColors: Boolean
    ) {
        val state = _uiState.value
        val pack = state.currentPack ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val palette = if (useWallpaperColors) wallpaperExtractor.extractPaletteHexes() else pack.paletteHexes
            val updated = storage.applyBatchStyleToPack(
                pack = pack,
                shape = shape,
                glyphScale = glyphScale,
                cornerSoftness = cornerSoftness,
                useWallpaperColors = useWallpaperColors,
                paletteHexes = palette,
                outputSizePx = state.settings.outputSizePx
            )
            persistPack(updated)
            emitEvent(UiEvent.Snackbar(str(R.string.vm_style_applied, updated.readyCount)))
            emitEvent(UiEvent.PopBack)
        }
    }

    fun renameCurrentPack(newName: String): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return false
        val pack = _uiState.value.currentPack ?: return false
        persistPack(pack.copy(name = trimmed, updatedAtEpochMs = System.currentTimeMillis()))
        emitEvent(UiEvent.Snackbar(str(R.string.vm_pack_renamed, trimmed)))
        return true
    }

    fun duplicateCurrentPack() {
        val pack = _uiState.value.currentPack ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val copyName = uniquePackName(str(R.string.vm_pack_copy_name, pack.name))
            val copy = storage.duplicatePackFiles(pack, storage.newPackId(), copyName)
            persistPack(copy)
            _uiState.update { it.copy(currentPackId = copy.id) }
            emitEvent(UiEvent.Snackbar(str(R.string.vm_pack_created, copyName)))
            emitEvent(UiEvent.Navigate(Routes.PACK_STUDIO, popUpToRoute = Routes.MY_PACKS, inclusive = false))
        }
    }

    fun deleteCurrentPack() {
        val pack = _uiState.value.currentPack ?: return
        viewModelScope.launch(Dispatchers.IO) {
            storage.deletePackFiles(pack.id)
            val next = _uiState.value.packs.filterNot { it.id == pack.id }
            storage.savePacks(next)
            _uiState.update { it.copy(packs = next, currentPackId = null) }
            emitEvent(UiEvent.Snackbar(str(R.string.vm_pack_deleted, pack.name)))
            val dest = if (next.isEmpty()) Routes.EMPTY_LIBRARY else Routes.MY_PACKS
            emitEvent(UiEvent.Navigate(dest, popUpToRoute = Routes.MY_PACKS, inclusive = true))
        }
    }

    // --- Skills Manager & Per-Pack Selection (17-22, 29) ---

    fun openSkillLibrary(origin: SkillsOrigin) {
        _uiState.update { it.copy(skillsOrigin = origin) }
        emitEvent(UiEvent.Navigate(Routes.SKILL_LIBRARY))
    }

    fun openPackSkills(origin: SkillsOrigin) {
        _uiState.update { it.copy(skillsOrigin = origin) }
        emitEvent(UiEvent.Navigate(Routes.PACK_SKILLS))
    }

    fun togglePackSkillSelection(skillId: String) {
        _uiState.update { state ->
            val current = state.draft.selectedSkillIds.toMutableList()
            if (skillId in current) current.remove(skillId) else current.add(skillId)
            val nextDraft = state.draft.copy(selectedSkillIds = current)
            storage.saveDraft(nextDraft)
            state.copy(draft = nextDraft)
        }
    }

    fun openSkillDetails(skillId: String) {
        _uiState.update { it.copy(selectedSkillId = skillId) }
        emitEvent(UiEvent.Navigate(Routes.SKILL_DETAILS))
    }

    fun openEditSkill(skillId: String?) {
        _uiState.update { it.copy(editingSkillId = skillId) }
        emitEvent(UiEvent.Navigate(Routes.EDIT_SKILL))
    }

    fun toggleSkillDefault(skillId: String, isDefault: Boolean) {
        val next = _uiState.value.skills.map {
            if (it.id == skillId) it.copy(isDefault = isDefault, updatedAtEpochMs = System.currentTimeMillis()) else it
        }
        storage.saveSkills(next)
        _uiState.update { it.copy(skills = next) }
    }

    fun saveSkill(name: String, description: String, instructions: String, isDefault: Boolean) {
        val editingId = _uiState.value.editingSkillId
        val nextList = if (editingId == null) {
            val created = Skill(
                id = "skill_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                description = description.trim().ifBlank {
                    str(R.string.vm_custom_style_guidance)
                },
                instructions = instructions.trim(),
                sourceLabel = str(R.string.vm_source_created),
                isDefault = isDefault,
                isBuiltIn = false
            )
            _uiState.value.skills + created
        } else {
            _uiState.value.skills.map {
                if (it.id == editingId) {
                    it.copy(
                        name = name.trim(),
                        description = description.trim().ifBlank { it.description },
                        instructions = instructions.trim(),
                        isDefault = isDefault,
                        updatedAtEpochMs = System.currentTimeMillis()
                    )
                } else it
            }
        }
        storage.saveSkills(nextList)
        _uiState.update { it.copy(skills = nextList) }
        emitEvent(
            UiEvent.Snackbar(
                str(if (editingId == null) R.string.vm_skill_added else R.string.vm_skill_saved)
            )
        )
        emitEvent(UiEvent.PopBack)
    }

    fun removeSkill(skillId: String) {
        val removed = _uiState.value.skills.firstOrNull { it.id == skillId } ?: return
        val nextSkills = _uiState.value.skills.filterNot { it.id == skillId }
        val nextDraft = _uiState.value.draft.copy(
            selectedSkillIds = _uiState.value.draft.selectedSkillIds.filterNot { it == skillId }
        )
        storage.saveSkills(nextSkills)
        storage.saveDraft(nextDraft)
        _uiState.update {
            it.copy(
                skills = nextSkills,
                draft = nextDraft,
                lastRemovedSkill = removed,
                selectedSkillId = null
            )
        }
        emitEvent(
            UiEvent.Snackbar(
                str(R.string.vm_skill_removed, removed.name),
                actionLabel = str(R.string.vm_undo),
                onActionId = "undo_remove_skill"
            )
        )
        emitEvent(UiEvent.Navigate(Routes.SKILL_LIBRARY, popUpToRoute = Routes.SKILL_LIBRARY, inclusive = true))
    }

    fun undoRemoveSkill() {
        val removed = _uiState.value.lastRemovedSkill ?: return
        val next = _uiState.value.skills + removed
        storage.saveSkills(next)
        _uiState.update { it.copy(skills = next, lastRemovedSkill = null) }
    }

    fun updateSkillImportUrl(url: String) {
        _uiState.update { it.copy(skillImportUrlInput = url, skillImportError = null) }
    }

    fun importSkillFromFileUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val fileName = queryDisplayName(uri) ?: "imported-skill.md"
            val text = runCatching {
                appContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.getOrElse {
                _uiState.update {
                    s -> s.copy(skillImportError = str(R.string.vm_read_file_failed))
                }
                return@launch
            }
            val parsed = SkillMarkdownParser.parse(
                text,
                fileName,
                str(R.string.vm_imported_from, fileName)
            )
            parsed.onSuccess { item ->
                if (_uiState.value.skills.any { it.name.equals(item.name, ignoreCase = true) }) {
                    _uiState.update {
                        it.copy(skillImportError = str(R.string.vm_skill_exists, item.name))
                    }
                } else {
                    _uiState.update { it.copy(pendingSkillImport = item, skillImportError = null) }
                    emitEvent(UiEvent.Navigate(Routes.REVIEW_IMPORT))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(skillImportError = err.message ?: str(R.string.vm_unsupported_file))
                }
            }
        }
    }

    fun reviewSkillFromUrl() {
        val url = _uiState.value.skillImportUrlInput.trim()
        _uiState.update { it.copy(skillImportLoading = true, skillImportError = null) }
        viewModelScope.launch {
            val fetched = aiClient.fetchSkillMarkdown(url)
            fetched.onSuccess { (fileName, raw) ->
                val parsed = SkillMarkdownParser.parse(
                    raw,
                    fileName,
                    str(R.string.vm_imported_from, url)
                )
                parsed.onSuccess { item ->
                    if (_uiState.value.skills.any { it.name.equals(item.name, ignoreCase = true) }) {
                        _uiState.update {
                            it.copy(
                                skillImportLoading = false,
                                skillImportError = str(R.string.vm_skill_exists, item.name)
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                skillImportLoading = false,
                                pendingSkillImport = item,
                                skillImportError = null
                            )
                        }
                        emitEvent(UiEvent.Navigate(Routes.REVIEW_IMPORT))
                    }
                }.onFailure { err ->
                    _uiState.update { it.copy(skillImportLoading = false, skillImportError = err.message) }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        skillImportLoading = false,
                        skillImportError = err.message ?: str(R.string.vm_load_linked_skill_failed)
                    )
                }
            }
        }
    }

    fun commitPendingSkillImport(defaultForNewPacks: Boolean) {
        val pending = _uiState.value.pendingSkillImport ?: return
        val newSkill = Skill(
            id = "skill_${UUID.randomUUID().toString().take(8)}",
            name = pending.name,
            description = pending.description,
            instructions = pending.instructions,
            sourceLabel = pending.sourceLabel,
            isDefault = defaultForNewPacks,
            isBuiltIn = false
        )
        val next = _uiState.value.skills + newSkill
        storage.saveSkills(next)
        _uiState.update { it.copy(skills = next, pendingSkillImport = null, skillImportUrlInput = "") }
        emitEvent(UiEvent.Snackbar(str(R.string.vm_skill_added_to_library, newSkill.name)))
        emitEvent(UiEvent.Navigate(Routes.SKILL_LIBRARY, popUpToRoute = Routes.SKILL_LIBRARY, inclusive = true))
    }

    // --- Apply, Export, Settings & Backup (10, 30, 27, 11, 12, 28) ---

    fun applyPackToLauncher(launcher: LauncherOptionInfo) {
        val pack = _uiState.value.currentPack ?: return
        if (!launcher.supportsDirectApply) {
            emitEvent(UiEvent.Navigate(Routes.LAUNCHER_OPTIONS))
            return
        }
        val result = launcherManager.applyToLauncher(launcher, pack)
        result.onSuccess { msg ->
            val updated = pack.copy(activeLauncher = launcher.displayName)
            persistPack(updated)
            refreshLaunchers()
            emitEvent(UiEvent.Snackbar(msg))
        }.onFailure { err ->
            emitEvent(
                UiEvent.Snackbar(
                    err.message ?: str(R.string.vm_unable_to_launch, launcher.displayName)
                )
            )
        }
    }

    fun pinSingleAppShortcut(icon: GeneratedIcon) {
        val res = launcherManager.requestPinnedAppShortcut(icon)
        res.onSuccess { msg -> emitEvent(UiEvent.Snackbar(msg)) }
            .onFailure { err ->
                emitEvent(
                    UiEvent.Snackbar(
                        err.message ?: str(R.string.vm_shortcut_unavailable)
                    )
                )
            }
    }

    fun exportPackZipToUri(uri: Uri) {
        val pack = _uiState.value.currentPack ?: return
        val fileName = "${pack.name.replace(Regex("[^a-zA-Z0-9._-]"), "-")}.zip"
        _uiState.update { it.copy(isBackupBusy = true, exportError = null) }
        viewModelScope.launch(Dispatchers.IO) {
            val res = backupManager.exportPackImagesToUri(pack, uri, fileName)
            res.onSuccess { info ->
                _uiState.update { it.copy(isBackupBusy = false, exportResult = info, exportError = null) }
                emitEvent(UiEvent.Navigate(Routes.EXPORT_COMPLETE))
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isBackupBusy = false,
                        exportError = err.message ?: str(R.string.vm_failed_save_pack_images)
                    )
                }
            }
        }
    }

    fun exportAllPacksBackupToUri(uri: Uri?) {
        val state = _uiState.value
        if (state.packs.isEmpty()) {
            emitEvent(UiEvent.Snackbar(str(R.string.vm_no_packs_to_export)))
            return
        }
        _uiState.update { it.copy(isBackupBusy = true, exportError = null) }
        viewModelScope.launch(Dispatchers.IO) {
            val res = backupManager.exportFullBackup(state.packs, state.skills, state.draft, uri)
            res.onSuccess { info ->
                _uiState.update { it.copy(isBackupBusy = false, exportResult = info) }
                emitEvent(
                    UiEvent.Snackbar(
                        str(R.string.vm_exported_backup, info.fileName, info.locationLabel)
                    )
                )
            }.onFailure { err ->
                _uiState.update { it.copy(isBackupBusy = false, exportError = err.message) }
                emitEvent(UiEvent.Snackbar(err.message ?: str(R.string.vm_backup_export_failed)))
            }
        }
    }

    fun inspectBackupArchive(uri: Uri) {
        _uiState.update { it.copy(isBackupBusy = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val res = backupManager.inspectBackupZip(uri, _uiState.value.packs)
            res.onSuccess { inspection ->
                _uiState.update {
                    it.copy(
                        isBackupBusy = false,
                        pendingBackupUri = uri,
                        pendingBackupInspection = inspection,
                        backupConflictStrategy = BackupConflictStrategy.KEEP_BOTH
                    )
                }
                emitEvent(UiEvent.Navigate(Routes.IMPORT_BACKUP))
            }.onFailure { err ->
                _uiState.update { it.copy(isBackupBusy = false) }
                emitEvent(UiEvent.Snackbar(err.message ?: str(R.string.vm_invalid_backup_archive)))
            }
        }
    }

    fun setBackupConflictStrategy(strategy: BackupConflictStrategy) {
        _uiState.update { it.copy(backupConflictStrategy = strategy) }
    }

    fun commitBackupImport() {
        val state = _uiState.value
        val uri = state.pendingBackupUri ?: return
        val inspection = state.pendingBackupInspection ?: return
        _uiState.update { it.copy(isBackupBusy = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val res = backupManager.commitBackupImport(
                uri = uri,
                inspection = inspection,
                strategy = state.backupConflictStrategy,
                currentPacks = state.packs,
                currentSkills = state.skills
            )
            res.onSuccess { (nextPacks, nextSkills, importedDraft) ->
                storage.savePacks(nextPacks)
                storage.saveSkills(nextSkills)
                val nextDraft = importedDraft ?: state.draft
                storage.saveDraft(nextDraft)
                _uiState.update {
                    it.copy(
                        isBackupBusy = false,
                        packs = nextPacks,
                        skills = nextSkills,
                        draft = nextDraft,
                        pendingBackupUri = null,
                        pendingBackupInspection = null
                    )
                }
                emitEvent(
                    UiEvent.Snackbar(
                        str(R.string.vm_imported_packs, inspection.manifest.packs.size)
                    )
                )
                emitEvent(UiEvent.Navigate(Routes.MY_PACKS, popUpToRoute = Routes.MY_PACKS, inclusive = true))
            }.onFailure { err ->
                _uiState.update { it.copy(isBackupBusy = false) }
                emitEvent(UiEvent.Snackbar(err.message ?: str(R.string.vm_backup_restore_failed)))
            }
        }
    }

    fun shareExportedFile() {
        val info = _uiState.value.exportResult ?: return
        val intent = backupManager.buildShareIntent(
            info.shareUri,
            str(R.string.vm_share_file, info.fileName)
        )
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
    }

    // --- Settings ---

    fun toggleDynamicColor(enabled: Boolean) {
        val next = _uiState.value.settings.copy(followDynamicColor = enabled)
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun cycleOutputSize() {
        val sizes = listOf(144, 192, 256, 384)
        val cur = _uiState.value.settings.outputSizePx
        val nextSize = sizes[(sizes.indexOf(cur) + 1) % sizes.size]
        val next = _uiState.value.settings.copy(outputSizePx = nextSize)
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleAutoWatchInstalls(enabled: Boolean) {
        val next = _uiState.value.settings.copy(autoWatchNewInstalls = enabled)
        storage.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun clearTransientCache() {
        viewModelScope.launch(Dispatchers.IO) {
            storage.clearTransientCache()
            val bytes = storage.calculateCacheBytes()
            _uiState.update { it.copy(cacheBytes = bytes) }
            emitEvent(UiEvent.Snackbar(str(R.string.vm_cleared_cache)))
        }
    }

    // --- Helpers ---

    private fun persistPack(pack: IconPack) {
        val current = _uiState.value.packs.toMutableList()
        val idx = current.indexOfFirst { it.id == pack.id }
        if (idx >= 0) current[idx] = pack else current.add(0, pack)
        storage.savePacks(current)
        _uiState.update { it.copy(packs = current) }
    }

    private fun uniquePackName(base: String): String {
        val existing = _uiState.value.packs.map { it.name.lowercase() }.toSet()
        if (base.lowercase() !in existing) return base
        var n = 2
        while ("$base $n".lowercase() in existing) n++
        return "$base $n"
    }

    private fun queryDisplayName(uri: Uri): String? {
        return appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }
}
