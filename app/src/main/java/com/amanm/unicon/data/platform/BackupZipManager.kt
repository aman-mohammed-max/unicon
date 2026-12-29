package com.amanm.unicon.data.platform

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.amanm.unicon.data.local.UniconStorage
import com.amanm.unicon.data.model.BackupConflictStrategy
import com.amanm.unicon.data.model.BackupInspection
import com.amanm.unicon.data.model.BackupManifest
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.PromptDraft
import com.amanm.unicon.data.model.Skill
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ExportWriteResult(
    val fileName: String,
    val locationLabel: String,
    val shareUri: Uri,
    val iconCount: Int
)

class BackupZipManager(
    private val context: Context,
    private val storage: UniconStorage
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Exports a single pack's PNG icons (plus metadata) to a user-chosen SAF URI or Downloads.
     */
    fun exportPackImagesToUri(pack: IconPack, targetUri: Uri, fileName: String): Result<ExportWriteResult> {
        return runCatching {
            val readyIcons = pack.icons.filter { !it.isMissing && it.imagePath.isNotBlank() && File(it.imagePath).exists() }
            val tempCopy = File(storage.exportsDir, fileName)
            tempCopy.parentFile?.mkdirs()

            FileOutputStream(tempCopy).use { fos ->
                writePackImagesZip(pack, readyIcons, fos)
            }

            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                FileInputStream(tempCopy).use { input -> input.copyTo(out) }
            } ?: error("Unable to open destination file for writing.")

            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempCopy
            )
            ExportWriteResult(
                fileName = fileName,
                locationLabel = "Selected folder",
                shareUri = shareUri,
                iconCount = readyIcons.size
            )
        }
    }

    /**
     * Writes a full Unicon backup ZIP (packs, PNGs, skills, draft — NEVER API keys or OAuth tokens)
     * to a user-selected SAF URI or MediaStore Downloads.
     */
    fun exportFullBackup(
        packs: List<IconPack>,
        skills: List<Skill>,
        draft: PromptDraft?,
        targetUri: Uri? = null
    ): Result<ExportWriteResult> {
        return runCatching {
            val fileName = "Unicon-backup-${System.currentTimeMillis()}.zip"
            val tempZip = File(storage.exportsDir, fileName)
            tempZip.parentFile?.mkdirs()

            val manifest = BackupManifest(
                version = 1,
                exportedAtEpochMs = System.currentTimeMillis(),
                packs = packs.map { pack ->
                    pack.copy(
                        icons = pack.icons.map { icon ->
                            val file = File(icon.imagePath)
                            val rel = if (file.exists()) "icons/${pack.id}/${file.name}" else ""
                            icon.copy(imagePath = rel, variantPaths = emptyList())
                        }
                    )
                },
                skills = skills,
                draft = draft
            )

            FileOutputStream(tempZip).use { fos ->
                ZipOutputStream(BufferedOutputStream(fos)).use { zos ->
                    zos.putNextEntry(ZipEntry("manifest.json"))
                    zos.write(json.encodeToString(manifest).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()

                    for (pack in packs) {
                        for (icon in pack.icons) {
                            if (icon.imagePath.isBlank()) continue
                            val file = File(icon.imagePath)
                            if (file.exists()) {
                                zos.putNextEntry(ZipEntry("icons/${pack.id}/${file.name}"))
                                FileInputStream(file).use { it.copyTo(zos) }
                                zos.closeEntry()
                            }
                        }
                    }
                }
            }

            val locationLabel: String
            if (targetUri != null) {
                context.contentResolver.openOutputStream(targetUri)?.use { out ->
                    FileInputStream(tempZip).use { input -> input.copyTo(out) }
                } ?: error("Could not write backup file.")
                locationLabel = "Selected folder"
            } else {
                saveToDownloads(tempZip, fileName)
                locationLabel = "Downloads"
            }

            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempZip
            )
            ExportWriteResult(
                fileName = fileName,
                locationLabel = locationLabel,
                shareUri = shareUri,
                iconCount = packs.sumOf { it.readyCount }
            )
        }
    }

    /**
     * Validates and inspects a backup ZIP before committing anything.
     */
    fun inspectBackupZip(uri: Uri, existingPacks: List<IconPack>): Result<BackupInspection> {
        return runCatching {
            val fileName = queryDisplayName(uri) ?: "Unicon-backup.zip"
            var manifest: BackupManifest? = null

            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(BufferedInputStream(input)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory && entry.name == "manifest.json") {
                            val bytes = zis.readBytes()
                            manifest = json.decodeFromString<BackupManifest>(String(bytes, Charsets.UTF_8))
                            break
                        }
                        entry = zis.nextEntry
                    }
                }
            } ?: error("Cannot open selected backup file.")

            val parsed = manifest ?: error("Invalid Unicon backup: manifest.json is missing.")
            val existingNames = existingPacks.map { it.name.lowercase() }.toSet()
            val conflicts = parsed.packs.filter { it.name.lowercase() in existingNames }.map { it.name }
            BackupInspection(
                fileName = fileName,
                manifest = parsed,
                conflictingPackNames = conflicts,
                totalIconCount = parsed.packs.sumOf { it.icons.size }
            )
        }
    }

    /**
     * Restores packs, skills, and draft atomically from a validated backup ZIP.
     * Existing credentials are untouched; backup contains zero credentials.
     */
    fun commitBackupImport(
        uri: Uri,
        inspection: BackupInspection,
        strategy: BackupConflictStrategy,
        currentPacks: List<IconPack>,
        currentSkills: List<Skill>
    ): Result<Triple<List<IconPack>, List<Skill>, PromptDraft?>> {
        return runCatching {
            // Extract icons into staging directory first for atomic commit
            val stagingDir = File(storage.iconCacheDir, "import_stage_${System.currentTimeMillis()}").apply {
                mkdirs()
            }
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    ZipInputStream(BufferedInputStream(input)).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            if (!entry.isDirectory && entry.name.startsWith("icons/")) {
                                val normalized = entry.name.removePrefix("icons/")
                                val outFile = File(stagingDir, normalized)
                                // Guard against Zip Slip
                                if (!outFile.canonicalPath.startsWith(stagingDir.canonicalPath)) {
                                    error("Unsafe ZIP entry path: ${entry.name}")
                                }
                                outFile.parentFile?.mkdirs()
                                FileOutputStream(outFile).use { fos -> zis.copyTo(fos) }
                            }
                            entry = zis.nextEntry
                        }
                    }
                } ?: error("Unable to read backup archive.")

                val updatedPacks = currentPacks.toMutableList()
                for (incoming in inspection.manifest.packs) {
                    val existingIndex = updatedPacks.indexOfFirst {
                        it.name.equals(incoming.name, ignoreCase = true)
                    }
                    val targetPackId = if (existingIndex >= 0 && strategy == BackupConflictStrategy.REPLACE_EXISTING) {
                        updatedPacks[existingIndex].id
                    } else if (updatedPacks.any { it.id == incoming.id }) {
                        storage.newPackId()
                    } else {
                        incoming.id
                    }

                    val targetName = if (existingIndex >= 0 && strategy == BackupConflictStrategy.KEEP_BOTH) {
                        uniqueCopyName(incoming.name, updatedPacks.map { it.name })
                    } else {
                        incoming.name
                    }

                    val destDir = storage.packDirectory(targetPackId)
                    val restoredIcons = incoming.icons.map { icon ->
                        val rel = icon.imagePath.removePrefix("icons/")
                        val staged = if (rel.isNotBlank()) File(stagingDir, rel) else null
                        val finalPath = if (staged != null && staged.exists()) {
                            val dest = File(destDir, staged.name)
                            staged.copyTo(dest, overwrite = true)
                            dest.absolutePath
                        } else ""
                        icon.copy(
                            imagePath = finalPath,
                            isMissing = finalPath.isBlank()
                        )
                    }

                    val restoredPack = incoming.copy(
                        id = targetPackId,
                        name = targetName,
                        activeLauncher = null,
                        icons = restoredIcons,
                        updatedAtEpochMs = System.currentTimeMillis()
                    )

                    if (existingIndex >= 0 && strategy == BackupConflictStrategy.REPLACE_EXISTING) {
                        updatedPacks[existingIndex] = restoredPack
                    } else {
                        updatedPacks.add(0, restoredPack)
                    }
                }

                val mergedSkills = currentSkills.toMutableList()
                for (skill in inspection.manifest.skills) {
                    if (mergedSkills.none { it.id == skill.id || it.name.equals(skill.name, ignoreCase = true) }) {
                        mergedSkills.add(skill)
                    }
                }

                Triple(updatedPacks, mergedSkills, inspection.manifest.draft)
            } finally {
                stagingDir.deleteRecursively()
            }
        }
    }

    fun buildShareIntent(uri: Uri, title: String): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, title)
    }

    private fun writePackImagesZip(
        pack: IconPack,
        icons: List<com.amanm.unicon.data.model.GeneratedIcon>,
        out: OutputStream
    ) {
        ZipOutputStream(BufferedOutputStream(out)).use { zos ->
            val metadata = json.encodeToString(pack.copy(icons = icons))
            zos.putNextEntry(ZipEntry("pack.json"))
            zos.write(metadata.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            for (icon in icons) {
                val file = File(icon.imagePath)
                if (file.exists()) {
                    zos.putNextEntry(ZipEntry("png/${icon.packageName}.png"))
                    FileInputStream(file).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
    }

    private fun saveToDownloads(sourceFile: File, displayName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Unicon")
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Failed to create file in Downloads.")
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(sourceFile).use { it.copyTo(out) }
            } ?: error("Failed to write to Downloads.")
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }

    private fun uniqueCopyName(baseName: String, existing: List<String>): String {
        val lower = existing.map { it.lowercase() }.toSet()
        var candidate = "$baseName (Imported)"
        var n = 2
        while (candidate.lowercase() in lower) {
            candidate = "$baseName (Imported $n)"
            n++
        }
        return candidate
    }
}
