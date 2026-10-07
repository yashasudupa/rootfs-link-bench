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
