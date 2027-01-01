package com.example.a206714_yurunhe_rimaniza_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a206714_yurunhe_rimaniza_project1.ui.theme.A206714_YURUNHE_RIMANIZA_Project1Theme

/**
 * PROJECT 1 - navigation host for the five required screens.
 *
 * Routes are plain strings in one object. Only the detail route carries an
 * argument, the record id, and it is read as a Long.
 */
object Routes {
    const val HOME = "home"
    const val INPUT = "input"
    const val ANALYSIS = "analysis"
    const val SUMMARY = "summary"
    const val DETAIL = "detail/{readingId}"

    fun detail(id: Long): String = "detail/$id"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A206714_YURUNHE_RIMANIZA_Project1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WaterWatchApp()
                }
            }
        }
    }
}

@Composable
fun WaterWatchApp() {
    val navController = rememberNavController()

    // ONE ViewModel for the whole app, as the guidelines require.
    val viewModel: ReadingViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onAdd = { navController.navigate(Routes.INPUT) },
                onAnalysis = { navController.navigate(Routes.ANALYSIS) },
                onSummary = { navController.navigate(Routes.SUMMARY) },
                onReading = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(Routes.INPUT) {
            InputScreen(
                viewModel = viewModel,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ANALYSIS) {
            AnalysisScreen(
                viewModel = viewModel,
                onReading = { id -> navController.navigate(Routes.detail(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SUMMARY) {
            SummaryScreen(
                viewModel = viewModel,
                onReading = { id -> navController.navigate(Routes.detail(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("readingId") { type = NavType.LongType })
        ) { entry ->
            val readingId = entry.arguments?.getLong("readingId") ?: -1L
            DetailScreen(
                viewModel = viewModel,
                readingId = readingId,
                onAnalysis = { station ->
                    viewModel.selectStation(station)
                    navController.navigate(Routes.ANALYSIS)
                },
                onDelete = {
                    viewModel.delete(readingId)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
