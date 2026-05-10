package com.weathersnap.ui.weather

import app.cash.turbine.test
import com.weathersnap.data.remote.dto.CityDto
import com.weathersnap.data.remote.dto.GeocodingResponse
import com.weathersnap.data.repository.WeatherRepository
import com.weathersnap.domain.model.CityResult
import com.weathersnap.domain.model.WeatherData
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: WeatherRepository
    private lateinit var viewModel: WeatherViewModel

    private val sampleCity = CityResult(
        id = 1L, name = "London", country = "GB",
        latitude = 51.5085, longitude = -0.1257, admin1 = "England"
    )
    private val sampleWeather = WeatherData(
        cityName = "London", country = "GB",
        latitude = 51.5085, longitude = -0.1257,
        temperature = 15.0, condition = "Mainly clear",
        humidity = 68, windSpeed = 3.5, pressure = 1012.0
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = WeatherViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial weather state is Idle`() {
        assertTrue(viewModel.weatherState.value is WeatherUiState.Idle)
    }

    @Test
    fun `initial suggestions state is Idle`() {
        assertTrue(viewModel.suggestionsState.value is SuggestionsState.Idle)
    }

    @Test
    fun `onQueryChanged with 2 or fewer characters keeps suggestions Idle`() = runTest {
        viewModel.onQueryChanged("Lo")
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.suggestionsState.value is SuggestionsState.Idle)
    }

    @Test
    fun `onQueryChanged with more than 2 chars triggers suggestion search`() = runTest {
        coEvery { repository.searchCities("Lon") } returns Result.success(listOf(sampleCity))

        viewModel.suggestionsState.test {
            viewModel.onQueryChanged("Lon")
            assertEquals(SuggestionsState.Idle, awaitItem())
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(SuggestionsState.Loading, awaitItem())
            val next = awaitItem()
            assertTrue(next is SuggestionsState.Success)
            val cities = (next as SuggestionsState.Success).cities
            assertEquals(1, cities.size)
            assertEquals("London", cities[0].name)
        }
    }

    @Test
    fun `onQueryChanged with failed search emits Error suggestions state`() = runTest {
        coEvery { repository.searchCities("Err") } returns Result.failure(RuntimeException("API down"))

        viewModel.suggestionsState.test {
            viewModel.onQueryChanged("Err")
            assertEquals(SuggestionsState.Idle, awaitItem())
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(SuggestionsState.Loading, awaitItem())
            val error = awaitItem()
            assertTrue(error is SuggestionsState.Error)
        }
    }

    @Test
    fun `onCitySelected fetches weather and emits Success state`() = runTest {
        coEvery { repository.getWeather(sampleCity) } returns Result.success(sampleWeather)

        viewModel.weatherState.test {
            viewModel.onCitySelected(sampleCity)
            assertEquals(WeatherUiState.Idle, awaitItem())
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(WeatherUiState.Loading, awaitItem())
            val success = awaitItem()
            assertTrue(success is WeatherUiState.Success)
            assertEquals("London", (success as WeatherUiState.Success).data.cityName)
        }
    }

    @Test
    fun `onCitySelected on API failure emits Error weather state`() = runTest {
        coEvery { repository.getWeather(sampleCity) } returns
            Result.failure(RuntimeException("No network"))

        viewModel.weatherState.test {
            viewModel.onCitySelected(sampleCity)
            assertEquals(WeatherUiState.Idle, awaitItem())
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(WeatherUiState.Loading, awaitItem())
            val error = awaitItem()
            assertTrue(error is WeatherUiState.Error)
            assertEquals("No network", (error as WeatherUiState.Error).message)
        }
    }

    @Test
    fun `onCitySelected clears suggestions`() = runTest {
        coEvery { repository.getWeather(sampleCity) } returns Result.success(sampleWeather)

        viewModel.onCitySelected(sampleCity)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.suggestionsState.value is SuggestionsState.Idle)
    }

    @Test
    fun `onCitySelected updates query to city displayName`() = runTest {
        coEvery { repository.getWeather(sampleCity) } returns Result.success(sampleWeather)

        viewModel.onCitySelected(sampleCity)

        assertEquals(sampleCity.displayName, viewModel.query.value)
    }
}
