package com.urbansetu.app.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.urbansetu.app.nav.NavGraph
import com.urbansetu.app.nav.Route

@Composable
fun MainScaffold() {

    val nav = rememberNavController()

    val backStackEntry by nav.currentBackStackEntryAsState()

    var currentRoute by remember {
        mutableStateOf(Route.Brands.r)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                // BRANDS
                NavigationBarItem(
                    selected = currentRoute == Route.Brands.r,
                    onClick = {
                        currentRoute = Route.Brands.r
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

                // GRIEVANCE SCANNER
                NavigationBarItem(
                    selected = currentRoute == Route.Grievance.r,
                    onClick = {
                        currentRoute = Route.Grievance.r
                        nav.navigate(Route.Grievance.r) {
                            popUpTo(nav.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            Icons.Filled.CameraAlt,
                            contentDescription = "Scanner"
                        )
                    },
                    label = {
                        Text("Scanner")
                    }
                )

                // PETITION
                NavigationBarItem(
                    selected = currentRoute == Route.Petition.r,
                    onClick = {
                        currentRoute = Route.Petition.r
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
                            Icons.Filled.Assignment,
                            contentDescription = "Petitions"
                        )
                    },
                    label = {
                        Text("Petitions")
                    }
                )

            }
        }
    ) { innerPadding ->
        NavGraph(
            navController = nav,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
