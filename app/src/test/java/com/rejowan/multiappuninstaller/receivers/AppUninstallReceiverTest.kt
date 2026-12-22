package com.rejowan.multiappuninstaller.receivers

import android.content.Context
import android.content.Intent
import android.net.Uri
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class AppUninstallReceiverTest {

    private val removed = mutableListOf<String>()
    private val receiver = AppUninstallReceiver { removed += it }

    private fun broadcast(replacing: Boolean) {
        val uri = mockk<Uri> { every { schemeSpecificPart } returns "com.example.app" }
        val intent = mockk<Intent>()
        every { intent.action } returns Intent.ACTION_PACKAGE_REMOVED
        every { intent.data } returns uri
        every { intent.getBooleanExtra(Intent.EXTRA_REPLACING, false) } returns replacing
        receiver.onReceive(mockk<Context>(), intent)
    }

    @Test
    fun `an app being updated is not reported as uninstalled`() {
        broadcast(replacing = true)

        assertEquals(emptyList<String>(), removed)
    }

    @Test
    fun `an uninstalled app is reported`() {
        broadcast(replacing = false)

        assertEquals(listOf("com.example.app"), removed)
    }
}
