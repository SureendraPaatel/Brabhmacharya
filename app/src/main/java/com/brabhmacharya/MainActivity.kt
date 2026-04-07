package com.brabhmacharya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.brabhmacharya.core.designsystem.theme.BrahmacharyaTheme
import com.datastore.PreferencesRepository
import com.datastore.model.ThemeMode
import com.datastore.model.UserPreferences
import com.presentation.navigation.AppNavHost
import com.presentation.navigation.Screen
import com.security.applock.AppLockManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var appLockManager: AppLockManager

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startDestination = mutableStateOf<String?>(null)
        var keepSplashScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }

        val openTracker = intent?.action == com.brabhmacharya.worker.DailyReminderWorker.ACTION_OPEN_TRACKER

        lifecycleScope.launch {
            try {
                withTimeout(5_000L) {
                    val onboardingCompleted = preferencesRepository.isOnboardingCompleted()
                    startDestination.value = when {
                        !onboardingCompleted -> Screen.Onboarding.route
                        openTracker -> Screen.Tracker.route
                        else -> Screen.Dashboard.route
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Timber.w("Preferences read timed out — defaulting to onboarding")
                startDestination.value = Screen.Onboarding.route
            } catch (e: Exception) {
                Timber.e(e, "Failed to read preferences — defaulting to onboarding")
                startDestination.value = Screen.Onboarding.route
            } finally {
                keepSplashScreen = false
            }
        }

        setContent {
            val preferences by preferencesRepository.userPreferences.collectAsState(
                initial = com.datastore.model.UserPreferences()
            )
            val darkTheme = when {
                preferences.darkModeScheduleEnabled -> isDarkModeScheduleActive(
                    preferences.darkModeStartHour, preferences.darkModeEndHour
                )
                preferences.themeMode == ThemeMode.LIGHT -> false
                preferences.themeMode == ThemeMode.DARK -> true
                else -> isSystemInDarkTheme()
            }

            BrahmacharyaTheme(
                darkTheme = darkTheme,
                dynamicColor = preferences.useDynamicColors
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val destination by startDestination
                    if (destination != null) {
                        // App lock overlay — rendered on top of NavHost when locked
                        val isLocked by appLockManager.isLocked.collectAsState()

                        // Lifecycle observer: update active time on resume, check lock on pause
                        val lifecycleOwner = LocalLifecycleOwner.current
                        DisposableEffect(lifecycleOwner) {
                            val observer = LifecycleEventObserver { _, event ->
                                when (event) {
                                    Lifecycle.Event.ON_RESUME -> appLockManager.updateLastActiveTime()
                                    Lifecycle.Event.ON_PAUSE -> {
                                        if (appLockManager.shouldLockApp()) {
                                            appLockManager.lockApp()
                                        }
                                    }
                                    else -> Unit
                                }
                            }
                            lifecycleOwner.lifecycle.addObserver(observer)
                            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                        }

                        if (isLocked) {
                            AppLockScreen(
                                onUnlock = { pin ->
                                    if (appLockManager.verifyPin(pin)) {
                                        appLockManager.unlockApp()
                                        true
                                    } else {
                                        false
                                    }
                                }
                            )
                        } else {
                            AppNavHost(startDestination = destination!!)
                        }
                    }
                }
            }
        }

        Timber.d("MainActivity created")
    }
}

/**
 * Returns true if the current hour falls within the scheduled dark-mode window.
 * Handles overnight ranges (e.g. startHour=20, endHour=7 → dark from 20:xx to 06:59).
 */
private fun isDarkModeScheduleActive(startHour: Int, endHour: Int): Boolean {
    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return if (startHour <= endHour) {
        currentHour in startHour until endHour
    } else {
        currentHour >= startHour || currentHour < endHour
    }
}

@Composable
private fun AppLockScreen(onUnlock: (String) -> Boolean) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("🔒", style = MaterialTheme.typography.displayMedium)
            Text(
                "App Locked",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "Enter your PIN to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = pin,
                onValueChange = {
                    if (it.length <= 6) {
                        pin = it
                        error = false
                    }
                },
                label = { Text("PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = error,
                supportingText = if (error) ({ Text("Incorrect PIN") }) else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val success = onUnlock(pin)
                    if (!success) {
                        error = true
                        pin = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = pin.isNotEmpty()
            ) {
                Text("Unlock")
            }
        }
    }
}
