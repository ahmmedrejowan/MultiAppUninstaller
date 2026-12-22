package com.rejowan.multiappuninstaller.utils

import android.content.pm.PackageInfo
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class BatchUninstallTest {

    private fun app(name: String) = mockk<PackageInfo>().also { it.packageName = name }

    private val installed = listOf(app("maps"), app("mail"), app("notes"))

    @Test
    fun `what is still on the phone is named, however the batch ended`() {
        val left = stillInstalled(listOf("maps", "mail")) { it == "mail" }

        assertEquals(listOf("mail"), left)
    }

    @Test
    fun `this app is uninstalled last`() {
        val apps = listOf(app("uninstaller"), app("maps"), app("mail"))

        val list = appsToUninstall(apps, setOf("uninstaller", "maps", "mail"), "uninstaller")

        assertEquals(listOf("maps", "mail", "uninstaller"), list.map { it.packageName })
    }

    @Test
    fun `every selected app is listed, whatever a search is showing`() {
        val list = appsToUninstall(installed, setOf("maps", "notes"), "uninstaller")

        assertEquals(listOf("maps", "notes"), list.map { it.packageName })
    }

    @Test
    fun `a selected app that has gone meanwhile is not listed`() {
        val list = appsToUninstall(installed, setOf("mail", "removed"), "uninstaller")

        assertEquals(listOf("mail"), list.map { it.packageName })
    }
}
