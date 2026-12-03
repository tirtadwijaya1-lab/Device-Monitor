package com.example.devicemonitor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    viewModel: HomeViewModel
) {
    val pendingCount by viewModel.pendingTelemetryData.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Device Monitor App",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            /* Security Status Card */
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        if (viewModel.isRooted)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = if (viewModel.isRooted)
                            "SECURITY ALERT: Rooted Device Detected"
                        else
                            "Device Integrity: Verified Safe",
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Pinned Host: ${viewModel.hostname}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Active Pin: ${viewModel.activeCertPin}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            /* Room Queue & WorkManager Status Card */
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Queued Events in Room DB: $pendingCount",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Worker Status: $syncStatus", style = MaterialTheme.typography.bodyMedium)
                }
            }

            /* Demo Controls */
            Button(
                onClick = { viewModel.onGenerateMockEvent() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isRooted
            ) {
                Text("1. Record Mock Telemetry Event")
            }

            OutlinedButton(
                onClick = { viewModel.onTriggerSync() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isRooted
            ) {
                Text("2. Trigger WorkManager Sync Now")
            }

        }
    }
}
