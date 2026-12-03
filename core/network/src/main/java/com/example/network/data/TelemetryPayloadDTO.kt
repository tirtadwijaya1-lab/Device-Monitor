package com.example.network.data

import com.google.gson.annotations.SerializedName

data class TelemetryBatchRequestDto(
    @SerializedName("batch_id") val batchId: String,
    @SerializedName("sent_at_utc") val sentAtUtc: String,
    @SerializedName("device_context") val deviceContext: DeviceContextDto,
    @SerializedName("events") val events: List<TelemetryEventDto>
)

data class DeviceContextDto(
    @SerializedName("terminal_id") val terminalId: String,
    @SerializedName("app_version") val appVersion: String,
    @SerializedName("os_version") val osVersion: String,
    @SerializedName("device_model") val deviceModel: String,
    @SerializedName("is_rooted") val isRooted: Boolean
)

data class TelemetryEventDto(
    @SerializedName("event_id") val eventId: String,
    @SerializedName("timestamp_utc") val timestampUtc: String,
    @SerializedName("category") val category: String,
    @SerializedName("name") val name: String,
    @SerializedName("metrics_json") val metricsJson: String
)
