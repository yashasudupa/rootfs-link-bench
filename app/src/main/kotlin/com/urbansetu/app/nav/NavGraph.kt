package com.urbansetu.app.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.urbansetu.app.wallet.WalletViewModel
import com.urbansetu.app.map.MapScreen
import com.urbansetu.app.map.DigitalTwinScreen

import com.urbansetu.app.hotspots.HotspotsScreen
import com.urbansetu.app.grievance.GrievanceScannerScreen
import com.urbansetu.app.brands.BrandsScreen
import com.urbansetu.app.petition.PetitionScreen

sealed class Route(val r: String) {
  object DigitalTwin : Route("digital_twin")
  object Brands : Route("brands")
  object Map : Route("map")


  object Hotspots : Route("hotspots")
  object Grievance : Route("grievance")
  object Petition : Route("petition")
}

@Composable
fun NavGraph(
  navController: NavHostController,
  modifier: Modifier = Modifier,
  start: String = Route.Brands.r
) {
  val walletViewModel: WalletViewModel = viewModel()

  NavHost(
    navController = navController,
    startDestination = start,
    modifier = modifier
  ) {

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

    composable(Route.Grievance.r) {
      GrievanceScannerScreen()
    }
    
    composable(Route.Petition.r) {
      PetitionScreen()
    }
  }
}
