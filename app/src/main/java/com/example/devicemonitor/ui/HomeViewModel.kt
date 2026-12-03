package com.example.devicemonitor.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.security.CertificatePinProvider
import com.example.security.DeviceIntegrityChecker
import com.example.telemetry.data.TelemetryRepository
import com.example.telemetry.worker.TelemetrySyncWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val telemetryRepository: TelemetryRepository,
    deviceIntegrityChecker: DeviceIntegrityChecker,
    certificatePinProvider: CertificatePinProvider
) : ViewModel() {
    /**
     * perform root detection and
     * shows SSL certificate
     * */
    val isRooted = deviceIntegrityChecker.isDeviceRooted()
    val hostname = certificatePinProvider.getHostname()
    val activeCertPin = certificatePinProvider.getSha256Pin().take(16) + "...."

    val pendingTelemetryData = telemetryRepository.getPendingTelemetry().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000), 0
    )

    private val _syncStatus = MutableStateFlow("Idle (15 minutes sync schedule active)")
    val syncStatus = _syncStatus.asStateFlow()

    private var jobStatus: Job? = null

    fun onGenerateMockEvent() {
        viewModelScope.launch { telemetryRepository.insertMockEvent() }
    }

    fun onTriggerSync() {
        val workId = TelemetrySyncWorker.triggerSync(context = appContext)
        jobStatus?.cancel()
        jobStatus = viewModelScope.launch {
            TelemetrySyncWorker.checkStatus(appContext, workId).collect {
                _syncStatus.value = it
            }
        }
    }

}
