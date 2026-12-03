package com.example.telemetry

import com.example.network.ApiService
import com.example.network.TelemetryApiService
import com.example.security.DeviceIntegrityChecker
import com.example.telemetry.data.SyncStatus
import com.example.telemetry.data.TelemetryDAO
import com.example.telemetry.data.TelemetryEntity
import com.example.telemetry.data.TelemetryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class TelemetryRepositoryTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var telemetryDAO: TelemetryDAO
    private lateinit var deviceIntegrityChecker: DeviceIntegrityChecker
    private lateinit var telemetryRepository: TelemetryRepository

    @Before
    fun setupTelemetryRepositoryTest() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        telemetryDAO = mockk(relaxed = true)

        deviceIntegrityChecker = mockk()
        every { deviceIntegrityChecker.isDeviceRooted() } returns false

        val testTelemetryApiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(TelemetryApiService::class.java)

        val testApiServices = ApiService(testTelemetryApiService)
        telemetryRepository =
            TelemetryRepository(
                telemetryDAO,
                testApiServices,
                deviceIntegrityChecker
            )
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `syncTelemetry uploads pending telemetry and clear them locally on HTTP 200`() = runTest {
        val pendingTelemetry = listOf(
            TelemetryEntity(
                11,
                "event_01",
                "2026-12-02T17:57:00Z",
                "SECURITY",
                "check",
                "{}"
            )
        )

        /** get every pending telemetry */
        coEvery { telemetryDAO.selectData(any()) } returns pendingTelemetry

        /** set success response (200) */
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"status":"ok"}"""))

        /** perform sync telemetry */
        val testStatus = telemetryRepository.syncTelemetry()

        /** verify success request */
        assertEquals(SyncStatus.Success(totalDataSync = 1), testStatus)
        coVerify(exactly = 1) { telemetryDAO.deleteTelemetryByIds(listOf(11)) }
        assertEquals(1, mockWebServer.requestCount)
    }

}