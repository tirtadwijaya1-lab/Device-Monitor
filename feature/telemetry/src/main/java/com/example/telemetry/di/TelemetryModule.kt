package com.example.telemetry.di

import android.content.Context
import androidx.room.Room
import com.example.telemetry.data.TelemetryDAO
import com.example.telemetry.data.TelemetryDB
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TelemetryModule {
    @Provides
    @Singleton
    fun provideTelemetryDB(@ApplicationContext appContext: Context): TelemetryDB {
        return Room.databaseBuilder(
            appContext,
            TelemetryDB::class.java,
            "telemetry_queue.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideTelemetryDAO(telemetryDB: TelemetryDB): TelemetryDAO {
        return telemetryDB.telemetryDAO()
    }
}
