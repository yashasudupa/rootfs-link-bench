package com.urbansetu.app.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.urbansetu.app.nav.NavGraph
import com.urbansetu.app.nav.Route
import kotlinx.coroutines.delay

@Composable
fun MainScaffold() {

    val nav = rememberNavController()

    val backStackEntry by nav.currentBackStackEntryAsState()

    var currentRoute by remember {
        mutableStateOf(Route.Brands.r)
    }

    // State to control visibility of the bottom bar
    var isBarVisible by remember { mutableStateOf(true) }
    // Counter to track interactions and reset the hide timer
    var interactionCount by remember { mutableIntStateOf(0) }

    // Effect to automatically hide the bottom bar after 5 seconds of inactivity
    LaunchedEffect(interactionCount) {
        isBarVisible = true
        delay(5000)
        isBarVisible = false
    }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = isBarVisible,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar {

                    // BRANDS
                    NavigationBarItem(
                        selected = currentRoute == Route.Brands.r,
                        onClick = {
                            currentRoute = Route.Brands.r
                            interactionCount++
                            nav.navigate(Route.Brands.r) {
                                popUpTo(nav.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Filled.LocalOffer,
                                contentDescription = "Brands"
                            )
                        },
                        label = {
                            Text("Brands")
                        }
                    )

                    // MAP
                    NavigationBarItem(
                        selected = currentRoute == Route.Map.r,
                        onClick = {
                            currentRoute = Route.Map.r
                            interactionCount++
                            nav.navigate(Route.Map.r) {
                                popUpTo(nav.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Filled.Place,
                                contentDescription = "Map"
                            )
                        },
                        label = {
                            Text("Map")
                        }
                    )

                    // DIGITAL TWIN
                    NavigationBarItem(
                        selected = currentRoute == Route.DigitalTwin.r,
                        onClick = {
                            currentRoute = Route.DigitalTwin.r
                            interactionCount++
                            nav.navigate(Route.DigitalTwin.r) {
                                popUpTo(nav.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Filled.Place,
                                contentDescription = "Digital Twin"
                            )
                        },
                        label = {
                            Text("3D Twin")
                        }
                    )

                    // HOTSPOTS
                    NavigationBarItem(
                        selected = currentRoute == Route.Hotspots.r,
                        onClick = {
                            currentRoute = Route.Hotspots.r
                            interactionCount++
                            nav.navigate(Route.Hotspots.r) {
                                popUpTo(nav.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Filled.Group,
                                contentDescription = "Hotspots"
                            )
                        },
                        label = {
                            Text("Hotspots")
                        }
                    )

                    // PETITION
                    NavigationBarItem(
                        selected = currentRoute == Route.Petition.r,
                        onClick = {
                            currentRoute = Route.Petition.r
                            interactionCount++
                            nav.navigate(Route.Petition.r) {
                                popUpTo(nav.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Filled.Flag,
                                contentDescription = "Petition"
                            )
                        },
                        label = {
                            Text("Petition")
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        // Wrap the main content in a Box that detects interactions to show the navigation bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // Use Initial pass to detect interaction without consuming it
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial)
                            interactionCount++
                        }
                    }
                }
        ) {
            NavGraph(
                navController = nav,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
