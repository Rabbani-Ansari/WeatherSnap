package com.weathersnap.ui.reports

import com.weathersnap.domain.model.Report

sealed class ReportsUiState {
    object Loading : ReportsUiState()
    object Empty : ReportsUiState()
    data class Success(val reports: List<Report>) : ReportsUiState()
}
