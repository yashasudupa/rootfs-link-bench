package com.urbansetu.app.map

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.navigation.NavController
import com.urbansetu.app.home.AppLanguageManager
import com.urbansetu.app.ui.theme.*

/**
 * State-of-the-Art Spatial Explorer combining 2D Geospatial Map & 3D Bengaluru Digital Twin.
 * Designed with senior UI/UX standards: seamless segmented navigation, immersive viewport, telemetry HUD.
 */
@Composable
fun ExploreCityScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("urbansetu_prefs", android.content.Context.MODE_PRIVATE) }
    val flagPrefs = remember { context.getSharedPreferences("urbansetu_flags", android.content.Context.MODE_PRIVATE) }
    val userRole = remember { prefs.getString("user_portal_role", "citizen") ?: "citizen" }
    val totalCitizenFlags = remember {
        val p = flagPrefs.getInt("flag_POTHOLE", 14)
        val g = flagPrefs.getInt("flag_GARBAGE", 9)
        val m = flagPrefs.getInt("flag_MANHOLE", 21)
        val pw = flagPrefs.getInt("flag_PATCH_WORK", 6)
        p + g + m + pw
    }

    var selectedMode by remember { mutableStateOf(if (userRole == "citizen") 0 else 1) } // 0: 2D Map, 1: Photos / 3D Twin
    val s = AppLanguageManager.strings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanNavy)
    ) {
        // Dedicated Top App Bar (never overlaps or clips content)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = UrbanNavy,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (!navController.popBackStack("home", false)) {
                                    navController.navigate("home")
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Home",
                                tint = UrbanCard,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (userRole == "citizen") Icons.Default.Shield else Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = UrbanTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (userRole == "citizen") "Citizen Civic Explorer" else s.spatialExplorer,
                                    style = UrbanTitleSans.copy(fontSize = 17.sp, color = UrbanCard)
                                )
                            }
                            Text(
                                text = if (userRole == "citizen")
                                    "BENGALURU WARD 193 · 2D CIVIC HOTSPOTS"
                                else
                                    "BENGALURU WARD 112 · LIVE SPATIAL TWIN",
                                style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTeal)
                            )
                        }
                    }

                    // Live Status Indicator / Citizen Flag Badge
                    if (userRole == "admin") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF4C0519),
                            border = BorderStroke(1.dp, Color(0xFFE11D48))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🚩 $totalCitizenFlags LIVE FLAGS",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFECDD3)
                                    )
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(UrbanMint)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "CITIZEN VIEW",
                                    style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanCard)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // High-End Segmented Pill Toggle Switch (Role-Specific)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Option 0: 2D Map
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (selectedMode == 0) UrbanTeal else Color.Transparent)
                                .clickable { selectedMode = 0 }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = "2D Map",
                                    tint = if (selectedMode == 0) UrbanCard else UrbanTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.map2d,
                                    style = UrbanBodyBold.copy(
                                        fontSize = 12.5.sp,
                                        color = if (selectedMode == 0) UrbanCard else UrbanTextMuted
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Option 1: Instant Civic Photos (Citizen) OR 3D Twin (Admin)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (selectedMode == 1) UrbanTeal else Color.Transparent)
                                .clickable { selectedMode = 1 }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (userRole == "citizen") Icons.Default.CameraAlt else Icons.Default.ViewInAr,
                                    contentDescription = if (userRole == "citizen") "Instant Photos" else "3D Twin",
                                    tint = if (selectedMode == 1) UrbanCard else UrbanTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (userRole == "citizen") "Civic Photos" else s.twin3d,
                                    style = UrbanBodyBold.copy(
                                        fontSize = 12.5.sp,
                                        color = if (selectedMode == 1) UrbanCard else UrbanTextMuted
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Option 2: Smart Traffic & Mobility
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFFEF3C7))
                                .clickable { navController?.navigate("traffic") }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "🚦 Mobility",
                                    style = UrbanBodyBold.copy(
                                        fontSize = 12.sp,
                                        color = Color(0xFFB45309),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Viewport Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (selectedMode == 0) {
                MapScreen(
                    modifier = Modifier.fillMaxSize(),
                    onOpenDigitalTwin = {
                        selectedMode = 1
                    }
                )
            } else {
                if (userRole == "citizen") {
                    // Citizen Mode: Pure Instant Civic Photo Collection (No 3D Twin)
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xFF0F172A)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp)
                        ) {
                            CivicIssueImageViewer(
                                onAssetVerified = { _, _ -> },
                                onSwitchToAdminTwin = {}
                            )
                        }
                    }
                } else {
                    // Admin Mode: Full 3D Digital Twin Command Center
                    DigitalTwinScreen(
                        navController = navController,
                        onBackToMap = {
                            selectedMode = 0
                        }
                    )
                }
            }

            // Bottom Floating Civic Telemetry Bar (Shown ONLY in 2D Map mode)
            if (selectedMode == 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = UrbanNavy.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Telemetry 1: AQI
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("AQI 72", style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanMint))
                        Text("MODERATE", style = UrbanMicroUppercase.copy(fontSize = 8.sp, color = UrbanTextMuted))
                    }
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.2f)))
                    // Telemetry 2: Traffic
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("NORMAL", style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanCard))
                        Text("TRAFFIC FLOW", style = UrbanMicroUppercase.copy(fontSize = 8.sp, color = UrbanTextMuted))
                    }
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.2f)))
                    // Telemetry 3: Active Sensors
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("98.4%", style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanTeal))
                        Text("LIGHTS ACTIVE", style = UrbanMicroUppercase.copy(fontSize = 8.sp, color = UrbanTextMuted))
                    }
                }
            }
        }
    }
}
}
