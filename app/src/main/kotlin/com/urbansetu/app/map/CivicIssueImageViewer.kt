package com.urbansetu.app.map

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import android.graphics.BitmapFactory
import java.io.InputStream

/**
 * INSTANT CIVIC ISSUE PHOTO MODEL
 * Authentic, unedited ground truth camera photos of civic issues
 */
data class InstantCivicPhoto(
    val id: String,
    val assetId: String,
    val title: String,
    val category: String,
    val iconEmoji: String,
    val imageResName: String,
    val captureTime: String,
    val locationName: String,
    val ward: String,
    val coordinates: String,
    val locationId: String,
    val description: String,
    val environmentalImpact: String, // Option 2: Clean human-readable civic consequence
    val dimensions: String,
    val severity: String,
    val severityColor: Color,
    val agencyOwner: String,
    val initialStatus: String,
    val verifiedStatus: String,
    val aiConfidence: String
)

val INSTANT_CIVIC_COLLECTION = listOf(
    InstantCivicPhoto(
        id = "instant-pothole-waterlogged",
        assetId = "POTHOLE",
        title = "Waterlogged Carriageway Crater",
        category = "Potholes",
        iconEmoji = "⚠️",
        imageResName = "pothole_waterlogged_ground.png",
        captureTime = "Today, 09:15 AM",
        locationName = "12th Main Road, Bannerghatta Arterial, Bengaluru",
        ward = "Ward 193 (Arakere Arterial)",
        coordinates = "12.8984° N, 77.5996° E",
        locationId = "bannerghatta",
        description = "Deep waterlogged cavity formed under elevated metro viaduct. Causes autos and two-wheelers to swerve into oncoming traffic.",
        environmentalImpact = "Causes deep water stagnation, mosquito breeding, and severe commuter two-wheeler skidding.",
        dimensions = "Depth: 6.4 cm • Area: 0.85 m²",
        severity = "Critical • P1",
        severityColor = Color(0xFFEF4444),
        agencyOwner = "BBMP Road Infrastructure Cell",
        initialStatus = "Level 1: Captured by Sensor (Awaiting Citizen Verification)",
        verifiedStatus = "Level 2: Citizen Verified • Forwarded to BBMP Batch C",
        aiConfidence = "96.4%"
    ),
    InstantCivicPhoto(
        id = "instant-garbage-dump",
        assetId = "GARBAGE",
        title = "Sidewalk Solid Waste Black-Spot",
        category = "Garbage",
        iconEmoji = "🗑️",
        imageResName = "garbage_dump_ground.jpg",
        captureTime = "Today, 08:30 AM",
        locationName = "12th Main Road, Jayanagar 4th Block, Bengaluru",
        ward = "Ward 168 (Jayanagar Commercial)",
        coordinates = "12.9299° N, 77.5833° E",
        locationId = "jayanagar",
        description = "Debris and municipal solid waste obstructing pedestrian walkway. Creates health hazard and road constriction.",
        environmentalImpact = "Causes solid waste leachate soil contamination, pedestrian footpath blockage, and stray animal foraging.",
        dimensions = "Volume: ~2.1 m³ • Length: 3.4m",
        severity = "High • P1 Sanitary",
        severityColor = Color(0xFFF97316),
        agencyOwner = "BBMP Solid Waste Management (SWM)",
        initialStatus = "Level 1: Captured by Camera (Awaiting Verification)",
        verifiedStatus = "Level 2: Citizen Verified • Auto-Tipper Crew Dispatched",
        aiConfidence = "97.6%"
    ),
    InstantCivicPhoto(
        id = "instant-manhole-overflow",
        assetId = "MANHOLE",
        title = "Overflowing Sewer Chamber",
        category = "Manholes",
        iconEmoji = "⚙️",
        imageResName = "manhole_overflow_ground.jpg",
        captureTime = "Yesterday, 04:10 PM",
        locationName = "11th Main Road, Koramangala 4th Block, Bengaluru",
        ward = "Ward 151 (Koramangala Valley)",
        coordinates = "12.9344° N, 77.6271° E",
        locationId = "koramangala",
        description = "Cast-iron inspection chamber protruding +2.5cm above road surface with stagnant runoff backflow along carriageway.",
        environmentalImpact = "Raw sewage overflow onto carriageway, toxic odor dispersion, and severe waterborne infection hazard.",
        dimensions = "Dia: 0.48m • Rim Offset: +2.5cm",
        severity = "Severe • P2",
        severityColor = Color(0xFF8B5CF6),
        agencyOwner = "BWSSB Sewerage Division",
        initialStatus = "Level 1: Logged in Spatial Twin (Awaiting Verification)",
        verifiedStatus = "Level 2: Citizen Verified • Suction & Leveling Order Queued",
        aiConfidence = "98.8%"
    ),
    InstantCivicPhoto(
        id = "instant-pothole-crack",
        assetId = "PATCH_WORK",
        title = "Carriageway Bitumen Fracture",
        category = "Patch Work",
        iconEmoji = "🛣️",
        imageResName = "pothole_cavity_closeup.jpg",
        captureTime = "Yesterday, 11:20 AM",
        locationName = "80ft Road, 6th Block Koramangala, Bengaluru",
        ward = "Ward 151 (Koramangala Central)",
        coordinates = "12.9351° N, 77.6265° E",
        locationId = "koramangala",
        description = "Sub-base aggregate erosion with edge fracturing. Cavity widening after recent precipitation.",
        environmentalImpact = "Asphalt stripping, sub-grade gravel displacement, and high-impact vehicular axle fatigue.",
        dimensions = "Depth: 5.2 cm • Aggregate Loss: 82%",
        severity = "Moderate • P3",
        severityColor = Color(0xFF0D9488),
        agencyOwner = "BBMP Engineering Division",
        initialStatus = "Level 1: Detected by Optical Profiling",
        verifiedStatus = "Level 2: Citizen Verified • Cold-Mix Patch Milling Scheduled",
        aiConfidence = "95.2%"
    ),
    InstantCivicPhoto(
        id = "instant-bannerghatta-corridor",
        assetId = "POTHOLE",
        title = "Bannerghatta Metro Arterial Survey",
        category = "Potholes",
        iconEmoji = "🚇",
        imageResName = "bannerghatta_street_annotated.png",
        captureTime = "Today, 10:45 AM",
        locationName = "Bannerghatta Road Corridor (Ward 193)",
        ward = "Ward 193 (Arakere - Hulimavu Corridor)",
        coordinates = "12.8980° N, 77.5991° E",
        locationId = "bannerghatta",
        description = "Arterial transit segment with clustered carriageway cratering directly along high-frequency BMTC bus lanes.",
        environmentalImpact = "Severe arterial traffic bottleneck under metro viaduct with dangerous vehicle lane deflection.",
        dimensions = "Corridor Span: 1.2 km • 14 Defects Tagged",
        severity = "Critical • P1",
        severityColor = Color(0xFFEF4444),
        agencyOwner = "BBMP Road Infrastructure & BMRCL",
        initialStatus = "Level 1: Orthomosaic Camera Stitched",
        verifiedStatus = "Level 2: Citizen Verified • Rapid Pothole Jetpatcher Order #JP-8812",
        aiConfidence = "98.1%"
    ),
    InstantCivicPhoto(
        id = "instant-jayanagar-grid",
        assetId = "GARBAGE",
        title = "Jayanagar 4th Block Corridor Survey",
        category = "Garbage",
        iconEmoji = "🏢",
        imageResName = "jayanagar_street_annotated.png",
        captureTime = "Today, 07:50 AM",
        locationName = "10th Main Road, Jayanagar 4th Block Commercial Grid, Bengaluru",
        ward = "Ward 153 (Jayanagar 4th T Block)",
        coordinates = "12.9288° N, 77.5830° E",
        locationId = "jayanagar",
        description = "Pedestrian sidewalk encroachment and recurring waste accumulation along mixed commercial promenade.",
        environmentalImpact = "Pedestrian promenade obstruction forcing elderly pedestrians onto high-speed vehicular roadway.",
        dimensions = "Footpath Stretch: 850m • Pedestrian Clearance 42%",
        severity = "High • P1 Sanitary",
        severityColor = Color(0xFFF97316),
        agencyOwner = "BBMP Solid Waste Management (SWM)",
        initialStatus = "Level 1: Street View Survey Stitched",
        verifiedStatus = "Level 2: Citizen Verified • Marshals Assigned for Spot-Fine & Clearance",
        aiConfidence = "97.2%"
    ),
    InstantCivicPhoto(
        id = "instant-koramangala-drainage",
        assetId = "MANHOLE",
        title = "Koramangala 11th Main Sewer Offset",
        category = "Manholes",
        iconEmoji = "🌊",
        imageResName = "koramangala_street_annotated.png",
        captureTime = "Yesterday, 03:30 PM",
        locationName = "11th Main Road, Koramangala 5th Block, Bengaluru",
        ward = "Ward 151 (Koramangala Commercial)",
        coordinates = "12.9344° N, 77.6253° E",
        locationId = "koramangala",
        description = "Sub-surface storm runoff junction with protruding chamber collars causing monsoon road flooding risks.",
        environmentalImpact = "Monsoon backflow risk with ground water contamination along busy commercial boulevard.",
        dimensions = "Corridor Stretch: 600m • 3 Sluice Inundation Points",
        severity = "Severe • P2",
        severityColor = Color(0xFF8B5CF6),
        agencyOwner = "BWSSB & SWD Engineering Cell",
        initialStatus = "Level 1: Corridor Telemetry Stitched",
        verifiedStatus = "Level 2: Citizen Verified • Heavy Desilting Machine Dispatched",
        aiConfidence = "96.8%"
    ),
    InstantCivicPhoto(
        id = "instant-roadway-degradation",
        assetId = "POTHOLE",
        title = "Arterial Bitumen Aggregate Breakdown",
        category = "Potholes",
        iconEmoji = "🚧",
        imageResName = "roadway_degradation_survey.jpg",
        captureTime = "Today, 11:05 AM",
        locationName = "Outer Ring Road, Bellandur Flyover Approach, Bengaluru",
        ward = "Ward 150 (Bellandur Arterial)",
        coordinates = "12.9312° N, 77.6845° E",
        locationId = "bannerghatta",
        description = "High-speed carriageway asphalt surface peeling under heavy axle commercial vehicle movement. Sub-grade exposure.",
        environmentalImpact = "Bitumen aggregate detachment creating dangerous projectile stone hazards for following vehicles.",
        dimensions = "Depth: 4.8 cm • Surface Stripping: 3.2m",
        severity = "Critical • P1",
        severityColor = Color(0xFFEF4444),
        agencyOwner = "BBMP Major Roads Division",
        initialStatus = "Level 1: High-Speed Profilometer Captured",
        verifiedStatus = "Level 2: Citizen Verified • Milling & Hot-Mix Resurfacing Queued",
        aiConfidence = "98.7%"
    ),
    InstantCivicPhoto(
        id = "instant-street-drainage",
        assetId = "MANHOLE",
        title = "Stormwater Conduit & Curb Breakdown",
        category = "Manholes",
        iconEmoji = "🌧️",
        imageResName = "street_drainage_survey.jpeg",
        captureTime = "Yesterday, 05:40 PM",
        locationName = "100ft Road, HAL 2nd Stage, Indiranagar, Bengaluru",
        ward = "Ward 112 (Domlur - Indiranagar)",
        coordinates = "12.9719° N, 77.6412° E",
        locationId = "koramangala",
        description = "Collapsed curb stone channel with sediment siltation blocking direct surface runoff into primary stormwater conduit.",
        environmentalImpact = "Stormwater channel sedimentation causing sudden street inundation and flash ponding during rainfall.",
        dimensions = "Curb Collapse: 4.5m • Silt Blockage: 12cm",
        severity = "High • P2 Drainage",
        severityColor = Color(0xFF0EA5E9),
        agencyOwner = "BBMP Stormwater Drains (SWD)",
        initialStatus = "Level 1: Monsoon Preparedness Survey Logged",
        verifiedStatus = "Level 2: Citizen Verified • Conduit Reconstruction Dispatched",
        aiConfidence = "97.9%"
    )
)

