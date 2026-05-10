package com.weathersnap.ui.createreport

sealed class CreateReportUiState {
    object Idle : CreateReportUiState()
    object Saving : CreateReportUiState()
    object Success : CreateReportUiState()
    data class Error(val message: String) : CreateReportUiState()
}
