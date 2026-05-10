package com.weathersnap.data.repository

import com.weathersnap.data.remote.GeocodingApi
import com.weathersnap.data.remote.WeatherApi
import com.weathersnap.domain.model.CityResult
import com.weathersnap.domain.model.WeatherData
import com.weathersnap.util.WeatherCodeMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface WeatherRepository {
    suspend fun searchCities(query: String): Result<List<CityResult>>
    suspend fun getWeather(city: CityResult): Result<WeatherData>
}

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val weatherApi: WeatherApi
) : WeatherRepository {

    // Simple in-memory cache: query -> list of city results
    private val suggestionsCache = mutableMapOf<String, List<CityResult>>()

    override suspend fun searchCities(query: String): Result<List<CityResult>> =
        withContext(Dispatchers.IO) {
            val cacheKey = query.lowercase().trim()
            suggestionsCache[cacheKey]?.let { return@withContext Result.success(it) }

            runCatching {
                val response = geocodingApi.searchCities(name = query)
                val cities = response.results?.map { dto ->
                    CityResult(
                        id = dto.id,
                        name = dto.name,
                        country = dto.country,
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        admin1 = dto.admin1
                    )
                } ?: emptyList()
                suggestionsCache[cacheKey] = cities
                cities
            }
        }

    override suspend fun getWeather(city: CityResult): Result<WeatherData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = weatherApi.getWeather(
                    latitude = city.latitude,
                    longitude = city.longitude
                )
                val current = response.current
                WeatherData(
                    cityName = city.name,
                    country = city.country,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    temperature = current.temperature,
                    condition = WeatherCodeMapper.toCondition(current.weatherCode),
                    humidity = current.humidity,
                    windSpeed = current.windSpeed,
                    pressure = current.pressure
                )
            }
        }
}
