package com.example.telemetry.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import com.example.telemetry.data.SyncStatus
import com.example.telemetry.data.TelemetryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLPeerUnverifiedException

@HiltWorker
class TelemetrySyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workParam: WorkerParameters,
    private val telemetryRepository: TelemetryRepository,
) : CoroutineWorker(appContext, workParam) {

    /** Schedule Worker Function */
    companion object {
        private val TAG: String = TelemetrySyncWorker::class.java.simpleName

        fun registerWorker(context: Context) {
            val periodicWorkRequest = PeriodicWorkRequestBuilder<TelemetrySyncWorker>(
                15,
                TimeUnit.MINUTES
            ).setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            ).setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                TAG, ExistingPeriodicWorkPolicy.KEEP, periodicWorkRequest
            )
        }

        fun triggerSync(context: Context): UUID {
            val oneTimeRequest = OneTimeWorkRequestBuilder<TelemetrySyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                ).build()

            WorkManager.getInstance(context).enqueue(oneTimeRequest)
            return oneTimeRequest.id
        }

        fun checkStatus(context: Context, workId: UUID): Flow<String> {
            return WorkManager.getInstance(context).getWorkInfoByIdFlow(workId).map { info ->
                when (info?.state) {
                    WorkInfo.State.ENQUEUED -> "Queued (waiting for network)..."
                    WorkInfo.State.RUNNING -> "Syncing batch over pinned HTTPS..."
                    WorkInfo.State.SUCCEEDED -> "Sync Succeeded (200 OK)"
                    WorkInfo.State.FAILED -> "Sync Failed (Check SSL Pin or endpoint)"
                    WorkInfo.State.BLOCKED -> "Blocked"
                    WorkInfo.State.CANCELLED -> "Cancelled"
                    null -> "Idle"
                }
            }
        }
    }


    /** Worker Impl */
    override suspend fun doWork(): Result {
        if (runAttemptCount > 3) return Result.failure()

        return try {
            val syncResult = telemetryRepository.syncTelemetry()

            when (syncResult) {
                is SyncStatus.NoSync,
                is SyncStatus.Success -> Result.success()

                is SyncStatus.Error -> Result.failure()
            }
        } catch (_: SSLPeerUnverifiedException) {
            Result.failure()
        } catch (_: IOException) {
            Result.retry()
        }
    }

}
