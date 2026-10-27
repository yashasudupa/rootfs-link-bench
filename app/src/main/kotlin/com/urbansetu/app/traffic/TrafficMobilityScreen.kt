package com.urbansetu.app.traffic

import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.ui.theme.*
import com.urbansetu.app.ai.SahayakVoice
import java.util.Locale

enum class VehicleMode {
    CAR,
    BIKE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrafficMobilityScreen(
    onBack: () -> Unit
) {
    var vehicleMode by remember { mutableStateOf(VehicleMode.CAR) }
    var activeScenario by remember { mutableStateOf("A") }
    var isLocationOptIn by remember { mutableStateOf(true) }
    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }

    // Unified AI Sahayak Voice Engine for Bike Hands-Free Voice Guidance
    val sahayakVoice = remember { SahayakVoice.getInstance(context) }

    val speakPrompt: (String) -> Unit = { text ->
        if (isMuted) {
            isMuted = false
        }
        sahayakVoice.speak(text, playChime = true)
        isSpeaking = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "UrbanSetu Mobility",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = UrbanNavy
                        )
                        Text(
                            text = "Intersection Intelligence (PRD v1.0)",
                            fontSize = 11.sp,
                            color = UrbanTextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = UrbanNavy
                        )
                    }
                },
                actions = {
                    // Scenario badge
                    Surface(
                        color = UrbanAmberLight,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = "Scenario $activeScenario",
                            color = UrbanAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UrbanSurface)
            )
        },
        containerColor = UrbanSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // VEHICLE MODE TOGGLE: CAR DISPLAY vs BIKE VOICE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UrbanCard, RoundedCornerShape(16.dp))
                    .border(1.dp, UrbanBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Car Mode Tab
                Surface(
                    color = if (vehicleMode == VehicleMode.CAR) UrbanNavy else Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vehicleMode = VehicleMode.CAR }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Car",
                            tint = if (vehicleMode == VehicleMode.CAR) Color.White else UrbanTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Car Display",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (vehicleMode == VehicleMode.CAR) Color.White else UrbanTextSecondary
                        )
                    }
                }

                // Bike Mode Tab
                Surface(
                    color = if (vehicleMode == VehicleMode.BIKE) UrbanNavy else Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vehicleMode = VehicleMode.BIKE }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TwoWheeler,
                            contentDescription = "Bike",
                            tint = if (vehicleMode == VehicleMode.BIKE) Color.White else UrbanTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Bike Voice",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (vehicleMode == VehicleMode.BIKE) Color.White else UrbanTextSecondary
                        )
                    }
                }
            }

            // SIMULATION SCENARIO SELECTOR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Simulation Scenario:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = UrbanTextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D", "E").forEach { sc ->
                        Surface(
                            color = if (activeScenario == sc) UrbanTeal else UrbanCard,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (activeScenario == sc) UrbanTeal else UrbanBorder),
                            modifier = Modifier.clickable { activeScenario = sc }
                        ) {
                            Text(
                                text = sc,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeScenario == sc) Color.White else UrbanNavy,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // MAIN INTERFACE PER VEHICLE TYPE
            if (vehicleMode == VehicleMode.CAR) {
                // ==========================================
                // CAR-USER COMPACT VISUAL CARD (PRD Section 3.2)
                // ==========================================
                Card(
                    colors = CardDefaults.cardColors(containerColor = UrbanCard),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, UrbanBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Traffic Alert",
                                    tint = UrbanAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (activeScenario == "C") "Road Hazard Ahead" else "Traffic Building",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (activeScenario == "C") UrbanRed else UrbanAmber
                                )
                            }
                            Text(
                                text = "in 400 m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = UrbanTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (activeScenario == "C") "Tolichowki East Corridor (Pothole Spillback)" else "Tolichowki 4-Way Intersection",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = UrbanTextPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        // Wait Range Card
                        Surface(
                            color = UrbanSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Estimated Wait Range",
                                    fontSize = 11.sp,
                                    color = UrbanTextSecondary
                                )
                                Text(
                                    text = when (activeScenario) {
                                        "A" -> "40 – 55 s"
                                        "B" -> "20 – 35 s"
                                        "C" -> "60 – 95 s"
                                        "D" -> "25 – 30 s"
                                        else -> "Unknown (Static)"
                                    },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = UrbanNavy
                                )
                                Text(
                                    text = "*Uncertainty-aware estimate, not a guaranteed countdown",
                                    fontSize = 10.sp,
                                    color = UrbanTextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        // Alternative Route Recommendation
                        Surface(
                            color = UrbanTealLight,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Alternative Bypass Available",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = UrbanTealDark
                                    )
                                    Text(
                                        text = "Take Right via Ring Road Bypass (-4 mins)",
                                        fontSize = 11.sp,
                                        color = UrbanNavy
                                    )
                                }
                                Surface(
                                    color = UrbanMint,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "-4 min",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        // Safe approach banner
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Safety",
                                tint = UrbanMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Obey actual physical traffic signals. Maintain safe distance.",
                                fontSize = 11.sp,
                                color = UrbanTextSecondary
                            )
                        }
                    }
                }
            } else {
                // ==========================================
                // BIKE-RIDER HANDS-FREE VOICE ASSISTANT (PRD Section 3.2)
                // ==========================================
                Card(
                    colors = CardDefaults.cardColors(containerColor = UrbanCard),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, UrbanBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Quick Mute Status Badge in Top-Right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isMuted) Color(0xFFFEF2F2) else Color(0xFFF0FDF4),
                                border = BorderStroke(1.dp, if (isMuted) Color(0xFFFECACA) else Color(0xFFBBF7D0)),
                                modifier = Modifier.clickable {
                                    isMuted = !isMuted
                                    if (isMuted) {
                                        sahayakVoice.stop()
                                        isSpeaking = false
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = if (isMuted) Color(0xFFDC2626) else Color(0xFF16A34A),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isMuted) "Audio Muted" else "Voice Active",
                                        color = if (isMuted) Color(0xFFDC2626) else Color(0xFF16A34A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Surface(
                            color = if (isMuted) Color(0xFFF1F5F9) else UrbanAmberLight,
                            shape = CircleShape,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Voice",
                                    tint = if (isMuted) Color(0xFF64748B) else UrbanAmber,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isMuted) "Helmet Audio (Muted)" else "Hands-Free Helmet Audio",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = UrbanNavy
                        )
                        Text(
                            text = if (isMuted) "Audio alerts currently muted. Tap Unmute to re-enable voice." else "Screen interaction disabled for rider safety. Prompts play automatically through your Bluetooth helmet headset.",
                            fontSize = 12.sp,
                            color = UrbanTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        // Spoken Script Box
                        Surface(
                            color = UrbanSurface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "SPOKEN AUDIO PROMPT:",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMuted) Color(0xFF94A3B8) else UrbanAmber
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when (activeScenario) {
                                        "C" -> "\"Caution: Road hazard ahead on East corridor. Alternative route available via North bypass.\""
                                        "B" -> "\"Approaching junction in 25 seconds. Prepare to slow down.\""
                                        else -> "\"Heavy traffic ahead in 300 metres. Prepare to slow down. An alternative route is available.\""
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isMuted) Color(0xFF64748B) else UrbanNavy,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Audio Action Controls with Mute Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (isSpeaking) {
                                        sahayakVoice.stop()
                                        isSpeaking = false
                                    } else {
                                        val prompt = when (activeScenario) {
                                            "C" -> "Caution: Road hazard ahead on East corridor. Alternative route available via North bypass."
                                            "B" -> "Approaching junction in 25 seconds. Prepare to slow down."
                                            else -> "Heavy traffic ahead in 300 metres. Prepare to slow down. An alternative route is available."
                                        }
                                        speakPrompt(prompt)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UrbanAmber),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Close else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSpeaking) "Stop Audio" else "Play Audio Prompt",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    isMuted = !isMuted
                                    if (isMuted) {
                                        sahayakVoice.stop()
                                        isSpeaking = false
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isMuted) Color(0xFFFEF2F2) else Color.White,
                                    contentColor = if (isMuted) Color(0xFFDC2626) else UrbanNavy
                                ),
                                border = BorderStroke(1.dp, if (isMuted) Color(0xFFDC2626) else UrbanBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = "Mute",
                                    tint = if (isMuted) Color(0xFFDC2626) else UrbanNavy,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isMuted) "Unmute" else "Mute",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isMuted) Color(0xFFDC2626) else UrbanNavy
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        // Safe Approach Deceleration Guidance (PRD Section 5)
                        Surface(
                            color = UrbanSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, UrbanBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Safe Speed", fontSize = 10.sp, color = UrbanTextSecondary)
                                    Text("30 km/h", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UrbanNavy)
                                }
                                Box(modifier = Modifier.width(1.dp).height(24.dp).background(UrbanBorder))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Deceleration", fontSize = 10.sp, color = UrbanTextSecondary)
                                    Text(if (activeScenario == "C") "150 m" else "250 m", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UrbanAmber)
                                }
                                Box(modifier = Modifier.width(1.dp).height(24.dp).background(UrbanBorder))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Rider Cluster", fontSize = 10.sp, color = UrbanTextSecondary)
                                    Text(if (activeScenario == "B") "28 Platoon" else "14 Riders", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UrbanTealDark)
                                }
                            }
                        }
                    }
                }
            }

            // OPT-IN TELEMETRY & PRIVACY CONTROLS (PRD Section 2: "Location sharing must be opt-in; no individual tracking")
            Card(
                colors = CardDefaults.cardColors(containerColor = UrbanCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, UrbanBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = if (isLocationOptIn) UrbanMint else UrbanTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Opt-in Corridor Telemetry",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = UrbanNavy
                            )
                        }
                        Text(
                            text = if (isLocationOptIn) 
                                "Sharing anonymized arrival queue signals to optimize green light extensions. No individual tracking." 
                            else 
                                "Telemetry sharing paused. Receiving corridor broadcasts only.",
                            fontSize = 10.5.sp,
                            color = UrbanTextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Switch(
                        checked = isLocationOptIn,
                        onCheckedChange = { isLocationOptIn = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = UrbanTeal
                        )
                    )
                }
            }

            // JUNCTION APPROACH QUEUE METRIC STRIP (AC-01)
            Card(
                colors = CardDefaults.cardColors(containerColor = UrbanCard),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, UrbanBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Junction Approach Overview",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UrbanNavy
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ApproachChip("North", 18, UrbanMint)
                        ApproachChip("South", 12, UrbanMint)
                        ApproachChip("East", 42, UrbanRed)
                        ApproachChip("West", 35, UrbanAmber)
                    }
                }
            }
        }
    }
}

@Composable
fun ApproachChip(name: String, queue: Int, statusColor: Color) {
    Surface(
        color = UrbanSurface,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, UrbanBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(statusColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = name, fontSize = 10.sp, color = UrbanTextSecondary)
            }
            Text(text = "$queue veh", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UrbanNavy)
        }
    }
}
