package com.amanm.unicon.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class IconShape(val label: String, val promptPhrase: String) {
    CIRCLE("Circle", "circular"),
    SQUIRCLE("Squircle", "squircle"),
    CLOVER("Clover", "clover-shaped"),
    ROUNDED("Rounded", "rounded square")
}

@Serializable
enum class StarterStyle(
    val title: String,
    val subtitle: String,
    val defaultFinish: PromptFinish,
    val defaultPrompt: String
) {
    SOFT_CLAY(
        title = "Soft clay",
        subtitle = "Matte, softly lit",
        defaultFinish = PromptFinish.SOFT_CLAY,
        defaultPrompt = "Soft clay icons with matte surfaces, soft upper-left lighting, and clean bold silhouettes."
    ),
    PAPER_CUT(
        title = "Paper cut",
        subtitle = "Stacked paper edges",
        defaultFinish = PromptFinish.PAPER_CUT,
        defaultPrompt = "Layered paper-cut icons with crisp stacked edges, gentle drop shadows, and clean silhouettes."
    ),
    BLOOM(
        title = "Bloom",
        subtitle = "Petal-like contours",
        defaultFinish = PromptFinish.BLOOM,
        defaultPrompt = "Organic bloom icons with soft petal-like contours, pastel gradients, and expressive glyphs."
    ),
    MONOCHROME(
        title = "Monochrome",
        subtitle = "Single-color silhouettes",
        defaultFinish = PromptFinish.MONOCHROME,
        defaultPrompt = "Minimal monochrome icons with crisp single-color glyphs and high-contrast tonal surfaces."
    ),
    GLASS(
        title = "Glass",
        subtitle = "Translucent highlights",
        defaultFinish = PromptFinish.GLASS,
        defaultPrompt = "Frosted glass icons with translucent highlights, soft specular rims, and vibrant inner glyphs."
    ),
    PLAYFUL(
        title = "Playful",
        subtitle = "Bold geometric shapes",
        defaultFinish = PromptFinish.PLAYFUL,
        defaultPrompt = "Playful geometric icons with chunky two-tone forms, bright accents, and friendly rounded edges."
    )
}

@Serializable
enum class PromptFinish(val displayName: String, val subtitle: String) {
    SOFT_CLAY("Soft clay", "Matte, softly lit"),
    PAPER_CUT("Paper cut", "Stacked paper edges"),
    BLOOM("Bloom", "Petal-like contours"),
    MONOCHROME("Monochrome", "Single-color silhouettes"),
    GLASS("Glass", "Translucent highlights"),
    PLAYFUL("Playful", "Bold geometric shapes")
}

@Serializable
enum class PromptPalette(val displayName: String, val subtitle: String, val hexes: List<String>) {
    LAVENDER("Lavender", "Soft lilac and plum tones", listOf("#67249B", "#E6C2FF", "#F1E3F9", "#FFD426", "#C6F4D6", "#543C66")),
    CREAM("Cream", "Warm ivory and soft sand", listOf("#7D5800", "#FFE794", "#FFF8E7", "#E6C2FF", "#6B4C82", "#2C2000")),
    SAGE("Sage", "Muted botanical greens", listOf("#146C3B", "#C6F4D6", "#EBF9F0", "#67249B", "#FFE794", "#1E3A2A")),
    CHARCOAL("Charcoal", "Deep slate and lilac ink", listOf("#2E1442", "#DDA8FF", "#4E2F66", "#FFD426", "#F6EAFF", "#190826")),
    CUSTOM("Custom", "Describe or pick custom hex", listOf("#67249B", "#D59EFF", "#FFE794", "#C6F4D6", "#2E1442", "#8A6900"))
}

@Serializable
enum class PromptShapeOption(val displayName: String, val subtitle: String, val toIconShape: IconShape) {
    ROUND("Round", "Pure circular silhouettes", IconShape.CIRCLE),
    ROUNDED_SQUARE("Rounded square", "Soft cornered tiles", IconShape.ROUNDED),
    SQUIRCLE("Squircle", "Continuous adaptive curves", IconShape.SQUIRCLE)
}

