package com.francikcss74.informacionsd.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.francikcss74.informacionsd.StorageViewModel
import com.francikcss74.informacionsd.VolumeUiModel
import com.francikcss74.informacionsd.storage.EstimateResult
import com.francikcss74.informacionsd.storage.UnavailableReason
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageScreen(viewModel: StorageViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Info SD") },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Memoria interna y tarjetas SD",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = viewModel::refresh,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uiState.isLoading) "Actualizando..." else "Actualizar")
            }
            Spacer(modifier = Modifier.height(16.dp))
            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (uiState.volumes.isEmpty() && !uiState.isLoading && uiState.errorMessage == null) {
                Text("No se encontraron volúmenes de almacenamiento.")
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.volumes, key = { it.volume.id }) { volume ->
                    StorageVolumeCard(volume = volume)
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "La vida útil mostrada es una estimación hasta quedarse sin espacio. No mide el desgaste físico de la tarjeta SD.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            uiState.lastUpdatedMillis?.let { timestamp ->
                Text(
                    text = "Actualizado: ${formatTimestamp(timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StorageVolumeCard(volume: VolumeUiModel) {
    val storage = volume.volume

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = storage.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = storage.kindLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Estado: ${storage.stateLabel}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Ruta: ${storage.path}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { storage.usedFraction },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "${FileSizeFormatter.format(storage.usedBytes)} usados de ${FileSizeFormatter.format(storage.totalBytes)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Libre: ${FileSizeFormatter.format(storage.freeBytes)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = estimateText(volume.estimateResult),
                style = MaterialTheme.typography.bodySmall
            )
            (volume.estimateResult as? EstimateResult.Available)?.let { available ->
                Text(
                    text = "Consumo medio: ${FileSizeFormatter.format(available.estimate.consumptionBytesPerDay.toLong())}/día · ${available.estimate.sampleCount} mediciones",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (storage.isRemovable) {
                Text(
                    text = "El desgaste físico de la tarjeta SD no está disponible en Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun estimateText(result: EstimateResult): String {
    return when (result) {
        is EstimateResult.Available -> {
            val estimate = result.estimate
            if (estimate.remainingDays <= 0.0) {
                "Sin espacio libre."
            } else {
                "Vida útil estimada: ${FileSizeFormatter.formatDuration(estimate.remainingDays)} hasta quedarse sin espacio."
            }
        }

        is EstimateResult.Unavailable -> when (result.reason) {
            UnavailableReason.NO_HISTORY -> "Abre la app otra vez más tarde para registrar el consumo."
            UnavailableReason.INSUFFICIENT_TIME -> "Necesitamos al menos 1 hora entre mediciones para estimar."
            UnavailableReason.NO_CONSUMPTION -> "Aún no hay suficiente consumo registrado para estimar."
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(timestamp))
}
