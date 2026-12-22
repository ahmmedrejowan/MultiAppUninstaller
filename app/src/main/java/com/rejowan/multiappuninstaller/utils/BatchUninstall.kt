package com.rejowan.multiappuninstaller.utils

import android.content.pm.PackageInfo

/**
 * The apps a batch uninstall is for: every selected app, whether or not the search shows
 * it at the moment. The confirmation lists exactly this, and exactly this is uninstalled.
 */
fun appsToUninstall(installed: List<PackageInfo>, selected: Set<String>): List<PackageInfo> =
    installed.filter { it.packageName in selected }