enum class PromptSlot {
    FINISH,
    PALETTE,
    SHAPE
}

@Serializable
enum class AiProviderKind(
    val displayName: String,
    val subtitle: String,
    val defaultBaseUrl: String,
    val defaultTextModel: String,
    val defaultImageModel: String,
    val supportsImageGeneration: Boolean,
    val supportsPromptAssistance: Boolean,
    val usesApiKey: Boolean
) {
    CHATGPT(
        displayName = "ChatGPT",
        subtitle = "Connected account / OpenAI token",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultTextModel = "gpt-4.1-mini",
        defaultImageModel = "gpt-image-1",
        supportsImageGeneration = true,
        supportsPromptAssistance = true,
        usesApiKey = true
    ),
    OPENAI(
        displayName = "OpenAI",
        subtitle = "API key",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultTextModel = "gpt-4.1-mini",
        defaultImageModel = "gpt-image-1",
        supportsImageGeneration = true,
        supportsPromptAssistance = true,
        usesApiKey = true
    ),
    GEMINI(
        displayName = "Gemini",
        subtitle = "API key",
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
        defaultTextModel = "gemini-2.5-flash",
        defaultImageModel = "imagen-3.0-generate-002",
        supportsImageGeneration = true,
        supportsPromptAssistance = true,
        usesApiKey = true
    ),
    ANTHROPIC(
        displayName = "Anthropic",
        subtitle = "Prompt assistance",
        defaultBaseUrl = "https://api.anthropic.com/v1",
        defaultTextModel = "claude-sonnet-4-20250514",
        defaultImageModel = "",
        supportsImageGeneration = false,
        supportsPromptAssistance = true,
        usesApiKey = true
    ),
    CUSTOM(
        displayName = "Custom endpoint",
        subtitle = "Compatible API",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultTextModel = "gpt-4.1-mini",
        defaultImageModel = "gpt-image-1",
        supportsImageGeneration = true,
        supportsPromptAssistance = true,
        usesApiKey = true
    )
}

@Serializable
data class ProviderConfig(
    val id: String,
    val kind: AiProviderKind,
    val displayName: String,
    val baseUrl: String,
    val textModel: String,
    val imageModel: String,
    val supportsImages: Boolean = kind.supportsImageGeneration,
    val supportsText: Boolean = kind.supportsPromptAssistance,
    val isConnected: Boolean = false,
    val verifiedAtEpochMs: Long = 0L
)

@Serializable
data class Skill(
    val id: String,
    val name: String,
    val description: String,
    val instructions: String,
    val sourceLabel: String = "Created in Unicon",
    val isDefault: Boolean = false,
    val isBuiltIn: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
data class SkillSnapshot(
    val id: String,
    val name: String,
    val instructions: String,
    val updatedAtEpochMs: Long
)

@Serializable
data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val category: String = "Other",
    val isThemed: Boolean = false
)

@Serializable
data class GeneratedIcon(
    val packageName: String,
    val appLabel: String,
    val category: String = "Other",
    val imagePath: String = "",
    val variantPaths: List<String> = emptyList(),
    val styleNote: String = "",
    val isMissing: Boolean = false,
    val isRedesigned: Boolean = false
)

@Serializable
data class GenerationRecord(
    val id: String,
    val timestampEpochMs: Long,
    val providerId: String,
    val model: String,
    val prompt: String,
    val skillSnapshots: List<SkillSnapshot>,
    val requestedPackages: List<String>,
    val failedPackages: List<String>
)

