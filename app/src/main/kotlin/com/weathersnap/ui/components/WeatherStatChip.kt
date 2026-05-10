package com.weathersnap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.weathersnap.ui.theme.HumidityGreen
import com.weathersnap.ui.theme.LabelGrey
import com.weathersnap.ui.theme.SurfaceChip
import com.weathersnap.ui.theme.WindAmber

enum class ChipValueColor { HUMIDITY, WIND, PRESSURE }

@Composable
fun WeatherStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: ChipValueColor = ChipValueColor.WIND
) {
    val (bgColor, textColor) = when (valueColor) {
        ChipValueColor.HUMIDITY -> Color(0xFF1B3A2D) to HumidityGreen
        ChipValueColor.WIND -> Color(0xFF1A2B3A) to WindAmber
        ChipValueColor.PRESSURE -> Color(0xFF3A2210) to WindAmber
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LabelGrey
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

enum class SizeChipType { ORIGINAL, COMPRESSED }

// Convenience overload used in report cards for size chips
@Composable
fun SizeChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    type: SizeChipType = SizeChipType.ORIGINAL
) {
    val (bgColor, textColor) = when (type) {
        SizeChipType.ORIGINAL -> Color(0xFF2E1F0A) to WindAmber
        SizeChipType.COMPRESSED -> Color(0xFF0F2A1E) to HumidityGreen
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LabelGrey
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}
