package com.example.telemetry.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface TelemetryDAO {
    @Query("select * from telemetry_event order by id asc limit :rowLimit")
    suspend fun selectData(rowLimit: Int): List<TelemetryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTelemetry(event: TelemetryEntity)

    @Query("delete from telemetry_event where id in (:rowIds)")
    suspend fun deleteTelemetryByIds(rowIds: List<Int>)

    @Query("select count(*) from telemetry_event")
    fun countAllData(): Flow<Int>
}

@Database(entities = [TelemetryEntity::class], version = 1, exportSchema = false)
abstract class TelemetryDB : RoomDatabase() {
    abstract fun telemetryDAO(): TelemetryDAO
}
