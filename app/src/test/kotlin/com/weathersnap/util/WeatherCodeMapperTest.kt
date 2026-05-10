package com.weathersnap.util

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodeMapperTest {

    @Test
    fun `toCondition returns correct string for known codes`() {
        assertEquals("Clear sky", WeatherCodeMapper.toCondition(0))
        assertEquals("Mainly clear", WeatherCodeMapper.toCondition(1))
        assertEquals("Partly cloudy", WeatherCodeMapper.toCondition(2))
        assertEquals("Fog", WeatherCodeMapper.toCondition(45))
        assertEquals("Rain", WeatherCodeMapper.toCondition(61))
        assertEquals("Snow fall", WeatherCodeMapper.toCondition(85))
        assertEquals("Thunderstorm", WeatherCodeMapper.toCondition(95))
    }

    @Test
    fun `toCondition returns Unknown for invalid codes`() {
        assertEquals("Unknown", WeatherCodeMapper.toCondition(-1))
        assertEquals("Unknown", WeatherCodeMapper.toCondition(100))
    }
}
