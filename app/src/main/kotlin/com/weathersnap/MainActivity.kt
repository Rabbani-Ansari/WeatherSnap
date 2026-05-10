package com.weathersnap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.weathersnap.ui.navigation.AppNavGraph
import com.weathersnap.ui.theme.BgDark
import com.weathersnap.ui.theme.WeatherSnapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(BgDark.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(BgDark.toArgb())
        )
        setContent {
            WeatherSnapTheme {
                AppNavGraph()
            }
        }
    }
}
