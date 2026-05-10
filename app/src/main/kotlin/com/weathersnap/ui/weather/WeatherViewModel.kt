package com.weathersnap.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.data.repository.WeatherRepository
import com.weathersnap.domain.model.CityResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _suggestionsState = MutableStateFlow<SuggestionsState>(SuggestionsState.Idle)
    val suggestionsState: StateFlow<SuggestionsState> = _suggestionsState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(text: String) {
        _query.value = text
        if (text.length <= 2) {
            _suggestionsState.value = SuggestionsState.Idle
            searchJob?.cancel()
            return
        }
        // Debounce: wait 400ms after last keystroke
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            _suggestionsState.value = SuggestionsState.Loading
            weatherRepository.searchCities(text)
                .onSuccess { cities ->
                    _suggestionsState.value = if (cities.isEmpty()) {
                        SuggestionsState.Empty
                    } else {
                        SuggestionsState.Success(cities)
                    }
                }
                .onFailure { error ->
                    _suggestionsState.value =
                        SuggestionsState.Error(error.message ?: "Search failed")
                }
        }
    }

    fun onCitySelected(city: CityResult) {
        _query.value = city.displayName
        _suggestionsState.value = SuggestionsState.Idle
        fetchWeather(city)
    }

    private fun fetchWeather(city: CityResult) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            weatherRepository.getWeather(city)
                .onSuccess { data ->
                    _weatherState.value = WeatherUiState.Success(data)
                }
                .onFailure { error ->
                    _weatherState.value =
                        WeatherUiState.Error(error.message ?: "Failed to fetch weather")
                }
        }
    }

    fun dismissSuggestions() {
        _suggestionsState.value = SuggestionsState.Idle
    }
}
