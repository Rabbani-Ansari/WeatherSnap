package com.weathersnap.ui.reports

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.weathersnap.domain.model.Report
import com.weathersnap.ui.theme.WeatherSnapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportsScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleReport = Report(
        id = 1,
        cityName = "Tokyo",
        country = "JP",
        temperature = 22.0,
        condition = "Clear sky",
        humidity = 60,
        windSpeed = 2.3,
        pressure = 1015.0,
        imagePath = "",
        originalSizeBytes = 600_000L,
        compressedSizeBytes = 90_000L,
        notes = "Beautiful day",
        timestamp = 1_700_000_000_000L
    )

    @Test
    fun reportsScreen_showsTitle() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                ReportsScreen(onBack = {})
            }
        }
        composeTestRule.onNodeWithText("Saved Reports").assertIsDisplayed()
    }

    @Test
    fun reportsScreen_showsBackButton() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                ReportsScreen(onBack = {})
            }
        }
        composeTestRule.onNodeWithText("Back").assertIsDisplayed()
    }

    @Test
    fun reportsScreen_backButtonClick_triggersCallback() {
        var clicked = false
        composeTestRule.setContent {
            WeatherSnapTheme {
                ReportsScreen(onBack = { clicked = true })
            }
        }
        composeTestRule.onNodeWithText("Back").performClick()
        assert(clicked)
    }

    @Test
    fun reportCard_displaysAllWeatherFields() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                ReportCard(report = sampleReport)
            }
        }
        composeTestRule.onNodeWithText("Tokyo, JP").assertIsDisplayed()
        composeTestRule.onNodeWithText("Clear sky").assertIsDisplayed()
        composeTestRule.onNodeWithText("22°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("Original").assertIsDisplayed()
        composeTestRule.onNodeWithText("Compressed").assertIsDisplayed()
    }

    @Test
    fun reportCard_showsNotes_whenNotBlank() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                ReportCard(report = sampleReport)
            }
        }
        composeTestRule.onNodeWithText("Beautiful day").assertIsDisplayed()
    }

    @Test
    fun reportCard_doesNotShowNotes_whenBlank() {
        val noNotesReport = sampleReport.copy(notes = "")
        composeTestRule.setContent {
            WeatherSnapTheme {
                ReportCard(report = noNotesReport)
            }
        }
        // "Beautiful day" should not appear since notes are blank
        composeTestRule.onNodeWithText("Beautiful day").assertDoesNotExist()
    }
}
