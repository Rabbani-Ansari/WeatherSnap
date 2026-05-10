package com.weathersnap.ui.createreport

import app.cash.turbine.test
import com.weathersnap.data.repository.ReportRepository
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
class CreateReportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ReportRepository
    private lateinit var viewModel: CreateReportViewModel

    private val sampleWeather = WeatherData(
        cityName = "London",
        country = "GB",
        latitude = 51.5,
        longitude = -0.1,
        temperature = 15.0,
        condition = "Cloudy",
        humidity = 80,
        windSpeed = 10.0,
        pressure = 1015.0
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = CreateReportViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveReport emits Success on success`() = runTest {
        coEvery { repository.saveReport(any()) } returns Result.success(Unit)

        viewModel.uiState.test {
            assertEquals(CreateReportUiState.Idle, awaitItem())

            viewModel.saveReport(
                weatherData = sampleWeather,
                imagePath = "path/to/image",
                originalSizeBytes = 1000,
                compressedSizeBytes = 500,
                notes = "Test notes"
            )

            assertEquals(CreateReportUiState.Saving, awaitItem())
            assertEquals(CreateReportUiState.Success, awaitItem())
        }
    }

    @Test
    fun `saveReport emits Error on failure`() = runTest {
        coEvery { repository.saveReport(any()) } returns Result.failure(Exception("DB Error"))

        viewModel.uiState.test {
            assertEquals(CreateReportUiState.Idle, awaitItem())

            viewModel.saveReport(
                weatherData = sampleWeather,
                imagePath = "path/to/image",
                originalSizeBytes = 1000,
                compressedSizeBytes = 500,
                notes = "Test notes"
            )

            assertEquals(CreateReportUiState.Saving, awaitItem())
            val errorState = awaitItem()
            assertTrue(errorState is CreateReportUiState.Error)
            assertEquals("DB Error", (errorState as CreateReportUiState.Error).message)
        }
    }

    @Test
    fun `resetState returns uiState to Idle`() = runTest {
        coEvery { repository.saveReport(any()) } returns Result.success(Unit)
        
        viewModel.saveReport(sampleWeather, "", 0, 0, "")
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value is CreateReportUiState.Success)

        viewModel.resetState()
        assertEquals(CreateReportUiState.Idle, viewModel.uiState.value)
    }
}
