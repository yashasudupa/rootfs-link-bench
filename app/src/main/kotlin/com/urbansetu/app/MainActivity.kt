package com.urbansetu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.urbansetu.app.home.LanguageSelectionScreen
import com.urbansetu.app.home.MainScaffold
import com.urbansetu.app.home.SplashScreen
import com.urbansetu.app.ui.theme.UrbanSetuTheme

enum class OnboardingStep {
    SPLASH,
    LANGUAGE,
    MAIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetRoute = intent?.getStringExtra("route")
        setContent {
            UrbanSetuTheme {
                var currentStep by remember {
                    mutableStateOf(if (targetRoute != null) OnboardingStep.MAIN else OnboardingStep.SPLASH)
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Crossfade(
                        targetState = currentStep,
                        animationSpec = tween(durationMillis = 600),
                        label = "AppScreenTransition"
                    ) { step ->
                        when (step) {
                            OnboardingStep.SPLASH -> {
                                SplashScreen {
                                    currentStep = OnboardingStep.LANGUAGE
                                }
                            }
                            OnboardingStep.LANGUAGE -> {
                                LanguageSelectionScreen { _ ->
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
