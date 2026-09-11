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

data class AssetMetadata(
    val id: String,
    val name: String,
    val category: AssetCategory,
    val details: String,
    val stats: Map<String, String> = emptyMap()
)

enum class AssetCategory(val label: String, val icon: ImageVector) {
    BUILDING("Building", Icons.Default.Business),
    ROAD("Road", Icons.Default.DirectionsCar),
    INFRASTRUCTURE("Infrastructure", Icons.Default.Train),
    UTILITY("Utility", Icons.Default.Lightbulb),
    ENVIRONMENT("Environment", Icons.Default.Nature),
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

object AssetRegistry {
    val assets = mapOf(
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
            "Newly reconstructed 3D model of the south residential complex.",
            mapOf("Units" to "120", "Status" to "Analyzed")
        )
    )

    fun getMetadata(nodeName: String): AssetMetadata {
        val baseName = nodeName.uppercase()

        val meta = when {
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
        return when (asset.category) {
            AssetCategory.ROAD -> "High congestion detected. Suggesting signal timing adjustment to 120s for north-bound lanes."
            AssetCategory.BUILDING -> "Occupancy is high. Recommend enabling HVAC eco-mode for optimized energy consumption."
            AssetCategory.INFRASTRUCTURE -> "Structural vibrations within normal limits. Next routine inspection scheduled for Oct 15."
            AssetCategory.UTILITY -> "Smart light operating in energy-saving mode based on ambient light levels."
            else -> "AI is analyzing real-time sensor data for this urban asset to provide optimization insights."
        }
    }
}
