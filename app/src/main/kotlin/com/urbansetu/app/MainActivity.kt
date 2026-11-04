package com.urbansetu.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.urbansetu.app.home.LanguageSelectionScreen
import com.urbansetu.app.home.MainScaffold
import com.urbansetu.app.home.SplashScreen
import com.urbansetu.app.ui.theme.UrbanSetuTheme

enum class OnboardingStep {
    SPLASH,
    LANGUAGE,
    PORTAL_SELECT,
    MAIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetRoute = intent?.getStringExtra("route")
        val prefs = getSharedPreferences("urbansetu_prefs", Context.MODE_PRIVATE)
        val isOnboarded = prefs.getBoolean("onboarding_complete", false)

        setContent {
            UrbanSetuTheme {
                var currentStep by rememberSaveable {
                    mutableStateOf(if (targetRoute != null || isOnboarded) OnboardingStep.MAIN else OnboardingStep.SPLASH)
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Crossfade(
                        targetState = currentStep,
                        animationSpec = tween(durationMillis = 400),
                        label = "AppScreenTransition"
                    ) { step ->
                        when (step) {
                            OnboardingStep.SPLASH -> {
                                SplashScreen {
                                    if (prefs.getBoolean("onboarding_complete", false)) {
                                        currentStep = OnboardingStep.MAIN
                                    } else {
                                        currentStep = OnboardingStep.LANGUAGE
                                    }
                                }
                            }
                            OnboardingStep.LANGUAGE -> {
                                LanguageSelectionScreen { _ ->
                                    currentStep = OnboardingStep.PORTAL_SELECT
                                }
                            }
                            OnboardingStep.PORTAL_SELECT -> {
                                com.urbansetu.app.home.PortalSelectionScreen { role ->
                                    prefs.edit()
                                        .putBoolean("onboarding_complete", true)
                                        .putString("user_portal_role", role)
                                        .apply()
                                    currentStep = OnboardingStep.MAIN
                                }
                            }
                            OnboardingStep.MAIN -> {
                                MainScaffold(startRoute = targetRoute ?: com.urbansetu.app.nav.Route.Home.r)
                            }
                        }
                    }
                }
            }
        }
    }
}
