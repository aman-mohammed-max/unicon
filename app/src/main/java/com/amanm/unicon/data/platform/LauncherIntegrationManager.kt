package com.amanm.unicon.data.platform

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.LauncherOptionInfo
import java.io.File

class LauncherIntegrationManager(private val context: Context) {

    data class LauncherCandidate(
        val packageName: String,
        val displayName: String,
        val supportsDirectApply: Boolean,
        val applyAction: String? = null
    )

    private val knownLaunchers = listOf(
        LauncherCandidate(
            packageName = "app.lawnchair",
            displayName = "Lawnchair",
            supportsDirectApply = true,
            applyAction = "ch.deletescape.lawnchair.APPLY_ICONS"
        ),
        LauncherCandidate(
            packageName = "com.teslacoilsw.launcher",
            displayName = "Nova Launcher",
            supportsDirectApply = true,
            applyAction = "com.teslacoilsw.launcher.APPLY_ICON_THEME"
        ),
        LauncherCandidate(
            packageName = "bitpit.launcher",
            displayName = "Niagara Launcher",
            supportsDirectApply = true,
            applyAction = "bitpit.launcher.APPLY_ICONS"
        ),
        LauncherCandidate(
            packageName = "com.google.android.apps.nexuslauncher",
            displayName = "Pixel Launcher",
            supportsDirectApply = false
        )
    )

    fun getAvailableLaunchers(activeLauncher: String?): List<LauncherOptionInfo> {
        val pm = context.packageManager
        val installedHomePackages = queryHomePackages(pm)

        val candidates = knownLaunchers.map { candidate ->
            val installed = isPackageInstalled(pm, candidate.packageName) ||
                installedHomePackages.contains(candidate.packageName)
            val isActive = activeLauncher == candidate.displayName ||
                (candidate.packageName == "app.lawnchair" && activeLauncher == "Lawnchair 14")
            val desc = when {
                !candidate.supportsDirectApply ->
                    if (installed) "Installed · Pinned shortcuts only (no pack API)" else "Pixel Launcher supports single-app pinned shortcuts only"
                isActive -> "Detected on device · Active"
                installed -> "Detected on device · Direct apply"
                else -> "Supported icon-pack launcher"
            }
            LauncherOptionInfo(
                packageName = candidate.packageName,
                displayName = candidate.displayName,
                description = desc,
                isInstalled = installed,
                supportsDirectApply = candidate.supportsDirectApply,
                isActive = isActive
            )
        }

        val knownSet = knownLaunchers.map { it.packageName }.toSet()
        val extraInstalled = installedHomePackages
            .filterNot { it in knownSet }
            .map { pkg ->
                val label = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                }.getOrDefault(pkg)
                LauncherOptionInfo(
                    packageName = pkg,
                    displayName = label,
                    description = "Installed launcher · Shortcut / theme settings",
                    isInstalled = true,
                    supportsDirectApply = false,
                    isActive = activeLauncher == label
                )
            }

        return candidates + extraInstalled
    }

    fun getDefaultHomePackage(): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val ri = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return ri?.activityInfo?.packageName
    }

    /**
     * Attempts to launch a supported third-party launcher's theme/icon apply screen
     * or open its app/home settings. Returns a user-facing status result.
     */
    fun applyToLauncher(launcher: LauncherOptionInfo, pack: IconPack): Result<String> {
        if (!launcher.supportsDirectApply) {
            return Result.failure(
                UnsupportedOperationException(
                    "${launcher.displayName} does not support third-party icon packs. Use single-app pinned shortcuts or switch to a supported launcher."
                )
            )
        }
        val pm = context.packageManager
        val candidate = knownLaunchers.firstOrNull { it.packageName == launcher.packageName }

        // First try launcher's explicit apply action if handled
        val actionIntent = candidate?.applyAction?.let { action ->
            Intent(action).apply {
                `package` = launcher.packageName
                putExtra("packageName", context.packageName)
                putExtra("packName", pack.name)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        if (actionIntent != null && actionIntent.resolveActivity(pm) != null) {
            context.startActivity(actionIntent)
            return Result.success("Opened ${launcher.displayName} theme picker")
        }

        // Fall back to opening the launcher itself if installed
        val launchIntent = pm.getLaunchIntentForPackage(launcher.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return if (launchIntent != null) {
            context.startActivity(launchIntent)
            Result.success(
                "Opened ${launcher.displayName}. Note: full icon-pack APK registration requires exporting an installable pack; individual icons can also be pinned or saved as PNGs."
            )
        } else {
            Result.failure(IllegalStateException("${launcher.displayName} is not installed on this device."))
        }
    }

    fun isPinShortcutSupported(): Boolean {
        return ShortcutManagerCompat.isRequestPinShortcutSupported(context)
    }

    /**
     * Creates a pinned home-screen shortcut for a single app using its custom Unicon icon.
     * Android shows a system confirmation sheet and creates a separate shortcut (does not replace original app icon).
     */
    fun requestPinnedAppShortcut(icon: GeneratedIcon): Result<String> {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            return Result.failure(IllegalStateException("Your current launcher does not support pinned shortcuts."))
        }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(icon.packageName)
            ?: return Result.failure(IllegalStateException("Cannot launch ${icon.appLabel}."))

        val file = File(icon.imagePath)
        val bitmap = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        val shortcutIcon = if (bitmap != null) {
            IconCompat.createWithBitmap(bitmap)
        } else {
            IconCompat.createWithResource(context, android.R.drawable.sym_def_app_icon)
        }

        val shortcut = ShortcutInfoCompat.Builder(context, "unicon_${icon.packageName}_${System.currentTimeMillis()}")
            .setShortLabel(icon.appLabel.take(25))
            .setLongLabel(icon.appLabel)
            .setIcon(shortcutIcon)
            .setIntent(launchIntent)
            .build()

        val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        return if (requested) {
            Result.success("Confirm the Android prompt to add ${icon.appLabel} to your home screen.")
        } else {
            Result.failure(IllegalStateException("Android could not request a pinned shortcut for ${icon.appLabel}."))
        }
    }

    private fun queryHomePackages(pm: PackageManager): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { it.activityInfo?.packageName }
            .toSet()
    }

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean {
        return runCatching { pm.getPackageInfo(packageName, 0) }.isSuccess
    }
}
