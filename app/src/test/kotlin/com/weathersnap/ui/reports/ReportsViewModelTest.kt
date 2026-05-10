package com.weathersnap.ui.reports

import app.cash.turbine.test
import com.weathersnap.data.repository.ReportRepository
import com.weathersnap.domain.model.Report
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class ReportsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ReportRepository
    private lateinit var viewModel: ReportsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState emits Success when repository has reports`() = runTest {
        val reports = listOf(
            Report(
                cityName = "Mumbai",
                country = "IN",
                temperature = 32.0,
                condition = "Sunny",
                humidity = 70,
                windSpeed = 2.0,
                pressure = 1010.0,
                imagePath = "",
                originalSizeBytes = 0,
                compressedSizeBytes = 0,
                notes = "",
                timestamp = 0
            )
        )
        every { repository.getAllReports() } returns flowOf(reports)

        viewModel = ReportsViewModel(repository)

        viewModel.uiState.test {
            assertEquals(ReportsUiState.Loading, awaitItem())
            val result = awaitItem()
            assertTrue(result is ReportsUiState.Success)
            assertEquals(1, (result as ReportsUiState.Success).reports.size)
            assertEquals("Mumbai", result.reports[0].cityName)
        }
    }

    @Test
    fun `uiState emits Empty when repository has no reports`() = runTest {
        every { repository.getAllReports() } returns flowOf(emptyList())

        viewModel = ReportsViewModel(repository)

        viewModel.uiState.test {
            assertEquals(ReportsUiState.Loading, awaitItem())
            assertEquals(ReportsUiState.Empty, awaitItem())
        }
    }
}
