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

data class AssetMetadata(
    val id: String,
    val name: String,
    val category: AssetCategory,
    val details: String,
    val stats: Map<String, String> = emptyMap(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val defectStatus: String = "Audit Pending"
)

enum class AssetCategory(val label: String, val icon: ImageVector) {
    BUILDING("Building", Icons.Default.Business),
    ROAD("Road", Icons.Default.DirectionsCar),
    INFRASTRUCTURE("Infrastructure", Icons.Default.Train),
    UTILITY("Utility", Icons.Default.Lightbulb),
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
    val wardName: String = "Ward 174 (Silk Board Corridor)",
    val auditId: String = "BLR-2026-TWIN-01"
)

object AssetRegistry {
    // Localized assets for the Bangalore Silk Board Digital Twin
    val potholeAsset = AssetMetadata(
        id = "POTHOLE",
        name = "Severe Pothole Defect #PT-104",
        category = AssetCategory.DEFECT,
        details = "Depressed road surface cavity on Outer Ring Road, Silk Board corridor. High accident risk for two-wheelers.",
        stats = mapOf(
            "Geo Location" to "12.91724° N, 77.62281° E",
            "Cavity Depth" to "4.2 cm (Critical)",
            "Surface Area" to "0.38 m²",
            "BBMP Priority" to "P1 - Immediate",
            "Municipal Audit" to "Flagged in Road Surface Audit",
            "Est. Material" to "0.016 m³ Cold-Mix Bitumen"
        ),
        latitude = 12.91724,
        longitude = 77.62281,
        defectStatus = "Defect Logged • Action Required"
    )

    val garbageAsset = AssetMetadata(
        id = "GARBAGE",
        name = "Solid Waste / Garbage Dump #GB-209",
        category = AssetCategory.ENVIRONMENT,
        details = "Illegal solid waste accumulation and commercial debris near electrical transformer security fence.",
        stats = mapOf(
            "Geo Location" to "12.91719° N, 77.62295° E",
            "Est. Volume" to "~1.25 m³",
            "Waste Class" to "Mixed Plastic & Commercial Waste",
            "Clearance" to "Dispatched to Auto-Tipper #WO-8821",
            "Municipal Audit" to "Sanitation Defect Logged"
        ),
        latitude = 12.91719,
        longitude = 77.62295,
        defectStatus = "Pending Sanitation Clearance"
    )

    val patchWorkAsset = AssetMetadata(
        id = "PATCH_WORK",
        name = "Degraded Bitumen Patch Work #PW-052",
        category = AssetCategory.ROAD,
        details = "Substandard utility trench restoration patch with visible seam settlement, uneven grade, and water pooling risk.",
        stats = mapOf(
            "Geo Location" to "12.91730° N, 77.62275° E",
            "Patch Area" to "3.2m × 1.1m",
            "Surface Index" to "IRI 4.8 (Poor Quality)",
            "Defect Liability" to "Active (Contractor Audit)",
            "Municipal Audit" to "Rework Required by Contractor"
        ),
        latitude = 12.91730,
        longitude = 77.62275,
        defectStatus = "Contractor Rectification Assigned"
    )

    val transformerAsset = AssetMetadata(
        id = "TRANSFORMER",
        name = "BESCOM Distribution Transformer #TR-018",
        category = AssetCategory.UTILITY,
        details = "11 kV step-down distribution transformer mounted on dual pole with protective fence enclosure.",
        stats = mapOf(
            "Geo Location" to "12.91715° N, 77.62302° E",
            "Carriageway Clearance" to "1.85m to road edge",
            "Safety Earthing" to "Passed Inspection (Oct 2026)",
            "Municipal Audit" to "Infrastructure Asset Verified"
        ),
        latitude = 12.91715,
        longitude = 77.62302,
        defectStatus = "Asset Verified OK"
    )

    val assets = mapOf(
        "POTHOLE" to potholeAsset,
        "GARBAGE" to garbageAsset,
        "PATCH_WORK" to patchWorkAsset,
        "TRANSFORMER" to transformerAsset,
        "BUILDING" to AssetMetadata(
            "BUILDING", "Corporate Center", AssetCategory.BUILDING,
            "Major office hub in the Silk Board area.",
            mapOf("Occupancy" to "85%", "Energy Class" to "A")
        ),
        "METRO_PILLAR" to AssetMetadata(
            "METRO_PILLAR", "Metro Line Pillar", AssetCategory.INFRASTRUCTURE,
            "Yellow Line metro pillar supporting the upcoming Silk Board interchange.",
            mapOf("Status" to "Operational", "Load" to "Normal")
        ),
        "MAIN_ROAD" to AssetMetadata(
            "MAIN_ROAD", "Outer Ring Road", AssetCategory.ROAD,
            "Primary arterial road connecting HSR Layout to Silk Board.",
            mapOf("Congestion" to "High", "Speed Limit" to "40 km/h")
        ),
        "LIGHT_POLE" to AssetMetadata(
            "LIGHT_POLE", "Smart Street Light", AssetCategory.UTILITY,
            "Equipped with environmental sensors and adaptive dimming.",
            mapOf("Power" to "Eco Mode", "Sensor" to "Air Quality")
        ),
        "TREE_CROWN" to AssetMetadata(
            "TREE_CROWN", "Urban Greenery", AssetCategory.ENVIRONMENT,
            "Maintained urban tree contributing to the area's micro-climate.",
            mapOf("Health" to "Good", "CO2 Absorption" to "12kg/yr")
        ),
        "SOUTH_BUILDING" to AssetMetadata(
            "SOUTH_BUILDING", "South Residential Block", AssetCategory.BUILDING,
            "Reconstructed 3D point cloud & mesh of the south residential structure (derived by Pavitra).",
            mapOf("Units" to "120", "Model Type" to "Point Cloud Reconstruction", "Status" to "Analyzed"),
            latitude = 12.91720,
            longitude = 77.62280,
            defectStatus = "Structural Baseline Audited"
        )
    )

    // Primary Georeferenced Digital Twin for the Bangalore Corridor
    val primaryTwin = GeoreferencedDigitalTwin(
        id = "DT-BLR-01",
        title = "Silk Board Corridor 3D Digital Twin",
        locationName = "Outer Ring Road, Silk Board Junction, Bengaluru",
        latitude = 12.9172,
        longitude = 77.6228,
        modelGlbPath = "SouthBuilding_Reconstruction.glb",
        description = "Georeferenced 3D point cloud & photogrammetry digital twin with single verified defect #PT-104 for municipal action.",
        localizedAssets = listOf(potholeAsset),
        wardName = "Ward 174 (HSR - Silk Board)",
        auditId = "BLR-2026-TWIN-01"
    )

    fun getMetadata(nodeName: String): AssetMetadata {
        val baseName = nodeName.uppercase()

        val meta = when {
            baseName.contains("POTHOLE") -> assets["POTHOLE"]!!
            baseName.contains("GARBAGE") || baseName.contains("LITTER") || baseName.contains("WASTE") -> assets["GARBAGE"]!!
            baseName.contains("PATCH") -> assets["PATCH_WORK"]!!
            baseName.contains("TRANSFORMER") -> assets["TRANSFORMER"]!!
            baseName.contains("SOUTH") -> assets["SOUTH_BUILDING"]!!
            baseName.contains("BUILDING") -> assets["BUILDING"]!!
            baseName.contains("METRO_PILLAR") -> assets["METRO_PILLAR"]!!
            baseName.contains("MAIN_ROAD") -> assets["MAIN_ROAD"]!!
            baseName.contains("LIGHT_POLE") -> assets["LIGHT_POLE"]!!
            baseName.contains("TREE_CROWN") -> assets["TREE_CROWN"]!!
            else -> AssetMetadata(
                nodeName, nodeName.lowercase().replaceFirstChar { it.uppercase() },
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
            "POTHOLE" -> "High accident risk for 2-wheelers. Recommend immediate cold-mix patch within 24h. Estimated asphalt volume: 0.016 m³."
            "GARBAGE" -> "Illegal dumping near electrical enclosure. Auto-dispatching BBMP Ward 174 sanitary team. Propose deterrent surveillance."
            "PATCH_WORK" -> "Settlement depression & seam cracking. Road surface contractor defect liability active. Mandate infrared seam re-milling."
            "TRANSFORMER" -> "Distribution substation verified. Safety clearance 1.85m is compliant. Next thermal imaging routine: Nov 12."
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
