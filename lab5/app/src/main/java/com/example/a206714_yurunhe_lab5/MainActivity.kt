package com.example.a206714_yurunhe_lab5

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
import com.example.a206714_yurunhe_lab5.ui.AddReadingScreen
import com.example.a206714_yurunhe_lab5.ui.DetailScreen
import com.example.a206714_yurunhe_lab5.ui.HomeScreen
import com.example.a206714_yurunhe_lab5.ui.ReadingViewModel
import com.example.a206714_yurunhe_lab5.ui.SummaryScreen
import com.example.a206714_yurunhe_lab5.ui.theme.A206714_YURUNHE_LAB5Theme

/** Routes, unchanged from Lab 4. */
object Routes {
    const val HOME = "home"
    const val ADD = "add"
    const val SUMMARY = "summary"
    const val DETAIL = "detail/{readingId}"

    fun detail(readingId: Int): String = "detail/$readingId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A206714_YURUNHE_LAB5Theme {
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

/**
 * One ReadingViewModel is created here. Because it is an AndroidViewModel, the
 * default factory supplies the Application, which the ViewModel needs in order to
 * build the Room database.
 */
@Composable
fun WaterWatchApp() {
    val navController = rememberNavController()
    val viewModel: ReadingViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.ADD) },
                onSummaryClick = { navController.navigate(Routes.SUMMARY) },
                onReadingClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(Routes.ADD) {
            AddReadingScreen(
                viewModel = viewModel,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SUMMARY) {
            SummaryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("readingId") { type = NavType.IntType })
        ) { entry ->
            val readingId = entry.arguments?.getInt("readingId") ?: -1
            DetailScreen(
                viewModel = viewModel,
                readingId = readingId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
