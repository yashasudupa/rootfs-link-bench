package com.urbansetu.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.ui.theme.*

// ============================================================
// 1. PRIMARY DARK PILL BUTTON (uxpilot: "Get Started ->", "Submit Report", etc.)
// ============================================================
@Composable
fun UrbanPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showArrow: Boolean = true,
    leadingIcon: ImageVector? = null,
    containerColor: Color = UrbanNavy
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = UrbanCard,
            disabledContainerColor = UrbanNavy.copy(alpha = 0.5f),
            disabledContentColor = UrbanCard.copy(alpha = 0.6f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = UrbanCard
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = UrbanBodyBold.copy(fontSize = 15.sp, color = UrbanCard)
            )
            if (showArrow) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = UrbanCard
                )
            }
        }
    }
}

// ============================================================
// 2. VERIFIED MINT BUTTON (uxpilot: "Verify Resolution (+20 Karma)")
// ============================================================
@Composable
fun UrbanMintButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = Icons.Default.CheckCircle
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = UrbanMint,
            contentColor = UrbanCard
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = UrbanCard
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = UrbanBodyBold.copy(fontSize = 15.sp, color = UrbanCard)
            )
        }
    }
}

// ============================================================
// 3. SECONDARY OUTLINED BUTTON (uxpilot: "Reopen / Work Incomplete", "Start Chat")
// ============================================================
@Composable
fun UrbanSecondaryOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    textColor: Color = UrbanTextPrimary
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = UrbanCard,
            contentColor = textColor
        ),
        border = BorderStroke(1.dp, UrbanBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = textColor
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = UrbanBodyBold.copy(fontSize = 14.sp, color = textColor)
            )
        }
    }
}

// ============================================================
// 4. STATUS & MICRO CHIP (uxpilot: "+10 Karma", "IN PROGRESS", "GPS VERIFIED")
// ============================================================
@Composable
fun UrbanStatusChip(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = UrbanNavy,
    contentColor: Color = UrbanCard,
    dotColor: Color? = null,
    leadingIcon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = UrbanMicroUppercase.copy(color = contentColor)
            )
        }
    }
}

// ============================================================
// 5. CATEGORY FILTER CHIP (uxpilot: ALL, FARMERS, HEALTHCARE)
// ============================================================
@Composable
fun UrbanCategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (isSelected) UrbanNavy else UrbanCard,
        border = if (isSelected) null else BorderStroke(1.dp, UrbanBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = UrbanMicroUppercase.copy(
                color = if (isSelected) UrbanCard else UrbanTextSecondary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

// ============================================================
// 6. TOP APP HEADER (uxpilot standard navigation header)
// ============================================================
@Composable
fun UrbanHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actionIcon: ImageVector? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(UrbanCard)
                    .border(1.dp, UrbanBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = UrbanTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = UrbanTitleSans
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextMuted)
                )
            }
        }

        if (actionIcon != null && onActionClick != null) {
            IconButton(
                onClick = onActionClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(UrbanCard)
                    .border(1.dp, UrbanBorder, CircleShape)
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = null,
                    tint = UrbanTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ============================================================
// 7. FLOATING BOTTOM NAVIGATION BAR WITH CENTER FAB (uxpilot)
// ============================================================
@Composable
fun UrbanBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = com.urbansetu.app.home.AppLanguageManager.strings
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("urbansetu_prefs", android.content.Context.MODE_PRIVATE) }
    val userRole = prefs.getString("user_portal_role", "citizen") ?: "citizen"
    val isAdmin = userRole == "admin"

    // Ultra-Sleek, Compact Low-Height Floating Dock
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            color = UrbanNavy,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                if (isAdmin) {
                    // Admin Tab 1: COMMAND
                    UrbanNavItem(
                        label = "Command",
                        icon = Icons.Default.Dashboard,
                        isSelected = currentRoute == "home",
                        onClick = { onNavigate("home") }
                    )

                    // Admin Tab 2: 3D TWIN
                    UrbanNavItem(
                        label = "3D Twin",
                        icon = Icons.Default.Layers,
                        isSelected = currentRoute == "explore",
                        onClick = { onNavigate("explore") }
                    )

                    // Center Elevated Triage Spacing
                    Spacer(modifier = Modifier.width(42.dp))

                    // Admin Tab 3: TRIAGE QUEUE
                    UrbanNavItem(
                        label = "Triage",
                        icon = Icons.Default.Rule,
                        isSelected = currentRoute == "track",
                        onClick = { onNavigate("track") }
                    )

                    // Admin Tab 4: SURVEYS
                    UrbanNavItem(
                        label = "Surveys",
                        icon = Icons.Default.Assessment,
                        isSelected = currentRoute == "welfare",
                        onClick = { onNavigate("welfare") }
                    )
                } else {
                    // Citizen Tab 1: HOME
                    UrbanNavItem(
                        label = s.tabHome,
                        icon = Icons.Default.Home,
                        isSelected = currentRoute == "home",
                        onClick = { onNavigate("home") }
                    )

                    // Citizen Tab 2: EXPLORE (2D Map & Ground Photos)
                    UrbanNavItem(
                        label = s.tabExplore,
                        icon = Icons.Default.Explore,
                        isSelected = currentRoute == "explore",
                        onClick = { onNavigate("explore") }
                    )

                    // Sleek Center FAB Spacing
                    Spacer(modifier = Modifier.width(42.dp))

                    // Citizen Tab 3: TRACK
                    UrbanNavItem(
                        label = s.tabTrack,
                        icon = Icons.Default.Assignment,
                        isSelected = currentRoute == "track",
                        onClick = { onNavigate("track") }
                    )

                    // Citizen Tab 4: WELFARE
                    UrbanNavItem(
                        label = s.tabWelfare,
                        icon = Icons.Default.VolunteerActivism,
                        isSelected = currentRoute == "welfare",
                        onClick = { onNavigate("welfare") }
                    )
                }
            }
        }

        // Compact Center Elevated Action Button
        Box(
            modifier = Modifier
                .offset(y = (-4).dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(UrbanNavy)
                .border(2.dp, if (isAdmin) Color(0xFFF59E0B) else UrbanTeal, CircleShape)
                .clickable(onClick = {
                    if (isAdmin) {
                        onNavigate("track")
                    } else {
                        onFabClick()
                    }
                }),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isAdmin) Icons.Default.AssignmentLate else Icons.Default.Add,
                contentDescription = if (isAdmin) "Triage" else "Report Hazard",
                tint = if (isAdmin) Color(0xFFF59E0B) else UrbanCard,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun UrbanNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) UrbanTeal else UrbanTextSecondary.copy(alpha = 0.8f),
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = UrbanMicroUppercase.copy(
                fontSize = 8.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) UrbanTeal else UrbanTextSecondary.copy(alpha = 0.8f)
            )
        )
    }
}
