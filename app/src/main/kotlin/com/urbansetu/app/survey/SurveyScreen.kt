package com.urbansetu.app.survey

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.R
import com.urbansetu.app.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

data class WardOption(
    val id: String,
    val name: String,
    val details: String
)

data class DefectPhotoItem(
    val id: String,
    val title: String,
    val category: String,
    val location: String,
    val severity: String,
    val severityColor: Color,
    val drawableRes: Int
)

/**
 * Admin Ward Survey Initiation & Live AnnotX AI Pipeline Console.
 * Directly fulfills Yashas Sir's demo specifications:
 * 1. Option 1: Street Video capture and save option with autonomous IMU, GPS RTK & Camera Pose HUD.
 * 2. Option 2: Start / Restart ward survey with Live Pipeline Status Tracker displaying:
 *    "It was forwarded to GCP (AnnotX engine) for hazard detection and successfully updated the digital twin."
 */
@Composable
fun SurveyScreen(
    onBack: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToTwin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val wardOptions = remember {
        listOf(
            WardOption("ward112", "Ward 112 • Indiranagar 100ft Rd", "30 km/h LiDAR Unit"),
            WardOption("ward193", "Ward 193 • Bannerghatta Arterial", "40 km/h Rapid Patrol"),
            WardOption("ward168", "Ward 168 • Jayanagar 4th Block", "20 km/h Dense Audit")
        )
    }

    var selectedWard by remember { mutableStateOf(wardOptions[0]) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableStateOf(0) }
    var isVideoSaved by remember { mutableStateOf(false) }
    var surveyRunCount by remember { mutableStateOf(1) }

    // Pipeline stages: 0 = Idle, 1 = Telemetry Logged, 2 = GCP Forwarded, 3 = 2D Georeferenced, 4 = 3D Twin Synced
    var pipelineStage by remember { mutableStateOf(0) }
    var isPipelineRunning by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    // Simulated IMU & GPS sensor fluctuations
    var lat by remember { mutableStateOf(12.8984) }
    var lng by remember { mutableStateOf(77.5996) }
    var accelX by remember { mutableStateOf(0.12f) }
    var accelY by remember { mutableStateOf(9.81f) }
    var pitch by remember { mutableStateOf(-3.6f) }

    // Timer for video recording
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                delay(1000)
                recordingSeconds += 1
            }
        }
    }

    // Telemetry sensor subtle live tick
    LaunchedEffect(Unit) {
        while (true) {
            delay(1200)
            lat = 12.8984 + (Math.random() - 0.5) * 0.00008
            lng = 77.5996 + (Math.random() - 0.5) * 0.00008
            accelX = (-0.1f + (Math.random() * 0.25f)).toFloat()
            accelY = (9.78f + (Math.random() * 0.08f)).toFloat()
            pitch = (-3.5f + (Math.random() * 0.5f)).toFloat()
        }
    }

    // Pipeline runner
    LaunchedEffect(isPipelineRunning) {
        if (isPipelineRunning) {
            pipelineStage = 1
            delay(1400)
            pipelineStage = 2
            delay(1500)
            pipelineStage = 3
            delay(1400)
            pipelineStage = 4
            isPipelineRunning = false
            toastMessage = "Digital Twin & 2D Map successfully updated!"
        }
    }

    // Ground Truth defect items
    val defectPhotos = remember {
        listOf(
            DefectPhotoItem(
                id = "pothole_1",
                title = "Waterlogged Crater",
                category = "Pothole Defect",
                location = "12th Main, Bannerghatta",
                severity = "Critical • P1",
                severityColor = UrbanRed,
                drawableRes = R.drawable.pothole_waterlogged_ground
            ),
            DefectPhotoItem(
                id = "garbage_1",
                title = "Solid Waste Black-Spot",
                category = "Garbage Dump",
                location = "4th Block, Jayanagar",
                severity = "High • P1 Sanitary",
                severityColor = UrbanAmber,
                drawableRes = R.drawable.garbage_dump_ground
            ),
            DefectPhotoItem(
                id = "manhole_1",
                title = "Sewer Protrusion (+2.5cm)",
                category = "Manhole Defect",
                location = "11th Main, Koramangala",
                severity = "Medium • P2",
                severityColor = Color(0xFF8B5CF6),
                drawableRes = R.drawable.manhole_overflow_ground
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 90.dp)
        ) {
            // ====================================================
            // 1. TOP HEADER
            // ====================================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = UrbanNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "Ward Survey & Telemetry Studio",
                                style = UrbanCardTitle.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UrbanNavy
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Admin Survey Initiation • AnnotX AI Pipeline",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD97706)
                                )
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // ADMIN Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UrbanAmberLight,
                            border = BorderStroke(1.dp, UrbanAmber.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "ADMIN",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF92400E)
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        // Restart Button
                        IconButton(
                            onClick = {
                                surveyRunCount += 1
                                isRecording = false
                                recordingSeconds = 0
                                isVideoSaved = false
                                pipelineStage = 0
                                isPipelineRunning = false
                                toastMessage = "Fresh Survey Run #$surveyRunCount Initialized!"
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(UrbanTealLight)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restart Survey",
                                tint = UrbanTealDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ====================================================
            // 2. ACTIVE WARD SELECTOR
            // ====================================================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = UrbanCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = BorderStroke(1.dp, UrbanBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = UrbanTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ACTIVE MUNICIPAL SURVEY CORRIDOR",
                            style = UrbanMicroUppercase.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = UrbanTextSecondary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        wardOptions.forEach { ward ->
                            val isSelected = ward.id == selectedWard.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) UrbanTealLight else UrbanSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) UrbanTeal else UrbanBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedWard = ward }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = ward.id.uppercase(),
                                        style = UrbanBodyBold.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) UrbanTealDark else UrbanNavy
                                        )
                                    )
                                    Text(
                                        text = ward.details.split(" ")[0] + " " + ward.details.split(" ")[1],
                                        style = UrbanMicroUppercase.copy(
                                            fontSize = 8.sp,
                                            color = UrbanTextSecondary
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ====================================================
            // 3. OPTION 1: VIDEO CAPTURE OPTION AND SAVE
            // ====================================================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = UrbanNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, Color(0xFF2A3756))
            ) {
                Column {
                    // Card Top Title
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF141E34))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = UrbanTeal.copy(alpha = 0.2f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = null,
                                        tint = Color(0xFF5EEAD4),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text(
                                    text = "Option 1: Street Video Capture & Save",
                                    style = UrbanCardTitle.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "Autonomous IMU, GPS RTK & Pose Synchronization",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        color = Color(0xFF5EEAD4)
                                    )
                                )
                            }
                        }

                        if (isRecording) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = UrbanRed.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, UrbanRed.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(UrbanRed)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val mins = recordingSeconds / 60
                                    val secs = recordingSeconds % 60
                                    Text(
                                        text = "REC %02d:%02d".format(mins, secs),
                                        style = UrbanMicroUppercase.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFCA5A5)
                                        )
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "READY",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            )
                        }
                    }

                    // Viewfinder Screen with Overlay HUD
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color.Black)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bannerghatta_street_annotated),
                            contentDescription = "Street Video Stream",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Dark vignette overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                        )

                        // Viewfinder Crosshairs Center
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(32.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(Color(0xFF2DD4BF), CircleShape)
                            )
                        }

                        // Top Telemetry Banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "GPS: %.4f, %.4f (±0.8m)".format(lat, lng),
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "ALT: 924.4m",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF6EE7B7)
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Bottom Telemetry Banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.BottomCenter),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "IMU: Ax:%.2f Ay:%.2f m/s²".format(accelX, accelY),
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFFDE047)
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "POSE: 042° NE (P:%.1f°)".format(pitch),
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF5EEAD4)
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Video Actions Row
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Capture/Stop Button
                            Button(
                                onClick = {
                                    if (!isRecording) {
                                        isRecording = true
                                        isVideoSaved = false
                                        recordingSeconds = 0
                                        toastMessage = "Street video recording started!"
                                    } else {
                                        isRecording = false
                                        toastMessage = "Recording stopped. Telemetry bundle ready."
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRecording) UrbanRed else Color(0xFF059669)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isRecording) "Stop (${recordingSeconds}s)" else "Capture Video",
                                    style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = Color.White)
                                )
                            }

                            // Save Video & Telemetry Button
                            Button(
                                onClick = {
                                    isVideoSaved = true
                                    toastMessage = "Video & Telemetry bundle saved! Forwarding to AnnotX..."
                                    isPipelineRunning = true
                                },
                                enabled = !isRecording,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isVideoSaved) Color(0xFF134E4A) else Color(0xFF1E293B)
                                ),
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null,
                                    tint = Color(0xFF5EEAD4),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isVideoSaved) "Saved" else "Save & Sync",
                                    style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = Color.White)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Payload Status Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF141E34),
                            border = BorderStroke(1.dp, Color(0xFF2A3756)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF2DD4BF),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "survey_${selectedWard.id}_vid_$surveyRunCount.mp4 + telemetry.json",
                                        style = UrbanMicroUppercase.copy(
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFFE2E8F0)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "30 FPS • 48.2 MB",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF34D399)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ====================================================
            // 4. OPTION 2: START / RESTART WARD SURVEY & PIPELINE TRACKER
            // ====================================================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = UrbanCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, UrbanBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Option 2 Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Option 2: Ward Survey & Status Tracker",
                                style = UrbanCardTitle.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UrbanNavy
                                )
                            )
                            Text(
                                text = "Live cloud hazard detection & digital twin pipeline",
                                style = UrbanBody.copy(
                                    fontSize = 10.sp,
                                    color = UrbanTextSecondary
                                )
                            )
                        }

                        // Restart Button
                        OutlinedButton(
                            onClick = {
                                surveyRunCount += 1
                                isRecording = false
                                recordingSeconds = 0
                                isVideoSaved = false
                                pipelineStage = 0
                                isPipelineRunning = false
                                toastMessage = "Survey Reset to Run #$surveyRunCount"
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, UrbanTeal),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = UrbanTealLight,
                                contentColor = UrbanTealDark
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Restart",
                                style = UrbanBodyBold.copy(fontSize = 10.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Main Run Pipeline Action Button
                    Button(
                        onClick = {
                            isPipelineRunning = true
                        },
                        enabled = !isPipelineRunning,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UrbanTealDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        if (isPipelineRunning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AnnotX Engine Ingestion in Progress...",
                                style = UrbanBodyBold.copy(fontSize = 12.sp, color = Color.White)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (pipelineStage == 4) "Re-Trigger AnnotX Detection" else "Run AnnotX Cloud Hazard Detection",
                                style = UrbanBodyBold.copy(fontSize = 12.sp, color = Color.White)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "LIVE SURVEY PROCESSING PIPELINE STATUS",
                        style = UrbanMicroUppercase.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = UrbanTextSecondary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pipeline Step 1
                    PipelineStepCard(
                        stepNumber = "1",
                        title = "Sensor Telemetry & Video Logged",
                        status = if (pipelineStage >= 1) "COMPLETED" else "STANDBY",
                        description = "IMU (6-axis), GPS RTK coordinates, camera pose heading, and millisecond timestamps captured.",
                        isActive = pipelineStage >= 1
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pipeline Step 2: EXACT QUOTE AS REQUESTED BY YASHAS SIR
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (pipelineStage >= 2) Color(0xFFF0FDFA) else UrbanSurface,
                        border = BorderStroke(
                            1.dp,
                            if (pipelineStage >= 2) Color(0xFF5EEAD4) else UrbanBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CloudUpload,
                                        contentDescription = null,
                                        tint = if (pipelineStage >= 2) UrbanTeal else UrbanTextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "2. Forwarded to GCP (AnnotX Engine)",
                                        style = UrbanCardTitle.copy(
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (pipelineStage >= 2) Color(0xFF134E4A) else UrbanNavy
                                        )
                                    )
                                }

                                Text(
                                    text = if (pipelineStage >= 2) "ACTIVE / PROCESSED" else "PENDING",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (pipelineStage >= 2) UrbanTealDark else UrbanTextSecondary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Yashas Sir's exact quote card
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFCCFBF1)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "“It was forwarded to GCP (AnnotX engine) for hazard detection and successfully updated the digital twin.”",
                                    style = UrbanBodyBold.copy(
                                        fontSize = 11.sp,
                                        color = Color(0xFF0F766E),
                                        lineHeight = 16.sp
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pipeline Step 3
                    PipelineStepCard(
                        stepNumber = "3",
                        title = "Civic Hazards Georeferenced on 2D Map",
                        status = if (pipelineStage >= 3) "GEOREFERENCED" else "PENDING",
                        description = "Classified road cavities, solid waste piles, and drainage defects plotted with GPS coordinates.",
                        isActive = pipelineStage >= 3
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pipeline Step 4
                    PipelineStepCard(
                        stepNumber = "4",
                        title = "3D Digital Twin Asset Synchronized",
                        status = if (pipelineStage >= 4) "SYNCHRONIZED" else "PENDING",
                        description = "Digital twin corridor mesh updated with verified defect bounding boxes and severity grades.",
                        isActive = pipelineStage >= 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Inspect 2D & 3D Direct Links
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNavigateToMap,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, UrbanBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = UrbanSurface,
                                contentColor = UrbanNavy
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Inspect 2D Map",
                                style = UrbanBodyBold.copy(fontSize = 11.sp)
                            )
                        }

                        Button(
                            onClick = onNavigateToTwin,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UrbanNavy
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Inspect 3D Twin",
                                style = UrbanBodyBold.copy(fontSize = 11.sp, color = Color.White)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ====================================================
            // 5. PHOTOGRAMMETRY DEFECT EVIDENCE GALLERY
            // ====================================================
            Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                Text(
                    text = "VERIFIED GROUND DEFECT EVIDENCE",
                    style = UrbanMicroUppercase.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = UrbanTextSecondary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 14.dp)
                ) {
                    items(defectPhotos) { defect ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = UrbanCard),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, UrbanBorder),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = defect.drawableRes),
                                        contentDescription = defect.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = defect.severityColor,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .align(Alignment.BottomEnd)
                                    ) {
                                        Text(
                                            text = defect.severity,
                                            style = UrbanMicroUppercase.copy(
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = defect.title,
                                        style = UrbanCardTitle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UrbanNavy
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = defect.location,
                                        style = UrbanBody.copy(
                                            fontSize = 9.5.sp,
                                            color = UrbanTextSecondary
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Toast Notification
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 70.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = UrbanNavy,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF5EEAD4),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = toastMessage ?: "",
                        style = UrbanBodyBold.copy(fontSize = 11.sp, color = Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun PipelineStepCard(
    stepNumber: String,
    title: String,
    status: String,
    description: String,
    isActive: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) Color(0xFFECFDF5) else UrbanSurface,
        border = BorderStroke(
            1.dp,
            if (isActive) Color(0xFF6EE7B7) else UrbanBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isActive) Color(0xFF059669) else UrbanTextSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$stepNumber. $title",
                        style = UrbanCardTitle.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Color(0xFF064E3B) else UrbanNavy
                        )
                    )
                }

                Text(
                    text = status,
                    style = UrbanMicroUppercase.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) Color(0xFF059669) else UrbanTextSecondary
                    )
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = description,
                style = UrbanBody.copy(
                    fontSize = 9.5.sp,
                    color = UrbanTextSecondary,
                    lineHeight = 14.sp
                )
            )
        }
    }
}

