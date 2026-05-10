package com.weathersnap.ui.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weathersnap.domain.model.CityResult
import com.weathersnap.domain.model.WeatherData
import com.weathersnap.ui.components.ChipValueColor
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

@Composable
fun WeatherScreen(
    onNavigateToCreateReport: (WeatherData) -> Unit,
    onNavigateToReports: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val weatherState by viewModel.weatherState.collectAsState()
    val suggestionsState by viewModel.suggestionsState.collectAsState()
    val query by viewModel.query.collectAsState()

    Scaffold(containerColor = BgDark) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(TopBarLight, TopBarDark)
                        )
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
                            text = "WeatherSnap",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Live weather reports with camera evidence",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextWhite.copy(alpha = 0.7f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TopBarDark)
                            .clickable { onNavigateToReports() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Reports",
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
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = viewModel::onQueryChanged,
                                modifier = Modifier.weight(1f),
                                label = { Text("City", color = LabelGrey) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OliveButton,
                                    unfocusedBorderColor = OutlineColor,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    cursorColor = OliveButton,
                                    focusedContainerColor = SurfaceChip,
                                    unfocusedContainerColor = SurfaceChip,
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(OliveButton)
                                    .clickable { /* search handled by text change */ }
                                    .padding(horizontal = 16.dp, vertical = 18.dp)
                            ) {
                                Text(
                                    text = "Search",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1A1C14)
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Enter more than 2 letters to start city suggestions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LabelGrey
                        )

                        AnimatedVisibility(
                            visible = suggestionsState is SuggestionsState.Success,
                            enter = expandVertically(tween(300)) + fadeIn(),
                            exit = shrinkVertically(tween(200)) + fadeOut()
                        ) {
                            val cities =
                                (suggestionsState as? SuggestionsState.Success)?.cities
                                    ?: emptyList()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceChip)
                                    .padding(vertical = 4.dp)
                            ) {
                                cities.forEachIndexed { index, city ->
                                    CityItem(city = city) { viewModel.onCitySelected(city) }
                                    if (index < cities.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            thickness = 0.5.dp,
                                            color = OutlineColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = weatherState,
                    transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                    label = "weather_state"
                ) { state ->
                    when (state) {
                        is WeatherUiState.Idle -> {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Search for a city to see live weather",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LabelGrey
                                )
                            }
                        }

                        is WeatherUiState.Loading -> {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = OliveButton,
                                        modifier = Modifier.size(32.dp),
                                        strokeWidth = 3.dp
                                    )
                                    Text(
                                        "Fetching weather...",
                                        color = LabelGrey,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        is WeatherUiState.Success -> {
                            WeatherResultCard(
                                data = state.data,
                                onCreateReport = { onNavigateToCreateReport(state.data) }
                            )
                        }

                        is WeatherUiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF3B1A1A))
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "⚠️  ${state.message}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFCF6679),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CityItem(city: CityResult, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = OliveButton,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = city.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextWhite
            )
            Text(
                text = if (!city.admin1.isNullOrBlank()) "${city.admin1}, ${city.country}"
                       else city.country,
                style = MaterialTheme.typography.bodySmall,
                color = LabelGrey
            )
        }
    }
}

@Composable
fun WeatherResultCard(data: WeatherData, onCreateReport: () -> Unit) {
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
                        text = "${data.cityName}, ${data.country}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = data.condition,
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
                        text = "${data.temperature.toInt()}°C",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TempPillText
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeatherStatChip(
                    label = "Humidity",
                    value = "${data.humidity}%",
                    modifier = Modifier.weight(1f),
                    valueColor = ChipValueColor.HUMIDITY
                )
                WeatherStatChip(
                    label = "Wind",
                    value = "${String.format("%.2f", data.windSpeed)} m/s",
                    modifier = Modifier.weight(1f),
                    valueColor = ChipValueColor.WIND
                )
                WeatherStatChip(
                    label = "Pressure",
                    value = "${data.pressure.toInt()}",
                    modifier = Modifier.weight(1f),
                    valueColor = ChipValueColor.PRESSURE
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Report readiness",
                    style = MaterialTheme.typography.bodySmall,
                    color = SubtitleGrey
                )
                Text(
                    text = "Camera and Room DB enabled",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = TextWhite
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onCreateReport,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = OliveButton)
            ) {
                Text(
                    text = "Create Report",
                    modifier = Modifier.padding(vertical = 4.dp),
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1C14)
                )
            }
        }
    }
}
