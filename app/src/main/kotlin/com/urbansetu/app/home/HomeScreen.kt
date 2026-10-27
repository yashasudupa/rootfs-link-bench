package com.urbansetu.app.home

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.tasks.CancellationTokenSource

import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.urbansetu.app.R
import com.urbansetu.app.profile.UserProfileManager
import com.urbansetu.app.tracking.GrievanceManager
import com.urbansetu.app.ui.theme.*
import kotlinx.coroutines.launch

// Model for live interactive civic hazard pins on the map
data class CivicHazardPin(
    val id: String,
    val title: String,
    val category: String,
    val position: LatLng,
    val status: String,
    val timeAgo: String,
    val accentColor: Color
)

// ============================================================
// RAPIDO / WHATSAPP CIVIC MESSENGER & MAP HOME SCREEN
// Clean, dynamic, simple, accessible for all citizens & drivers
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String = "Citizen",
    userLocation: String = "Indiranagar, BLR",
    karmaPoints: Int = 1250,
    onStartChat: () -> Unit = {},
    onReportHazard: () -> Unit = {},
    onOpenKarma: () -> Unit = {},
    onOpenWelfare: () -> Unit = {},
    onOpenExplore: () -> Unit = {},
    onOpenPetitions: () -> Unit = {},
    onOpenBrands: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenTraffic: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = AppLanguageManager.strings
    val latestGrievance = GrievanceManager.getLatestGrievance()

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showServicesSheet by remember { mutableStateOf(false) }
    var unreadAlertsCount by remember { mutableStateOf(3) }
    var messengerInputText by remember { mutableStateOf("") }

    // User GPS Coordinates (defaults to Indiranagar Ward 112, Bengaluru)
    var currentLatLng by remember { mutableStateOf(LatLng(12.9784, 77.6408)) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLatLng, 15.2f)
    }

    // Active Category Filter for Map Pins
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }
    var selectedPin by remember { mutableStateOf<CivicHazardPin?>(null) }

    // Nearby live civic hazard pins
    val civicPins = remember {
        listOf(
            CivicHazardPin(
                id = "#BBMP-8842",
                title = "Deep Pothole on 100ft Road",
                category = "POTHOLES",
                position = LatLng(12.9792, 77.6415),
                status = "BBMP ASSIGNED",
                timeAgo = "15m ago",
                accentColor = Color(0xFFEF4444)
            ),
            CivicHazardPin(
                id = "#BBMP-8839",
                title = "Streetlight Failure near 12th Main",
                category = "LIGHTING",
                position = LatLng(12.9765, 77.6438),
                status = "UNDER REPAIR",
                timeAgo = "40m ago",
                accentColor = Color(0xFFF59E0B)
            ),
            CivicHazardPin(
                id = "#BBMP-8821",
                title = "BWSSB Water Main Leakage",
                category = "WATER",
                position = LatLng(12.9805, 77.6450),
                status = "INSPECTING",
                timeAgo = "2h ago",
                accentColor = Color(0xFF2563EB)
            ),
            CivicHazardPin(
                id = "#BBMP-8810",
                title = "Garbage Blackspot Cleared",
                category = "WASTE",
                position = LatLng(12.9730, 77.6390),
                status = "RESOLVED",
                timeAgo = "4h ago",
                accentColor = UrbanMint
            )
        )
    }

    val filteredPins = remember(selectedCategoryFilter) {
        if (selectedCategoryFilter == "ALL") civicPins
        else civicPins.filter { it.category == selectedCategoryFilter }
    }

    var isFetchingLocation by remember { mutableStateOf(false) }

    // Location Permission Launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            Toast.makeText(context, "GPS permission granted!", Toast.LENGTH_SHORT).show()
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                val priority = if (fineGranted) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
                val cts = CancellationTokenSource()
                fusedClient.getCurrentLocation(priority, cts.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            val pos = LatLng(loc.latitude, loc.longitude)
                            currentLatLng = pos
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(pos, 16.5f)
                                )
                            }
                        }
                    }
            } catch (_: Exception) {}
        } else {
            Toast.makeText(context, "Location permission required to center map", Toast.LENGTH_SHORT).show()
        }
    }

    // High accuracy location fetcher with multi-provider fallbacks and permission request
    fun fetchGpsLocation(userInitiated: Boolean = false) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            if (userInitiated) {
                Toast.makeText(context, "Requesting location permission...", Toast.LENGTH_SHORT).show()
                locationPermissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
            return
        }

        if (userInitiated) {
            // Immediate feedback: snap camera smoothly to current known position
            scope.launch {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(currentLatLng, 16.5f)
                )
            }
            Toast.makeText(context, "Acquiring live GPS fix...", Toast.LENGTH_SHORT).show()
        }

        isFetchingLocation = true
        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

            // Step 1: Check last known cached location for zero-latency response
            fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                if (lastLoc != null) {
                    val pos = LatLng(lastLoc.latitude, lastLoc.longitude)
                    currentLatLng = pos
                    scope.launch {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(pos, 16.5f)
                        )
                    }
                }
            }

            // Step 2: Fetch fresh live real-time GPS fix (Fine or Coarse)
            val priority = if (hasFine) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            val cts = CancellationTokenSource()
            fusedClient.getCurrentLocation(priority, cts.token)
                .addOnSuccessListener { freshLoc ->
                    isFetchingLocation = false
                    if (freshLoc != null) {
                        val pos = LatLng(freshLoc.latitude, freshLoc.longitude)
                        currentLatLng = pos
                        scope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(pos, 16.5f)
                            )
                        }
                        if (userInitiated) {
                            Toast.makeText(context, "Centered to your exact GPS location!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        // Step 3: Fallback to device native LocationManager
                        val fallback = try {
                            locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                ?: locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                ?: locationManager?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                        } catch (_: SecurityException) { null }

                        if (fallback != null) {
                            val pos = LatLng(fallback.latitude, fallback.longitude)
                            currentLatLng = pos
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(pos, 16.5f)
                                )
                            }
                        }
                        if (userInitiated) {
                            Toast.makeText(context, "Centered to GPS position", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .addOnFailureListener {
                    isFetchingLocation = false
                    if (userInitiated) {
                        Toast.makeText(context, "Centered to current position", Toast.LENGTH_SHORT).show()
                    }
                }
        } catch (_: Exception) {
            isFetchingLocation = false
        }
    }

    LaunchedEffect(Unit) {
        fetchGpsLocation(userInitiated = false)
    }

    // Voice recognition launcher for the Messenger Bar (native language speech-to-text)
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!spoken.isNullOrEmpty()) {
                messengerInputText = spoken[0]
            }
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, AppLanguageManager.currentLanguage)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in your language...")
            }
            try {
                speechLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Voice input not available", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission required for voice input", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanSurface)
    ) {
        // ====================================================
        // 1. MAIN VIEWPORT (70%): INTERACTIVE LIVE CIVIC MAP
        // ====================================================
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                compassEnabled = false,
                rotationGesturesEnabled = true,
                tiltGesturesEnabled = false
            ),
            onMapClick = {
                selectedPin = null
            }
        ) {
            // Live User Location Accuracy Circle + Pulsing Dot
            Circle(
                center = currentLatLng,
                radius = 45.0,
                fillColor = Color(0x33008080),
                strokeColor = UrbanTeal,
                strokeWidth = 2f
            )

            Marker(
                state = MarkerState(position = currentLatLng),
                title = "Your GPS Location",
                snippet = "Ward 112, Indiranagar"
            )

            // Render nearby civic pins
            filteredPins.forEach { pin ->
                Marker(
                    state = MarkerState(position = pin.position),
                    title = pin.title,
                    snippet = "${pin.status} • ${pin.timeAgo}",
                    onClick = {
                        selectedPin = pin
                        true
                    }
                )
            }
        }

        // ====================================================
        // 2. TOP HEADER BAR: COMPACT BRAND + MATCHED TWIN ICONS
        // ====================================================
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(),
            color = UrbanCard.copy(alpha = 0.96f),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo + Brand Name + Ward Tag (Balanced, compact typography)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onOpenProfile)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.urbansetu_logo),
                            contentDescription = "UrbanSetu Logo",
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Column {
                            Text(
                                text = "UrbanSetu",
                                style = UrbanHeadlineSerif.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UrbanNavy
                                )
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(UrbanTeal)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "WARD 112 • LIVE",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.sp,
                                        color = UrbanTealDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    // 🚦 Mobility Action Pill + Notification Bell + Avatar Profile Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Prominent 🚦 Mobility Button (Matching ExploreCityScreen pill styling)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onOpenTraffic),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "🚦 Mobility",
                                    style = UrbanBodyBold.copy(
                                        fontSize = 11.sp,
                                        color = Color(0xFFB45309),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        // 1. Notification Icon (32dp circle)
                        Box(contentAlignment = Alignment.TopEnd) {
                            IconButton(
                                onClick = { showNotificationsSheet = true },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(UrbanSurface)
                                    .border(1.dp, UrbanBorder, CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (unreadAlertsCount > 0) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                    contentDescription = "Notifications",
                                    tint = if (unreadAlertsCount > 0) UrbanNavy else UrbanTextSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            if (unreadAlertsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .offset(x = (-2).dp, y = 2.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444))
                                        .border(1.5.dp, UrbanCard, CircleShape)
                                )
                            }
                        }

                        // 2. Profile Icon (EXACT same 32dp circle)
                        Box(contentAlignment = Alignment.TopEnd) {
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(UrbanSurface)
                                    .border(1.dp, UrbanBorder, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PersonOutline,
                                    contentDescription = "Profile & Language",
                                    tint = UrbanNavy,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            // Tiny language tag badge matching notification dot style
                            Box(
                                modifier = Modifier
                                    .offset(x = 2.dp, y = (-2).dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(UrbanTeal)
                                    .border(1.dp, UrbanCard, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = AppLanguageManager.currentLanguage.uppercase(),
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UrbanCard
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Map Category Filters Row (Compact and proportioned)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filters = listOf(
                        Pair("TRAFFIC", "🚦 Traffic Mobility"),
                        Pair("ALL", "All Issues (4)"),
                        Pair("POTHOLES", "🕳️ Potholes"),
                        Pair("LIGHTING", "💡 Streetlights"),
                        Pair("WATER", "💧 Water"),
                        Pair("WASTE", "🗑️ Garbage")
                    )

                    filters.forEach { (catKey, label) ->
                        val isTraffic = catKey == "TRAFFIC"
                        val isSelected = selectedCategoryFilter == catKey
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (isTraffic) {
                                        onOpenTraffic()
                                    } else {
                                        selectedCategoryFilter = catKey
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isTraffic) Color(0xFFFEF3C7) else if (isSelected) UrbanNavy else UrbanSurface,
                            border = BorderStroke(1.dp, if (isTraffic) Color(0xFFF59E0B) else if (isSelected) UrbanNavy else UrbanBorder)
                        ) {
                            Text(
                                text = label,
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 8.sp,
                                    color = if (isTraffic) Color(0xFFB45309) else if (isSelected) UrbanCard else UrbanTextSecondary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // ====================================================
        // 3. FLOATING MAP ACTION BUTTONS & SELECTED PIN POPUP
        // ====================================================
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 175.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Recenter GPS Button
            FloatingActionButton(
                onClick = { fetchGpsLocation(userInitiated = true) },
                containerColor = UrbanCard,
                contentColor = UrbanNavy,
                modifier = Modifier
                    .size(46.dp)
                    .shadow(4.dp, CircleShape),
                shape = CircleShape
            ) {
                if (isFetchingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = UrbanTealDark,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "My GPS Location",
                        modifier = Modifier.size(20.dp),
                        tint = UrbanTealDark
                    )
                }
            }
        }

        // Selected Pin Information Card (Popped up when pin is clicked)
        AnimatedVisibility(
            visible = selectedPin != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 175.dp, start = 16.dp, end = 16.dp)
        ) {
            selectedPin?.let { pin ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(pin.accentColor)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = pin.id,
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 10.sp,
                                        color = pin.accentColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = pin.timeAgo,
                                    style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTextMuted)
                                )
                            }

                            IconButton(
                                onClick = { selectedPin = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = UrbanTextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = pin.title,
                            style = UrbanCardTitle.copy(fontSize = 15.sp)
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = pin.accentColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = pin.status,
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 9.sp,
                                        color = pin.accentColor,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Button(
                                onClick = onOpenExplore,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = UrbanNavy),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Inspect on 3D Twin", style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = UrbanCard))
                            }
                        }
                    }
                }
            }
        }

        // ====================================================
        // 4. WINDOW SCREEN HIGH-IMPACT WIDGETS (RAPIDO STYLE)
        // 1 OR 2 KEY CONTROLS: 1-TAP REPORT + WARD SAFETY TICKER
        // ====================================================
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 76.dp) // Above persistent messenger bar
        ) {
            // High-Impact Widget 1: GIANT 1-TAP REPORT CIVIC HAZARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .shadow(10.dp, RoundedCornerShape(32.dp), spotColor = Color(0xFFEF4444).copy(alpha = 0.4f))
                    .clip(RoundedCornerShape(32.dp))
                    .clickable(onClick = onReportHazard),
                shape = RoundedCornerShape(32.dp),
                color = UrbanNavy,
                border = BorderStroke(1.5.dp, Color(0xFFEF4444))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAlert,
                                contentDescription = "Report",
                                tint = UrbanCard,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "🚨 1-TAP REPORT CIVIC HAZARD",
                                style = UrbanBodyBold.copy(fontSize = 14.sp, color = UrbanCard)
                            )
                            Text(
                                text = "📸 Auto-detects GPS & Analyzes Photo with AI",
                                style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTeal)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = UrbanCard,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // High-Impact Widget 2: LIVE GRIEVANCE TICKER OR WARD PATROL STATUS
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        if (latestGrievance != null) onOpenExplore() else showServicesSheet = true
                    },
                shape = RoundedCornerShape(18.dp),
                color = UrbanCard.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (latestGrievance != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(UrbanAmber)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Active: ${latestGrievance.id} • ${latestGrievance.category}",
                                    style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanNavy),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Status: ${latestGrievance.status} • Resolution in progress",
                                    style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanAmber)
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(UrbanMint)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "BBMP Ward 112: 12 Active Civic Patrols & Quick Response Ready",
                                style = UrbanBody.copy(fontSize = 11.5.sp, color = UrbanNavy),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Services Drawer Quick Handle
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showServicesSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = UrbanSurface,
                        border = BorderStroke(1.dp, UrbanBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Services ▴",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    color = UrbanTealDark,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // ====================================================
        // 5. PERSISTENT BOTTOM MESSENGER ACTION BAR (WHATSAPP STYLE)
        // [ 📷 Camera | 'Tell us what\'s wrong...' | 🎙️ Mic | Send ]
        // ====================================================
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = UrbanCard,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, UrbanBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Direct Quick Camera Button
                IconButton(
                    onClick = onReportHazard,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(UrbanSurface)
                        .border(1.dp, UrbanBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Camera Report",
                        tint = UrbanTealDark,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 2. Messenger Text Input Bar
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp),
                    color = UrbanSurface,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (messengerInputText.isEmpty()) {
                                Text(
                                    text = "Tell us what's wrong or ask AI...",
                                    style = UrbanBody.copy(
                                        color = UrbanTextMuted,
                                        fontSize = 13.5.sp
                                    )
                                )
                            }
                            BasicTextField(
                                value = messengerInputText,
                                onValueChange = { messengerInputText = it },
                                textStyle = UrbanBody.copy(color = UrbanTextPrimary, fontSize = 13.5.sp),
                                cursorBrush = SolidColor(UrbanTeal),
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = {
                                    if (messengerInputText.trim().isNotEmpty()) {
                                        com.urbansetu.app.nav.AIChatBridge.pendingPrompt = messengerInputText.trim()
                                        messengerInputText = ""
                                    }
                                    onStartChat()
                                })
                            )
                        }

                        // 3. Voice Mic Button (Tap to Speak in Native Language)
                        IconButton(
                            onClick = {
                                val hasAudio = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasAudio) {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, AppLanguageManager.currentLanguage)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the civic problem...")
                                    }
                                    try {
                                        speechLauncher.launch(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Voice input not available", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input",
                                tint = UrbanTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 4. Send / AI Action Button
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(UrbanNavy)
                        .clickable {
                            if (messengerInputText.trim().isNotEmpty()) {
                                com.urbansetu.app.nav.AIChatBridge.pendingPrompt = messengerInputText.trim()
                                messengerInputText = ""
                            }
                            onStartChat()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (messengerInputText.trim().isNotEmpty()) Icons.AutoMirrored.Filled.Send else Icons.Default.AutoAwesome,
                        contentDescription = "Submit",
                        tint = UrbanCard,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }

    // ====================================================
    // 6. EXPANDABLE SERVICES BOTTOM SHEET (TUCKED SECONDARY WIDGETS)
    // Houses Karma Wallet, Brands, Welfare, 3D Explorer, Language
    // ====================================================
    if (showServicesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showServicesSheet = false },
            containerColor = UrbanSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Citizen Services & Rewards",
                            style = UrbanHeadlineSerif.copy(fontSize = 20.sp, color = UrbanNavy)
                        )
                        Text(
                            text = "Everything for ${UserProfileManager.name} in Ward 112",
                            style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextSecondary)
                        )
                    }

                    IconButton(
                        onClick = { showServicesSheet = false },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(UrbanCard)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = UrbanTextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Service Card 1: Karma Wallet & Points
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            showServicesSheet = false
                            onOpenKarma()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF3C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Stars, contentDescription = null, tint = UrbanAmber, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(s.karmaWallet, style = UrbanCardTitle.copy(fontSize = 15.sp))
                                Text("Redeem for Fuel, Grocery & EV Discounts", style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UrbanAmber.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "$karmaPoints PTS",
                                style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanAmber),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Service Card 2: Partner Brands & Perks (Indian Oil, BigBasket, Apollo)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            showServicesSheet = false
                            onOpenBrands()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEEF2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(s.brands, style = UrbanCardTitle.copy(fontSize = 15.sp))
                                Text("40% Off Fuel & EV Charging", style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary))
                            }
                        }

                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Service Card 3: Verified Welfare Schemes (Gruha Jyothi, Ayushman)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            showServicesSheet = false
                            onOpenWelfare()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEFF6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(s.welfareTitle, style = UrbanCardTitle.copy(fontSize = 15.sp))
                                Text("Gruha Jyothi 200 Units Free, Ayushman Bharat", style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary))
                            }
                        }

                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Service Card 4: Bengaluru 2D Map & 3D Spatial Digital Twin
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            showServicesSheet = false
                            onOpenExplore()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(UrbanTealLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(s.spatialExplorer, style = UrbanCardTitle.copy(fontSize = 15.sp))
                                Text("3D Digital Twin & Full-Screen GIS Map", style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary))
                            }
                        }

                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Service Card 4B: Smart Traffic & Intersection Intelligence (PRD v1.0)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            showServicesSheet = false
                            onOpenTraffic()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(UrbanAmberLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = UrbanAmber, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("Smart Traffic & Rider Intelligence", style = UrbanCardTitle.copy(fontSize = 15.sp))
                                Text("Junction Wait Estimates, Car Card & Bike Voice", style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary))
                            }
                        }

                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = UrbanAmber, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Service Card 5: Profile & Language Settings
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            showServicesSheet = false
                            onOpenProfile()
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(UrbanSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("Change App Language / Profile", style = UrbanCardTitle.copy(fontSize = 15.sp))
                                Text("Kannada, Hindi, Tamil, Telugu, Malayalam, English", style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary))
                            }
                        }

                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    // ====================================================
    // 7. CIVIC NOTIFICATIONS MODAL BOTTOM SHEET
    // ====================================================
    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = UrbanSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(UrbanTealLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Civic Notifications", style = UrbanHeadlineSerif.copy(fontSize = 18.sp, color = UrbanNavy))
                            Text(
                                text = if (unreadAlertsCount > 0) "$unreadAlertsCount unread notifications" else "All caught up",
                                style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary)
                            )
                        }
                    }

                    if (unreadAlertsCount > 0) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { unreadAlertsCount = 0 },
                            shape = RoundedCornerShape(14.dp),
                            color = UrbanCard,
                            border = BorderStroke(1.dp, UrbanBorder)
                        ) {
                            Text(
                                "Mark Read",
                                style = UrbanMicroUppercase.copy(fontSize = 9.5.sp, color = UrbanTealDark, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Alert 1: BBMP Ward Road Resurfacing
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444))
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("ROAD ADVISORY • BBMP WARD 112", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold))
                            }
                            Text("10m ago", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTextMuted))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Night Road Resurfacing on 100ft Road", style = UrbanCardTitle.copy(fontSize = 14.sp))
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Asphalt milling and re-carpeting scheduled tonight from 10:00 PM to 5:00 AM. Light vehicular diversions in place via 12th Main.",
                            style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextSecondary, lineHeight = 17.sp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Alert 2: Grievance Assigned
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD97706))
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("GRIEVANCE #BBMP-8842", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = Color(0xFFD97706), fontWeight = FontWeight.Bold))
                            }
                            Text("1h ago", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTextMuted))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Officer Assigned for Road Inspection", style = UrbanCardTitle.copy(fontSize = 14.sp))
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Assistant Executive Engineer Ramesh K. has been designated to inspect the reported pothole. Resolution expected within 48h.",
                            style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextSecondary, lineHeight = 17.sp)
                        )
                    }
                }
            }
        }
    }
}
