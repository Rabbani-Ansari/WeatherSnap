package com.weathersnap.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.weathersnap.domain.model.WeatherData
import com.weathersnap.ui.camera.CameraScreen
import com.weathersnap.ui.createreport.CreateReportScreen
import com.weathersnap.ui.reports.ReportsScreen
import com.weathersnap.ui.weather.WeatherScreen
import com.google.gson.Gson
import java.net.URLDecoder

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val gson = Gson()

    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(350)
            ) + fadeIn(animationSpec = tween(350))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(350)
            ) + fadeOut(animationSpec = tween(350))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(350)
            ) + fadeIn(animationSpec = tween(350))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(350)
            ) + fadeOut(animationSpec = tween(350))
        }
    ) {
        composable(Screen.Weather.route) {
            WeatherScreen(
                onNavigateToCreateReport = { weatherData ->
                    val json = gson.toJson(weatherData)
                    navController.navigate(Screen.CreateReport.createRoute(json))
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route)
                }
            )
        }

        composable(
            route = Screen.CreateReport.route,
            arguments = listOf(
                navArgument("weatherJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("weatherJson") ?: ""
            val json = URLDecoder.decode(encoded, "UTF-8")
            val weatherData = gson.fromJson(json, WeatherData::class.java)

            // Retrieve camera result from back stack
            val capturedImagePath = navController.currentBackStackEntry
                ?.savedStateHandle?.get<String>("captured_image_path")
            val originalSize = navController.currentBackStackEntry
                ?.savedStateHandle?.get<Long>("original_size") ?: 0L
            val compressedSize = navController.currentBackStackEntry
                ?.savedStateHandle?.get<Long>("compressed_size") ?: 0L

            CreateReportScreen(
                weatherData = weatherData,
                capturedImagePath = capturedImagePath,
                originalSizeBytes = originalSize,
                compressedSizeBytes = compressedSize,
                onNavigateToCamera = {
                    navController.navigate(Screen.Camera.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route) {
                        popUpTo(Screen.Weather.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Camera.route) {
            CameraScreen(
                onImageCaptured = { imagePath, originalSize, compressedSize ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle?.set("captured_image_path", imagePath)
                    navController.previousBackStackEntry
                        ?.savedStateHandle?.set("original_size", originalSize)
                    navController.previousBackStackEntry
                        ?.savedStateHandle?.set("compressed_size", compressedSize)
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(Screen.Reports.route) {
            ReportsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
