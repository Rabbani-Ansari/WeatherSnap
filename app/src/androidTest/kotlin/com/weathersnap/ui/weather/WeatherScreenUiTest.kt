package com.weathersnap.ui.weather

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.weathersnap.domain.model.WeatherData
import com.weathersnap.ui.theme.WeatherSnapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleWeather = WeatherData(
        cityName = "London", country = "GB",
        latitude = 51.5085, longitude = -0.1257,
        temperature = 15.0, condition = "Mainly clear",
        humidity = 68, windSpeed = 3.5, pressure = 1012.0
    )

    @Test
    fun weatherScreen_showsAppTitle() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherScreen(
                    onNavigateToCreateReport = {},
                    onNavigateToReports = {}
                )
            }
        }
        composeTestRule.onNodeWithText("WeatherSnap").assertIsDisplayed()
    }

    @Test
    fun weatherScreen_showsHelperText() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherScreen(
                    onNavigateToCreateReport = {},
                    onNavigateToReports = {}
                )
            }
        }
        composeTestRule
            .onNodeWithText("Enter more than 2 letters to start city suggestions.")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_showsReportsButton() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherScreen(
                    onNavigateToCreateReport = {},
                    onNavigateToReports = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Reports").assertIsDisplayed()
    }

    @Test
    fun weatherScreen_reportsButtonClick_triggersCallback() {
        var clicked = false
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherScreen(
                    onNavigateToCreateReport = {},
                    onNavigateToReports = { clicked = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Reports").performClick()
        assert(clicked)
    }

    @Test
    fun weatherResultCard_displaysAllWeatherFields() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherResultCard(data = sampleWeather, onCreateReport = {})
            }
        }
        composeTestRule.onNodeWithText("London, GB").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mainly clear").assertIsDisplayed()
        composeTestRule.onNodeWithText("15°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("Humidity").assertIsDisplayed()
        composeTestRule.onNodeWithText("Wind").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pressure").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create Report").assertIsDisplayed()
    }

    @Test
    fun weatherResultCard_createReportButtonClick_triggersCallback() {
        var clicked = false
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherResultCard(data = sampleWeather, onCreateReport = { clicked = true })
            }
        }
        composeTestRule.onNodeWithText("Create Report").performClick()
        assert(clicked)
    }
}
