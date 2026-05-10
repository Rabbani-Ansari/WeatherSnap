package com.weathersnap.ui.createreport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.weathersnap.domain.model.WeatherData
import com.weathersnap.ui.components.ChipValueColor
import com.weathersnap.ui.components.SizeChip
import com.weathersnap.ui.components.SizeChipType
import com.weathersnap.ui.components.WeatherStatChip
import com.weathersnap.ui.theme.BgDark
import com.weathersnap.ui.theme.HumidityGreen
import com.weathersnap.ui.theme.LabelGrey
import com.weathersnap.ui.theme.OliveButton
import com.weathersnap.ui.theme.OutlineColor
import com.weathersnap.ui.theme.SubtitleGrey
import com.weathersnap.ui.theme.SurfaceCard
import com.weathersnap.ui.theme.SurfaceChip
import com.weathersnap.ui.theme.TempPillBg
import com.weathersnap.ui.theme.TempPillText
import com.weathersnap.ui.theme.TextWhite
import com.weathersnap.ui.theme.TopBarDark
import com.weathersnap.ui.theme.TopBarLight
import com.weathersnap.ui.theme.WindAmber
import com.weathersnap.util.FormatUtils
import java.io.File

@Composable
fun CreateReportScreen(
    weatherData: WeatherData,
    capturedImagePath: String?,
    originalSizeBytes: Long,
    compressedSizeBytes: Long,
    onNavigateToCamera: () -> Unit,
    onNavigateToReports: () -> Unit,
    onBack: () -> Unit,
    viewModel: CreateReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var notes by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (uiState) {
            is CreateReportUiState.Success -> onNavigateToReports()
            is CreateReportUiState.Error -> {
                snackbarHostState.showSnackbar((uiState as CreateReportUiState.Error).message)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BgDark
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(TopBarLight, TopBarDark))
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Create Report",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            "Capture, compress, annotate",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextWhite.copy(alpha = 0.7f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF1A1C14))
                            .clickable { onBack() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "Back",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    "${weatherData.cityName}, ${weatherData.country}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                Text(
                                    weatherData.condition,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LabelGrey
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TempPillBg)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    "${weatherData.temperature.toInt()}°C",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TempPillText
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WeatherStatChip(
                                label = "Humidity",
                                value = "${weatherData.humidity}%",
                                modifier = Modifier.weight(1f),
                                valueColor = ChipValueColor.HUMIDITY
                            )
                            WeatherStatChip(
                                label = "Wind",
                                value = "${String.format("%.2f", weatherData.windSpeed)} m/s",
                                modifier = Modifier.weight(1f),
                                valueColor = ChipValueColor.WIND
                            )
                            WeatherStatChip(
                                label = "Pressure",
                                value = "${weatherData.pressure.toInt()}",
                                modifier = Modifier.weight(1f),
                                valueColor = ChipValueColor.PRESSURE
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .padding(12.dp)
                ) {
                    Column {
                        AnimatedVisibility(
                            visible = capturedImagePath != null,
                            enter = fadeIn(tween(500)) + scaleIn(tween(500))
                        ) {
                            capturedImagePath?.let { path ->
                                Column {
                                    AsyncImage(
                                        model = File(path),
                                        contentDescription = "Captured photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    if (originalSizeBytes > 0) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SizeChip(
                                                label = "Original",
                                                value = FormatUtils.formatFileSize(originalSizeBytes),
                                                modifier = Modifier.weight(1f),
                                                type = SizeChipType.ORIGINAL
                                            )
                                            SizeChip(
                                                label = "Compressed",
                                                value = FormatUtils.formatFileSize(compressedSizeBytes),
                                                modifier = Modifier.weight(1f),
                                                type = SizeChipType.COMPRESSED
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                }
                            }
                        }

                        if (capturedImagePath == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF2A3018), Color(0xFF1E2010))
                                        )
                                    )
                                    .border(
                                        1.dp, OutlineColor, RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Photo preview",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LabelGrey
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                        }

                        Button(
                            onClick = onNavigateToCamera,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = OliveButton)
                        ) {
                            Text(
                                if (capturedImagePath != null) "Retake Photo" else "Capture Photo",
                                modifier = Modifier.padding(vertical = 4.dp),
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1C14)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            "Field Notes",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            placeholder = { Text("Notes", color = LabelGrey) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OliveButton,
                                unfocusedBorderColor = OutlineColor,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                cursorColor = OliveButton,
                                focusedContainerColor = SurfaceChip,
                                unfocusedContainerColor = SurfaceChip,
                            ),
                            maxLines = 5
                        )
                    }
                }

                Button(
                    onClick = {
                        capturedImagePath?.let { path ->
                            viewModel.saveReport(
                                weatherData = weatherData,
                                imagePath = path,
                                originalSizeBytes = originalSizeBytes,
                                compressedSizeBytes = compressedSizeBytes,
                                notes = notes
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = capturedImagePath != null && uiState !is CreateReportUiState.Saving,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveButton,
                        disabledContainerColor = OliveButton.copy(alpha = 0.4f)
                    )
                ) {
                    if (uiState is CreateReportUiState.Saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF1A1C14)
                        )
                        Text(
                            "  Saving...",
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = Color(0xFF1A1C14)
                        )
                    } else {
                        Text(
                            "Save Report",
                            modifier = Modifier.padding(vertical = 4.dp),
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1A1C14)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