@Serializable
data class IconPack(
    val id: String,
    val name: String,
    val prompt: String,
    val starterStyle: StarterStyle = StarterStyle.SOFT_CLAY,
    val shape: IconShape = IconShape.CIRCLE,
    val glyphScale: Float = 0.50f,
    val cornerSoftness: Float = 1.0f,
    val useWallpaperColors: Boolean = true,
    val paletteHexes: List<String> = PromptPalette.LAVENDER.hexes,
    val activeLauncher: String? = null,
    val icons: List<GeneratedIcon> = emptyList(),
    val selectedSkillIds: List<String> = emptyList(),
    val generationHistory: List<GenerationRecord> = emptyList(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
) {
    val readyCount: Int get() = icons.count { !it.isMissing && it.imagePath.isNotBlank() }
    val missingCount: Int get() = icons.count { it.isMissing || it.imagePath.isBlank() }
}

@Serializable
data class PromptDraft(
    val id: String = "active_draft",
    val name: String = "Sage Lavender",
    val prompt: String = "Minimal circular icons with bold rounded two-tone glyphs, soft sage & lavender pastel surfaces.",
    val starterStyle: StarterStyle = StarterStyle.SOFT_CLAY,
    val finish: PromptFinish = PromptFinish.SOFT_CLAY,
    val palette: PromptPalette = PromptPalette.LAVENDER,
    val customPaletteDescription: String = "Lilac, sage & sunshine gold",
    val shapeOption: PromptShapeOption = PromptShapeOption.ROUND,
    val iconShape: IconShape = IconShape.CIRCLE,
    val useWallpaperColors: Boolean = true,
    val paletteHexes: List<String> = PromptPalette.LAVENDER.hexes,
    val selectedSkillIds: List<String> = emptyList(),
    val selectedPackages: List<String> = emptyList(),
    val samplePreviewPaths: List<String> = emptyList(),
    val activeJobPackId: String? = null,
    val pendingAppPackages: List<String> = emptyList(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
) {
    fun buildGuidedSentence(): String {
        val finishWord = finish.displayName.lowercase()
        val paletteWord = when (palette) {
            PromptPalette.CUSTOM -> customPaletteDescription.ifBlank { "custom tones" }
            else -> "${palette.displayName.lowercase()} tones"
        }
        val shapeWord = when (shapeOption) {
            PromptShapeOption.ROUND -> "rounded shapes"
            PromptShapeOption.ROUNDED_SQUARE -> "rounded square shapes"
            PromptShapeOption.SQUIRCLE -> "squircle shapes"
        }
        return "An icon pack in $finishWord, with $paletteWord and $shapeWord."
    }
}

@Serializable
data class AppSettings(
    val followDynamicColor: Boolean = true,
    val outputSizePx: Int = 192,
    val autoWatchNewInstalls: Boolean = true,
    val activeProviderId: String? = null,
    val autoDescribeEnabled: Boolean = true,
    val wallpaperColorsEnabled: Boolean = true
)

@Serializable
data class BackupManifest(
    val version: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val packs: List<IconPack> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val draft: PromptDraft? = null
)

enum class BackupConflictStrategy {
    KEEP_BOTH,
    REPLACE_EXISTING
}

data class BackupInspection(
    val fileName: String,
    val manifest: BackupManifest,
    val conflictingPackNames: List<String>,
    val totalIconCount: Int
)

data class LauncherOptionInfo(
    val packageName: String,
    val displayName: String,
    val description: String,
    val isInstalled: Boolean,
    val supportsDirectApply: Boolean,
    val isActive: Boolean
)

data class GenerationProgressState(
    val packId: String = "",
    val packName: String = "",
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val failedPackages: List<String> = emptyList(),
    val currentStage: String = "",
    val liveIconPaths: List<String> = emptyList(),
    val isRunning: Boolean = false
)

enum class ProviderOrigin {
    WELCOME,
    LIBRARY,
    SETTINGS,
    DESCRIBE,
    GUIDED,
    CONNECTION_PAUSED
}

enum class SkillsOrigin {
    SETTINGS,
    PACK_SKILLS,
    DESCRIBE,
    GUIDED
}
