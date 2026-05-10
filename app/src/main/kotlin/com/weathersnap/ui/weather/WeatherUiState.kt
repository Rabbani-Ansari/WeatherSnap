package com.weathersnap.ui.weather

import com.weathersnap.domain.model.CityResult
import com.weathersnap.domain.model.WeatherData

sealed class WeatherUiState {
    object Idle : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val data: WeatherData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

sealed class SuggestionsState {
    object Idle : SuggestionsState()
    object Loading : SuggestionsState()
    data class Success(val cities: List<CityResult>) : SuggestionsState()
    object Empty : SuggestionsState()
    data class Error(val message: String) : SuggestionsState()
}
