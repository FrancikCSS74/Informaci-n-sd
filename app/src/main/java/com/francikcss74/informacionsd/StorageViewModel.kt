package com.francikcss74.informacionsd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.francikcss74.informacionsd.storage.EstimateResult
import com.francikcss74.informacionsd.storage.StorageEstimateCalculator
import com.francikcss74.informacionsd.storage.StorageHistory
import com.francikcss74.informacionsd.storage.StorageRepository
import com.francikcss74.informacionsd.storage.StorageVolumeInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class VolumeUiModel(
    val volume: StorageVolumeInfo,
    val estimateResult: EstimateResult
)

data class StorageUiState(
    val volumes: List<VolumeUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastUpdatedMillis: Long? = null
)

class StorageViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StorageRepository(application)
    private val history = StorageHistory(application)
    private val _uiState = MutableStateFlow(StorageUiState())
    val uiState: StateFlow<StorageUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = withContext(Dispatchers.IO) {
                    val now = System.currentTimeMillis()
                    val volumes = repository.readVolumes().map { volume ->
                        history.recordSample(volume.id, volume.freeBytes, now)
                        val estimateResult = StorageEstimateCalculator.calculate(history.samples(volume.id))
                        VolumeUiModel(volume, estimateResult)
                    }
                    volumes to now
                }
                _uiState.value = StorageUiState(
                    volumes = result.first,
                    isLoading = false,
                    lastUpdatedMillis = result.second
                )
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se pudo leer el almacenamiento del teléfono."
                    )
                }
            }
        }
    }
}
