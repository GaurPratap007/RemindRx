package com.example.remindrx

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.compose.rememberNavController
import java.util.Locale
import com.example.remindrx.ui.MainScreen
import com.example.remindrx.ui.onboarding.LanguagePickerScreen
import com.example.remindrx.ui.onboarding.PermissionsScreen
import com.example.remindrx.ui.theme.RemindRxTheme
import com.example.remindrx.util.LanguagePreference
import com.example.remindrx.util.OnboardingState

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context?) {
        val context = newBase ?: return super.attachBaseContext(newBase)
        val language = LanguagePreference.getLanguage(context)
        val locale = if (language == "hi") {
            Locale.Builder().setLanguage("hi").setRegion("IN").build()
        } else {
            Locale.ENGLISH
        }
        val config = context.resources.configuration
        val wrappedContext = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            config.setLocale(locale)
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            context
        }
        super.attachBaseContext(wrappedContext)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Create notification channel
        com.example.remindrx.util.NotificationChannelManager.createNotificationChannel(this)
        
        setContent {
            RemindRxApp()
        }
    }
}

@Composable
fun RemindRxApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isOnboardingComplete = remember {
        OnboardingState.isOnboardingComplete(context)
    }
    var currentLanguage by remember {
        mutableStateOf(LanguagePreference.getLanguage(context))
    }
    var onboardingStep by remember { mutableStateOf(0) }
    var permissionsGranted by remember { mutableStateOf(false) }

    RemindRxTheme {
        if (!isOnboardingComplete) {
            when (onboardingStep) {
                0 -> {
                    LanguagePickerScreen(
                        onLanguageSelected = { lang ->
                            LanguagePreference.setLanguage(context, lang)
                            currentLanguage = lang
                            onboardingStep = 1
                        },
                        context = context
                    )
                }
                1 -> {
                    PermissionsScreen(
                        onPermissionsGranted = {
                            permissionsGranted = true
                            OnboardingState.setOnboardingComplete(context, true)
                        }
                    )
                }
            }
        } else {
            val navController = rememberNavController()
            MainScreen(navController = navController)
        }
    }
}