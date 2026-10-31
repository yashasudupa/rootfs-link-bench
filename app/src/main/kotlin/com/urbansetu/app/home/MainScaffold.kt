package com.urbansetu.app.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.urbansetu.app.nav.NavGraph
import com.urbansetu.app.nav.Route
import com.urbansetu.app.ui.components.UrbanBottomNavBar

object BottomBarController {
    var isBottomBarVisible by mutableStateOf(true)
}

@Composable
fun MainScaffold(startRoute: String = Route.Home.r) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination?.route ?: Route.Home.r

    // Hide bottom bar on fullscreen chat and grievance reporting flows
    val shouldHideBottomBar = currentDestination == Route.AIChat.r ||
            currentDestination == Route.ReportHazard.r ||
            currentDestination == Route.VerifyResolution.r

    Scaffold(
        bottomBar = {
            if (BottomBarController.isBottomBarVisible && !shouldHideBottomBar) {
                UrbanBottomNavBar(
                    currentRoute = when (currentDestination) {
                        Route.Home.r -> "home"
                        Route.Explore.r, Route.Map.r, Route.DigitalTwin.r -> "explore"
                        Route.Tracking.r -> "track"
                        Route.Survey.r -> "survey"
                        Route.Welfare.r, Route.Wallet.r -> "welfare"
                        else -> ""
                    },
                    onNavigate = { tab ->
                        when (tab) {
                            "home" -> {
                                if (currentDestination != Route.Home.r) {
                                    if (!nav.popBackStack(Route.Home.r, false)) {
                                        nav.navigate(Route.Home.r) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                            "explore" -> {
                                if (currentDestination != Route.Explore.r) {
                                    nav.navigate(Route.Explore.r) {
                                        popUpTo(nav.graph.startDestinationId) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                            "track" -> {
                                if (currentDestination != Route.Tracking.r) {
                                    nav.navigate(Route.Tracking.r) {
                                        popUpTo(nav.graph.startDestinationId) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                            "survey" -> {
                                if (currentDestination != Route.Survey.r) {
                                    nav.navigate(Route.Survey.r) {
                                        popUpTo(nav.graph.startDestinationId) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                            "welfare" -> {
                                if (currentDestination != Route.Welfare.r) {
                                    nav.navigate(Route.Welfare.r) {
                                        popUpTo(nav.graph.startDestinationId) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    },
                    onFabClick = {
                        nav.navigate(Route.ReportHazard.r)
                    }
                )
            }
        }
    ) { innerPadding ->
        NavGraph(
            navController = nav,
            modifier = Modifier.padding(innerPadding),
            start = startRoute
        )
    }
}
