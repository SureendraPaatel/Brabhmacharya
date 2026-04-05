package com.brabhmacharya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.brabhmacharya.core.designsystem.theme.BrahmacharyaTheme
import com.datastore.PreferencesRepository
import com.presentation.navigation.AppNavHost
import com.presentation.navigation.Screen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Null until the async check completes — NavHost must not be created before
        // the correct start destination is known (NavHost ignores startDestination
        // changes after the first composition).
        val startDestination = mutableStateOf<String?>(null)
        var keepSplashScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }

        lifecycleScope.launch {
            try {
                // 5-second safety net: if DataStore never emits, dismiss the splash
                // and fall back to onboarding rather than hanging forever.
                withTimeout(5_000L) {
                    val onboardingCompleted = preferencesRepository.isOnboardingCompleted()
                    startDestination.value = if (onboardingCompleted) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Onboarding.route
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Timber.w("Preferences read timed out — defaulting to onboarding")
                startDestination.value = Screen.Onboarding.route
            } catch (e: Exception) {
                Timber.e(e, "Failed to read preferences — defaulting to onboarding")
                startDestination.value = Screen.Onboarding.route
            } finally {
                // Always clear the flag so the splash is never stuck on-screen.
                keepSplashScreen = false
            }
        }

        setContent {
            BrahmacharyaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Only render AppNavHost once the destination is determined.
                    // Reading `startDestination.value` inside the composable makes
                    // Compose recompose this block when the coroutine writes the value.
                    val destination by startDestination
                    if (destination != null) {
                        AppNavHost(startDestination = destination!!)
                    }
                }
            }
        }

        Timber.d("MainActivity created")
    }
}

/*

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.brabhmacharya.core.designsystem.theme.BrahmacharyaTheme
import com.datastore.PreferencesRepository
import com.presentation.navigation.AppNavHost
import com.presentation.navigation.Screen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        var keepSplashScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }

        enableEdgeToEdge()

        val startDestination = mutableStateOf(Screen.Dashboard.route)

        lifecycleScope.launch {
            val onboardingCompleted = preferencesRepository.isOnboardingCompleted()
            startDestination.value = if (onboardingCompleted) {
                Screen.Dashboard.route
            } else {
                Screen.Onboarding.route
            }
            keepSplashScreen = false
        }

        setContent {
            BrahmacharyaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(startDestination = startDestination.value)
                }
            }
        }

        Timber.d("✅ MainActivity created")
    }

    override fun onResume() {
        super.onResume()
        Timber.d("MainActivity resumed")
    }

    override fun onPause() {
        super.onPause()
        Timber.d("MainActivity paused")
    }
}



@Composable
private fun AppContent(
    onThemeToggle: () -> Unit
) {
    // Temporary placeholder screen
    // This will be replaced with proper navigation in Phase 2
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.Text(
                text = "🕉️",
                style = MaterialTheme.typography.displayLarge
            )
            androidx.compose.material3.Text(
                text = "Brahmacharya",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            androidx.compose.material3.Text(
                text = "Foundation Setup Complete",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            androidx.compose.material3.Button(
                onClick = onThemeToggle,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                androidx.compose.material3.Text("Toggle Theme")
            }
        }
    }
}


 */
