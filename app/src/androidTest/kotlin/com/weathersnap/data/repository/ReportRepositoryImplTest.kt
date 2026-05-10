package com.weathersnap.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.weathersnap.data.local.ReportDao
import com.weathersnap.data.local.WeatherSnapDatabase
import com.weathersnap.domain.model.Report
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class ReportRepositoryImplTest {

    private lateinit var database: WeatherSnapDatabase
    private lateinit var dao: ReportDao
    private lateinit var repository: ReportRepositoryImpl

    private val sampleReport = Report(
        cityName = "Mumbai",
        country = "IN",
        temperature = 32.0,
        condition = "Partly cloudy",
        humidity = 85,
        windSpeed = 5.1,
        pressure = 1005.0,
        imagePath = "/data/local/tmp/test.jpg",
        originalSizeBytes = 512_000L,
        compressedSizeBytes = 80_000L,
        notes = "Monsoon season",
        timestamp = 1_700_000_000L
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WeatherSnapDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.reportDao()
        repository = ReportRepositoryImpl(dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveReport_insertsRecordSuccessfully() = runTest {
        val result = repository.saveReport(sampleReport)

        assertTrue(result.isSuccess)
        val reports = repository.getAllReports().first()
        assertEquals(1, reports.size)
        assertEquals("Mumbai", reports[0].cityName)
    }

    @Test
    fun getAllReports_returnsEmptyListWhenNoReports() = runTest {
        val reports = repository.getAllReports().first()
        assertTrue(reports.isEmpty())
    }

    @Test
    fun getAllReports_returnsMultipleReportsOrderedByTimestampDesc() = runTest {
        val older = sampleReport.copy(cityName = "Delhi", timestamp = 1_000L)
        val newer = sampleReport.copy(cityName = "Bangalore", timestamp = 2_000L)

        repository.saveReport(older)
        repository.saveReport(newer)

        val reports = repository.getAllReports().first()
        assertEquals(2, reports.size)
        assertEquals("Bangalore", reports[0].cityName)
        assertEquals("Delhi", reports[1].cityName)
    }

    @Test
    fun saveReport_persistsAllFields() = runTest {
        repository.saveReport(sampleReport)

        val saved = repository.getAllReports().first()[0]
        assertEquals(sampleReport.country, saved.country)
        assertEquals(sampleReport.temperature, saved.temperature, 0.001)
        assertEquals(sampleReport.humidity, saved.humidity)
        assertEquals(sampleReport.windSpeed, saved.windSpeed, 0.001)
        assertEquals(sampleReport.originalSizeBytes, saved.originalSizeBytes)
        assertEquals(sampleReport.compressedSizeBytes, saved.compressedSizeBytes)
        assertEquals(sampleReport.notes, saved.notes)
        assertEquals(sampleReport.timestamp, saved.timestamp)
    }
}
