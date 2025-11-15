package com.example.remindrx.ui.medicines

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import android.Manifest
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.model.Medicine
import com.example.remindrx.data.model.Schedule
import com.example.remindrx.data.repository.MedicineRepository
import com.example.remindrx.ui.components.CardWithShadow
import com.example.remindrx.util.ImageUtils
import com.example.remindrx.viewmodel.MedicineViewModel
import com.example.remindrx.viewmodel.MedicineViewModelFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddEditMedicineScreen(
    medId: Long? = null,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: MedicineViewModel = viewModel(
        factory = MedicineViewModelFactory(
            MedicineRepository(
                AppDatabase.getDatabase(context).medicineDao(),
                AppDatabase.getDatabase(context).scheduleDao(),
                AppDatabase.getDatabase(context).doseLogDao()
            )
        )
    )

    val selectedMedicine = if (medId != null) {
        viewModel.selectedMedicine.collectAsState().value
    } else null
    
    var brandName by remember { mutableStateOf(selectedMedicine?.brandName ?: "") }
    var genericName by remember { mutableStateOf(selectedMedicine?.genericName ?: "") }
    var strength by remember { mutableStateOf(selectedMedicine?.strength ?: "") }
    var form by remember { mutableStateOf(selectedMedicine?.form ?: "Tablet") }
    var instructions by remember { mutableStateOf(selectedMedicine?.instructions ?: "") }
    var notes by remember { mutableStateOf(selectedMedicine?.notes ?: "") }
    var imagePath by remember { mutableStateOf(selectedMedicine?.imagePath) }
    var scheduleType by remember { mutableStateOf("daily") }
    var timesPerDay by remember { mutableStateOf(1) }
    var selectedTimes by remember { mutableStateOf<List<String>>(listOf("09:00")) }
    var selectedDays by remember { mutableStateOf<List<Int>>(listOf(1, 2, 3, 4, 5, 6, 7)) }
    var startDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var endDate by remember { mutableStateOf<Long?>(null) }
    
    // Time picker state
    var showTimePicker by remember { mutableStateOf(false) }
    var timePickerIndex by remember { mutableStateOf(0) }
    var refillCount by remember { mutableStateOf(selectedMedicine?.refillCount?.toString() ?: "") }
    var refillThreshold by remember { mutableStateOf(selectedMedicine?.refillReminderThreshold?.toString() ?: "") }
    
    val coroutineScope = rememberCoroutineScope()
    
    // Update fields when medicine is loaded
    LaunchedEffect(selectedMedicine) {
        selectedMedicine?.let { med ->
            brandName = med.brandName
            genericName = med.genericName ?: ""
            strength = med.strength
            form = med.form
            instructions = med.instructions ?: ""
            notes = med.notes ?: ""
            imagePath = med.imagePath
            refillCount = med.refillCount?.toString() ?: ""
            refillThreshold = med.refillReminderThreshold?.toString() ?: ""
        }
    }
    
    // Load schedule when editing
    LaunchedEffect(medId) {
        if (medId != null) {
            viewModel.loadMedicine(medId)
            coroutineScope.launch {
                val repository = com.example.remindrx.data.repository.MedicineRepository(
                    AppDatabase.getDatabase(context).medicineDao(),
                    AppDatabase.getDatabase(context).scheduleDao(),
                    AppDatabase.getDatabase(context).doseLogDao()
                )
                val schedule = repository.getScheduleByMedId(medId)
                schedule?.let {
                    scheduleType = it.type
                    selectedTimes = it.times
                    selectedDays = it.daysOfWeek
                    startDate = it.startDate
                    endDate = it.endDate
                    timesPerDay = it.times.size
                }
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = ImageUtils.saveImageToInternalStorage(context, it)
            imagePath = savedPath
        }
    }

    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraImageUri != null) {
            val savedPath = ImageUtils.saveImageToInternalStorage(context, cameraImageUri!!)
            imagePath = savedPath
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (medId == null) stringResource(R.string.add_medicine) else stringResource(R.string.edit_medicine)) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image Section
            CardWithShadow {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (imagePath != null) {
                        AsyncImage(
                            model = java.io.File(imagePath!!),
                            contentDescription = brandName,
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.choose_from_gallery))
                        }
                        OutlinedButton(
                            onClick = {
                                when {
                                    cameraPermissionState.status.isGranted -> {
                                        val photoFile = java.io.File(
                                            context.cacheDir,
                                            "temp_photo_${System.currentTimeMillis()}.jpg"
                                        )
                                        cameraImageUri = ImageUtils.getImageUri(context, photoFile)
                                        cameraLauncher.launch(cameraImageUri)
                                    }
                                    cameraPermissionState.status.shouldShowRationale -> {
                                        // Show rationale dialog
                                    }
                                    else -> {
                                        cameraPermissionState.launchPermissionRequest()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.take_photo))
                        }
                    }
                }
            }

            // Basic Information
            CardWithShadow {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Basic Information",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = brandName,
                        onValueChange = { brandName = it },
                        label = { Text(stringResource(R.string.brand_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Info, null) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = genericName,
                        onValueChange = { genericName = it },
                        label = { Text(stringResource(R.string.generic_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = strength,
                            onValueChange = { strength = it },
                            label = { Text(stringResource(R.string.strength)) },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("500 mg") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = form,
                            onValueChange = { form = it },
                            label = { Text(stringResource(R.string.form)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text(stringResource(R.string.instructions)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g., With food") }
                    )
                }
            }

            // Schedule Section
            CardWithShadow {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.schedule),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    // Schedule Type Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("daily", "weekly", "one_time", "as_needed").forEach { type ->
                            FilterChip(
                                selected = scheduleType == type,
                                onClick = { scheduleType = type },
                                label = { Text(type.replace("_", " ").capitalize()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (scheduleType == "daily") {
                        OutlinedTextField(
                            value = timesPerDay.toString(),
                            onValueChange = { 
                                val newValue = it.toIntOrNull() ?: 1
                                timesPerDay = newValue.coerceIn(1, 10)
                                // Adjust selectedTimes list to match timesPerDay
                                val currentTimes = selectedTimes.toMutableList()
                                if (currentTimes.size < timesPerDay) {
                                    // Add default times
                                    while (currentTimes.size < timesPerDay) {
                                        val hour = 9 + (currentTimes.size * 4) % 24
                                        currentTimes.add(String.format("%02d:00", hour))
                                    }
                                } else if (currentTimes.size > timesPerDay) {
                                    // Remove extra times
                                    while (currentTimes.size > timesPerDay) {
                                        currentTimes.removeLast()
                                    }
                                }
                                selectedTimes = currentTimes
                            },
                            label = { Text("Times per day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Select Times",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        // Time picker buttons
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedTimes.forEachIndexed { index, time ->
                                OutlinedButton(
                                    onClick = {
                                        timePickerIndex = index
                                        showTimePicker = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Time ${index + 1}: $time")
                                }
                            }
                        }
                    }
                    
                    if (scheduleType == "weekly") {
                        Text(
                            "Select days of week",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                            days.forEachIndexed { index, day ->
                                FilterChip(
                                    selected = selectedDays.contains(index + 1),
                                    onClick = {
                                        val dayNum = index + 1
                                        selectedDays = if (selectedDays.contains(dayNum)) {
                                            selectedDays.filter { it != dayNum }
                                        } else {
                                            selectedDays + dayNum
                                        }
                                    },
                                    label = { Text(day) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Select Times",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        // Time picker buttons for weekly
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedTimes.forEachIndexed { index, time ->
                                OutlinedButton(
                                    onClick = {
                                        timePickerIndex = index
                                        showTimePicker = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Time ${index + 1}: $time")
                                }
                            }
                        }
                    }
                    
                    if (scheduleType == "one_time") {
                        // Date and time picker for one-time schedule
                        OutlinedButton(
                            onClick = { /* Date picker would go here */ },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(startDate)))
                        }
                        
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedTimes.forEachIndexed { index, time ->
                                OutlinedButton(
                                    onClick = {
                                        timePickerIndex = index
                                        showTimePicker = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Time ${index + 1}: $time")
                                }
                            }
                        }
                    }

                }
            }
            
            // Time Picker Dialog
            if (showTimePicker) {
                TimePickerDialog(
                    initialTime = selectedTimes[timePickerIndex],
                    onTimeSelected = { time ->
                        val updatedTimes = selectedTimes.toMutableList()
                        updatedTimes[timePickerIndex] = time
                        selectedTimes = updatedTimes
                        showTimePicker = false
                    },
                    onDismiss = { showTimePicker = false }
                )
            }

            // Refill Tracking
            CardWithShadow {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Refill Tracking",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = refillCount,
                            onValueChange = { refillCount = it },
                            label = { Text(stringResource(R.string.refill_count)) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = refillThreshold,
                            onValueChange = { refillThreshold = it },
                            label = { Text(stringResource(R.string.refill_reminder)) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }
            }

            // Notes
            CardWithShadow {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }

            // Save Button
            Button(
                onClick = {
                    val medicine = Medicine(
                        medId = medId ?: 0L,
                        userId = "PRIMARY_USER",
                        brandName = brandName,
                        genericName = genericName.ifBlank { null },
                        strength = strength,
                        form = form,
                        instructions = instructions.ifBlank { null },
                        scheduleId = 0L, // Will be set after schedule creation
                        refillCount = refillCount.toIntOrNull(),
                        refillReminderThreshold = refillThreshold.toIntOrNull(),
                        notes = notes.ifBlank { null },
                        imagePath = imagePath
                    )
                    val schedule = Schedule(
                        scheduleId = 0L,
                        medId = medId ?: 0L,
                        type = scheduleType,
                        times = selectedTimes,
                        daysOfWeek = selectedDays,
                        startDate = startDate,
                        endDate = endDate
                    )
                    coroutineScope.launch {
                        if (medId == null) {
                            viewModel.addMedicine(medicine, schedule, context)
                        } else {
                            viewModel.updateMedicine(medicine, schedule, context)
                        }
                        onSave()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    initialTime: String,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val timeParts = initialTime.split(":")
    var hour by remember { mutableStateOf(timeParts[0].toIntOrNull() ?: 9) }
    var minute by remember { mutableStateOf(timeParts.getOrNull(1)?.toIntOrNull() ?: 0) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Time") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hour picker
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hour", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { hour = (hour - 1 + 24) % 24 }) {
                                Icon(Icons.Default.Delete, contentDescription = "Decrease hour")
                            }
                            Text(
                                text = String.format("%02d", hour),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            IconButton(onClick = { hour = (hour + 1) % 24 }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase hour")
                            }
                        }
                    }
                    
                    Text(":", style = MaterialTheme.typography.headlineMedium)
                    
                    // Minute picker
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Minute", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { minute = (minute - 5 + 60) % 60 }) {
                                Icon(Icons.Default.Delete, contentDescription = "Decrease minute")
                            }
                            Text(
                                text = String.format("%02d", minute),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            IconButton(onClick = { minute = (minute + 5) % 60 }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase minute")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val timeString = String.format("%02d:%02d", hour, minute)
                    onTimeSelected(timeString)
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

