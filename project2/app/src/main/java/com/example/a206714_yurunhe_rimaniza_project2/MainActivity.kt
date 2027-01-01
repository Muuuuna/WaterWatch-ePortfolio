package com.example.a206714_yurunhe_rimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.AnalysisScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.CommunityScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.DetailScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.HomeScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.InputScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.LoginScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.ProfileScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.screens.SummaryScreen
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.WaterWatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WaterWatchTheme {
                val vm: WaterViewModel = viewModel()
                WaterNav(vm)
            }
        }
    }
}

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val INPUT = "input"
    const val ANALYSIS = "analysis"
    const val DETAIL = "detail/{id}"
    const val SUMMARY = "summary"
    const val COMMUNITY = "community"
    const val PROFILE = "profile"
    fun detail(id: Long) = "detail/$id"
}

@Composable
fun WaterNav(vm: WaterViewModel) {
    val nav = rememberNavController()
    val user by vm.user.collectAsState()
    val message by vm.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessage()
        }
    }

    // Session restore / logout redirect
    LaunchedEffect(user?.email) {
        val current = nav.currentDestination?.route
        if (user == null) {
            if (current != null && current != Routes.LOGIN) {
                nav.navigate(Routes.LOGIN) {
                    popUpTo(nav.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else if (current == Routes.LOGIN) {
            nav.navigate(Routes.HOME) {
                popUpTo(Routes.LOGIN) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(vm)
            }
            composable(Routes.HOME) {
                HomeScreen(
                    vm = vm,
                    onInput = { nav.navigate(Routes.INPUT) },
                    onAnalysis = { nav.navigate(Routes.ANALYSIS) },
                    onSummary = { nav.navigate(Routes.SUMMARY) },
                    onCommunity = { nav.navigate(Routes.COMMUNITY) },
                    onProfile = { nav.navigate(Routes.PROFILE) }
                )
            }
            composable(Routes.INPUT) {
                InputScreen(vm = vm, onBack = { nav.popBackStack() })
            }
            composable(Routes.ANALYSIS) {
                AnalysisScreen(vm = vm, onBack = { nav.popBackStack() })
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                DetailScreen(vm = vm, id = id, onBack = { nav.popBackStack() })
            }
            composable(Routes.SUMMARY) {
                SummaryScreen(
                    vm = vm,
                    onBack = { nav.popBackStack() },
                    onDetail = { id -> nav.navigate(Routes.detail(id)) },
                    onCommunity = { nav.navigate(Routes.COMMUNITY) }
                )
            }
            composable(Routes.COMMUNITY) {
                CommunityScreen(vm = vm, onBack = { nav.popBackStack() })
            }
            composable(Routes.PROFILE) {
                ProfileScreen(vm = vm, onBack = { nav.popBackStack() }, onLogout = { vm.logout() })
            }
        }
    }
}
