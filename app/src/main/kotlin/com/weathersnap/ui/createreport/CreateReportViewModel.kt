package com.weathersnap.ui.createreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.data.repository.ReportRepository
import com.weathersnap.domain.model.Report
import com.weathersnap.domain.model.WeatherData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateReportUiState>(CreateReportUiState.Idle)
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    fun saveReport(
        weatherData: WeatherData,
        imagePath: String,
        originalSizeBytes: Long,
        compressedSizeBytes: Long,
        notes: String
    ) {
        viewModelScope.launch {
            _uiState.value = CreateReportUiState.Saving
            val report = Report(
                cityName = weatherData.cityName,
                country = weatherData.country,
                temperature = weatherData.temperature,
                condition = weatherData.condition,
                humidity = weatherData.humidity,
                windSpeed = weatherData.windSpeed,
                pressure = weatherData.pressure,
                imagePath = imagePath,
                originalSizeBytes = originalSizeBytes,
                compressedSizeBytes = compressedSizeBytes,
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            reportRepository.saveReport(report)
                .onSuccess { _uiState.value = CreateReportUiState.Success }
                .onFailure { e ->
                    _uiState.value =
                        CreateReportUiState.Error(e.message ?: "Failed to save report")
                }
        }
    }

    fun resetState() {
        _uiState.value = CreateReportUiState.Idle
    }
}
