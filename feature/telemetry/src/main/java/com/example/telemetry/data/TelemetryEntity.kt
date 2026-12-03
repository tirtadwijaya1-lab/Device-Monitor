package com.example.telemetry.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "telemetry_event")
data class TelemetryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: String,
    val timestamp: String,
    val category: String,
    val name: String,
    val metricJson: String
)
