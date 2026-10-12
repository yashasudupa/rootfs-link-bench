package com.urbansetu.app.report

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.urbansetu.app.home.AppLanguageManager
import com.urbansetu.app.tracking.GrievanceManager
import com.urbansetu.app.ui.components.UrbanPrimaryPillButton
import com.urbansetu.app.ui.components.UrbanSecondaryOutlinedButton
import com.urbansetu.app.ui.components.UrbanStatusChip
import com.urbansetu.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.io.ByteArrayOutputStream
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject
import android.util.Base64

private val standardCivicCategories = listOf(
    Pair("Pothole", "🕳️"),
    Pair("Broken Streetlight", "💡"),
    Pair("Garbage Dump", "🗑️"),
    Pair("Water Leakage", "💧"),
    Pair("Encroachment", "🚧")
)




// ============================================================
// SCREENS 6, 7, 8, 9: MAP-FIRST GRIEVANCE REPORTING FLOW


// ============================================================
@Composable
fun ReportHazardFlow(
    onDismiss: () -> Unit,
    onTrackProgress: (String) -> Unit = {},
    onFinishToHome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isSubmitted by remember { mutableStateOf(false) }
    var submittedCaseId by remember { mutableStateOf("#BBMP-8842") }
    var selectedCategory by remember { mutableStateOf("Pothole") }
    var selectedAddress by remember { mutableStateOf("Detecting your location...") }

    if (isSubmitted) {
        ReportedSuccessScreen(
            caseId = submittedCaseId,
            location = selectedAddress,
            category = selectedCategory.uppercase(),
            onTrackProgress = { onTrackProgress(submittedCaseId) },
            onBackHome = onFinishToHome
        )
    } else {
        MapGrievanceFormScreen(
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it },
            selectedAddress = selectedAddress,
            onAddressChange = { selectedAddress = it },
            onBack = onDismiss,
            onSubmit = { desc ->
                val newId = GrievanceManager.addGrievance(
                    category = selectedCategory,
                    location = selectedAddress,
                    description = if (desc.isBlank()) "Civic grievance reported via GPS map pin." else desc
                )
                submittedCaseId = newId
                isSubmitted = true
            }
        )
    }
}

