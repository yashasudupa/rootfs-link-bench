package com.urbansetu.app.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Nature
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.Warning

data class SurveyObservation(
    val surveyId: String,
    val date: String,
    val surveyType: String,
    val status: String,
    val details: String,
    val evidenceConfidence: String,
    val surveyorBadge: String
)

data class AssetMetadata(
    val id: String,
    val code: String,
    val name: String,
    val category: AssetCategory,
    val details: String,
    val stats: Map<String, String> = emptyMap(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val defectStatus: String = "Audit Pending",
    val firstObservedDate: String = "23 Oct 2026",
    val lastSurveyDate: String = "30 Oct 2026",
    val surveyHistory: List<SurveyObservation> = emptyList(),
    val physicalDimensions: String = "",
    val remediationPriority: String = "P2 - Standard"
)

enum class AssetCategory(val label: String, val icon: ImageVector) {
    BUILDING("Building", Icons.Default.Business),
    ROAD("Road & Surface", Icons.Default.DirectionsCar),
    INFRASTRUCTURE("Drain & Infrastructure", Icons.Default.Train),
    UTILITY("Utility & Manhole", Icons.Default.Lightbulb),
    ENVIRONMENT("Environment", Icons.Default.Nature),
    DEFECT("Civic Defect", Icons.Default.Warning),
    UNKNOWN("Unknown", Icons.Default.QuestionMark)
}

enum class TrafficStatus(val color: Color, val label: String) {
    FREE_FLOW(Color(0xFF4CAF50), "Free Flowing"),
    MODERATE(Color(0xFFFFC107), "Moderate"),
    CONGESTED(Color(0xFFF44336), "Heavy Congestion")
}

object UrbanIntelligence {
    var roadTraffic by mutableStateOf(TrafficStatus.CONGESTED)
    var airQualityIndex by mutableIntStateOf(82)
    var averageSpeed by mutableIntStateOf(12) // km/h
}

data class GeoreferencedDigitalTwin(
    val id: String,
    val title: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val modelGlbPath: String,
    val description: String,
    val localizedAssets: List<AssetMetadata>,
    val wardName: String = "Ward 112 (Indiranagar / ORR Corridor)",
    val auditId: String = "BLR-2026-TWIN-01"
)

object AssetRegistry {
    // -------------------------------------------------------------------------
    // Yashas Udupa Sir's Stage 3 Civic Digital Twin Assets:
    // Identifiable real-world civic infrastructure assets bound to persistent IDs,
    // millimeter geometry, and multi-survey observation timelines.
    // -------------------------------------------------------------------------

    // 1. Road Surface Depression / Pothole (US-ROAD-001)
    val potholeAsset = AssetMetadata(
        id = "POTHOLE",
        code = "US-ROAD-001",
        name = "Road Surface Depression #US-ROAD-001",
        category = AssetCategory.DEFECT,
        details = "Depressed road surface cavity on 100ft Road corridor. High accident risk for two-wheelers and auto-rickshaws.",
        stats = mapOf(
            "Asset ID" to "US-ROAD-001",
            "Geo Location" to "12.97924° N, 77.64181° E",
            "Cavity Depth" to "4.2 cm (Critical Depression)",
            "Surface Area" to "0.38 m²",
            "BBMP Priority" to "P1 - Immediate Remediation",
            "Est. Material" to "0.016 m³ Cold-Mix Bitumen",
            "Survey Count" to "3 Repeat Observations"
        ),
        latitude = 12.97924,
        longitude = 77.64181,
        defectStatus = "Requires Verification",
        firstObservedDate = "23 Oct 2026",
        lastSurveyDate = "30 Oct 2026",
        physicalDimensions = "4.2 cm Depth • 0.38 m² Cavity",
        remediationPriority = "P1 - Critical",
        surveyHistory = listOf(
            SurveyObservation(
                surveyId = "SRV-2026-1023-01",
                date = "23 Oct 2026, 09:15 AM",
                surveyType = "Mobile Survey (Dashcam / Video)",
                status = "Initial Detection (Requires Verification)",
                details = "AI detected road surface depression with 0.94 confidence. Severity index: 4.2cm depth.",
                evidenceConfidence = "94.8% (YOLOv8 + SAM)",
                surveyorBadge = "Citizen Surveyor Auto-Capture #812"
            ),
            SurveyObservation(
                surveyId = "SRV-2026-1030-02",
                date = "30 Oct 2026, 11:40 AM",
                surveyType = "Repeat Mobile Survey",
                status = "Verified Active Defect",
                details = "Repeat observation confirmed expanding depression after post-monsoon vehicle trafficking.",
                evidenceConfidence = "97.2% (Multi-Pass Matching)",
                surveyorBadge = "Ward Patrol Surveyor #104"
            ),
            SurveyObservation(
                surveyId = "SRV-2026-1102-03",
                date = "02 Nov 2026, 03:20 PM",
                surveyType = "Municipal Field Audit",
                status = "Assigned to Contractor",
                details = "AEE Indiranagar Subdivision issued emergency pothole filling work order to BBMP Batch C.",
                evidenceConfidence = "100% (AEE Sign-off)",
                surveyorBadge = "AEE Ward 112 Inspection"
            )
        )
    )

    // 2. Open Stormwater Drain (US-DRAIN-002)
    val drainAsset = AssetMetadata(
        id = "DRAIN",
        code = "US-DRAIN-002",
        name = "Stormwater Drain Channel #US-DRAIN-002",
        category = AssetCategory.INFRASTRUCTURE,
        details = "Concrete road-side stormwater drain (Rajakaluve lateral). Silt accumulation and monsoon water overflow hazard.",
        stats = mapOf(
            "Asset ID" to "US-DRAIN-002",
            "Geo Location" to "12.97910° N, 77.64165° E",
            "Channel Width" to "0.85 m Concrete Culvert",
            "Channel Depth" to "0.55 m Below Grade",
            "Silt Infiltration" to "40% Cross-Section Blocked",
            "Overflow Risk" to "High during Monsoon Downpour",
            "Survey Count" to "2 Repeat Observations"
        ),
        latitude = 12.97910,
        longitude = 77.64165,
        defectStatus = "Silt Desilting Required",
        firstObservedDate = "24 Oct 2026",
        lastSurveyDate = "31 Oct 2026",
        physicalDimensions = "0.85m Width • 0.55m Depth",
        remediationPriority = "P2 - Pre-Monsoon Maintenance",
        surveyHistory = listOf(
            SurveyObservation(
                surveyId = "SRV-2026-1024-04",
                date = "24 Oct 2026, 02:10 PM",
                surveyType = "Drone Orthophoto + Stereo Profiling",
                status = "Silt Encroachment Flagged",
                details = "Identified standing wastewater and 0.22m sludge accumulation blocking road drainage intake.",
                evidenceConfidence = "92.5% (Volumetric Mesh Profiling)",
                surveyorBadge = "Stormwater Management Unit"
            ),
            SurveyObservation(
                surveyId = "SRV-2026-1031-05",
                date = "31 Oct 2026, 10:05 AM",
                surveyType = "Street Walk Audit",
                status = "Work Order Dispatched",
                details = "Desilting tender assigned to BBMP SWD Division. Slit extraction suction truck scheduled.",
                evidenceConfidence = "98.0% (Field Engineer)",
                surveyorBadge = "BBMP SWD Assistant Engineer"
            )
        )
    )

    // 3. Exposed Utility Manhole Chamber (US-UTIL-003)
    val manholeAsset = AssetMetadata(
        id = "MANHOLE",
        code = "US-UTIL-003",
        name = "Exposed Utility Manhole #US-UTIL-003",
        category = AssetCategory.UTILITY,
        details = "Circular cast-iron utility inspection chamber. Protruding 2.5cm above road grade causing vehicle tire damage.",
        stats = mapOf(
            "Asset ID" to "US-UTIL-003",
            "Geo Location" to "12.97932° N, 77.64170° E",
            "Lid Diameter" to "0.48 m Cast-Iron Cover",
            "Grade Elevation" to "+2.5 cm Above Finished Asphalt",
            "Agency Owner" to "BWSSB Sewerage & Drainage",
            "Impact Class" to "Suspension Hazard for 2W & 4W",
            "Survey Count" to "2 Repeat Observations"
        ),
        latitude = 12.97932,
        longitude = 77.64170,
        defectStatus = "Collar Leveling Required",
        firstObservedDate = "25 Oct 2026",
        lastSurveyDate = "01 Nov 2026",
        physicalDimensions = "0.48m Dia • +2.5cm Rim Offset",
        remediationPriority = "P2 - Grade Recalibration",
        surveyHistory = listOf(
            SurveyObservation(
                surveyId = "SRV-2026-1025-06",
                date = "25 Oct 2026, 04:30 PM",
                surveyType = "LiDAR / Laser Profilometer",
                status = "Collar Protrusion Flagged",
                details = "Manhole frame sits unevenly across the driving lane with broken mortar bedding.",
                evidenceConfidence = "96.4% (LiDAR Elevation Profile)",
                surveyorBadge = "Corridor Profiler Unit #2"
            ),
            SurveyObservation(
                surveyId = "SRV-2026-1101-07",
                date = "01 Nov 2026, 09:15 AM",
                surveyType = "BWSSB Joint Inspection",
                status = "Scheduled for Flush Re-seating",
                details = "BWSSB maintenance team scheduled bitumen milling and flush cast-iron ring re-installation.",
                evidenceConfidence = "99.1% (Joint Verification)",
                surveyorBadge = "BWSSB Junior Engineer"
            )
        )
    )

    // 4. Degraded Bitumen Utility Trench Patch (US-PATCH-004)
    val patchWorkAsset = AssetMetadata(
        id = "PATCH_WORK",
        code = "US-PATCH-004",
        name = "Degraded Trench Cut #US-PATCH-004",
        category = AssetCategory.ROAD,
        details = "Substandard utility trench restoration patch with visible seam settlement, uneven grade, and water pooling risk.",
        stats = mapOf(
            "Asset ID" to "US-PATCH-004",
            "Geo Location" to "12.97930° N, 77.64175° E",
            "Patch Area" to "3.2m × 1.1m Utility Cut",
            "Surface Index" to "IRI 4.8 (Substandard Restoration)",
            "Defect Liability" to "Active (Telecom OFC Trenching)",
            "Municipal Audit" to "Contractor Liability Invoked",
            "Survey Count" to "2 Repeat Observations"
        ),
        latitude = 12.97930,
        longitude = 77.64175,
        defectStatus = "Contractor Rectification Assigned",
        firstObservedDate = "22 Oct 2026",
        lastSurveyDate = "29 Oct 2026",
        physicalDimensions = "3.2m × 1.1m Trench • IRI 4.8",
        remediationPriority = "P2 - Contractor Rectification",
        surveyHistory = listOf(
            SurveyObservation(
                surveyId = "SRV-2026-1022-08",
                date = "22 Oct 2026, 11:00 AM",
                surveyType = "Automated Street Survey",
                status = "Settlement Depression Logged",
                details = "Telecom optical fiber trench backfilled with uncompacted aggregate; 1.8cm seam depression.",
                evidenceConfidence = "95.1% (Surface Ruggedness)",
                surveyorBadge = "Urban Intelligence Vehicle #09"
            ),
            SurveyObservation(
                surveyId = "SRV-2026-1029-09",
                date = "29 Oct 2026, 02:45 PM",
                surveyType = "Contractor Compliance Review",
                status = "Notice Issued to Trenching Agency",
                details = "BBMP Road Infrastructure Cell served 7-day penalty notice to contractor for cold-mill repaving.",
                evidenceConfidence = "100% (Legal Audit)",
                surveyorBadge = "BBMP Quality Control Cell"
            )
        )
    )

    // 5. BESCOM 11kV Distribution Transformer (US-TRANS-005)
    val transformerAsset = AssetMetadata(
        id = "TRANSFORMER",
        code = "US-TRANS-005",
        name = "BESCOM Transformer #US-TRANS-005",
        category = AssetCategory.UTILITY,
        details = "11 kV step-down distribution transformer mounted on dual pole with protective fence enclosure.",
        stats = mapOf(
            "Asset ID" to "US-TRANS-005",
            "Geo Location" to "12.97915° N, 77.64202° E",
            "Carriageway Clearance" to "1.85m to road edge (Compliant)",
            "Safety Earthing" to "Passed Inspection (Tested Oct 2026)",
            "Thermal Loading" to "68% Capacity (Nominal)",
            "Agency Owner" to "BESCOM Bangalore East Substation",
            "Survey Count" to "2 Repeat Observations"
        ),
        latitude = 12.97915,
        longitude = 77.64202,
        defectStatus = "Asset Verified OK",
        firstObservedDate = "20 Oct 2026",
        lastSurveyDate = "28 Oct 2026",
        physicalDimensions = "11 kV Dual-Pole Substation",
        remediationPriority = "P4 - Routine Monitoring",
        surveyHistory = listOf(
            SurveyObservation(
                surveyId = "SRV-2026-1020-10",
                date = "20 Oct 2026, 10:15 AM",
                surveyType = "Thermal Infrared Street Scan",
                status = "Nominal Baseline",
                details = "Infrared thermal imaging verified all busbars and transformer windings operating at normal temperatures.",
                evidenceConfidence = "99.4% (Calibrated Flir IR)",
                surveyorBadge = "BESCOM Smart Grid Scanner"
            ),
            SurveyObservation(
                surveyId = "SRV-2026-1028-11",
                date = "28 Oct 2026, 04:00 PM",
                surveyType = "Safety Perimeter Inspection",
                status = "Verified Compliant",
                details = "Fencing barrier and earthing copper continuity confirmed intact with no vegetative encroachment.",
                evidenceConfidence = "100% (Electrical Inspector)",
                surveyorBadge = "Karnataka Electrical Inspectorate"
            )
        )
    )

    val assets = mapOf(
        "POTHOLE" to potholeAsset,
        "DRAIN" to drainAsset,
        "MANHOLE" to manholeAsset,
        "PATCH_WORK" to patchWorkAsset,
        "TRANSFORMER" to transformerAsset,
        "GARBAGE" to AssetMetadata(
            id = "GARBAGE",
            code = "US-SAN-006",
            name = "Solid Waste / Garbage Dump #US-SAN-006",
            category = AssetCategory.ENVIRONMENT,
            details = "Illegal solid waste accumulation and commercial debris near electrical transformer security fence.",
            stats = mapOf(
                "Asset ID" to "US-SAN-006",
                "Geo Location" to "12.97919° N, 77.64195° E",
                "Est. Volume" to "~1.25 m³",
                "Waste Class" to "Mixed Plastic & Commercial Waste",
                "Clearance" to "Dispatched to Auto-Tipper #WO-8821"
            ),
            latitude = 12.97919,
            longitude = 77.64195,
            defectStatus = "Pending Sanitation Clearance"
        ),
        "BUILDING" to AssetMetadata(
            id = "BUILDING",
            code = "US-BLDG-101",
            name = "Corporate Center #US-BLDG-101",
            category = AssetCategory.BUILDING,
            details = "Major commercial commercial complex on the 100ft Road corridor.",
            stats = mapOf("Occupancy" to "85%", "Energy Class" to "A")
        ),
        "METRO_PILLAR" to AssetMetadata(
            id = "METRO_PILLAR",
            code = "US-METRO-042",
            name = "Metro Viaduct Pillar #US-METRO-042",
            category = AssetCategory.INFRASTRUCTURE,
            details = "Concrete pier supporting the rapid transit metro viaduct.",
            stats = mapOf("Status" to "Operational", "Structural Health" to "Normal")
        ),
        "MAIN_ROAD" to AssetMetadata(
            id = "MAIN_ROAD",
            code = "US-CORR-01",
            name = "100ft Road Arterial Corridor",
            category = AssetCategory.ROAD,
            details = "Primary commercial arterial corridor connecting Indiranagar to Old Airport Road.",
            stats = mapOf("Carriageway" to "13.5m Dual", "Speed Limit" to "40 km/h")
        ),
        "LIGHT_POLE" to AssetMetadata(
            id = "LIGHT_POLE",
            code = "US-LIGHT-019",
            name = "Smart LED Street Light #US-LIGHT-019",
            category = AssetCategory.UTILITY,
            details = "Equipped with environmental telemetry sensors and adaptive LED dimming.",
            stats = mapOf("Power" to "Eco Mode", "Air Quality Telemetry" to "AQI 82")
        ),
        "TREE_CROWN" to AssetMetadata(
            id = "TREE_CROWN",
            code = "US-TREE-088",
            name = "Canopy Shade Tree #US-TREE-088",
            category = AssetCategory.ENVIRONMENT,
            details = "Maintained roadside tree canopy contributing to urban heat island mitigation.",
            stats = mapOf("Canopy Diameter" to "6.2m", "Health" to "Good")
        )
    )

    // -------------------------------------------------------------------------
    // Stitched Georeferenced Digital Twins for the 3 Locations from Sir
    // -------------------------------------------------------------------------
    val bannerghattaTwin = GeoreferencedDigitalTwin(
        id = "DT-BLR-BG",
        title = "Bannerghatta Road Corridor Digital Twin",
        locationName = "Bannerghatta Road, Bengaluru",
        latitude = 12.8984,
        longitude = 77.5996,
        modelGlbPath = "street_scene_v3.glb",
        description = "Arterial corridor under elevated metro viaduct with georeferenced Pothole, Sidewalk Manhole, and Patch Work.",
        localizedAssets = listOf(potholeAsset, manholeAsset, patchWorkAsset),
        wardName = "Ward 193 (Arakere / Bannerghatta Corridor)",
        auditId = "BLR-2026-BG-01"
    )

    val jayanagarTwin = GeoreferencedDigitalTwin(
        id = "DT-BLR-JN",
        title = "Jayanagar 4th Block Digital Twin",
        locationName = "Jayanagar 4th Block, Bengaluru",
        latitude = 12.9288,
        longitude = 77.5830,
        modelGlbPath = "corridor_model.glb",
        description = "Residential & commercial corridor with georeferenced Garbage Dump and Road Manhole.",
        localizedAssets = listOf(assets["GARBAGE"]!!, manholeAsset),
        wardName = "Ward 153 (Jayanagar 4th T Block)",
        auditId = "BLR-2026-JN-02"
    )

    val koramangalaTwin = GeoreferencedDigitalTwin(
        id = "DT-BLR-KM",
        title = "11th Main Road Koramangala Digital Twin",
        locationName = "11th Main Road, Koramangala, Bengaluru",
        latitude = 12.9344,
        longitude = 77.6253,
        modelGlbPath = "street_scene_v3.glb",
        description = "High-density commercial street with georeferenced Garbage Dump, Pothole, Patch Work, and Overflowing Manhole.",
        localizedAssets = listOf(assets["GARBAGE"]!!, potholeAsset, patchWorkAsset, manholeAsset),
        wardName = "Ward 151 (Koramangala 4th/5th Block)",
        auditId = "BLR-2026-KM-03"
    )

    val stitchedSites = listOf(bannerghattaTwin, jayanagarTwin, koramangalaTwin)

    // Primary Georeferenced Digital Twin for backward compatibility
    val primaryTwin = bannerghattaTwin

    fun getMetadata(nodeName: String): AssetMetadata {
        val baseName = nodeName.uppercase()

        val meta = when {
            baseName.contains("POTHOLE") -> assets["POTHOLE"]!!
            baseName.contains("DRAIN") -> assets["DRAIN"]!!
            baseName.contains("MANHOLE") -> assets["MANHOLE"]!!
            baseName.contains("GARBAGE") || baseName.contains("LITTER") || baseName.contains("WASTE") -> assets["GARBAGE"]!!
            baseName.contains("PATCH") -> assets["PATCH_WORK"]!!
            baseName.contains("TRANSFORMER") -> assets["TRANSFORMER"]!!
            baseName.contains("BUILDING") -> assets["BUILDING"]!!
            baseName.contains("METRO_PILLAR") -> assets["METRO_PILLAR"]!!
            baseName.contains("MAIN_ROAD") -> assets["MAIN_ROAD"]!!
            baseName.contains("LIGHT_POLE") -> assets["LIGHT_POLE"]!!
            baseName.contains("TREE_CROWN") -> assets["TREE_CROWN"]!!
            else -> AssetMetadata(
                nodeName, "US-GEN-999", nodeName.lowercase().replaceFirstChar { it.uppercase() },
                AssetCategory.UNKNOWN,
                "No detailed information available for this asset."
            )
        }

        // Dynamic update for road
        if (baseName.contains("MAIN_ROAD")) {
            return meta.copy(
                stats = meta.stats + mapOf(
                    "Live Status" to UrbanIntelligence.roadTraffic.label,
                    "Avg Speed" to "${UrbanIntelligence.averageSpeed} km/h"
                )
            )
        }

        return meta
    }

    fun getAiSuggestion(asset: AssetMetadata): String {
        return when (asset.id) {
            "POTHOLE" -> "High accident risk for 2-wheelers. 3 repeat surveys confirm depth expanding to 4.2cm. Recommend cold-mix patch within 24h (Est: 0.016 m³ bitumen)."
            "DRAIN" -> "Stormwater drain silt accumulation at 40%. High water-logging risk for Indiranagar corridor during next rainfall. Sludge suction team dispatched."
            "MANHOLE" -> "Cast-iron rim sits 2.5cm above road grade causing vehicle tire and rim puncture risk. Schedule BWSSB flush re-bedding with fast-setting polymer mortar."
            "PATCH_WORK" -> "Settlement depression & seam cracking along utility trench. Road surface contractor defect liability active. Mandate infrared seam re-milling under guarantee."
            "TRANSFORMER" -> "Distribution substation verified compliant. Safety clearance 1.85m to carriageway meets Indian Electricity Rules. Next IR thermography audit: Nov 12."
            "GARBAGE" -> "Illegal dumping near electrical enclosure. Auto-dispatching BBMP Ward 112 sanitary team. Propose deterrent surveillance."
            else -> when (asset.category) {
                AssetCategory.ROAD -> "High congestion detected. Suggesting signal timing adjustment to 120s for north-bound lanes."
                AssetCategory.BUILDING -> "Occupancy is high. Recommend enabling HVAC eco-mode for optimized energy consumption."
                AssetCategory.INFRASTRUCTURE -> "Structural vibrations within normal limits. Routine inspection verified."
                AssetCategory.UTILITY -> "Smart light operating in energy-saving mode based on ambient light levels."
                AssetCategory.DEFECT -> "Civic defect prioritized in smart city queue for immediate contractor remediation."
                else -> "AI is analyzing real-time sensor data for this urban asset to provide optimization insights."
            }
        }
    }
}
