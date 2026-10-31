package com.urbansetu.app.nav

import com.urbansetu.app.survey.SurveyScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.urbansetu.app.wallet.WalletViewModel
import com.urbansetu.app.map.MapScreen
import com.urbansetu.app.map.DigitalTwinScreen
import com.urbansetu.app.map.ExploreCityScreen
import com.urbansetu.app.hotspots.HotspotsScreen
import com.urbansetu.app.grievance.GrievanceScannerScreen
import com.urbansetu.app.brands.BrandsScreen
import com.urbansetu.app.petition.PetitionScreen
import com.urbansetu.app.ai.CitizenAIScreen
import com.urbansetu.app.ai.AIChatScreen
import com.urbansetu.app.home.HomeScreen
import com.urbansetu.app.tracking.IssueTrackingScreen
import com.urbansetu.app.report.ReportHazardFlow
import com.urbansetu.app.report.VerifyResolutionScreen
import com.urbansetu.app.welfare.VerifiedSchemesScreen
import com.urbansetu.app.wallet.KarmaWalletScreen
import com.urbansetu.app.profile.ProfileScreen
import com.urbansetu.app.traffic.TrafficMobilityScreen

object AIChatBridge {
    var pendingPrompt: String? = null
}

sealed class Route(val r: String) {
    object Home : Route("home")
    object Explore : Route("explore")
    object AIChat : Route("ai_chat")
    object Tracking : Route("tracking")
    object ReportHazard : Route("report_hazard")
    object Welfare : Route("welfare")
    object Survey : Route("survey")
    object Wallet : Route("wallet")
    object VerifyResolution : Route("verify_resolution")
    object Profile : Route("profile")

    // Additional & Grievance routes
    object Grievance : Route("grievance")
    object CitizenAI : Route("citizen_ai")
    object Brands : Route("brands")
    object Map : Route("map")
    object DigitalTwin : Route("digital_twin")
    object Hotspots : Route("hotspots")
    object Petition : Route("petition")
    object Traffic : Route("traffic")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    start: String = Route.Home.r
) {
    val walletViewModel: WalletViewModel = viewModel()
    val karmaBalance by walletViewModel.points.collectAsState()

    NavHost(
        navController = navController,
        startDestination = start,
        modifier = modifier
    ) {
        // SCREEN 3: HOME DASHBOARD
        composable(Route.Home.r) {
            HomeScreen(
                karmaPoints = karmaBalance,
                onStartChat = { navController.navigate(Route.AIChat.r) },
                onReportHazard = { navController.navigate(Route.ReportHazard.r) },
                onOpenKarma = { navController.navigate(Route.Wallet.r) },
                onOpenWelfare = { navController.navigate(Route.Welfare.r) },
                onOpenExplore = { navController.navigate(Route.Explore.r) },
                onOpenPetitions = { navController.navigate(Route.Petition.r) },
                onOpenBrands = { navController.navigate(Route.Brands.r) },
                onOpenProfile = { navController.navigate(Route.Profile.r) },
                onOpenTraffic = { navController.navigate(Route.Traffic.r) }
            )
        }

        // CITIZEN PROFILE & APP LANGUAGE PREFERENCES
        composable(Route.Profile.r) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Route.Home.r) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        // UNIFIED EXPLORE SCREEN (2D Map & 3D Bengaluru Digital Twin)
        composable(Route.Explore.r) {
            ExploreCityScreen(navController = navController)
        }

        // SCREEN 4: AI CHAT (UrbanSetu AI Live)
        composable(Route.AIChat.r) {
            AIChatScreen(
                initialPrompt = AIChatBridge.pendingPrompt,
                onClearInitialPrompt = { AIChatBridge.pendingPrompt = null },
                onBack = { navController.popBackStack() },
                onOpenCamera = { navController.navigate(Route.ReportHazard.r) }
            )
        }

        // SCREEN 5: ISSUE TRACKING (Dynamic real-time timeline)
        composable(Route.Tracking.r) {
            IssueTrackingScreen(
                onBack = { navController.popBackStack() },
                onChatWithOfficer = { navController.navigate(Route.AIChat.r) },
                onReportGrievance = { navController.navigate(Route.ReportHazard.r) }
            )
        }

        // SCREENS 6, 7, 8, 9: REPORT HAZARD MAP-FIRST GRIEVANCE FORM
        composable(Route.ReportHazard.r) {
            ReportHazardFlow(
                onDismiss = { navController.popBackStack() },
                onTrackProgress = { _ -> navController.navigate(Route.Tracking.r) },
                onFinishToHome = { navController.navigate(Route.Home.r) }
            )
        }

        // ADMIN WARD SURVEY & TELEMETRY STUDIO
        composable(Route.Survey.r) {
            SurveyScreen(
                onBack = { navController.popBackStack() },
                onNavigateToMap = { navController.navigate(Route.Home.r) },
                onNavigateToTwin = { navController.navigate(Route.Explore.r) }
            )
        }

        // SCREEN 10: VERIFIED SCHEMES / WELFARE
        composable(Route.Welfare.r) {
            VerifiedSchemesScreen(
                onBack = { navController.popBackStack() },
                onCheckEligibility = { query ->
                    AIChatBridge.pendingPrompt = query
                    navController.navigate(Route.AIChat.r)
                }
            )
        }

        // SCREEN 11: KARMA WALLET
        composable(Route.Wallet.r) {
            KarmaWalletScreen(
                balancePoints = karmaBalance,
                onBack = { navController.popBackStack() },
                onRedeem = { _ -> }
            )
        }

        // SCREEN 12: VERIFY RESOLUTION
        composable(Route.VerifyResolution.r) {
            VerifyResolutionScreen(
                onBack = { navController.popBackStack() },
                onConfirmVerification = {
                    walletViewModel.addPoints(50)
                    navController.navigate(Route.Wallet.r)
                },
                onReopen = { navController.popBackStack() }
            )
        }

        // GRIEVANCE SCANNER
        composable(Route.Grievance.r) {
            GrievanceScannerScreen()
        }

        // PRESERVED ROUTES
        composable(Route.CitizenAI.r) {
            CitizenAIScreen()
        }

        composable(Route.Brands.r) {
            BrandsScreen(
                onBrandClick = { },
                walletViewModel = walletViewModel
            )
        }

        composable(Route.Map.r) {
            MapScreen()
        }

        composable(Route.DigitalTwin.r) {
            DigitalTwinScreen(navController = navController)
        }

        composable(Route.Hotspots.r) {
            HotspotsScreen()
        }

        composable(Route.Petition.r) {
            PetitionScreen()
        }

        composable(Route.Traffic.r) {
            TrafficMobilityScreen(onBack = { navController.popBackStack() })
        }
    }
}
