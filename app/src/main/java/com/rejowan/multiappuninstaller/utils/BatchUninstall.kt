package com.rejowan.multiappuninstaller.utils

import android.content.pm.PackageManager
import android.content.pm.PackageInfo

/**
 * The apps a batch uninstall is for: every selected app, whether or not the search shows
 * it at the moment. The confirmation lists exactly this, and exactly this is uninstalled.
 * This app, if selected, comes last: removing it ends the batch.
 */
fun appsToUninstall(
    installed: List<PackageInfo>,
    selected: Set<String>,
    ownPackage: String
): List<PackageInfo> = installed
    .filter { it.packageName in selected }
    .sortedBy { it.packageName == ownPackage }

/** The apps of a batch that the phone still has: cancelled, failed or never asked about. */
fun stillInstalled(batch: List<String>, isInstalled: (String) -> Boolean): List<String> =
    batch.filter(isInstalled)

fun PackageManager.has(packageName: String): Boolean = try {
    getApplicationInfo(packageName, 0)
    true
} catch (_: PackageManager.NameNotFoundException) {
    false
}
