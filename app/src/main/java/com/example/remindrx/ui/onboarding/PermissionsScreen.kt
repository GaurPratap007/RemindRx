package com.example.remindrx.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.remindrx.R
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionsScreen(
    onPermissionsGranted: () -> Unit
) {
    val permissions = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
        add(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val permissionsState = rememberMultiplePermissionsState(permissions)
    val coroutineScope = rememberCoroutineScope()

    // Track if we've already called the callback to prevent multiple calls
    var hasCalledCallback by remember { mutableStateOf(false) }

    // Function to check and proceed if permissions are granted
    fun checkAndProceed() {
        if (!hasCalledCallback && (permissions.isEmpty() || permissionsState.allPermissionsGranted)) {
            hasCalledCallback = true
            onPermissionsGranted()
        }
    }

    // Check permissions on initial load
    LaunchedEffect(Unit) {
        checkAndProceed()
    }

    // Watch for permission status changes
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        checkAndProceed()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.permissions_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text(
            text = stringResource(R.string.notification_permission_desc),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = {
                permissionsState.launchMultiplePermissionRequest()
                // Check permissions after a delay to allow state to update when dialog is dismissed
                coroutineScope.launch {
                    delay(300)
                    checkAndProceed()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.grant_permission))
        }
    }
}

