package com.urbansetu.app.tracking

import androidx.compose.runtime.mutableStateListOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GrievanceActivityLog(
    val title: String,
    val subtitle: String,
    val timestamp: String?,
    val isPending: Boolean = false,
    val isCurrent: Boolean = false
)

data class GrievanceRecord(
    val id: String,
    val category: String,
    val location: String,
    val description: String,
    val status: String = "UNDER REVIEW",
    val reportedAt: String,
    val estimatedCompletion: String,
    val photoUri: String? = null,
    val logs: List<GrievanceActivityLog>
)

object GrievanceManager {
    private val timeFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())

    // Live dynamic grievances reported by the citizen (no hardcoded dummy data)
    val activeGrievances = mutableStateListOf<GrievanceRecord>()

    fun addGrievance(
        category: String,
        location: String,
        description: String,
        photoUri: String? = null
    ): String {
        val now = Date()
        val newId = "#BBMP-${(1000..9999).random()}"
        val estDate = Date(System.currentTimeMillis() + 48 * 3600 * 1000)

        val newRecord = GrievanceRecord(
            id = newId,
            category = category,
            location = location,
            description = description,
            status = "UNDER REVIEW",
            reportedAt = "Just now",
            estimatedCompletion = dateFormat.format(estDate),
            photoUri = photoUri,
            logs = listOf(
                GrievanceActivityLog(
                    title = "Issue Resolved",
                    subtitle = "Awaiting field team photo verification",
                    timestamp = null,
                    isPending = true
                ),
                GrievanceActivityLog(
                    title = "Assigned to Ward Engineer",
                    subtitle = "Routing to local municipal division",
                    timestamp = "PENDING",
                    isPending = true
                ),
                GrievanceActivityLog(
                    title = "Report Submitted Successfully",
                    subtitle = "AI registered grievance with GPS verification",
                    timestamp = timeFormat.format(now),
                    isPending = false,
                    isCurrent = true
                )
            )
        )

        activeGrievances.add(0, newRecord)
        return newId
    }

    fun getLatestGrievance(): GrievanceRecord? {
        return activeGrievances.firstOrNull()
    }
}
