package com.weathersnap.data.repository

import com.weathersnap.data.remote.GeocodingApi
import com.weathersnap.data.remote.WeatherApi
import com.weathersnap.data.remote.dto.CityDto
import com.weathersnap.data.remote.dto.CurrentWeatherDto
import com.weathersnap.data.remote.dto.GeocodingResponse
import com.weathersnap.data.remote.dto.WeatherResponse
import com.weathersnap.domain.model.CityResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WeatherRepositoryImplTest {

    private lateinit var geocodingApi: GeocodingApi
    private lateinit var weatherApi: WeatherApi
    private lateinit var repository: WeatherRepositoryImpl

    private val testCity = CityResult(
        id = 1L,
        name = "London",
        country = "GB",
        latitude = 51.5085,
        longitude = -0.1257,
        admin1 = "England"
    )

    @Before
    fun setUp() {
        geocodingApi = mockk()
        weatherApi = mockk()
        repository = WeatherRepositoryImpl(geocodingApi, weatherApi)
    }

    @Test
    fun `searchCities returns mapped city list on success`() = runTest {
        val dto = CityDto(
            id = 1L, name = "London", country = "GB",
            latitude = 51.5085, longitude = -0.1257, admin1 = "England"
        )
        coEvery { geocodingApi.searchCities(name = "London") } returns
            GeocodingResponse(results = listOf(dto))

        val result = repository.searchCities("London")

        assertTrue(result.isSuccess)
        val cities = result.getOrThrow()
        assertEquals(1, cities.size)
        assertEquals("London", cities[0].name)
        assertEquals("GB", cities[0].country)
    }

    @Test
    fun `searchCities returns empty list when API results are null`() = runTest {
        coEvery { geocodingApi.searchCities(name = "Xyzzy") } returns
            GeocodingResponse(results = null)

        val result = repository.searchCities("Xyzzy")

        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
    }

    @Test
    fun `searchCities returns failure on network error`() = runTest {
        coEvery { geocodingApi.searchCities(name = "Err") } throws
            RuntimeException("Network error")

        val result = repository.searchCities("Err")

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `searchCities uses cache and does not call API twice for same query`() = runTest {
        val dto = CityDto(id = 2L, name = "Paris", country = "FR",
            latitude = 48.85, longitude = 2.35, admin1 = null)
        coEvery { geocodingApi.searchCities(name = "Paris") } returns
            GeocodingResponse(results = listOf(dto))

        repository.searchCities("Paris")
        repository.searchCities("Paris")

        coVerify(exactly = 1) { geocodingApi.searchCities(name = "Paris") }
    }

    @Test
    fun `searchCities cache is case-insensitive`() = runTest {
        val dto = CityDto(id = 3L, name = "Berlin", country = "DE",
            latitude = 52.52, longitude = 13.40, admin1 = null)
        coEvery { geocodingApi.searchCities(name = any()) } returns
            GeocodingResponse(results = listOf(dto))

        repository.searchCities("berlin")
        repository.searchCities("BERLIN")  // same cache key after lowercase trim

        coVerify(exactly = 1) { geocodingApi.searchCities(name = any()) }
    }

    @Test
    fun `getWeather returns correctly mapped WeatherData on success`() = runTest {
        val current = CurrentWeatherDto(
            temperature = 17.5,
            weatherCode = 1,
            humidity = 72,
            windSpeed = 4.2,
            pressure = 1013.0
        )
        coEvery {
            weatherApi.getWeather(latitude = testCity.latitude, longitude = testCity.longitude)
        } returns WeatherResponse(current = current)

        val result = repository.getWeather(testCity)

        assertTrue(result.isSuccess)
        val data = result.getOrThrow()
        assertEquals("London", data.cityName)
        assertEquals("GB", data.country)
        assertEquals(17.5, data.temperature, 0.001)
        assertEquals(72, data.humidity)
        assertEquals(4.2, data.windSpeed, 0.001)
        assertEquals(1013.0, data.pressure, 0.001)
    }

    @Test
    fun `getWeather returns failure on API exception`() = runTest {
        coEvery {
            weatherApi.getWeather(latitude = any(), longitude = any())
        } throws RuntimeException("Timeout")

        val result = repository.getWeather(testCity)

        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }
}