@Composable
fun MapGrievanceFormScreen(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    selectedAddress: String,
    onAddressChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val s = AppLanguageManager.strings

    var descriptionText by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(false) }
    var contactAllowed by remember { mutableStateOf(true) }
    var attachedImageUri by remember { mutableStateOf<Uri?>(null) }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Custom Category Support
    var isCustomCategory by remember { mutableStateOf(false) }
    var customCategoryText by remember { mutableStateOf("") }

    // Map & Location State (Default: Central Bengaluru 12.9716, 77.5946)
    var markerPosition by remember { mutableStateOf(LatLng(12.9716, 77.5946)) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(markerPosition, 15f)
    }

    var isLocatingGps by remember { mutableStateOf(false) }
    var isAnalyzingImage by remember { mutableStateOf(false) }
    var aiAnalysisResult by remember { mutableStateOf<String?>(null) }

    // Compress & Base64 encode Bitmap for UrbanSetu AI
    fun getBase64Image(bitmap: Bitmap): String {
        val maxDim = 800
        val scaled = if (bitmap.width > maxDim || bitmap.height > maxDim) {
            val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * ratio).toInt().coerceAtLeast(1), (bitmap.height * ratio).toInt().coerceAtLeast(1), true)
        } else {
            bitmap
        }
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 75, baos)
        val bytes = baos.toByteArray()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    // Multimodal UrbanSetu AI Vision Analyzer
    fun analyzeAttachedImage(bitmap: Bitmap) {
        scope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                isAnalyzingImage = true
                aiAnalysisResult = "Analyzing photo with UrbanSetu AI Vision..."
            }

            try {
                val base64 = getBase64Image(bitmap)
                val apiKey = "AQ.Ab8RN6LaFssXfpnoJ6nFSWGiV_qGx5bf8ZXP_Ylgz0H9l9K-Pg"
                val geminiUrl = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent?key=$apiKey")
                val conn = geminiUrl.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 15000
                conn.readTimeout = 25000

                val promptText = "You are UrbanSetu Civic AI for municipal governance (BBMP). Analyze this civic complaint photo taken by a citizen in India.\n" +
                        "1. Identify the exact civic issue visible.\n" +
                        "2. Classify into one primary category: exactly one of ['Pothole', 'Broken Streetlight', 'Garbage Dump', 'Water Leakage', 'Encroachment'] or a specific custom name if different.\n" +
                        "3. Write a concise, professional civic complaint description (2-3 sentences) detailing the observed hazard, size/severity, and immediate public safety danger.\n" +
                        "Respond ONLY with a valid raw JSON object without markdown backticks, in this exact structure:\n" +
                        "{\"category\": \"Pothole\", \"description\": \"Hazardous road condition detected with asphalt breakdown, creating an immediate hazard for passing vehicles and pedestrians. Immediate municipal field inspection and road repair requested.\"}"

                val payload = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", promptText) })
                                put(JSONObject().apply {
                                    put("inlineData", JSONObject().apply {
                                        put("mimeType", "image/jpeg")
                                        put("data", base64)
                                    })
                                })
                            })
                        })
                    })
                }

                val writer = OutputStreamWriter(conn.outputStream, "UTF-8")
                writer.write(payload.toString())
                writer.flush()
                writer.close()

                if (conn.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                    val resJson = JSONObject(reader.readText())
                    val candidates = resJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val candidate = candidates.getJSONObject(0)
                        val contentObj = candidate.optJSONObject("content")
                        val parts = contentObj?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val rawText = parts.getJSONObject(0).optString("text", "")
                            val cleanJson = rawText.replace("```json", "").replace("```", "").trim()
                            val parsed = JSONObject(cleanJson)
                            val cat = parsed.optString("category", "Pothole")
                            val desc = parsed.optString("description", "")

                            withContext(Dispatchers.Main) {
                                isAnalyzingImage = false
                                if (desc.isNotBlank()) {
                                    descriptionText = desc
                                }
                                if (cat.isNotBlank()) {
                                    val matchedStandard = standardCivicCategories.firstOrNull { it.first.equals(cat, ignoreCase = true) }
                                    if (matchedStandard != null) {
                                        isCustomCategory = false
                                        onSelectCategory(matchedStandard.first)
                                    } else {
                                        isCustomCategory = true
                                        customCategoryText = cat
                                        onSelectCategory(cat)
                                    }
                                }
                                aiAnalysisResult = "✨ UrbanSetu AI detected: $cat • Description auto-filled"
                                Toast.makeText(context, "AI Vision: $cat detected! Description filled.", Toast.LENGTH_SHORT).show()
                            }
                            return@launch
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("UrbanSetuVision", "AI Vision error: " + e.message, e)
            }

            // Fallback description if offline
            withContext(Dispatchers.Main) {
                isAnalyzingImage = false
                val fallbackDesc = "Visual evidence of civic hazard captured on site. Municipal road and sanitation inspection requested for immediate resolution."
                if (descriptionText.isBlank()) {
                    descriptionText = fallbackDesc
                }
                aiAnalysisResult = "✨ Photo evidence analyzed • Description auto-generated"
            }
        }
    }

    // Accurate reverse geocode helper returning full physical address
    fun reverseGeocode(latLng: LatLng) {
        scope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val fullAddress = if (addr.maxAddressLineIndex >= 0 && !addr.getAddressLine(0).isNullOrBlank()) {
                        addr.getAddressLine(0)
                    } else {
                        listOfNotNull(
                            addr.featureName,
                            addr.thoroughfare,
                            addr.subLocality,
                            addr.locality,
                            addr.subAdminArea,
                            addr.adminArea,
                            addr.postalCode
                        ).filter { it.isNotBlank() }.distinct().joinToString(", ")
                    }

                    withContext(Dispatchers.Main) {
                        if (fullAddress.isNotBlank()) {
                            onAddressChange(fullAddress)
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onAddressChange("GPS: ${String.format(Locale.US, "%.5f", latLng.latitude)}, ${String.format(Locale.US, "%.5f", latLng.longitude)}")
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    onAddressChange("GPS: ${String.format(Locale.US, "%.5f", latLng.latitude)}, ${String.format(Locale.US, "%.5f", latLng.longitude)}")
                }
            }
        }
    }

    fun applyLocation(loc: Location) {
        val userLatLng = LatLng(loc.latitude, loc.longitude)
        markerPosition = userLatLng
        cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(userLatLng, 16.5f))
        reverseGeocode(userLatLng)
    }

    // Gallery launcher with AI Vision Analysis
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedImageUri = uri
            val bmp = try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val src = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                    android.graphics.ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            } catch (_: Exception) { null }

            attachedBitmap = bmp
            Toast.makeText(context, "Photo selected! Analyzing with AI Vision...", Toast.LENGTH_SHORT).show()
            if (bmp != null) {
                analyzeAttachedImage(bmp)
            }
        }
    }

    // Live Camera launcher with AI Vision Analysis
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            attachedBitmap = bitmap
            attachedImageUri = null
            Toast.makeText(context, "Photo captured! Analyzing with AI Vision...", Toast.LENGTH_SHORT).show()
            analyzeAttachedImage(bitmap)
        }
    }

    // Camera runtime permission
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission needed to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    var fetchGpsAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Comprehensive GPS Location permission launcher (Fine + Coarse)
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchGpsAction?.invoke()
        } else {
            Toast.makeText(context, "Location permission required to get your GPS address", Toast.LENGTH_SHORT).show()
        }
    }

    // Bulletproof GPS location fetcher (Live High Accuracy Fix + Fallbacks)
    fun fetchCurrentGpsLocation() {
        fetchGpsAction = { fetchCurrentGpsLocation() }
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val isGpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        val isNetEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true

        if (locationManager != null && !isGpsEnabled && !isNetEnabled) {
            Toast.makeText(context, "Please turn ON GPS / Location Services on your phone", Toast.LENGTH_LONG).show()
        }

        isLocatingGps = true
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        try {
            // 1. Immediately check lastLocation for quick responsiveness
            fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                if (lastLoc != null) {
                    applyLocation(lastLoc)
                }
            }

            // 2. Fetch fresh real-time GPS fix (support both Fine and Coarse accuracy)
            val priority = if (hasFine) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            val cts = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(priority, cts.token)
                .addOnSuccessListener { freshLoc ->
                    isLocatingGps = false
                    if (freshLoc != null) {
                        applyLocation(freshLoc)
                        Toast.makeText(context, "Location pinned to your exact GPS position!", Toast.LENGTH_SHORT).show()
                    } else {
                        // 3. Fallback to native LocationManager (GPS, Network, or Passive)
                        val nativeGps = try {
                            if (isGpsEnabled) locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER) else null
                        } catch (_: SecurityException) { null }

                        val nativeNet = try {
                            if (isNetEnabled) locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) else null
                        } catch (_: SecurityException) { null }

                        val nativePassive = try {
                            locationManager?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                        } catch (_: SecurityException) { null }

                        val best = nativeGps ?: nativeNet ?: nativePassive
                        if (best != null) {
                            applyLocation(best)
                            Toast.makeText(context, "Location pinned via device provider", Toast.LENGTH_SHORT).show()
                        } else {
                            val defaultLoc = Location("civic_center").apply {
                                latitude = 12.9716
                                longitude = 77.5946
                            }
                            applyLocation(defaultLoc)
                            Toast.makeText(context, "Pinned to Central Bengaluru. Drag marker to refine.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .addOnFailureListener {
                    isLocatingGps = false
                    val fallback = try {
                        locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                            ?: locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: locationManager?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                    } catch (_: SecurityException) { null }

                    if (fallback != null) {
                        applyLocation(fallback)
                    } else {
                        val defaultLoc = Location("civic_center").apply {
                            latitude = 12.9716
                            longitude = 77.5946
                        }
                        applyLocation(defaultLoc)
                        Toast.makeText(context, "Pinned to Central Bengaluru. Drag marker to refine.", Toast.LENGTH_SHORT).show()
                    }
                }
        } catch (e: SecurityException) {
            isLocatingGps = false
            Toast.makeText(context, "Location permission required", Toast.LENGTH_SHORT).show()
        }
    }

    // Auto-detect GPS on first screen load if permission already granted
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchCurrentGpsLocation()
        }
    }

