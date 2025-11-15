package com.example.remindrx.ui.reference

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.repository.ReferenceRepository
import com.example.remindrx.viewmodel.ReferenceViewModel
import com.example.remindrx.viewmodel.ReferenceViewModelFactory

@Composable
fun ReferenceScreen(
    navController: androidx.navigation.NavHostController? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: ReferenceViewModel = viewModel(
        factory = ReferenceViewModelFactory(
            ReferenceRepository(
                AppDatabase.getDatabase(context).medicineReferenceDao()
            )
        )
    )
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by viewModel.searchResults.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.know_your_medicine),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                viewModel.searchMedicines(it)
            },
            label = { Text(stringResource(R.string.search_medicine)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (searchResults.isEmpty() && searchQuery.isNotBlank()) {
            Text(
                text = stringResource(R.string.no_results),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(searchResults) { reference ->
                    MedicineReferenceCard(
                        reference = reference,
                        onClick = { /* Navigation removed - Reference section disabled */ }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicineReferenceCard(
    reference: com.example.remindrx.data.model.MedicineReference,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = reference.genericName,
                style = MaterialTheme.typography.titleMedium
            )
            if (reference.brandNames.isNotEmpty()) {
                Text(
                    text = reference.brandNames.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

