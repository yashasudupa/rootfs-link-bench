package com.urbansetu.app.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.ui.components.UrbanMintButton
import com.urbansetu.app.ui.components.UrbanSecondaryOutlinedButton
import com.urbansetu.app.ui.theme.*

// ============================================================
// SCREEN 12: VERIFY RESOLUTION - uxpilot page 12
// ============================================================
@Composable
fun VerifyResolutionScreen(
    caseId: String = "#BBMP-8842",
    onBack: () -> Unit = {},
    onConfirmVerification: () -> Unit = {},
    onReopen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(UrbanSurface)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = UrbanTextPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Verify Resolution", style = UrbanTitleSans.copy(fontSize = 18.sp))
                        Text("CASE ID: $caseId", style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTextMuted))
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    UrbanMintButton(
                        text = "Verify Resolution (+20 Karma)",
                        onClick = onConfirmVerification,
                        leadingIcon = Icons.Default.CheckCircle
                    )

                    Spacer(Modifier.height(10.dp))

                    UrbanSecondaryOutlinedButton(
                        text = "Reopen / Work Incomplete",
                        onClick = onReopen,
                        icon = Icons.Default.Warning,
                        textColor = UrbanTextPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text("Did we fix it?", style = UrbanDisplaySerif.copy(fontSize = 26.sp))
            Spacer(Modifier.height(4.dp))
            Text(
                "Verify the repair on-site to help us close this case and earn points.",
                style = UrbanBody.copy(fontSize = 13.5.sp, color = UrbanTextSecondary)
            )

            Spacer(Modifier.height(20.dp))

            // Photo 1: BEFORE (REPORTED)
            Text(
                "BEFORE (REPORTED) • 12 AUG 2024",
                style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanRed)
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF334155))
            )

            Spacer(Modifier.height(18.dp))

            // Photo 2: AFTER (CONTRACTOR PROOF)
            Text(
                "AFTER (CONTRACTOR PROOF) • TODAY, 09:45 AM",
                style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTeal)
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF475569))
            )

            Spacer(Modifier.height(22.dp))

            // Dark Citizen Audit Disclaimer Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = UrbanNavy,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = UrbanMint, modifier = Modifier.size(20.dp))
                    }

                    Spacer(Modifier.width(14.dp))

                    Column {
                        Text(
                            "CITIZEN AUDIT",
                            style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTextMuted)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Your confirmation triggers contractor payment. Please be accurate!",
                            style = UrbanBodyBold.copy(fontSize = 12.5.sp, color = UrbanCard)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
