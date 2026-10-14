package com.urbansetu.app.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.urbansetu.app.ipc.AnnotXIPC
import com.urbansetu.app.ipc.SceneMetadata
import kotlinx.coroutines.launch

@Composable
fun DigitalTwinScreen(navController: NavController) {
    var showFullScreen by remember { mutableStateOf(false) }
    var selectedAsset by remember { mutableStateOf<AssetMetadata?>(null) }
    var currentModel by remember { mutableStateOf("SouthBuilding_Reconstruction.glb") }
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
                    UrbanSetuStreamViewer(
                        modifier = Modifier.fillMaxSize()
                    )

                    IconButton(
                        onClick = { showFullScreen = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.5f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }

                    AssetOverlay(
                        asset = selectedAsset,
                        onClose = { selectedAsset = null },
                        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                    )

                    Text(
                        text = "UrbanSetu 3D Explorer",
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(20.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "UrbanSetu",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bengaluru Digital Twin",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "A smart 3D representation of an urban environment",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                UrbanSetuStreamViewer(
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // Model Selector Overlay (Now Dynamic)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.5f), MaterialTheme.shapes.small)
                    .padding(4.dp)
            ) {
                if (nearbyScenes.isEmpty()) {
                    Text("Searching for 3D Scenes...", color = Color.White, modifier = Modifier.padding(8.dp))
                } else {
                    nearbyScenes.forEach { scene ->
                        TextButton(onClick = { currentModel = scene.asset_url }) {
                            Text(scene.name, color = if (currentModel == scene.asset_url) Color.Cyan else Color.White)
                        }
                    }
                }
            }

            Icon(
                Icons.Default.Fullscreen,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                tint = Color.White.copy(alpha = 0.7f)
            )

            AssetOverlay(
                asset = selectedAsset,
                onClose = { selectedAsset = null },
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Urban Intelligence Controls",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Simulate Traffic Condition", style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TrafficStatus.entries.forEach { status ->
                        FilterChip(
                            selected = UrbanIntelligence.roadTraffic == status,
                            onClick = { UrbanIntelligence.roadTraffic = status },
                            label = { Text(status.label) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Digital Twin Features",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        TechCard(
            title = "Interactive Digital Twin",
            description = "Tap on buildings, roads, or metro pillars to view real-time urban metadata."
        )

        TechCard(
            title = "Urban Infrastructure",
            description = "Detailed 3D models of Silk Board junction, reconstructed from multi-angle imagery."
        )

        TechCard(
            title = "Digital Transformation",
            description = "Converting urban raw data into a semantic 3D layer for city-level analytics."
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun AssetOverlay(
    asset: AssetMetadata?,
    onClose: () -> Unit,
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
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp).widthIn(max = 300.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(asset.category.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(asset.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(asset.category.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(asset.details, style = MaterialTheme.typography.bodySmall)

                    if (asset.stats.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(4.dp))
                        asset.stats.forEach { (k, v) ->
                            Row {
                                Text("$k: ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text(v, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = AssetRegistry.getAiSuggestion(asset),
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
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
            .padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
