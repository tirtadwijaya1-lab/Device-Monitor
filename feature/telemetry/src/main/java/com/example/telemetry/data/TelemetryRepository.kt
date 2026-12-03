package com.example.telemetry.data

import android.os.Build
import com.example.network.ApiService
import com.example.network.data.DeviceContextDto
import com.example.network.data.TelemetryBatchRequestDto
import com.example.network.data.TelemetryEventDto
import com.example.security.DeviceIntegrityChecker
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock

sealed interface SyncStatus {
    data object NoSync : SyncStatus
    data class Success(val totalDataSync: Int) : SyncStatus
    data class Error(val httpCode: Int) : SyncStatus
}

@Singleton
class TelemetryRepository @Inject constructor(
    private val telemetryDAO: TelemetryDAO,
    private val telemetryApiService: ApiService,
    private val deviceIntegrityChecker: DeviceIntegrityChecker,
) {
    fun getPendingTelemetry(): Flow<Int> = telemetryDAO.countAllData()

    suspend fun insertMockEvent(
        category: String = "NETWORK_HEALTH",
        name: String = "network_latency_check",
        metricJson: String = """{"duration": 182, "status_code": 200}"""
    ) {
        val mockEvent = TelemetryEntity(
            eventId = UUID.randomUUID().toString(),
            timestamp = "",
            category = category,
            name = name,
            metricJson = metricJson,
        )

        telemetryDAO.insertTelemetry(mockEvent)
    }

    suspend fun syncTelemetry(batchLimit: Int = 20): SyncStatus {
        val pendingTelemetryData = telemetryDAO.selectData(batchLimit)
        if (pendingTelemetryData.isEmpty()) return SyncStatus.NoSync

        val telemetryPayload = TelemetryBatchRequestDto(
            batchId = UUID.randomUUID().toString(),
            sentAtUtc = Clock.System.now().toString(),
            deviceContext = DeviceContextDto(
                terminalId = "droid_mach_011",
                appVersion = "1.0",
                osVersion = "Android-${Build.VERSION.RELEASE}",
                deviceModel = Build.MODEL ?: "unknown",
                isRooted = deviceIntegrityChecker.isDeviceRooted()
            ),
            events = pendingTelemetryData.map { data ->
                TelemetryEventDto(
                    eventId = data.eventId,
                    timestampUtc = data.timestamp,
                    category = data.category,
                    name = data.name,
                    metricsJson = data.metricJson,
                )
            }
        )

        val res = telemetryApiService.sendTelemetryBatch(telemetryPayload)

        return when {
            res.isSuccess -> {
                telemetryDAO.deleteTelemetryByIds(pendingTelemetryData.map { it.id })
                SyncStatus.Success(totalDataSync = pendingTelemetryData.size)
            }

            else -> SyncStatus.Error(httpCode = res.code)
        }
    }

}
