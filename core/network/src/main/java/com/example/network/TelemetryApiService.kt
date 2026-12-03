package com.example.network

import com.example.network.data.NetworkResponse
import com.example.network.data.TelemetryBatchRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import javax.inject.Inject
import javax.inject.Singleton

interface TelemetryApiService {
    @POST("post")
    suspend fun sendTelemetry(
        @Body payload: TelemetryBatchRequestDto
    ): Response<Unit>
}

@Singleton
class ApiService @Inject constructor(
    private val telemetryApiService: TelemetryApiService
) {
    suspend fun sendTelemetryBatch(payload: TelemetryBatchRequestDto): NetworkResponse {
        val response = telemetryApiService.sendTelemetry(payload)
        return NetworkResponse(
            isSuccess = response.isSuccessful,
            code = response.code()
        )
    }
}
