package com.weathersnap.ui.reports

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.weathersnap.domain.model.Report
import com.weathersnap.ui.components.ChipValueColor
import com.weathersnap.ui.components.SizeChip
import com.weathersnap.ui.components.SizeChipType
import com.weathersnap.ui.components.WeatherStatChip
import com.weathersnap.ui.theme.BgDark
import com.weathersnap.ui.theme.HumidityGreen
import com.weathersnap.ui.theme.LabelGrey
import com.weathersnap.ui.theme.NotesPillBg
import com.weathersnap.ui.theme.OliveButton
import com.weathersnap.ui.theme.SubtitleGrey
import com.weathersnap.ui.theme.SurfaceCard
import com.weathersnap.ui.theme.TempPillBg
import com.weathersnap.ui.theme.TempPillText
import com.weathersnap.ui.theme.TextWhite
import com.weathersnap.ui.theme.TopBarDark
import com.weathersnap.ui.theme.TopBarLight
import com.weathersnap.ui.theme.WindAmber
import com.weathersnap.util.FormatUtils
import java.io.File

@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(containerColor = BgDark) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                            "Saved Reports",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        val subtitle = when (val s = uiState) {
                            is ReportsUiState.Success ->
                                "${s.reports.size} report${if (s.reports.size > 1) "s" else ""} stored locally"
                            else -> "Stored locally"
                        }
                        Text(
                            subtitle,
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

            AnimatedVisibility(
                visible = uiState is ReportsUiState.Success || uiState is ReportsUiState.Empty,
                enter = expandVertically(tween(300)) + fadeIn(tween(300)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A2B1A))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = HumidityGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Offline ready — all reports are stored locally on this device.",
                        style = MaterialTheme.typography.labelSmall,
                        color = HumidityGreen
                    )
                }
            }

            AnimatedContent(
                targetState = uiState,
                transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                label = "reports_state"
            ) { state ->
                when (state) {
                    is ReportsUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = OliveButton,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    is ReportsUiState.Empty -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("📋", style = MaterialTheme.typography.displayMedium)
                                Text(
                                    "No reports yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextWhite
                                )
                                Text(
                                    "Create your first weather report\nfrom the Weather screen.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LabelGrey,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    is ReportsUiState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp
                            )
                        ) {
                            items(state.reports, key = { it.id }) { report ->
                                ReportCard(report = report)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportCard(report: Report) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
    ) {
        Column {
            AsyncImage(
                model = File(report.imagePath),
                contentDescription = "Report image",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            "${report.cityName}, ${report.country}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            report.condition,
                            style = MaterialTheme.typography.bodySmall,
                            color = LabelGrey
                        )
                        Text(
                            FormatUtils.formatTimestamp(report.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = SubtitleGrey
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TempPillBg)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "${report.temperature.toInt()}°C",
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
                    SizeChip(
                        label = "Original",
                        value = FormatUtils.formatFileSize(report.originalSizeBytes),
                        modifier = Modifier.weight(1f),
                        type = SizeChipType.ORIGINAL
                    )
                    SizeChip(
                        label = "Compressed",
                        value = FormatUtils.formatFileSize(report.compressedSizeBytes),
                        modifier = Modifier.weight(1f),
                        type = SizeChipType.COMPRESSED
                    )
                }

                if (report.notes.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NotesPillBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = report.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = LabelGrey
                        )
                    }
                }
            }
        }
    }
}
