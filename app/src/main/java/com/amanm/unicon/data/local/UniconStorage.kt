package com.amanm.unicon.data.local

import android.content.Context
import android.graphics.BitmapFactory
import com.amanm.unicon.R
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.data.model.AppSettings
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.PromptDraft
import com.amanm.unicon.data.model.PromptPalette
import com.amanm.unicon.data.model.ProviderConfig
import com.amanm.unicon.data.model.Skill
import com.amanm.unicon.data.model.StarterStyle
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class UniconStorage(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val rootDir: File get() = context.filesDir
    private val packsFile: File get() = File(rootDir, "packs.json")
    private val skillsFile: File get() = File(rootDir, "skills.json")
    private val draftFile: File get() = File(rootDir, "draft.json")
    private val settingsFile: File get() = File(rootDir, "settings.json")
    private val providersFile: File get() = File(rootDir, "providers.json")

    val packsMediaDir: File get() = File(rootDir, "pack_icons").apply { mkdirs() }
    val previewsDir: File get() = File(rootDir, "preview_icons").apply { mkdirs() }
    val exportsDir: File get() = File(rootDir, "exports").apply { mkdirs() }
    val iconCacheDir: File get() = File(context.cacheDir, "generated_cache").apply { mkdirs() }

    fun loadSettings(): AppSettings {
        if (!settingsFile.exists()) {
            val defaults = AppSettings()
            saveSettings(defaults)
            return defaults
        }
        return runCatching {
            json.decodeFromString<AppSettings>(settingsFile.readText())
        }.getOrElse { AppSettings() }
    }

    fun saveSettings(settings: AppSettings) {
        settingsFile.writeText(json.encodeToString(settings))
    }

    fun loadProviders(): List<ProviderConfig> {
        if (!providersFile.exists()) {
            val defaults = AiProviderKind.entries.map { kind ->
                ProviderConfig(
                    id = kind.name.lowercase(),
                    kind = kind,
                    displayName = kind.displayName,
                    baseUrl = kind.defaultBaseUrl,
                    textModel = kind.defaultTextModel,
                    imageModel = kind.defaultImageModel,
                    supportsImages = kind.supportsImageGeneration,
                    supportsText = kind.supportsPromptAssistance,
                    isConnected = false
                )
            }
            saveProviders(defaults)
            return defaults
        }
        return runCatching {
            json.decodeFromString<List<ProviderConfig>>(providersFile.readText())
        }.getOrElse { emptyList() }
    }

    fun saveProviders(providers: List<ProviderConfig>) {
        providersFile.writeText(json.encodeToString(providers))
    }

    fun loadSkills(): List<Skill> {
        if (!skillsFile.exists()) {
            val builtinSource = context.getString(R.string.label_builtin_default_source)
            val defaults = listOf(
                Skill(
                    id = "skill_consistent_family",
                    name = context.getString(R.string.label_builtin_skill_family_name),
                    description = context.getString(R.string.label_builtin_skill_family_description),
                    instructions = context.getString(R.string.label_builtin_skill_family_instructions),
                    sourceLabel = builtinSource,
                    isDefault = true,
                    isBuiltIn = true
                ),
                Skill(
                    id = "skill_readable_small",
                    name = context.getString(R.string.label_builtin_skill_readable_name),
                    description = context.getString(R.string.label_builtin_skill_readable_description),
                    instructions = context.getString(R.string.label_builtin_skill_readable_instructions),
                    sourceLabel = builtinSource,
                    isDefault = true,
                    isBuiltIn = true
                )
            )
            saveSkills(defaults)
            return defaults
        }
        return runCatching {
            json.decodeFromString<List<Skill>>(skillsFile.readText())
        }.getOrElse { emptyList() }
    }

    fun saveSkills(skills: List<Skill>) {
        skillsFile.writeText(json.encodeToString(skills))
    }

    fun loadPacks(): List<IconPack> {
        if (!packsFile.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<List<IconPack>>(packsFile.readText())
        }.getOrElse { emptyList() }
    }

    fun savePacks(packs: List<IconPack>) {
        packsFile.writeText(json.encodeToString(packs))
    }

    fun loadDraft(defaultSkillIds: List<String>): PromptDraft {
        if (!draftFile.exists()) {
            val draft = PromptDraft(selectedSkillIds = defaultSkillIds)
            saveDraft(draft)
            return draft
        }
        return runCatching {
            json.decodeFromString<PromptDraft>(draftFile.readText())
        }.getOrElse { PromptDraft(selectedSkillIds = defaultSkillIds) }
    }

    fun saveDraft(draft: PromptDraft) {
        draftFile.writeText(json.encodeToString(draft))
    }

    fun packDirectory(packId: String): File {
        return File(packsMediaDir, packId).apply { mkdirs() }
    }

    fun iconFile(packId: String, packageName: String, suffix: String = ""): File {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val fileName = if (suffix.isBlank()) "$safePkg.png" else "${safePkg}_$suffix.png"
        return File(packDirectory(packId), fileName)
    }

    fun previewFile(index: Int, seed: Long): File {
        return File(previewsDir, "preview_${seed}_$index.png")
    }

    fun duplicatePackFiles(sourcePack: IconPack, newPackId: String, newName: String): IconPack {
        val targetDir = packDirectory(newPackId)
        val copiedIcons = sourcePack.icons.map { icon ->
            val newPath = if (icon.imagePath.isNotBlank() && File(icon.imagePath).exists()) {
                val dest = File(targetDir, File(icon.imagePath).name)
                File(icon.imagePath).copyTo(dest, overwrite = true)
                dest.absolutePath
            } else ""
            val newVariants = icon.variantPaths.mapNotNull { vp ->
                val f = File(vp)
                if (f.exists()) {
                    val dest = File(targetDir, f.name)
                    f.copyTo(dest, overwrite = true)
                    dest.absolutePath
                } else null
            }
            icon.copy(imagePath = newPath, variantPaths = newVariants)
        }
        return sourcePack.copy(
            id = newPackId,
            name = newName,
            activeLauncher = null,
            icons = copiedIcons,
            updatedAtEpochMs = System.currentTimeMillis()
        )
    }

    fun deletePackFiles(packId: String) {
        File(packsMediaDir, packId).deleteRecursively()
    }

    fun calculateCacheBytes(): Long {
        fun dirSize(dir: File): Long {
            if (!dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        return dirSize(iconCacheDir) + dirSize(previewsDir) + dirSize(exportsDir)
    }

    fun clearTransientCache() {
        iconCacheDir.deleteRecursively()
        iconCacheDir.mkdirs()
        previewsDir.deleteRecursively()
        previewsDir.mkdirs()
        exportsDir.deleteRecursively()
        exportsDir.mkdirs()
    }

    fun createRawSamplePreviews(
        draft: PromptDraft,
        outputSizePx: Int = 192
    ): List<String> {
        val sampleApps = listOf(
            "com.android.dialer" to "Phone",
            "com.android.camera2" to "Camera",
            "com.google.android.apps.messaging" to "Messages",
            "com.google.android.apps.maps" to "Maps",
            "com.google.android.apps.photos" to "Photos",
            "com.google.android.music" to "Music"
        )
        val seed = System.currentTimeMillis()
        return sampleApps.mapIndexed { idx, (pkg, label) ->
            val bmp = IconRenderer.renderStyledGlyphIcon(
                appLabel = label,
                packageName = pkg,
                style = draft.starterStyle,
                shape = draft.iconShape,
                paletteHexes = draft.paletteHexes,
                outputSizePx = outputSizePx,
                variantSeed = (seed % 10000).toInt() + idx
            )
            IconRenderer.savePng(bmp, previewFile(idx, seed)).absolutePath
        }
    }

    fun applyBatchStyleToPack(
        pack: IconPack,
        shape: IconShape,
        glyphScale: Float,
        cornerSoftness: Float,
        useWallpaperColors: Boolean,
        paletteHexes: List<String>,
        outputSizePx: Int
    ): IconPack {
        val updatedIcons = pack.icons.map { icon ->
            if (icon.isMissing || icon.imagePath.isBlank()) return@map icon
            val file = File(icon.imagePath)
            val source = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            val styled = if (source != null) {
                IconRenderer.shapeMaskBitmap(
                    source = source,
                    outputSizePx = outputSizePx,
                    shape = shape,
                    glyphScale = glyphScale,
                    cornerSoftness = cornerSoftness,
                    backgroundHex = if (useWallpaperColors) paletteHexes.firstOrNull() else null
                )
            } else {
                IconRenderer.renderStyledGlyphIcon(
                    appLabel = icon.appLabel,
                    packageName = icon.packageName,
                    style = pack.starterStyle,
                    shape = shape,
                    paletteHexes = paletteHexes,
                    outputSizePx = outputSizePx,
                    glyphScale = glyphScale,
                    cornerSoftness = cornerSoftness
                )
            }
            val dest = iconFile(pack.id, icon.packageName, "styled_${System.currentTimeMillis()}")
            IconRenderer.savePng(styled, dest)
            icon.copy(imagePath = dest.absolutePath)
        }
        return pack.copy(
            shape = shape,
            glyphScale = glyphScale,
            cornerSoftness = cornerSoftness,
            useWallpaperColors = useWallpaperColors,
            paletteHexes = paletteHexes,
            icons = updatedIcons,
            updatedAtEpochMs = System.currentTimeMillis()
        )
    }

    fun newPackId(): String = "pack_${UUID.randomUUID().toString().take(8)}"
}