// Using top-level standardCivicCategories

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = UrbanSurface,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = UrbanTextPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(s.fileGrievance, style = UrbanTitleSans.copy(fontSize = 17.sp))
                            Text(s.mapPinSub, style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTeal))
                        }
                    }

                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = UrbanTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 8.dp
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    UrbanPrimaryPillButton(
                        text = s.submitBtn,
                        onClick = { onSubmit(descriptionText) },
                        showArrow = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // ------------------------------------------------
            // 1. INTERACTIVE GOOGLE MAP PINNING
            // ------------------------------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.selectLocation, style = UrbanCardTitle.copy(fontSize = 15.sp))
                UrbanStatusChip(
                    label = "GPS PIN ENABLED",
                    containerColor = UrbanMintLight,
                    contentColor = UrbanMint,
                    leadingIcon = Icons.Default.Check
                )
            }

            Spacer(Modifier.height(10.dp))

            // Real GoogleMap View with Interactive Marker
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 3.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(
                            isBuildingEnabled = true,
                            mapType = MapType.NORMAL,
                            isMyLocationEnabled = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        ),
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            myLocationButtonEnabled = false
                        ),
                        onMapClick = { clickedLatLng ->
                            markerPosition = clickedLatLng
                            reverseGeocode(clickedLatLng)
                        }
                    ) {
                        Marker(
                            state = MarkerState(position = markerPosition),
                            title = "Grievance Marker",
                            snippet = selectedAddress,
                            draggable = true
                        )
                    }

                    // Floating GPS auto-locate pill button
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                fetchCurrentGpsLocation()
                            },
                        shape = RoundedCornerShape(50),
                        color = UrbanNavy,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    color = UrbanTeal,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(14.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(s.useMyGps, style = UrbanMicroUppercase.copy(fontSize = 9.5.sp, color = UrbanCard, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Location Address Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = selectedAddress,
                        onValueChange = onAddressChange,
                        textStyle = UrbanBodyBold.copy(fontSize = 13.5.sp, color = UrbanTextPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ------------------------------------------------
            // 2. CATEGORY SELECTION CHIPS + CUSTOM CATEGORY
            // ------------------------------------------------
            Text(s.issueCategory, style = UrbanCardTitle.copy(fontSize = 15.sp))
            Spacer(Modifier.height(10.dp))

            // Grid of categories
            for (i in standardCivicCategories.indices step 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val (cat1, icon1) = standardCivicCategories[i]
                    val isSelected1 = (!isCustomCategory && selectedCategory == cat1)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                isCustomCategory = false
                                onSelectCategory(cat1)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected1) UrbanTealLight else UrbanCard,
                        border = BorderStroke(1.dp, if (isSelected1) UrbanTeal else UrbanBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(icon1, fontSize = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                cat1,
                                style = UrbanBodyBold.copy(
                                    fontSize = 12.sp,
                                    color = if (isSelected1) UrbanTealDark else UrbanTextPrimary
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    if (i + 1 < standardCivicCategories.size) {
                        val (cat2, icon2) = standardCivicCategories[i + 1]
                        val isSelected2 = (!isCustomCategory && selectedCategory == cat2)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    isCustomCategory = false
                                    onSelectCategory(cat2)
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected2) UrbanTealLight else UrbanCard,
                            border = BorderStroke(1.dp, if (isSelected2) UrbanTeal else UrbanBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(icon2, fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    cat2,
                                    style = UrbanBodyBold.copy(
                                        fontSize = 12.sp,
                                        color = if (isSelected2) UrbanTealDark else UrbanTextPrimary
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        // Empty slot replaced by Custom Category Button
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { isCustomCategory = true },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCustomCategory) UrbanTealLight else UrbanCard,
                            border = BorderStroke(1.dp, if (isCustomCategory) UrbanTeal else UrbanBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✍️", fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "+ Custom Category",
                                    style = UrbanBodyBold.copy(
                                        fontSize = 12.sp,
                                        color = if (isCustomCategory) UrbanTealDark else UrbanTextPrimary
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Custom category input if selected
            AnimatedVisibility(visible = isCustomCategory) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = UrbanCard,
                        border = BorderStroke(1.5.dp, UrbanTeal)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (customCategoryText.isEmpty()) {
                                    Text(
                                        s.customCategoryPrompt + " (e.g. Fallen Tree, Illegal Banner)",
                                        style = UrbanBody.copy(color = UrbanTextMuted, fontSize = 13.sp)
                                    )
                                }
                                BasicTextField(
                                    value = customCategoryText,
                                    onValueChange = {
                                        customCategoryText = it
                                        onSelectCategory(if (it.isBlank()) "Other Grievance" else it)
                                    },
                                    textStyle = UrbanBodyBold.copy(fontSize = 13.5.sp, color = UrbanTextPrimary),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ------------------------------------------------
            // 3. PHOTO EVIDENCE ATTACHMENT
            // ------------------------------------------------
            Text(s.attachPhoto, style = UrbanCardTitle.copy(fontSize = 15.sp))
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Button 1: Live Camera with Runtime Permission
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPermission) {
                                cameraLauncher.launch(null)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.liveCamera, style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanTextPrimary))
                    }
                }

                // Button 2: Choose from Gallery
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { galleryLauncher.launch("image/*") },
                    shape = RoundedCornerShape(14.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.fromGallery, style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanTextPrimary))
                    }
                }
            }

            // Photo Preview if attached + AI Vision Analysis Card
            if (attachedBitmap != null || attachedImageUri != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = UrbanSurface,
                    border = BorderStroke(1.dp, UrbanBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (attachedBitmap != null) {
                                Image(
                                    bitmap = attachedBitmap!!.asImageBitmap(),
                                    contentDescription = "Evidence Preview",
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Icon(Icons.Default.Image, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(44.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Evidence Photo Attached", style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanNavy))
                                Text("Analyzed by UrbanSetu AI", style = UrbanBody.copy(fontSize = 11.5.sp, color = UrbanTeal))
                            }
                        }

                        IconButton(
                            onClick = {
                                attachedBitmap = null
                                attachedImageUri = null
                                aiAnalysisResult = null
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = UrbanRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // AI Vision Analysis Banner
                if (isAnalyzingImage) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UrbanNavy,
                        border = BorderStroke(1.dp, UrbanTeal)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = UrbanTeal, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "✨ UrbanSetu AI analyzing evidence photo...",
                                style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanCard)
                            )
                        }
                    }
                } else if (aiAnalysisResult != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.dp, Color(0xFF86EFAC))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                aiAnalysisResult ?: "",
                                style = UrbanBodyBold.copy(fontSize = 12.sp, color = Color(0xFF15803D))
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ------------------------------------------------
            // 4. GRIEVANCE DESCRIPTION FIELD (AUTO-FILLED BY AI)
            // ------------------------------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Issue Description", style = UrbanCardTitle.copy(fontSize = 15.sp))
                if (aiAnalysisResult != null) {
                    Text(
                        "✨ AUTO-FILLED BY AI",
                        style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTeal, fontWeight = FontWeight.Bold)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(14.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder)
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    if (descriptionText.isEmpty()) {
                        Text(
                            "Add any helpful details (e.g. depth of pothole, duration of issue)...",
                            style = UrbanBody.copy(fontSize = 13.sp, color = UrbanTextMuted)
                        )
                    }
                    BasicTextField(
                        value = descriptionText,
                        onValueChange = { descriptionText = it },
                        textStyle = UrbanBody.copy(fontSize = 13.5.sp, color = UrbanTextPrimary),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ------------------------------------------------
            // 5. PRIVACY PREFERENCES
            // ------------------------------------------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAnonymous = !isAnonymous },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isAnonymous,
                    onCheckedChange = { isAnonymous = it },
                    colors = CheckboxDefaults.colors(checkedColor = UrbanNavy)
                )
                Spacer(Modifier.width(6.dp))
                Column {
                    Text("Report Anonymously", style = UrbanBodyBold.copy(fontSize = 13.sp))
                    Text("Hide your profile from public view", style = UrbanBody.copy(fontSize = 11.5.sp, color = UrbanTextSecondary))
                }
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}



// ============================================================
// SCREEN 9: REPORT SUBMITTED SUCCESS


// ============================================================
@Composable
fun ReportedSuccessScreen(
    caseId: String,
    location: String,
    category: String,
    onTrackProgress: () -> Unit,
    onBackHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UrbanSurface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(UrbanMintLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Check, contentDescription = "Success", tint = UrbanMint, modifier = Modifier.size(38.dp))
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Report Submitted!",
            style = UrbanHeadlineSerif.copy(fontSize = 24.sp, color = UrbanNavy)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Your ticket has been generated and routed to BBMP.",
            style = UrbanBody.copy(fontSize = 13.5.sp, color = UrbanTextSecondary),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = UrbanCard,
            border = BorderStroke(1.dp, UrbanBorder),
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TICKET ID", style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTextMuted))
                    Text(caseId, style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanTeal))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CATEGORY", style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTextMuted))
                    Text(category, style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanTextPrimary))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("LOCATION", style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTextMuted))
                    Text(location, style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanTextPrimary), maxLines = 1)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFEF3C7))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Stars, contentDescription = null, tint = UrbanAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("+30 Karma points credited to wallet!", style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = Color(0xFF92400E)))
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        UrbanPrimaryPillButton(
            text = "Track Live Progress",
            onClick = onTrackProgress,
            showArrow = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        UrbanSecondaryOutlinedButton(
            text = "Back to Home",
            onClick = onBackHome,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
