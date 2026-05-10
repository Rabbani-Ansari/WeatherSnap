package com.weathersnap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark        = Color(0xFF1A1C14)
val SurfaceCard   = Color(0xFF272B1C)
val SurfaceChip   = Color(0xFF1E2116)
val TopBarLight   = Color(0xFF8FAF55)
val TopBarDark    = Color(0xFF2A3018)

val OliveButton   = Color(0xFFB5C96A)
val TempPillBg    = Color(0xFF3D4F1C)
val TempPillText  = Color(0xFFFFFFFF)

val HumidityGreen = Color(0xFF8BC34A)
val WindAmber     = Color(0xFFE8A838)
val PressureAmber = Color(0xFFE8A838)

val LabelGrey     = Color(0xFF8A8D7A)
val SubtitleGrey  = Color(0xFF7A7D6A)
val TextWhite     = Color(0xFFEDEDE2)
val OutlineColor  = Color(0xFF3A3D2C)
val NotesPillBg   = Color(0xFF2A2E1E)

private val DarkColorScheme = darkColorScheme(
    primary            = OliveButton,
    onPrimary          = Color(0xFF1A1C14),
    primaryContainer   = TempPillBg,
    onPrimaryContainer = TempPillText,
    secondary          = HumidityGreen,
    tertiary           = WindAmber,
    background         = BgDark,
    onBackground       = TextWhite,
    surface            = SurfaceCard,
    onSurface          = TextWhite,
    onSurfaceVariant   = LabelGrey,
    outline            = OutlineColor,
    surfaceVariant     = SurfaceChip,
    error              = Color(0xFFCF6679),
)

@Composable
fun WeatherSnapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
