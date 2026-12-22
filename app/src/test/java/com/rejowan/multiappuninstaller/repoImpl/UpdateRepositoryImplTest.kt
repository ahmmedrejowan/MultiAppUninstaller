package com.rejowan.multiappuninstaller.repoImpl

import com.rejowan.multiappuninstaller.data.UpdatePrefHelper
import com.rejowan.multiappuninstaller.data.UpdateState
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.HttpURLConnection

class UpdateRepositoryImplTest {

    private val prefs = mockk<UpdatePrefHelper>(relaxed = true)

    private fun assertNotCounted(connection: () -> HttpURLConnection) = runBlocking {
        val repository = UpdateRepositoryImpl(prefs) { connection() }

        repository.runCheck("1.0.0")

        assertTrue(repository.updateState.value is UpdateState.Error)
        coVerify(exactly = 0) { prefs.setLastCheckTime(any()) }
    }

    @Test
    fun `a check without a network does not count as checked`() =
        assertNotCounted { throw IOException("offline") }

    @Test
    fun `a check the server refuses does not count as checked`() {
        val connection = mockk<HttpURLConnection>(relaxed = true)
        every { connection.responseCode } returns 503
        assertNotCounted { connection }
    }
}
