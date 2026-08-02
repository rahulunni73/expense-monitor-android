package com.lazycoder.expensemonitor

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.applock.AppLockViewModel
import com.lazycoder.expensemonitor.navigation.AppNavHost
import com.lazycoder.expensemonitor.ui.screens.applock.LockScreen
import com.lazycoder.expensemonitor.ui.screens.onboarding.OnboardingScreen
import com.lazycoder.expensemonitor.ui.screens.onboarding.OnboardingViewModel
import com.lazycoder.expensemonitor.ui.theme.AppThemeViewModel
import com.lazycoder.expensemonitor.ui.theme.ExpenseMonitorTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

// FragmentActivity, not ComponentActivity — BiometricPrompt (Phase 10) requires a
// FragmentActivity/Fragment host to manage its dialog across configuration changes.
// FragmentActivity extends ComponentActivity, so setContent/enableEdgeToEdge are
// unaffected.
@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // installSplashScreen() must be called before super.onCreate(), per the standard
        // core-splashscreen migration guide.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var keepSplashOnScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }
        // The framework re-applies postSplashScreenTheme to the window when the splash
        // exits, which can reset system bar appearance back to the theme's default —
        // after Compose's own SideEffect (below) already set it. Re-apply once more right
        // after removal to close that timing gap.
        var currentDarkThemeForStatusBar = false
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            splashScreenView.view.animate()
                .alpha(0f)
                .setDuration(300L)
                .withEndAction {
                    splashScreenView.remove()
                    WindowCompat.getInsetsController(window, splashScreenView.view).apply {
                        isAppearanceLightStatusBars = !currentDarkThemeForStatusBar
                        isAppearanceLightNavigationBars = !currentDarkThemeForStatusBar
                    }
                }
                .start()
        }

        setContent {
            // Spec calls for a "brief" splash — this minimum hold also covers the typical
            // DataStore read latency for the flows below, so Onboarding/App Lock's real
            // state is ready before the splash's own fade-out even starts.
            LaunchedEffect(Unit) {
                delay(400)
                keepSplashOnScreen = false
            }

            val appThemeViewModel: AppThemeViewModel = hiltViewModel()
            val themePreset by appThemeViewModel.themePreset.collectAsState()
            val appLockViewModel: AppLockViewModel = hiltViewModel()
            val shouldShowLockScreen by appLockViewModel.shouldShowLockScreen.collectAsState()
            val onboardingViewModel: OnboardingViewModel = hiltViewModel()
            val shouldShowOnboarding by onboardingViewModel.shouldShowOnboarding.collectAsState()
            val darkTheme = isSystemInDarkTheme()

            // System status/nav bar icon appearance doesn't follow ExpenseMonitorTheme's
            // colorScheme automatically (that's Compose-only) — set it explicitly here so
            // it reacts to the same dark/light resolution the app theme uses.
            val view = LocalView.current
            SideEffect {
                currentDarkThemeForStatusBar = darkTheme
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            ExpenseMonitorTheme(themePreset = themePreset, darkTheme = darkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavHost()
                    // LockScreen auto-triggers a system biometric prompt as soon as it
                    // composes, so it must not even mount while onboarding is pending —
                    // not just render underneath it. Onboarding always takes priority.
                    if (shouldShowLockScreen && !shouldShowOnboarding) {
                        LockScreen()
                    }
                    if (shouldShowOnboarding) {
                        OnboardingScreen(onFinished = onboardingViewModel::onOnboardingFinished)
                    }
                }
            }
        }
    }
}
