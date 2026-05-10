package com.weathersnap.data.repository

import com.weathersnap.data.local.ReportDao
import com.weathersnap.data.local.entity.ReportEntity
import com.weathersnap.domain.model.Report
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface ReportRepository {
    suspend fun saveReport(report: Report): Result<Unit>
    fun getAllReports(): Flow<List<Report>>
}

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val dao: ReportDao
) : ReportRepository {

    override suspend fun saveReport(report: Report): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                dao.insertReport(
                    ReportEntity(
                        cityName = report.cityName,
                        country = report.country,
                        temperature = report.temperature,
                        condition = report.condition,
                        humidity = report.humidity,
                        windSpeed = report.windSpeed,
                        pressure = report.pressure,
                        imagePath = report.imagePath,
                        originalSizeBytes = report.originalSizeBytes,
                        compressedSizeBytes = report.compressedSizeBytes,
                        notes = report.notes,
                        timestamp = report.timestamp
                    )
                )
                Unit
            }
        }

    override fun getAllReports(): Flow<List<Report>> =
        dao.getAllReports().map { entities ->
            entities.map { entity ->
                Report(
                    id = entity.id,
                    cityName = entity.cityName,
                    country = entity.country,
                    temperature = entity.temperature,
                    condition = entity.condition,
                    humidity = entity.humidity,
                    windSpeed = entity.windSpeed,
                    pressure = entity.pressure,
                    imagePath = entity.imagePath,
                    originalSizeBytes = entity.originalSizeBytes,
                    compressedSizeBytes = entity.compressedSizeBytes,
                    notes = entity.notes,
                    timestamp = entity.timestamp
                )
            }
        }
}
