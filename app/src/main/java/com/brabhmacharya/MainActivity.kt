package com.brabhmacharya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.brabhmacharya.core.designsystem.theme.BrahmacharyaTheme
import com.brabhmacharya.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import timber.log.Timber

/**
 * ARCHITECT LEVEL OPTIMIZATION:
 * 
 * Key principle: Minimize main thread blocking during setContent()
 * 
 * Strategy:
 * 1. Call setContent() immediately (this is FAST if done right)
 * 2. Keep splash visible during composition
 * 3. Use LaunchedEffect to defer heavy work INSIDE Compose
 * 4. Compose lazy-loads child composables
 * 
 * Why this works:
 * - setContent() returns quickly (doesn't wait for composition)
 * - Splash screen stays visible while Compose builds tree
 * - Heavy initialization (theme, navigation) deferred
 * - Main thread free to render frames
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. Install splash FIRST (before super.onCreate)
        val splashScreen = installSplashScreen()
        
        // 2. Super.onCreate() ASAP
        super.onCreate(savedInstanceState)
        
        // 3. enableEdgeToEdge ASAP (lightweight operation)
        enableEdgeToEdge()
        
        // 4. Call setContent() IMMEDIATELY
        // This returns quickly - Compose handles composition asynchronously
        setContent {
            // 5. Track composition completion
            var isCompositionReady by remember { mutableStateOf(false) }
            
            // 6. Keep splash visible until composition is done
            splashScreen.setKeepOnScreenCondition { !isCompositionReady }
            
            // 7. Design-system theme — provides custom colors, spacing, shapes
            // BrahmacharyaTheme (design system) instead of BrabhmacharyaTheme (app stub),
            // so LocalCustomColors is always available for all child composables.
            BrahmacharyaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 8. Lazy navigation - screens load on demand
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavigation()
                    }
                }
            }
            
            // 9. Mark composition complete after first frame
            LaunchedEffect(Unit) {
                // Wait for first frame to render
                delay(50)
                isCompositionReady = true
                Timber.d("MainActivity composition ready, splash hidden")
            }
        }
        
        Timber.d("MainActivity onCreate completed immediately")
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
