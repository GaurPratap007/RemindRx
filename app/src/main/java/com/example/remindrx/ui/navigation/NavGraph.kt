package com.example.remindrx.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.remindrx.ui.home.HomeScreen
import com.example.remindrx.ui.medicines.MedicinesListScreen
import com.example.remindrx.ui.medicines.AddEditMedicineScreen
import com.example.remindrx.ui.medicines.MedicineDetailScreen
import com.example.remindrx.ui.bp.BPTrackerScreen
import com.example.remindrx.ui.bp.AddBPScreen
import com.example.remindrx.ui.bp.BPTrendChartScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Medicines : Screen("medicines")
    object AddEditMedicine : Screen("add_edit_medicine/{medId}") {
        fun createRoute(medId: Long? = null) = "add_edit_medicine/${medId ?: "new"}"
    }
    object MedicineDetail : Screen("medicine_detail/{medId}") {
        fun createRoute(medId: Long) = "medicine_detail/$medId"
    }
    object BPTracker : Screen("bp_tracker")
    object AddBP : Screen("add_bp")
    object BPTrendChart : Screen("bp_trend_chart")
}

@Composable
fun RemindRxNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Medicines.route) {
            MedicinesListScreen(navController = navController)
        }
        composable(
            route = "add_edit_medicine/{medId}",
            arguments = listOf(navArgument("medId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medIdStr = backStackEntry.arguments?.getString("medId")
            val medId = if (medIdStr == "new") null else medIdStr?.toLongOrNull()
            AddEditMedicineScreen(
                medId = medId,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(
            route = "medicine_detail/{medId}",
            arguments = listOf(navArgument("medId") { type = NavType.LongType })
        ) { backStackEntry ->
            val medId = backStackEntry.arguments?.getLong("medId") ?: 0L
            MedicineDetailScreen(
                medId = medId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.BPTracker.route) {
            BPTrackerScreen(navController = navController)
        }
        composable(Screen.AddBP.route) {
            AddBPScreen(
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(Screen.BPTrendChart.route) {
            BPTrendChartScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

