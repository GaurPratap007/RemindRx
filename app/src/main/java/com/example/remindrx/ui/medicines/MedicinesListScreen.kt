package com.example.remindrx.ui.medicines

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.repository.MedicineRepository
import com.example.remindrx.ui.navigation.Screen
import com.example.remindrx.viewmodel.MedicineViewModel
import com.example.remindrx.viewmodel.MedicineViewModelFactory

@Composable
fun MedicinesListScreen(
    navController: NavController
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: MedicineViewModel = viewModel(
        factory = MedicineViewModelFactory(
            MedicineRepository(
                AppDatabase.getDatabase(context).medicineDao(),
                AppDatabase.getDatabase(context).scheduleDao(),
                AppDatabase.getDatabase(context).doseLogDao()
            )
        )
    )
    val medicines by viewModel.medicines.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddEditMedicine.createRoute()) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_medicine))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (medicines.isEmpty()) {
            EmptyMedicinesState(
                onAddClick = { navController.navigate(Screen.AddEditMedicine.createRoute()) }
            )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(medicines) { medicine ->
                        MedicineCard(
                            medicine = medicine,
                            onClick = { navController.navigate(Screen.MedicineDetail.createRoute(medicine.medId)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyMedicinesState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.no_medicines),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Button(onClick = onAddClick) {
            Text(stringResource(R.string.add_first_medicine))
        }
    }
}

