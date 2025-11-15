package com.example.remindrx.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.remindrx.R
import com.example.remindrx.util.LanguagePreference

@Composable
fun LanguagePickerScreen(
    onLanguageSelected: (String) -> Unit,
    context: android.content.Context
) {
    val currentLanguage = LanguagePreference.getLanguage(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.select_language),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        LanguageOption(
            language = "English",
            code = "en",
            isSelected = currentLanguage == "en",
            onClick = { onLanguageSelected("en") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LanguageOption(
            language = "हिन्दी",
            code = "hi",
            isSelected = currentLanguage == "hi",
            onClick = { onLanguageSelected("hi") }
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { onLanguageSelected(currentLanguage) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.continue_btn))
        }
    }
}

@Composable
fun LanguageOption(
    language: String,
    code: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = language,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

