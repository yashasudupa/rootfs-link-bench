package com.urbansetu.app.tracking

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.urbansetu.app.home.AppLanguageManager
import com.urbansetu.app.ui.components.UrbanPrimaryPillButton
import com.urbansetu.app.ui.components.UrbanSecondaryOutlinedButton
import com.urbansetu.app.ui.theme.*

// ============================================================
// SCREEN 5: REAL DYNAMIC ISSUE TRACKING (NO DUMMY DATA)
// ============================================================
@Composable
fun IssueTrackingScreen(
    caseId: String? = null,
    location: String? = null,
    onBack: () -> Unit = {},
    onChatWithOfficer: () -> Unit = {},
    onReportGrievance: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = AppLanguageManager.strings
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("urbansetu_prefs", android.content.Context.MODE_PRIVATE) }
    var userRole by remember { mutableStateOf(prefs.getString("user_portal_role", "citizen") ?: "citizen") }

    if (userRole == "admin") {
        AdminMunicipalTriageScreen(
            onBack = onBack,
            onSwitchToCitizen = {
                prefs.edit().putString("user_portal_role", "citizen").apply()
                userRole = "citizen"
            },
            modifier = modifier
        )
        return
    }

    val grievances = GrievanceManager.activeGrievances
    var selectedIndex by remember { mutableStateOf(0) }

    val activeItem = if (grievances.isNotEmpty()) {
        val found = grievances.indexOfFirst { it.id == caseId }
        if (found >= 0) grievances[found] else grievances[selectedIndex.coerceIn(0, grievances.lastIndex)]
    } else null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = UrbanSurface,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = UrbanTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                s.trackingTitle,
                                style = UrbanTitleSans.copy(fontSize = 17.sp)
                            )
                            Text(
                                if (activeItem != null) "ID: ${activeItem.id}" else s.noActiveGrievances.uppercase(),
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 10.sp,
                                    color = if (activeItem != null) UrbanTeal else UrbanTextMuted
                                )
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UrbanTealLight,
                            border = BorderStroke(1.dp, UrbanTeal),
                            modifier = Modifier.clickable {
                                prefs.edit().putString("user_portal_role", "admin").apply()
                                userRole = "admin"
                            }
                        ) {
                            Text(
                                text = "🏛️ Admin ⇄",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 10.sp,
                                    color = UrbanTealDark,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        IconButton(
                            onClick = { },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = UrbanTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (activeItem != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = UrbanCard,
                    shadowElevation = 6.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        UrbanSecondaryOutlinedButton(
                            text = "Chat with Case Officer",
                            onClick = onChatWithOfficer,
                            icon = Icons.Default.ChatBubbleOutline
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (activeItem == null) {
            // Clean Zero State - No fake data
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(UrbanTealLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = UrbanTeal,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = s.noActiveGrievances,
                        style = UrbanHeadlineSerif.copy(fontSize = 22.sp, color = UrbanNavy)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = s.fileGrievancePrompt,
                        style = UrbanBody.copy(color = UrbanTextSecondary, fontSize = 13.5.sp),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))

                    UrbanPrimaryPillButton(
                        text = "${s.fileGrievance} (+30 Pts)",
                        onClick = onReportGrievance,
                        showArrow = true,
                        modifier = Modifier.fillMaxWidth(0.85f)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Multi-complaint selector chips if more than 1 real grievance exists
                if (grievances.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grievances.forEachIndexed { idx, item ->
                            val isSelected = (idx == selectedIndex)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) UrbanNavy else UrbanCard,
                                border = BorderStroke(1.dp, if (isSelected) UrbanNavy else UrbanBorder),
                                modifier = Modifier.clickable { selectedIndex = idx }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.id} · ${item.category}",
                                        style = UrbanBodyBold.copy(
                                            fontSize = 12.sp,
                                            color = if (isSelected) UrbanCard else UrbanTextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Status & Location Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "CURRENT STATUS",
                                    style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanAmber)
                                )
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(UrbanAmber)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        activeItem.status,
                                        style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanTextPrimary)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "EST. RESOLUTION",
                                    style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTextMuted)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    activeItem.estimatedCompletion,
                                    style = UrbanBodyBold.copy(fontSize = 13.sp, color = UrbanTextPrimary)
                                )
                            }
                        }

                        // Category & Description Bar
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = UrbanSurface.copy(alpha = 0.6f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                                Text(
                                    text = activeItem.category.uppercase(),
                                    style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTeal)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = activeItem.description,
                                    style = UrbanBody.copy(fontSize = 13.sp, color = UrbanTextPrimary)
                                )
                            }
                        }

                        // Location Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.25f))
                            )
                            Surface(
                                modifier = Modifier.padding(14.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = UrbanNavy.copy(alpha = 0.85f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        tint = UrbanTeal,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = activeItem.location,
                                        style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanCard)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(26.dp))

                Text(
                    "Resolution Timeline",
                    style = UrbanHeadlineSerif.copy(fontSize = 20.sp)
                )

                Spacer(Modifier.height(16.dp))

                activeItem.logs.forEachIndexed { index, log ->
                    TimelineItem(
                        title = log.title,
                        subtitle = log.subtitle,
                        timestamp = log.timestamp,
                        icon = if (log.isCurrent) Icons.Default.Engineering else if (log.isPending) Icons.Default.HourglassEmpty else Icons.Default.Check,
                        nodeColor = if (log.isCurrent) UrbanTeal else if (log.isPending) UrbanTextMuted else UrbanNavy,
                        isPending = log.isPending,
                        badge = if (log.isCurrent) "ACTIVE" else null,
                        showBottomLine = index < activeItem.logs.lastIndex
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TimelineItem(
    title: String,
    subtitle: String,
    timestamp: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    nodeColor: Color,
    badge: String? = null,
    isPending: Boolean = false,
    showBottomLine: Boolean = true
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isPending) UrbanSurface else nodeColor)
                    .border(
                        width = if (isPending) 1.5.dp else 0.dp,
                        color = if (isPending) UrbanBorder else Color.Transparent,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPending) UrbanTextMuted else UrbanCard,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (showBottomLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(44.dp)
                        .background(UrbanBorder)
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.padding(top = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = UrbanCardTitle.copy(
                        fontSize = 14.5.sp,
                        color = if (isPending) UrbanTextMuted else UrbanTextPrimary
                    )
                )
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = UrbanTealLight
                    ) {
                        Text(
                            text = badge,
                            style = UrbanMicroUppercase.copy(
                                fontSize = 9.sp,
                                color = UrbanTealDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = UrbanBody.copy(
                    fontSize = 12.5.sp,
                    color = UrbanTextSecondary
                )
            )

            if (timestamp != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = timestamp,
                    style = UrbanMicroUppercase.copy(
                        fontSize = 10.sp,
                        color = UrbanTextMuted
                    )
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

// ============================================================
// ADMIN MUNICIPAL EXECUTIVE GRIEVANCE TRIAGE DASHBOARD
// ============================================================
data class TriageItem(
    val id: String,
    val title: String,
    val category: String,
    val severity: String,
    val location: String,
    val ward: String,
    val slaRemaining: String,
    val reporter: String,
    val contractor: String,
    var status: String,
    var workOrder: String? = null
)

@Composable
fun AdminMunicipalTriageScreen(
    onBack: () -> Unit,
    onSwitchToCitizen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val flagPrefs = remember { context.getSharedPreferences("urbansetu_defect_flags", android.content.Context.MODE_PRIVATE) }
    val flagCount = remember {
        listOf("flag_bannerghatta_pothole", "flag_jayanagar_garbage", "flag_koramangala_manhole")
            .sumOf { flagPrefs.getInt(it, 2) }
    }

    var tickets by remember {
        mutableStateOf(
            listOf(
                TriageItem(
                    id = "#BBMP-PT-8842",
                    title = "Waterlogged Carriageway Crater",
                    category = "ROAD DEFECT",
                    severity = "P1 CRITICAL",
                    location = "Bannerghatta Main Road, under Metro Viaduct",
                    ward = "Ward 193 (Arakere Arterial)",
                    slaRemaining = "3h 45m SLA",
                    reporter = "Arjun Kumar (Verified Resident)",
                    contractor = "BBMP Road Infrastructure Cell",
                    status = "PENDING_TRIAGE"
                ),
                TriageItem(
                    id = "#BBMP-SW-8839",
                    title = "Sidewalk Solid Waste Black-Spot",
                    category = "SOLID WASTE",
                    severity = "P1 CRITICAL",
                    location = "4th Block, Jayanagar Commercial Corridor",
                    ward = "Ward 168 (Jayanagar)",
                    slaRemaining = "1h 15m Urgent",
                    reporter = "Sneha Rao (Resident)",
                    contractor = "BBMP SWM Tipper Gang 4",
                    status = "WORK_ORDER_ISSUED",
                    workOrder = "BBMP-WO-4919"
                ),
                TriageItem(
                    id = "#BBMP-MH-8821",
                    title = "Overflowing Sewer Chamber",
                    category = "DRAINAGE",
                    severity = "P2 MODERATE",
                    location = "11th Main Road, Koramangala",
                    ward = "Ward 112 (Koramangala Commercial)",
                    slaRemaining = "5h 20m SLA",
                    reporter = "Karthik V (Citizen)",
                    contractor = "BWSSB Drainage Rapid Squad",
                    status = "PENDING_TRIAGE"
                )
            )
        )
    }

    var selectedFilter by remember { mutableStateOf("ALL") }
    var inspectingTicket by remember { mutableStateOf<TriageItem?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF0F172A),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF0B1528),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Municipality Staff Command",
                                    style = UrbanTitleSans.copy(fontSize = 15.sp, color = Color.White)
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFF3B82F6).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        "STAFF DESK",
                                        style = UrbanMicroUppercase.copy(fontSize = 8.sp, color = Color(0xFF60A5FA), fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                "WARD 193/112 • 4-TIER ESCALATION & TRIAGE DESK",
                                style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = Color(0xFF2DD4BF))
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF064E3B),
                            border = BorderStroke(1.dp, Color(0xFF10B981)),
                            modifier = Modifier.clickable(onClick = onSwitchToCitizen)
                        ) {
                            Text(
                                text = "🛡️ Citizen ⇄",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    color = Color(0xFF6EE7B7),
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("${tickets.size}", "ACTIVE CASES"),
                    Pair("${tickets.count { it.status == "PENDING_TRIAGE" }}", "PENDING"),
                    Pair("${tickets.count { it.status != "PENDING_TRIAGE" }}", "DISPATCHED"),
                    Pair("$flagCount", "CITIZEN FLAGS")
                ).forEach { (value, label) ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1E293B),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                value,
                                style = UrbanTitleSans.copy(
                                    fontSize = 15.sp,
                                    color = if (label.contains("FLAGS")) Color(0xFFF43F5E) else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                label,
                                style = UrbanMicroUppercase.copy(fontSize = 7.5.sp, color = Color(0xFF94A3B8))
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("ALL", "P1 CRITICAL", "PENDING TRIAGE", "WORK ORDERS").forEach { f ->
                    val isSelected = selectedFilter == f
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Color(0xFFF59E0B) else Color(0xFF1E293B),
                        border = BorderStroke(1.dp, if (isSelected) Color(0xFFF59E0B) else Color(0xFF334155)),
                        modifier = Modifier.clickable { selectedFilter = f }
                    ) {
                        Text(
                            text = f,
                            style = UrbanMicroUppercase.copy(
                                fontSize = 9.sp,
                                color = if (isSelected) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Ticket Cards
            val displayedTickets = tickets.filter { ticket ->
                when (selectedFilter) {
                    "P1 CRITICAL" -> ticket.severity.startsWith("P1")
                    "PENDING TRIAGE" -> ticket.status == "PENDING_TRIAGE"
                    "WORK ORDERS" -> ticket.status != "PENDING_TRIAGE"
                    else -> true
                }
            }

            displayedTickets.forEach { ticket ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1E293B),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFEF4444).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        ticket.severity,
                                        style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = Color(0xFFF87171), fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    ticket.id,
                                    style = UrbanMicroUppercase.copy(fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                )
                            }
                            Text(
                                ticket.slaRemaining,
                                style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = Color(0xFFFBBF24))
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            ticket.title,
                            style = UrbanTitleSans.copy(fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        )

                        Spacer(Modifier.height(2.dp))

                        Text(
                            "${ticket.location} • ${ticket.ward}",
                            style = UrbanBody.copy(fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            "Reporter: ${ticket.reporter} • Assigned: ${ticket.contractor}",
                            style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = Color(0xFF64748B))
                        )

                        Spacer(Modifier.height(8.dp))

                        // Status Badge: 4-Tier Escalation Hierarchy
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (ticket.status) {
                                "TIER2_AEE_SANCTIONED", "WORK_ORDER_ISSUED" -> Color(0xFF0369A1).copy(alpha = 0.3f)
                                "TIER3_DISPATCHED", "CREW_DISPATCHED" -> Color(0xFFB45309).copy(alpha = 0.3f)
                                "RESOLVED" -> Color(0xFF15803D).copy(alpha = 0.3f)
                                else -> Color(0xFFDC2626).copy(alpha = 0.2f)
                            }
                        ) {
                            Text(
                                text = when (ticket.status) {
                                    "TIER2_AEE_SANCTIONED", "WORK_ORDER_ISSUED" -> "Tier 2: AEE Budget Sanctioned (${ticket.workOrder})"
                                    "TIER3_DISPATCHED", "CREW_DISPATCHED" -> "Tier 3: Sub-Division Engineering Active"
                                    "RESOLVED" -> "Tier 4: Remediated & Closed"
                                    else -> "Tier 1: Ward Officer Verified"
                                },
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    color = when (ticket.status) {
                                        "TIER2_AEE_SANCTIONED", "WORK_ORDER_ISSUED" -> Color(0xFF38BDF8)
                                        "TIER3_DISPATCHED", "CREW_DISPATCHED" -> Color(0xFFFBBF24)
                                        "RESOLVED" -> Color(0xFF4ADE80)
                                        else -> Color(0xFFFCA5A5)
                                    },
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // 4-Tier Escalation Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (ticket.status == "PENDING_TRIAGE") {
                                Button(
                                    onClick = {
                                        val wo = "MUN-WO-${(1000..9999).random()}"
                                        tickets = tickets.map {
                                            if (it.id == ticket.id) it.copy(status = "TIER2_AEE_SANCTIONED", workOrder = wo) else it
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                                ) {
                                    Text("Tier 2: AEE Sanction", style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold))
                                }
                            } else if (ticket.status == "TIER2_AEE_SANCTIONED" || ticket.status == "WORK_ORDER_ISSUED") {
                                Button(
                                    onClick = {
                                        tickets = tickets.map {
                                            if (it.id == ticket.id) it.copy(status = "TIER3_DISPATCHED") else it
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
                                ) {
                                    Text("Tier 3: Dispatch Sub-Division", style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = Color.White, fontWeight = FontWeight.Bold))
                                }
                            } else if (ticket.status == "TIER3_DISPATCHED" || ticket.status == "CREW_DISPATCHED") {
                                Button(
                                    onClick = {
                                        tickets = tickets.map {
                                            if (it.id == ticket.id) it.copy(status = "RESOLVED") else it
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text("Tier 4: Mark Remediated", style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = Color.White, fontWeight = FontWeight.Bold))
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { inspectingTicket = ticket },
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF)),
                            modifier = Modifier.fillMaxWidth().height(32.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Asset Inspection Panel", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2DD4BF))
                        }
                    }
                }
            }
        }
    }

    // EXECUTIVE ASSET INSPECTION PANEL (DIALOG)
    if (inspectingTicket != null) {
        val t = inspectingTicket!!
        Dialog(onDismissRequest = { inspectingTicket = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0B1528),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF)),
                modifier = Modifier.fillMaxWidth().padding(4.dp)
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
                            Text(
                                text = "Asset Inspection Panel",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF3B82F6).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    t.id,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF60A5FA),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { inspectingTicket = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }
                    }

                    // Title
                    Text(
                        text = t.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    // Option 2 Two-Line Info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF15233D), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(13.dp).padding(top = 1.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Location: ${t.location}", fontSize = 10.5.sp, color = Color(0xFFF1F5F9))
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp).padding(top = 1.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Environmental Impact: Severe road surface cavity causing commuter skids and runoff stagnation", fontSize = 10.sp, color = Color(0xFFFCD34D))
                        }
                    }

                    // Telemetry Grid
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF15233D), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Ward / Sector: ${t.ward}", fontSize = 10.sp, color = Color(0xFFCBD5E1))
                        Text("Assigned Unit: ${t.contractor}", fontSize = 10.sp, color = Color(0xFFCBD5E1))
                        Text("Reporter: ${t.reporter}", fontSize = 10.sp, color = Color(0xFF94A3B8))
                        Text("SLA Window: ${t.slaRemaining}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                    }

                    // Current 4-Tier Status
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF047857).copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Status: ${t.status}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF34D399),
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Button(
                        onClick = { inspectingTicket = null },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Text("Done Inspecting", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
