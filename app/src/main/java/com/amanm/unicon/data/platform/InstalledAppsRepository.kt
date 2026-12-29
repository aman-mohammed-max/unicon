package com.amanm.unicon.data.platform

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.amanm.unicon.data.model.InstalledAppInfo

class InstalledAppsRepository(private val context: Context) {

    fun queryLaunchableApps(themedPackages: Set<String> = emptySet()): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)

        val seen = HashSet<String>()
        val apps = mutableListOf<InstalledAppInfo>()
        for (ri in resolveInfos) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val label = ri.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
            val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull()
            val category = classifyApp(pkg, appInfo)
            apps += InstalledAppInfo(
                packageName = pkg,
                label = label,
                category = category,
                isThemed = pkg in themedPackages
            )
        }
        return apps.sortedBy { it.label.lowercase() }
    }

    private fun classifyApp(packageName: String, appInfo: ApplicationInfo?): String {
        val lower = packageName.lowercase()
        return when {
            lower.startsWith("com.google.") -> "Google"
            lower.contains("whatsapp") || lower.contains("discord") ||
                lower.contains("instagram") || lower.contains("telegram") ||
                lower.contains("signal") || lower.contains("slack") ||
                lower.contains("messaging") || lower.contains("reddit") -> "Social"
            appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 -> "System"
            else -> "Other"
        }
    }
}
