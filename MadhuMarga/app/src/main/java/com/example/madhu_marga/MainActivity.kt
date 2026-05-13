package com.example.madhu_marga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.madhu_marga.ui.Screen
import com.example.madhu_marga.ui.screens.*
import com.example.madhu_marga.ui.theme.HoneyPale
import com.example.madhu_marga.ui.theme.MadhuMargaTheme
import com.example.madhu_marga.viewmodel.MadhuMargaViewModel
import com.example.madhu_marga.viewmodel.MadhuMargaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MadhuMargaTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = HoneyPale) {
                    MadhuMargaApp()
                }
            }
        }
    }
}

@Composable
fun MadhuMargaApp() {
    val navController = rememberNavController()
    val viewModel: MadhuMargaViewModel = viewModel(
        factory = MadhuMargaViewModelFactory(
            androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application
        )
    )

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToHives = { navController.navigate(Screen.HiveRegister.route) },
                onNavigateToHarvest = { navController.navigate(Screen.HarvestTracker.route) },
                onNavigateToFlora = { navController.navigate(Screen.FloraCalendar.route) },
                onNavigateToHiveDetail = { hiveId ->
                    navController.navigate(Screen.HiveDetail.createRoute(hiveId))
                }
            )
        }

        composable(Screen.HiveRegister.route) {
            HiveRegisterScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onHiveClick = { hiveId ->
                    navController.navigate(Screen.HiveDetail.createRoute(hiveId))
                }
            )
        }

        composable(
            route = Screen.HiveDetail.route,
            arguments = listOf(navArgument("hiveId") { type = NavType.IntType })
        ) { backStack ->
            val hiveId = backStack.arguments?.getInt("hiveId") ?: return@composable
            HiveDetailScreen(
                hiveId = hiveId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAddInspection = { id ->
                    navController.navigate(Screen.AddInspection.createRoute(id))
                },
                onAddHarvest = { id ->
                    navController.navigate(Screen.AddHarvest.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.AddInspection.route,
            arguments = listOf(navArgument("hiveId") { type = NavType.IntType })
        ) { backStack ->
            val hiveId = backStack.arguments?.getInt("hiveId") ?: return@composable
            AddInspectionScreen(
                hiveId = hiveId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Screen.HarvestTracker.route) {
            HarvestTrackerScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AddHarvest.route,
            arguments = listOf(navArgument("hiveId") { type = NavType.IntType })
        ) { backStack ->
            val hiveId = backStack.arguments?.getInt("hiveId") ?: return@composable
            AddHarvestScreen(
                hiveId = hiveId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Screen.FloraCalendar.route) {
            FloraCalendarScreen(onBack = { navController.popBackStack() })
        }
    }
}
