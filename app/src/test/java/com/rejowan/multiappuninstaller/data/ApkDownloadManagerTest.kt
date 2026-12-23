package com.rejowan.multiappuninstaller.data

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.database.Cursor
import android.net.Uri
import androidx.core.content.ContextCompat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ApkDownloadManagerTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val context = mockk<Context>(relaxed = true)
    private val downloads = mockk<DownloadManager>()
    private val cursor = mockk<Cursor>(relaxed = true)

    @Before
    fun setup() {
        mockkStatic(ContextCompat::class)
        mockkStatic(Uri::class)
        mockkConstructor(DownloadManager.Request::class)
        mockkConstructor(DownloadManager.Query::class)
        every {
            anyConstructed<DownloadManager.Query>().setFilterById(*anyLongVararg())
        } answers { self as DownloadManager.Query }
        every {
            ContextCompat.getSystemService(context, DownloadManager::class.java)
        } returns downloads
        every {
            ContextCompat.registerReceiver(
                context, any<BroadcastReceiver>(), any<IntentFilter>(), any()
            )
        } returns null
        every { Uri.parse(any()) } returns mockk<Uri>(relaxed = true)
        val request = mockk<DownloadManager.Request>()
        every { anyConstructed<DownloadManager.Request>().setTitle(any()) } returns request
        every { anyConstructed<DownloadManager.Request>().setDescription(any()) } returns request
        every {
            anyConstructed<DownloadManager.Request>().setNotificationVisibility(any())
        } returns request
        every {
            anyConstructed<DownloadManager.Request>()
                .setDestinationInExternalFilesDir(any(), any(), any())
        } returns request
        every { anyConstructed<DownloadManager.Request>().setAllowedOverMetered(any()) } returns request
        every { anyConstructed<DownloadManager.Request>().setAllowedOverRoaming(any()) } returns request
        every { context.getExternalFilesDir(null) } returns folder.root
        every { downloads.enqueue(any()) } returns 7L
        every { downloads.query(any()) } returns cursor
    }

    @After
    fun tearDown() = unmockkAll()

    private fun status(value: Int) {
        every { cursor.moveToFirst() } returns true
        every { cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS) } returns 1
        every { cursor.getInt(1) } returns value
    }

    private fun download() =
        ApkDownloadManager(context).downloadApk("https://example.invalid/a.apk", "a.apk")

    /** Everything the download reports; times out if it never finishes. */
    private fun states() = runBlocking { withTimeout(5_000) { download().toList() } }

    @Test(timeout = 20_000)
    fun `watching ends when the download fails`() {
        status(DownloadManager.STATUS_FAILED)

        val states = states()

        assertEquals(ApkDownloadManager.DownloadState.Failed::class, states.last()::class)
        verify { context.unregisterReceiver(any()) }
    }

    @Test(timeout = 20_000)
    fun `watching ends when the download succeeds`() {
        status(DownloadManager.STATUS_SUCCESSFUL)
        every { cursor.getString(any()) } returns null

        val states = states()

        assertEquals(ApkDownloadManager.DownloadState.Completed::class, states.last()::class)
        verify { context.unregisterReceiver(any()) }
    }

    @Test(timeout = 20_000)
    fun `watching ends when the download is cancelled`() {
        every { cursor.moveToFirst() } returns false

        assertEquals(ApkDownloadManager.DownloadState.Cancelled, states().last())
        verify { context.unregisterReceiver(any()) }
    }

    @Test(timeout = 20_000)
    fun `the receiver is unregistered when nobody is watching any more`() {
        status(DownloadManager.STATUS_RUNNING)

        runBlocking { withTimeout(5_000) { download().first() } }

        verify(timeout = 2_000) { context.unregisterReceiver(any()) }
    }
}
