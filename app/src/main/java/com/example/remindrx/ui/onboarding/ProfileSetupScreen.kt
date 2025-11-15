package com.example.remindrx.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.remindrx.R
import com.example.remindrx.data.model.User
import java.util.Calendar

@Composable
fun ProfileSetupScreen(
    onProfileComplete: (User) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var conditions by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var emergencyContactName by remember { mutableStateOf("") }
    var emergencyContactPhone by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = stringResource(R.string.profile_setup),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.name)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text(stringResource(R.string.age)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text(stringResource(R.string.weight)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )

        OutlinedTextField(
            value = conditions,
            onValueChange = { conditions = it },
            label = { Text(stringResource(R.string.conditions)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            placeholder = { Text("e.g., Hypertension, Diabetes") }
        )

        OutlinedTextField(
            value = allergies,
            onValueChange = { allergies = it },
            label = { Text(stringResource(R.string.allergies)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            placeholder = { Text("e.g., Penicillin, Nuts") }
        )

        OutlinedTextField(
            value = emergencyContactName,
            onValueChange = { emergencyContactName = it },
            label = { Text(stringResource(R.string.emergency_contact)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        OutlinedTextField(
            value = emergencyContactPhone,
            onValueChange = { emergencyContactPhone = it },
            label = { Text("Phone") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        Button(
            onClick = {
                val calendar = Calendar.getInstance()
                calendar.add(Calendar.YEAR, -(age.toIntOrNull() ?: 0))
                val dob = calendar.timeInMillis

                val user = User(
                    userId = "PRIMARY_USER",
                    name = name.ifBlank { null },
                    dob = if (age.isNotBlank()) dob else null,
                    weightKg = weight.toDoubleOrNull(),
                    conditions = conditions.split(",").map { it.trim() }.filter { it.isNotBlank() },
                    allergies = allergies.split(",").map { it.trim() }.filter { it.isNotBlank() },
                    emergencyContactName = emergencyContactName.ifBlank { null },
                    emergencyContactPhone = emergencyContactPhone.ifBlank { null }
                )
                onProfileComplete(user)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

