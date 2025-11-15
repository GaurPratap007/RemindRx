package com.example.remindrx.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.remindrx.R
import com.example.remindrx.ui.navigation.RemindRxNavGraph
import com.example.remindrx.ui.navigation.Screen

@Composable
fun MainScreen(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.nav_home)) },
                    label = { Text(stringResource(R.string.nav_home)) },
                    selected = currentRoute == Screen.Home.route,
                    onClick = { navController.navigate(Screen.Home.route) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(R.string.nav_medicines)) },
                    label = { Text(stringResource(R.string.nav_medicines)) },
                    selected = currentRoute == Screen.Medicines.route,
                    onClick = { navController.navigate(Screen.Medicines.route) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Favorite, contentDescription = stringResource(R.string.nav_bp)) },
                    label = { Text(stringResource(R.string.nav_bp)) },
                    selected = currentRoute == Screen.BPTracker.route,
                    onClick = { navController.navigate(Screen.BPTracker.route) }
                )
            }
        }
    ) { innerPadding ->
        RemindRxNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