/**
 * INSTANT CIVIC ISSUE PHOTO COLLECTION
 * Renders authentic raw ground photos as an instant collection
 * with selection, verification pipeline, and digital twin sync.
 */
@Composable
fun CivicIssueImageViewer(
    modifier: Modifier = Modifier,
    onAssetVerified: (assetId: String, newStatus: String) -> Unit = { _, _ -> },
    onSwitchToAdminTwin: (locationId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("urbansetu_flags", android.content.Context.MODE_PRIVATE) }
    var flagMap by remember {
        mutableStateOf(
            mapOf(
                "POTHOLE" to prefs.getInt("flag_POTHOLE", 14),
                "GARBAGE" to prefs.getInt("flag_GARBAGE", 9),
                "MANHOLE" to prefs.getInt("flag_MANHOLE", 21),
                "PATCH_WORK" to prefs.getInt("flag_PATCH_WORK", 6)
            )
        )
    }
    var flaggedByMeMap by remember {
        mutableStateOf(
            mapOf(
                "POTHOLE" to prefs.getBoolean("flagged_me_POTHOLE", false),
                "GARBAGE" to prefs.getBoolean("flagged_me_GARBAGE", false),
                "MANHOLE" to prefs.getBoolean("flagged_me_MANHOLE", false),
                "PATCH_WORK" to prefs.getBoolean("flagged_me_PATCH_WORK", false)
            )
        )
    }

    var selectedPhotoId by remember { mutableStateOf(INSTANT_CIVIC_COLLECTION[0].id) }
    var verifiedMap by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var verifyingPhotoId by remember { mutableStateOf<String?>(null) }
    var expandedImagePhoto by remember { mutableStateOf<InstantCivicPhoto?>(null) }
    var surveyModalPhoto by remember { mutableStateOf<InstantCivicPhoto?>(null) }
    var refinedDescriptionText by remember { mutableStateOf("") }
    var surveyNoteText by remember { mutableStateOf("") }
    var successToast by remember { mutableStateOf<String?>(null) }

    val selectedPhoto = remember(selectedPhotoId) {
        INSTANT_CIVIC_COLLECTION.find { it.id == selectedPhotoId } ?: INSTANT_CIVIC_COLLECTION[0]
    }

    // Bitmap Loader helper
    fun loadAssetBitmap(filename: String): androidx.compose.ui.graphics.ImageBitmap? {
        return try {
            val stream: InputStream = context.assets.open("civic_issues/$filename")
            val bmp = BitmapFactory.decodeStream(stream)
            bmp?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. TOP HEADER BAR: INSTANT PHOTO COLLECTION
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0B1528),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF0D9488).copy(alpha = 0.20f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF)),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color(0xFF2DD4BF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "INSTANT CIVIC PHOTO COLLECTION",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                        }
                        Text(
                            text = "Raw unedited camera photos of civic defects",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = {
                            verifiedMap = emptyMap()
                            flaggedByMeMap = emptyMap()
                            selectedPhotoId = INSTANT_CIVIC_COLLECTION[0].id
                            successToast = "🔄 Survey session restarted! All 9 defect cards open for a fresh survey run."
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0D9488).copy(alpha = 0.25f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = Color(0xFF2DD4BF), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Restart",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2DD4BF)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E293B),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Text(
                            text = "${INSTANT_CIVIC_COLLECTION.size} Captures",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2DD4BF),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 2. HORIZONTAL PHOTO COLLECTION DECK (User selects an image)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            INSTANT_CIVIC_COLLECTION.forEach { photo ->
                val isSelected = photo.id == selectedPhoto.id
                val isVerified = verifiedMap[photo.id] == true
                val thumbBmp = remember(photo.imageResName) { loadAssetBitmap(photo.imageResName) }

                Surface(
                    onClick = { selectedPhotoId = photo.id },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Color(0xFF15233D) else Color(0xFF0F172A),
                    border = androidx.compose.foundation.BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) Color(0xFF2DD4BF) else Color(0xFF334155)
                    ),
                    modifier = Modifier.width(140.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .background(Color.Black)
                        ) {
                            if (thumbBmp != null) {
                                Image(
                                    bitmap = thumbBmp,
                                    contentDescription = photo.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Instant tag badge
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = "INSTANT",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2DD4BF),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }

                            // Verification checkmark overlay
                            if (isVerified) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF047857),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            // Severity tag pill
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = photo.severityColor.copy(alpha = 0.90f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = photo.category,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(6.dp)) {
                            Text(
                                text = photo.title,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = photo.locationName.split(",")[0],
                                    fontSize = 9.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                val cardFlags = flagMap[photo.assetId] ?: 14
                                Text(
                                    text = "🚩 $cardFlags",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFB7185)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Success Toast Notification
        if (successToast != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF047857),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = successToast ?: "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = { successToast = null },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // 3. SELECTED CIVIC ISSUE INSPECTION CARD
        val isCurrentVerified = verifiedMap[selectedPhoto.id] == true
        val mainBmp = remember(selectedPhoto.imageResName) { loadAssetBitmap(selectedPhoto.imageResName) }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1528)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = selectedPhoto.severityColor.copy(alpha = 0.20f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, selectedPhoto.severityColor),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(selectedPhoto.iconEmoji, fontSize = 16.sp)
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = selectedPhoto.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = selectedPhoto.severityColor
                                ) {
                                    Text(
                                        text = selectedPhoto.severity,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFF2DD4BF),
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "${selectedPhoto.locationName} • ${selectedPhoto.ward}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Jump to 3D Twin Button
                    Surface(
                        onClick = { onSwitchToAdminTwin(selectedPhoto.locationId) },
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF0D9488),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ViewInAr, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "3D Twin",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // High-Resolution Unedited Photo Frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .clickable {
                            surveyModalPhoto = selectedPhoto
                            refinedDescriptionText = selectedPhoto.description
                            surveyNoteText = ""
                        }
                ) {
                    if (mainBmp != null) {
                        Image(
                            bitmap = mainBmp,
                            contentDescription = selectedPhoto.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Capture Time badge bottom-left
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.75f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = selectedPhoto.captureTime,
                                fontSize = 9.5.sp,
                                color = Color.White
                            )
                        }
                    }

                    // Tap to Open Survey Window hint
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0D9488).copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Tap to Survey",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Full-screen tap hint bottom-right
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.70f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .size(28.dp)
                            .clickable { expandedImagePhoto = selectedPhoto }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Expand", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // OPTION 2: CLEAN & IMPACT-FOCUSED PRESENTATION
                // Exactly two lines: Location Line + Environmental Impact Line
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF15233D), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Line 1: Spatial Location Line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Place,
                            contentDescription = null,
                            tint = Color(0xFF2DD4BF),
                            modifier = Modifier.size(15.dp).padding(top = 1.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Location: ${selectedPhoto.locationName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF1F5F9),
                            lineHeight = 15.sp
                        )
                    }

                    // Line 2: Human-Readable Environmental Impact Line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(15.dp).padding(top = 1.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Environmental Impact: ${selectedPhoto.environmentalImpact}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFFFCD34D),
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // USER ACTIONS: SURVEY WINDOW TRIGGER & DIGITAL TWIN SYNC
                val isFlaggedByMe = flaggedByMeMap[selectedPhoto.assetId] == true
                val currentFlags = flagMap[selectedPhoto.assetId] ?: 14

                // Primary Button: Open Survey Window Modal to Refine & Sync
                Button(
                    onClick = {
                        surveyModalPhoto = selectedPhoto
                        refinedDescriptionText = selectedPhoto.description
                        surveyNoteText = ""
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCurrentVerified) Color(0xFF047857) else Color(0xFF0D9488)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isCurrentVerified) Icons.Default.CheckCircle else Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isCurrentVerified)
                                "Citizen-Verified Survey Flag Logged ✓"
                            else
                                "Tap to Open Survey Window & Refine Flag (+15 Karma)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Quick Flag Defect Action (Citizen Instant Action for Municipality Staff Audit)
                Button(
                    onClick = {
                        if (isFlaggedByMe) {
                            val updated = (currentFlags - 1).coerceAtLeast(0)
                            flagMap = flagMap + (selectedPhoto.assetId to updated)
                            flaggedByMeMap = flaggedByMeMap + (selectedPhoto.assetId to false)
                            prefs.edit()
                                .putInt("flag_${selectedPhoto.assetId}", updated)
                                .putBoolean("flagged_me_${selectedPhoto.assetId}", false)
                                .apply()
                            successToast = "🏳️ Defect unflagged."
                        } else {
                            val updated = currentFlags + 1
                            flagMap = flagMap + (selectedPhoto.assetId to updated)
                            flaggedByMeMap = flaggedByMeMap + (selectedPhoto.assetId to true)
                            prefs.edit()
                                .putInt("flag_${selectedPhoto.assetId}", updated)
                                .putBoolean("flagged_me_${selectedPhoto.assetId}", true)
                                .apply()
                            successToast = "🚩 Defect marked! Flag count updated live for Municipality Staff audit (+10 Karma)"
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFlaggedByMe) Color(0xFF4C0519) else Color(0xFF1E293B)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isFlaggedByMe) Color(0xFFE11D48) else Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = null,
                            tint = if (isFlaggedByMe) Color(0xFFFB7185) else Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isFlaggedByMe)
                                "🚩 Flagged ($currentFlags) • Tap to Unflag"
                            else
                                "🚩 Flag Defect for Staff ($currentFlags Citizen Flags)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFlaggedByMe) Color(0xFFFB7185) else Color(0xFFCBD5E1)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Submitting this survey flag updates the digital twin asset record to Citizen-Verified and forwards it to Municipality Staff.",
                    fontSize = 9.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // 4. DEDICATED CITIZEN SURVEY WINDOW DIALOG
    if (surveyModalPhoto != null) {
        val sPhoto = surveyModalPhoto!!
        val surveyBmp = remember(sPhoto.imageResName) { loadAssetBitmap(sPhoto.imageResName) }

        Dialog(onDismissRequest = { surveyModalPhoto = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0B1528),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color(0xFF2DD4BF),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Citizen Civic Survey Window",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(
                            onClick = { surveyModalPhoto = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }
                    }

                    // Photo Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black)
                    ) {
                        if (surveyBmp != null) {
                            Image(
                                bitmap = surveyBmp,
                                contentDescription = sPhoto.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.7f),
                            modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)
                        ) {
                            Text(
                                text = sPhoto.category,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2DD4BF),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Option 2 Two-Line Info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF15233D), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📍 Location: ${sPhoto.locationName}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = "⚠️ Environmental Impact: ${sPhoto.environmentalImpact}",
                            fontSize = 10.sp,
                            color = Color(0xFFFCD34D)
                        )
                    }

                    // Refine Description Input
                    Text(
                        text = "Refine / Add Issue Description:",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF94A3B8)
                    )
                    OutlinedTextField(
                        value = refinedDescriptionText,
                        onValueChange = { refinedDescriptionText = it },
                        placeholder = { Text("E.g., Deep crater causing two-wheeler skids near junction", fontSize = 11.sp, color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color(0xFFCBD5E1),
                            focusedBorderColor = Color(0xFF2DD4BF),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedContainerColor = Color(0xFF15233D),
                            unfocusedContainerColor = Color(0xFF15233D)
                        )
                    )

                    // Optional Surveyor Notes
                    Text(
                        text = "Field Observation Notes (Optional):",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF94A3B8)
                    )
                    OutlinedTextField(
                        value = surveyNoteText,
                        onValueChange = { surveyNoteText = it },
                        placeholder = { Text("Add landmark details, lane info, or water flow remarks", fontSize = 11.sp, color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color(0xFFCBD5E1),
                            focusedBorderColor = Color(0xFF2DD4BF),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedContainerColor = Color(0xFF15233D),
                            unfocusedContainerColor = Color(0xFF15233D)
                        )
                    )

                    Spacer(Modifier.height(4.dp))

                    // Submit Button: Sync Twin & Award Karma
                    Button(
                        onClick = {
                            // 1. Mark verified in state
                            verifiedMap = verifiedMap + (sPhoto.id to true)
                            // 2. Add flag
                            val prevF = flagMap[sPhoto.assetId] ?: 14
                            flagMap = flagMap + (sPhoto.assetId to prevF + 1)
                            flaggedByMeMap = flaggedByMeMap + (sPhoto.assetId to true)
                            // 3. Persist in SharedPreferences
                            prefs.edit()
                                .putBoolean("survey_verified_${sPhoto.id}", true)
                                .putString("survey_desc_${sPhoto.id}", refinedDescriptionText)
                                .putString("survey_note_${sPhoto.id}", surveyNoteText)
                                .putInt("flag_${sPhoto.assetId}", prevF + 1)
                                .putBoolean("flagged_me_${sPhoto.assetId}", true)
                                .apply()
                            // 4. Synchronize 3D Digital Twin asset status
                            onAssetVerified(sPhoto.assetId, "Citizen-Verified (Survey Flag)")
                            // 5. Toast
                            successToast = "+15 Karma! Survey Flag Logged & 3D Twin Synchronized ✓"
                            // 6. Dismiss
                            surveyModalPhoto = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Submit Survey Flag & Sync Twin (+15 Karma)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // 4. FULL-SCREEN IMAGE INSPECTION MODAL
    if (expandedImagePhoto != null) {
        val exp = expandedImagePhoto!!
        val expBmp = remember(exp.imageResName) { loadAssetBitmap(exp.imageResName) }

        Dialog(onDismissRequest = { expandedImagePhoto = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0B1528),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = exp.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(
                            onClick = { expandedImagePhoto = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black)
                    ) {
                        if (expBmp != null) {
                            Image(
                                bitmap = expBmp,
                                contentDescription = exp.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Raw Ground Truth Photo • ${exp.coordinates}",
                        fontSize = 10.sp,
                        color = Color(0xFF2DD4BF)
                    )
                }
            }
        }
    }
}
