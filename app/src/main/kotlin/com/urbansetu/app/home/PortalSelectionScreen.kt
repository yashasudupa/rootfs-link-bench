package com.urbansetu.app.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.R
import com.urbansetu.app.ui.theme.*

@Composable
fun PortalSelectionScreen(
    onPortalSelected: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val isKannada = AppLanguageManager.currentLanguage == "kn"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UrbanSurface)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Logo & Identity
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.urbansetu_logo),
                            contentDescription = "UrbanSetu Logo",
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(2.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "UrbanSetu",
                                style = UrbanHeadlineSerif.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UrbanNavy
                                )
                            )
                            Text(
                                text = if (isKannada) "ಪೋರ್ಟಲ್ ಆಯ್ಕೆ" else "PORTAL GATEWAY",
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    color = UrbanTeal,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = UrbanTeal.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, UrbanTeal.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = if (isKannada) "ಹಂತ 2/2" else "STEP 2 OF 2",
                            style = UrbanMicroUppercase.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = UrbanTeal
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Title & Subtitle
                Text(
                    text = if (isKannada) "ನಿಮ್ಮ ಪ್ರವೇಶದ್ವಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ" else "Select Your Portal",
                    style = UrbanHeadlineSerif.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = UrbanNavy
                    )
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = if (isKannada)
                        "ಮುಂದುವರಿಯಲು ನಿಮ್ಮ ಪೋರ್ಟಲ್ ಆಯ್ಕೆಮಾಡಿ"
                    else
                        "Choose your portal to enter UrbanSetu",
                    style = UrbanBody.copy(
                        fontSize = 12.sp,
                        color = UrbanTextSecondary
                    )
                )
            }

            // Two Direct Simple Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Button 1: Normal User / Citizen
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPortalSelected("citizen") },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, UrbanNavy),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = UrbanNavy,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(14.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isKannada) "ಸಾಮಾನ್ಯ ಬಳಕೆದಾರ (ನಾಗರಿಕ)" else "Normal User (Citizen)",
                                        style = UrbanBodyBold.copy(fontSize = 14.sp, color = UrbanNavy)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFD1FAE5)
                                    ) {
                                        Text(
                                            text = "PUBLIC",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF065F46),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isKannada)
                                        "ದೂರು ನೋಂದಣಿ, 2D ಮ್ಯಾಪ್ ಹಾಗೂ ಲೈವ್ ಟ್ರ್ಯಾಕಿಂಗ್"
                                    else
                                        "Report civic issues, 2D defect map & track grievances",
                                    style = UrbanBody.copy(fontSize = 11.sp, color = UrbanTextSecondary)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Enter",
                            tint = UrbanNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Button 2: Admin Portal / Municipal Officer
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPortalSelected("admin") },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, Color(0xFFCBD5E1)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Apartment,
                                        contentDescription = null,
                                        tint = Color(0xFF92400E),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(14.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isKannada) "ಪುರಸಭೆ ಸಿಬ್ಬಂದಿ (ಅಡ್ಮಿನ್)" else "Municipality Staff (Admin Portal)",
                                        style = UrbanBodyBold.copy(fontSize = 14.sp, color = UrbanNavy)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFDBEAFE)
                                    ) {
                                        Text(
                                            text = "OFFICIAL",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E40AF),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isKannada)
                                        "3D ಡಿಜಿಟಲ್ ಟ್ವಿನ್, ಟ್ರಯೇಜ್ ಹಾಗೂ ಗುತ್ತಿಗೆದಾರರ ನಿಯೋಜನೆ"
                                    else
                                        "3D digital twin, triage command & contractor dispatch",
                                    style = UrbanBody.copy(fontSize = 11.sp, color = UrbanTextSecondary)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Enter",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bottom Hint Note
            Text(
                text = if (isKannada)
                    "💡 ಮೇಲಿನ ಬಟನ್ ಬಳಸಿ ನೀವು ಯಾವುದೇ ಸಮಯದಲ್ಲಿ ಪೋರ್ಟಲ್ ಬದಲಾಯಿಸಬಹುದು"
                else
                    "💡 You can easily switch between portals at any time",
                style = UrbanBody.copy(
                    fontSize = 11.sp,
                    color = UrbanTextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
