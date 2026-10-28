package com.urbansetu.app.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.urbansetu.app.ipc.AnnotXIPC
import com.urbansetu.app.ipc.SceneMetadata
import kotlinx.coroutines.launch
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.unit.Dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalTwinScreen(
    navController: NavController? = null,
    onBackToMap: (() -> Unit)? = null,
    initialAssetId: String? = null
) {
    var showFullScreen by remember { mutableStateOf(false) }
    var selectedAsset by remember { 
        mutableStateOf<AssetMetadata?>(
            if (initialAssetId != null) AssetRegistry.assets[initialAssetId]
            else null
        ) 
    }
    
    // Model selection: Indian Street Scene V3 (street_scene_v3.glb)
    var currentModel by remember { mutableStateOf("street_scene_v3.glb") }
    
    // Camera Perspective: 2.5D Top-Down, 2.5D Isometric, 3D Street
    var currentCameraView by remember { mutableStateOf(TwinCameraView.ISOMETRIC) }

    // Engine selector: Native Filament 3D Viewer or Stream/Web Viewer
    var useFilamentEngine by remember { mutableStateOf(true) }
    
    // Stage 3 Civic Digital Twin Asset Lifecycle State
    var approvalStatusMap by remember { 
        mutableStateOf(
            mapOf(
                "POTHOLE" to "Requires Verification (3 Surveys)",
                "DRAIN" to "Desilting Work Order Dispatched",
                "MANHOLE" to "Collar Leveling Scheduled",
                "PATCH_WORK" to "Contractor Rectification Assigned",
                "TRANSFORMER" to "Verified Compliant"
            )
        ) 
    }
    
    var showSuccessToast by remember { mutableStateOf<String?>(null) }

    // Georeferenced site info
    val twinSite = AssetRegistry.primaryTwin

    var nearbyScenes by remember { mutableStateOf<List<SceneMetadata>>(emptyList()) }
    var gpsStatus by remember { mutableStateOf("Locating...") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    gpsStatus = "GPS: ${location.latitude}, ${location.longitude}"
                    coroutineScope.launch {
                        try {
                            val scenes = AnnotXIPC.api.getNearbyScenes(location.latitude, location.longitude, 5000.0)
                            nearbyScenes = scenes
                            if (scenes.isNotEmpty() && !scenes.first().asset_url.isNullOrBlank() && !scenes.first().asset_url.startsWith("http")) {
                                currentModel = scenes.first().asset_url
                            }
                        } catch (e: Exception) {
                            gpsStatus = "API Error: ${e.message}"
                        }
                    }
                } else {
                    gpsStatus = "Using simulated location (Bangalore)"
                    coroutineScope.launch {
                        try {
                            // Fallback to Bangalore simulation
                            val scenes = AnnotXIPC.api.getNearbyScenes(12.9716, 77.5946, 5000.0)
                            nearbyScenes = scenes
                        } catch (e: Exception) {}
                    }
                }
            }
        }
    }


    if (showFullScreen) {
        Dialog(
            onDismissRequest = { showFullScreen = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (useFilamentEngine) {
                        FilamentGlbViewer(
                            modifier = Modifier.fillMaxSize(),
                            isFullScreen = true,
                            modelPath = currentModel,
                            cameraView = currentCameraView,
                            selectedAsset = selectedAsset,
                            onAssetSelected = { asset -> selectedAsset = asset }
                        )
                    } else {
                        UrbanSetuStreamViewer(modifier = Modifier.fillMaxSize())
                    }

                    // Fullscreen Top Bar
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.75f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0D9488))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF14B8A6))
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "3D Twin • ${twinSite.title}",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = { showFullScreen = false },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = Color.Black.copy(alpha = 0.6f),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Exit Fullscreen")
                        }
                    }

                    // Top Pinpoint Zoom Callout Overlay in Fullscreen
                    if (selectedAsset != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0B132B).copy(alpha = 0.95f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 68.dp, start = 16.dp, end = 16.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "📍 PINPOINT ZOOM • ${selectedAsset?.code ?: ""}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFF14B8A6).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = selectedAsset?.physicalDimensions ?: "",
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF5EEAD4),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { selectedAsset = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Zoom Out",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Hotspot Badges in Fullscreen
                    if (selectedAsset == null) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 18.dp, end = 16.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FloatingHotspotBadge(
                                label = "🕳️ #PT-104 (4.2cm)",
                                isSelected = selectedAsset?.id == "POTHOLE",
                                onClick = {
                                    selectedAsset = if (selectedAsset?.id == "POTHOLE") null else AssetRegistry.potholeAsset
                                }
                            )
                            FloatingHotspotBadge(
                                label = "🗑️ #GB-209 (1.25m²)",
                                isSelected = selectedAsset?.id == "DRAIN",
                                onClick = {
                                    selectedAsset = if (selectedAsset?.id == "DRAIN") null else AssetRegistry.drainAsset
                                }
                            )
                            FloatingHotspotBadge(
                                label = "🛣️ #PW-052 (Trench)",
                                isSelected = selectedAsset?.id == "PATCH_WORK",
                                onClick = {
                                    selectedAsset = if (selectedAsset?.id == "PATCH_WORK") null else AssetRegistry.patchWorkAsset
                                }
                            )
                            FloatingHotspotBadge(
                                label = "⚙️ #MH-032 (Manhole)",
                                isSelected = selectedAsset?.id == "MANHOLE",
                                onClick = {
                                    selectedAsset = if (selectedAsset?.id == "MANHOLE") null else AssetRegistry.manholeAsset
                                }
                            )
                            FloatingHotspotBadge(
                                label = "⚡ #TR-018 (11kV)",
                                isSelected = selectedAsset?.id == "TRANSFORMER",
                                onClick = {
                                    selectedAsset = if (selectedAsset?.id == "TRANSFORMER") null else AssetRegistry.transformerAsset
                                }
                            )
                        }
                    }

                    // Localized Asset Overlay in Fullscreen
                    AssetOverlay(
                        asset = selectedAsset,
                        approvalStatus = approvalStatusMap[selectedAsset?.id] ?: "Pending",
                        onApprove = { assetId ->
                            approvalStatusMap = approvalStatusMap + (assetId to "Approved for Remediation")
                            showSuccessToast = "Asset #$assetId remediation order approved!"
                        },
                        onClose = { selectedAsset = null },
                        onLocateOnMap = {
                            showFullScreen = false
                            if (onBackToMap != null) onBackToMap.invoke() else { navController?.popBackStack() }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {

        // ====================================================
        // GEOREFERENCING TELEMETRY STRIP
        // ====================================================
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Georeferenced Location & Active Asset Count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Indiranagar Ward 112 • 12.9792° N, 77.6415° E",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFECFDF5),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "4 Assets",
                                color = Color(0xFF065F46),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Row 2: Model Switcher (Option A Corridor, Khronos City, Dense Mesh)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val availableModels = listOf(
                        Triple("street_scene_v3.glb", "Indian Street Scene V3", "🇮🇳"),
                        Triple("corridor_model.glb", "Indian Road Corridor (BBMP)", "🛣️"),
                        Triple("option_a_25d_twin.glb", "2.5D City Twin", "🏙️")
                    )
                    availableModels.forEach { (path, title, emoji) ->
                        val isSelected = currentModel == path
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF0F172A) else Color(0xFFE2E8F0)),
                            modifier = Modifier.clickable { currentModel = path }
                        ) {
                            Text(
                                text = "$emoji $title",
                                color = if (isSelected) Color.White else Color(0xFF334155),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.5.dp)
                            )
                        }
                    }
                }

                // Row 3: Projection Modes (Top, 2.5D Isometric, 3D Street)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TwinCameraView.values().forEach { viewOption ->
                        val isSelected = currentCameraView == viewOption
                        val shortLabel = when (viewOption) {
                            TwinCameraView.TOP_DOWN -> "Top View"
                            TwinCameraView.ISOMETRIC -> "2.5D Isometric"
                            TwinCameraView.STREET -> "3D Street"
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (isSelected) Color(0xFF0D9488) else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF0F766E) else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { currentCameraView = viewOption }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 4.5.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${viewOption.icon} $shortLabel",
                                    color = if (isSelected) Color.White else Color(0xFF334155),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ====================================================
        // 3D DIGITAL TWIN VIEWPORT (FILAMENT ENGINE)
        // Cinematic 330dp height with high contrast architectural styling
        // ====================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF334155).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0F19)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                if (useFilamentEngine && !showFullScreen) {
                    FilamentGlbViewer(
                        modifier = Modifier.fillMaxSize(),
                        modelPath = currentModel,
                        cameraView = currentCameraView,
                        selectedAsset = selectedAsset,
                        onAssetSelected = { asset -> selectedAsset = asset }
                    )
                } else if (!showFullScreen) {
                    UrbanSetuStreamViewer(modifier = Modifier.fillMaxSize())
                }
            }

            // Top-Left: Live Engine & Model Status HUD
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0B132B).copy(alpha = 0.82f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = 0.4f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Text(
                        text = "Live 60 FPS • PBR Engine",
                        color = Color(0xFFE2E8F0),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Top-Right: Fullscreen & Engine Toggle Buttons (Glassmorphic Circles)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.70f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { useFilamentEngine = !useFilamentEngine }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = if (useFilamentEngine) Icons.Default.AutoAwesome else Icons.Default.Refresh,
                            contentDescription = "Toggle Engine",
                            tint = Color(0xFF2DD4BF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.70f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { showFullScreen = true }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            // Floating 3D Hotspot Badges with soft gradient scrim
            if (selectedAsset == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 10.dp, end = 10.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FloatingHotspotBadge(
                        label = "🕳️ #PT-104 (4.2cm)",
                        isSelected = selectedAsset?.id == "POTHOLE",
                        onClick = {
                            selectedAsset = if (selectedAsset?.id == "POTHOLE") null else AssetRegistry.potholeAsset
                        }
                    )
                    FloatingHotspotBadge(
                        label = "🗑️ #GB-209 (1.25m²)",
                        isSelected = selectedAsset?.id == "DRAIN",
                        onClick = {
                            selectedAsset = if (selectedAsset?.id == "DRAIN") null else AssetRegistry.drainAsset
                        }
                    )
                    FloatingHotspotBadge(
                        label = "🛣️ #PW-052 (Trench)",
                        isSelected = selectedAsset?.id == "PATCH_WORK",
                        onClick = {
                            selectedAsset = if (selectedAsset?.id == "PATCH_WORK") null else AssetRegistry.patchWorkAsset
                        }
                    )
                    FloatingHotspotBadge(
                        label = "⚙️ #MH-032 (Manhole)",
                        isSelected = selectedAsset?.id == "MANHOLE",
                        onClick = {
                            selectedAsset = if (selectedAsset?.id == "MANHOLE") null else AssetRegistry.manholeAsset
                        }
                    )
                    FloatingHotspotBadge(
                        label = "⚡ #TR-018 (11kV)",
                        isSelected = selectedAsset?.id == "TRANSFORMER",
                        onClick = {
                            selectedAsset = if (selectedAsset?.id == "TRANSFORMER") null else AssetRegistry.transformerAsset
                        }
                    )
                }
            }

            // Top Pinpoint Zoom Callout Overlay
            if (selectedAsset != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0B132B).copy(alpha = 0.95f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 46.dp, start = 10.dp, end = 10.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "📍 PINPOINT ZOOM • ${selectedAsset?.code ?: ""}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF14B8A6).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = selectedAsset?.physicalDimensions ?: "",
                                    fontSize = 9.sp,
                                    color = Color(0xFF5EEAD4),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(
                            onClick = { selectedAsset = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Zoom Out",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Asset Card Overlay on 3D viewport
            AssetOverlay(
                asset = selectedAsset,
                approvalStatus = approvalStatusMap[selectedAsset?.id] ?: "Pending",
                onApprove = { assetId ->
                    approvalStatusMap = approvalStatusMap + (assetId to "Approved for Remediation")
                    showSuccessToast = "Asset #$assetId marked approved for remediation!"
                },
                onClose = { selectedAsset = null },
                onLocateOnMap = {
                    if (onBackToMap != null) onBackToMap.invoke() else { navController?.popBackStack() }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            )
        }

        // Success Feedback Banner
        AnimatedVisibility(
            visible = showSuccessToast != null,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                color = Color(0xFF10B981),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(showSuccessToast ?: "", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { showSuccessToast = null }, modifier = Modifier.size(20.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ====================================================
        // LOCALIZED ASSET SELECTOR BAR
        // ====================================================
        Text(
            text = "Localized Civic Assets in 3D Point Cloud",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        Text(
            text = "Select any asset to inspect millimeter-level photogrammetric defect data",
            fontSize = 11.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LocalizedAssetChip(
                label = "Road Depression #US-ROAD-001",
                tag = "4.2cm Depth • P1 Critical",
                iconEmoji = "🕳️",
                isSelected = selectedAsset?.id == "POTHOLE",
                onClick = { selectedAsset = if (selectedAsset?.id == "POTHOLE") null else AssetRegistry.potholeAsset }
            )
            LocalizedAssetChip(
                label = "Stormwater Drain #US-DRAIN-002",
                tag = "0.85m Culvert • SWD",
                iconEmoji = "🌊",
                isSelected = selectedAsset?.id == "DRAIN",
                onClick = { selectedAsset = if (selectedAsset?.id == "DRAIN") null else AssetRegistry.drainAsset }
            )
            LocalizedAssetChip(
                label = "Utility Manhole #US-UTIL-003",
                tag = "0.48m Dia • BWSSB",
                iconEmoji = "⚙️",
                isSelected = selectedAsset?.id == "MANHOLE",
                onClick = { selectedAsset = if (selectedAsset?.id == "MANHOLE") null else AssetRegistry.manholeAsset }
            )
            LocalizedAssetChip(
                label = "Trench Cut Patch #US-PATCH-004",
                tag = "3.2m × 1.1m • Contractor",
                iconEmoji = "🛣️",
                isSelected = selectedAsset?.id == "PATCH_WORK",
                onClick = { selectedAsset = if (selectedAsset?.id == "PATCH_WORK") null else AssetRegistry.patchWorkAsset }
            )
            LocalizedAssetChip(
                label = "BESCOM Substation #US-TRANS-005",
                tag = "11 kV Substation • BESCOM",
                iconEmoji = "⚡",
                isSelected = selectedAsset?.id == "TRANSFORMER",
                onClick = { selectedAsset = if (selectedAsset?.id == "TRANSFORMER") null else AssetRegistry.transformerAsset }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================
        // MUNICIPAL CIVIC AUDIT CARD (STAGE 3 CIVIC DIGITAL TWIN)
        // ====================================================
        selectedAsset?.let { asset ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Stage 3 Header Indicator
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF0D9488).copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0D9488).copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "STAGE 3 • CIVIC DIGITAL TWIN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0D9488)
                            )
                            Text(
                                text = "Code: ${asset.code}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = asset.category.icon,
                                contentDescription = null,
                                tint = Color(0xFF0D9488),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = asset.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF0F172A)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                approvalStatusMap[asset.id]?.contains("Repaired") == true -> Color(0xFFECFDF5)
                                approvalStatusMap[asset.id]?.contains("Dispatched") == true || approvalStatusMap[asset.id]?.contains("Assigned") == true -> Color(0xFFFEF3C7)
                                asset.id == "POTHOLE" -> Color(0xFFFEF2F2)
                                else -> Color(0xFFEFF6FF)
                            }
                        ) {
                            Text(
                                text = approvalStatusMap[asset.id] ?: asset.defectStatus,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    approvalStatusMap[asset.id]?.contains("Repaired") == true -> Color(0xFF059669)
                                    approvalStatusMap[asset.id]?.contains("Dispatched") == true || approvalStatusMap[asset.id]?.contains("Assigned") == true -> Color(0xFFD97706)
                                    asset.id == "POTHOLE" -> Color(0xFFDC2626)
                                    else -> Color(0xFF2563EB)
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = asset.details,
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Spacer(Modifier.height(10.dp))

                    // Metric grid
                    Text(
                        text = "Technical & Spatial Telemetry",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )
                    Spacer(Modifier.height(6.dp))

                    asset.stats.forEach { (key, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = key, fontSize = 11.5.sp, color = Color(0xFF64748B))
                            Text(text = value, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // AI Suggestion Box
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF0FDFA),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF99F6E4)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = AssetRegistry.getAiSuggestion(asset),
                                fontSize = 11.sp,
                                color = Color(0xFF134E4A)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Spacer(Modifier.height(10.dp))

                    // ====================================================
                    // STAGE 3: REPEAT SURVEY OBSERVATION TIMELINE
                    // ====================================================
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Survey Observation History (${asset.surveyHistory.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155)
                        )
                        Text(
                            text = "First: ${asset.firstObservedDate}",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    if (asset.surveyHistory.isEmpty()) {
                        Text(
                            text = "No repeat street surveys recorded yet for this asset.",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            asset.surveyHistory.forEachIndexed { index, obs ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Survey #${index + 1} • ${obs.date}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF0D9488).copy(alpha = 0.15f)
                                            ) {
                                                Text(
                                                    text = obs.status,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0D9488),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = obs.details,
                                            fontSize = 11.sp,
                                            color = Color(0xFF475569)
                                        )

                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Confidence: ${obs.evidenceConfidence}",
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF059669),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = obs.surveyorBadge,
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Lifecycle Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                approvalStatusMap = approvalStatusMap + (asset.id to "Verified (Repeat Survey Confirmed)")
                                showSuccessToast = "Repeat survey confirmed for ${asset.code}! Status: Verified Active Defect."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Log Repeat Survey", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                approvalStatusMap = approvalStatusMap + (asset.id to "Work Order Dispatched to BBMP")
                                showSuccessToast = "Work order dispatched for ${asset.code}!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dispatch Fix", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                approvalStatusMap = approvalStatusMap + (asset.id to "Repaired & Closed (AEE Verified)")
                                showSuccessToast = "Asset ${asset.code} verified as repaired and closed!"
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mark Repaired", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    OutlinedButton(
                        onClick = {
                            if (onBackToMap != null) onBackToMap.invoke() else { navController?.popBackStack() }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Locate ${asset.code} on 2D Map", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================
        // URBAN INTELLIGENCE CONTROLS
        // ====================================================
        Text(
            text = "Digital Twin Simulation & Controls",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Simulate Bengaluru Traffic Condition",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF334155)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TrafficStatus.entries.forEach { status ->
                        FilterChip(
                            selected = UrbanIntelligence.roadTraffic == status,
                            onClick = { UrbanIntelligence.roadTraffic = status },
                            label = { Text(status.label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TechCard(
            title = "Georeferenced 3D Point Cloud",
            description = "Models georeferenced to WGS84 coordinates (12.9172° N, 77.6228° E) for seamless overlay on Bengaluru GIS layers."
        )

        TechCard(
            title = "Geo-Referenced Asset Inspection",
            description = "Road surface defect #PT-104 georeferenced and audited in millimeter 3D precision for municipal remediation."
        )

        TechCard(
            title = "Pavitra's Photogrammetry Foundation",
            description = "Built upon Pavitra's reconstructed 3D point cloud architecture with Filament GLB rendering and spatial indexing."
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun FloatingHotspotBadge(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFF0D9488) else Color.Black.copy(alpha = 0.75f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) Color(0xFF5EEAD4) else Color.White.copy(alpha = 0.3f)
        ),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun LocalizedAssetChip(
    label: String,
    tag: String,
    iconEmoji: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFF0D9488) else Color.White,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) Color(0xFF0F766E) else Color(0xFFE2E8F0)
        ),
        shadowElevation = if (isSelected) 3.dp else 1.dp,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(iconEmoji, fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color(0xFF1E293B)
                )
                Text(
                    text = tag,
                    fontSize = 9.5.sp,
                    color = if (isSelected) Color(0xFFCCFBF1) else Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
private fun AssetOverlay(
    asset: AssetMetadata?,
    approvalStatus: String,
    onApprove: (String) -> Unit,
    onClose: () -> Unit,
    onLocateOnMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = asset != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (asset != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp).widthIn(max = 320.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(asset.category.icon, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            asset.name,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClose, modifier = Modifier.size(22.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(14.dp))
                        }
                    }

                    Text(
                        text = "${asset.code} • ${asset.category.label} • $approvalStatus",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF0D9488),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        asset.details,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = Color(0xFF334155)
                    )

                    if (asset.stats.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        Spacer(Modifier.height(4.dp))
                        asset.stats.entries.take(3).forEach { (k, v) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$k: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                Text(v, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { onApprove(asset.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f).height(28.dp)
                        ) {
                            Text("Approve Fix", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onLocateOnMap,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f).height(28.dp)
                        ) {
                            Text("Map View", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
            )
        }
    }
}

@Composable
fun CivicPinpointsOverlay(
    selectedAsset: AssetMetadata?,
    isFullScreen: Boolean = false,
    onSelectAsset: (AssetMetadata?) -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = if (isFullScreen) 1.25f else 0.85f

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // 1. Pothole Defect #PT-104 (Center Carriageway)
        CivicPinpointMarker(
            icon = "🕳️",
            code = "#PT-104",
            color = Color(0xFFEF4444),
            isSelected = selectedAsset?.id == "POTHOLE",
            offsetX = (15 * scale).dp,
            offsetY = (50 * scale).dp,
            onClick = { onSelectAsset(if (selectedAsset?.id == "POTHOLE") null else AssetRegistry.potholeAsset) }
        )

        // 2. Storm Drain & Silt #GB-209 (Left Curb)
        CivicPinpointMarker(
            icon = "🗑️",
            code = "#GB-209",
            color = Color(0xFF06B6D4),
            isSelected = selectedAsset?.id == "DRAIN",
            offsetX = (-70 * scale).dp,
            offsetY = (0 * scale).dp,
            onClick = { onSelectAsset(if (selectedAsset?.id == "DRAIN") null else AssetRegistry.drainAsset) }
        )

        // 3. Exposed Manhole #MH-032 (Upper Driving Lane)
        CivicPinpointMarker(
            icon = "⚙️",
            code = "#MH-032",
            color = Color(0xFF8B5CF6),
            isSelected = selectedAsset?.id == "MANHOLE",
            offsetX = (55 * scale).dp,
            offsetY = (-60 * scale).dp,
            onClick = { onSelectAsset(if (selectedAsset?.id == "MANHOLE") null else AssetRegistry.manholeAsset) }
        )

        // 4. Degraded Trench Cut #PW-052 (Lower Intersection)
        CivicPinpointMarker(
            icon = "🛣️",
            code = "#PW-052",
            color = Color(0xFF0D9488),
            isSelected = selectedAsset?.id == "PATCH_WORK",
            offsetX = (-25 * scale).dp,
            offsetY = (110 * scale).dp,
            onClick = { onSelectAsset(if (selectedAsset?.id == "PATCH_WORK") null else AssetRegistry.patchWorkAsset) }
        )

        // 5. BESCOM Substation #TR-018 (Right Facade Setback)
        CivicPinpointMarker(
            icon = "⚡",
            code = "#TR-018",
            color = Color(0xFFEAB308),
            isSelected = selectedAsset?.id == "TRANSFORMER",
            offsetX = (85 * scale).dp,
            offsetY = (-5 * scale).dp,
            onClick = { onSelectAsset(if (selectedAsset?.id == "TRANSFORMER") null else AssetRegistry.transformerAsset) }
        )
    }
}

@Composable
fun CivicPinpointMarker(
    icon: String,
    code: String,
    color: Color,
    isSelected: Boolean,
    offsetX: Dp,
    offsetY: Dp,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pin_$code")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        // Floating Billboard Tag
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0B132B).copy(alpha = if (isSelected) 0.98f else 0.88f),
            border = androidx.compose.foundation.BorderStroke(
                width = if (isSelected) 2.dp else 1.2.dp,
                color = if (isSelected) color else color.copy(alpha = 0.7f)
            ),
            shadowElevation = if (isSelected) 10.dp else 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = icon, fontSize = 11.sp)
                Text(
                    text = code,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Slender vertical pin stem
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(16.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(color, Color.White.copy(alpha = 0.85f))
                    )
                )
        )

        // Ground Radar Pulse Beacon
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Animated Radar Ring
            Box(
                modifier = Modifier
                    .size(22.dp * (if (isSelected) 1.3f else 1f) * pulseScale)
                    .clip(CircleShape)
                    .background(color.copy(alpha = pulseAlpha * (if (isSelected) 0.65f else 0.4f)))
            )
            // Solid Anchor Core
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}
