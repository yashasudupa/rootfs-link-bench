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
            if (initialAssetId != null) AssetRegistry.assets[initialAssetId] ?: AssetRegistry.potholeAsset
            else AssetRegistry.potholeAsset
        ) 
    }
    
    // Model selection: Pavitra's reconstructed model, our pipeline dense twin, or city street
    var currentModel by remember { mutableStateOf("SouthBuilding_Reconstruction.glb") }
    // Engine selector: Native Filament 3D Viewer or Stream/Web Viewer
    var useFilamentEngine by remember { mutableStateOf(true) }
    
    // Civic Evaluation Approval status state
    var approvalStatusMap by remember { 
        mutableStateOf(
            mapOf(
                "POTHOLE" to "Pending Municipal Action",
                "GARBAGE" to "Dispatched to BBMP",
                "PATCH_WORK" to "Flagged for Contractor",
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
                            if (scenes.isNotEmpty()) {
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
                            color = Color.Black.copy(alpha = 0.7f),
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
        // CIVIC DIGITAL TWIN TOP BADGE & NAV
        // ====================================================
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF0D9488)
                        ) {
                            Text(
                                text = "CIVIC PANEL",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "3D Digital Twin Evaluation",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Bengaluru Urban Corridor • ${twinSite.wardName}",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }

                // Quick Back to 2D Map Button
                OutlinedButton(
                    onClick = {
                        if (onBackToMap != null) onBackToMap.invoke() else { navController?.popBackStack() }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF14B8A6)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0D9488)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("2D Map", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ====================================================
        // GEOREFERENCING TELEMETRY STRIP
        // ====================================================
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Georeferenced Map Origin",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        Text(
                            text = "${"%.4f".format(twinSite.latitude)}° N, ${"%.4f".format(twinSite.longitude)}° E (Indiranagar 100ft Road)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "1 Geo-Referenced Defect",
                            color = Color(0xFF065F46),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ====================================================
        // 3D DIGITAL TWIN VIEWPORT (FILAMENT ENGINE)
        // ====================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(16.dp))
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                if (useFilamentEngine) {
                    FilamentGlbViewer(
                        modifier = Modifier.fillMaxSize(),
                        modelPath = currentModel,
                        onAssetSelected = { asset -> selectedAsset = asset }
                    )
                } else {
                    UrbanSetuStreamViewer(modifier = Modifier.fillMaxSize())
                }
            }

            // Top-Left: Model & Engine Selector
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                TextButton(
                    onClick = { currentModel = "SouthBuilding_Reconstruction.glb" },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "Pavitra's Model",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentModel.contains("South")) Color(0xFF2DD4BF) else Color.White
                    )
                }

                TextButton(
                    onClick = { currentModel = "UrbanSetu_Reconstruction.glb" },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "Pipeline Twin",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentModel.contains("UrbanSetu_Reconstruction")) Color(0xFF2DD4BF) else Color.White
                    )
                }

                TextButton(
                    onClick = { currentModel = "UrbanSetu_Bengaluru_Street.glb" },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "Street",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentModel.contains("Street")) Color(0xFF2DD4BF) else Color.White
                    )
                }
            }

            // Top-Right: Fullscreen & Engine Toggle Buttons
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Engine Switch (Filament / Stream)
                IconButton(
                    onClick = { useFilamentEngine = !useFilamentEngine },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = if (useFilamentEngine) Icons.Default.AutoAwesome else Icons.Default.Refresh,
                        contentDescription = "Toggle Engine",
                        tint = Color(0xFF2DD4BF),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(Modifier.width(6.dp))

                IconButton(
                    onClick = { showFullScreen = true },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Floating 3D Hotspot Badges directly hovering over the 3D Scene
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
            ) {
                FloatingHotspotBadge(
                    label = "🕳️ Pothole #PT-104 (4.2cm)",
                    isSelected = selectedAsset?.id == "POTHOLE",
                    onClick = { selectedAsset = AssetRegistry.potholeAsset }
                )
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
                label = "Pothole Defect #PT-104",
                tag = "4.2cm Depth",
                iconEmoji = "🕳️",
                isSelected = selectedAsset?.id == "POTHOLE",
                onClick = { selectedAsset = AssetRegistry.potholeAsset }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ====================================================
        // MUNICIPAL CIVIC AUDIT CARD
        // ====================================================
        selectedAsset?.let { asset ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                                approvalStatusMap[asset.id]?.contains("Approved") == true -> Color(0xFFECFDF5)
                                asset.id == "POTHOLE" -> Color(0xFFFEF2F2)
                                else -> Color(0xFFEFF6FF)
                            }
                        ) {
                            Text(
                                text = approvalStatusMap[asset.id] ?: asset.defectStatus,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    approvalStatusMap[asset.id]?.contains("Approved") == true -> Color(0xFF059669)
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

                    Spacer(Modifier.height(12.dp))

                    // Action buttons for Municipal Panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                approvalStatusMap = approvalStatusMap + (asset.id to "Approved for Remediation")
                                showSuccessToast = "Work order dispatched for ${asset.name}"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0D9488)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Approve Fix", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                if (onBackToMap != null) onBackToMap.invoke() else { navController?.popBackStack() }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Locate on 2D Map", fontSize = 11.sp)
                        }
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

        Spacer(modifier = Modifier.height(80.dp))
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
                        text = "${asset.category.label} • $approvalStatus",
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
