package com.example.remindrx.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.activity.ComponentActivity
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.repository.MedicineRepository
import com.example.remindrx.data.repository.BPRepository
import com.example.remindrx.viewmodel.MedicineViewModel
import com.example.remindrx.viewmodel.MedicineViewModelFactory
import com.example.remindrx.viewmodel.BPViewModel
import com.example.remindrx.viewmodel.BPViewModelFactory
import com.example.remindrx.ui.medicines.MedicineCard
import com.example.remindrx.ui.navigation.Screen
import com.example.remindrx.ui.bp.getBPStatus
import com.example.remindrx.ui.bp.getBPStatusColor
import com.example.remindrx.util.LanguagePreference
import com.example.remindrx.ui.onboarding.LanguagePickerScreen
import com.example.remindrx.util.getTodayTimetable
import com.example.remindrx.util.getUpcomingMedicines
import com.example.remindrx.util.TimetableEntry
import com.example.remindrx.ui.components.CardWithShadow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import java.text.SimpleDateFormat
import java.util.*
import android.os.Build

@Composable
fun HomeScreen(
    navController: NavController
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showLanguagePicker by remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf(LanguagePreference.getLanguage(context)) }
    
    val medicineViewModel: MedicineViewModel = viewModel(
        factory = MedicineViewModelFactory(
            MedicineRepository(
                AppDatabase.getDatabase(context).medicineDao(),
                AppDatabase.getDatabase(context).scheduleDao(),
                AppDatabase.getDatabase(context).doseLogDao()
            )
        )
    )
    val bpViewModel: BPViewModel = viewModel(
        factory = BPViewModelFactory(
            BPRepository(
                AppDatabase.getDatabase(context).bpReadingDao()
            )
        )
    )
    val medicines by medicineViewModel.medicines.collectAsState()
    val bpReadings by bpViewModel.bpReadings.collectAsState()
    
    val medicineRepository = remember {
        MedicineRepository(
            AppDatabase.getDatabase(context).medicineDao(),
            AppDatabase.getDatabase(context).scheduleDao(),
            AppDatabase.getDatabase(context).doseLogDao()
        )
    }
    
    var timetable by remember { mutableStateOf<List<TimetableEntry>>(emptyList()) }
    var upcomingMedicines by remember { mutableStateOf<List<com.example.remindrx.data.model.Medicine>>(emptyList()) }
    var refreshKey by remember { mutableStateOf(0) }
    
    // Refresh every minute to update taken status
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60000) // 1 minute
            refreshKey++
        }
    }
    
    LaunchedEffect(medicines, refreshKey) {
        timetable = getTodayTimetable(medicines, medicineRepository)
        upcomingMedicines = getUpcomingMedicines(medicines, medicineRepository)
    }
    
    val lastBPReadings = remember(bpReadings) {
        bpReadings.sortedByDescending { it.timestamp }.take(2)
    }
    
    if (showLanguagePicker) {
        LanguagePickerScreen(
            onLanguageSelected = { lang ->
                LanguagePreference.setLanguage(context, lang)
                currentLanguage = lang
                showLanguagePicker = false
                // Restart activity to apply language change
                val activity = context as? ComponentActivity
                activity?.recreate()
            },
            context = context
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    IconButton(onClick = { showLanguagePicker = true }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Change Language",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            // Daily Timetable Section
            if (timetable.isNotEmpty()) {
                item {
                    Text(
                        text = "Today's Schedule",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(timetable) { entry ->
                    TimetableCard(
                        entry = entry,
                        onClick = { navController.navigate(Screen.MedicineDetail.createRoute(entry.medicine.medId)) }
                    )
                }
            }
        
        // Upcoming Medicines Section
        if (upcomingMedicines.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.upcoming_doses),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(upcomingMedicines) { medicine ->
                MedicineCard(
                    medicine = medicine,
                    onClick = { navController.navigate(Screen.MedicineDetail.createRoute(medicine.medId)) }
                )
            }
        }
        
        // Last 2 BP Records Section
        if (lastBPReadings.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Recent BP Readings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(lastBPReadings) { reading ->
                BPReadingCardCompact(reading = reading)
            }
        }
        
        if (timetable.isEmpty() && upcomingMedicines.isEmpty() && lastBPReadings.isEmpty()) {
            item {
                EmptyMedicinesState(
                    onAddClick = { navController.navigate(Screen.AddEditMedicine.createRoute()) }
                )
            }
        }
    }
    }
}

@Composable
fun TimetableCard(
    entry: TimetableEntry,
    onClick: () -> Unit
) {
    CardWithShadow {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (entry.isTaken) Icons.Default.CheckCircle else Icons.Default.Info,
                    contentDescription = null,
                    tint = if (entry.isTaken) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.time,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = entry.medicine.brandName,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (entry.medicine.genericName != null) {
                        Text(
                            text = entry.medicine.genericName!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (entry.isTaken) {
                Text(
                    text = "Taken",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun BPReadingCardCompact(reading: com.example.remindrx.data.model.BPReading) {
    val bpStatus = getBPStatus(reading.systolic, reading.diastolic)
    val statusColor = getBPStatusColor(bpStatus)
    val dateFormat = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault())
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${reading.systolic}/${reading.diastolic}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = bpStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor
                )
                Text(
                    text = dateFormat.format(Date(reading.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Pulse: ${reading.pulse}",
                style = MaterialTheme.typography.bodyMedium
            )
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

