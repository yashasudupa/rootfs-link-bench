package com.urbansetu.app.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.ui.components.UrbanPrimaryPillButton
import com.urbansetu.app.ui.theme.*
import com.urbansetu.app.home.AppLanguageManager

data class PartnerOffer(
    val id: String,
    val brandName: String,
    val offerTitle: String,
    val costPoints: Int,
    val icon: ImageVector,
    val isRedeemed: Boolean = false
)

// ============================================================
// SCREEN 11: KARMA WALLET - uxpilot page 11
// ============================================================
@Composable
fun KarmaWalletScreen(
    balancePoints: Int = 1250,
    onBack: () -> Unit = {},
    onRedeem: (PartnerOffer) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = AppLanguageManager.strings
    val offers = listOf(
        PartnerOffer("metro", "NAMMA METRO", "2 Commute Rides", 50, Icons.Default.DirectionsSubway),
        PartnerOffer("bigbasket", "BIGBASKET", "₹50 Grocery Pass", 30, Icons.Default.ShoppingBasket),
        PartnerOffer("medplus", "MEDPLUS", "10% Off Voucher", 40, Icons.Default.LocalHospital),
        PartnerOffer("bescom", "BESCOM", "₹30 Bill Credit", 30, Icons.Default.ElectricBolt, isRedeemed = true)
    )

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
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = UrbanTextPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(s.walletTitle, style = UrbanTitleSans.copy(fontSize = 18.sp))
                    }

                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = UrbanTextSecondary, modifier = Modifier.size(20.dp))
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Dark Navy Balance Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = UrbanNavy
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF1E293B)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "SILVER CITIZEN TIER",
                                style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = Color(0xFFCBD5E1))
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text("TOTAL KARMA BALANCE", style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTextMuted))
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "1,250",
                            style = UrbanDisplaySerif.copy(fontSize = 36.sp, color = UrbanCard)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "POINTS",
                            style = UrbanMicroUppercase.copy(fontSize = 13.sp, color = UrbanTeal, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Dual Buttons Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF1E293B))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { },
                            shape = RoundedCornerShape(50),
                            color = UrbanCard
                        ) {
                            Text(
                                "How to earn?",
                                style = UrbanBodyBold.copy(fontSize = 12.5.sp, color = UrbanNavy),
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { },
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent
                        ) {
                            Text(
                                "View Perks",
                                style = UrbanBodyBold.copy(fontSize = 12.5.sp, color = UrbanCard),
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Partner Store Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.partnerRewards, style = UrbanHeadlineSerif.copy(fontSize = 19.sp))
                Text(
                    s.exploreAll,
                    style = UrbanMicroUppercase.copy(fontSize = 10.sp, color = UrbanTeal, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(Modifier.height(14.dp))

            // 2x2 Grid of Partner Offers
            for (i in offers.indices step 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PartnerOfferCard(offer = offers[i], onRedeem = onRedeem, modifier = Modifier.weight(1f))
                    if (i + 1 < offers.size) {
                        PartnerOfferCard(offer = offers[i + 1], onRedeem = onRedeem, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            Text("Activity History", style = UrbanHeadlineSerif.copy(fontSize = 19.sp))

            Spacer(Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(UrbanSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocationCity, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Reported Pothole", style = UrbanCardTitle.copy(fontSize = 14.sp))
                            Text("24 SEP 2024", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTextMuted))
                        }
                    }

                    Text("+10 pts", style = UrbanBodyBold.copy(fontSize = 14.sp, color = UrbanMint))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PartnerOfferCard(
    offer: PartnerOffer,
    onRedeem: (PartnerOffer) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = UrbanCard,
        border = BorderStroke(1.dp, UrbanBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(offer.icon, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(offer.brandName, style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTextMuted))
            Spacer(Modifier.height(2.dp))
            Text(offer.offerTitle, style = UrbanCardTitle.copy(fontSize = 13.sp), maxLines = 1)
            Spacer(Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = !offer.isRedeemed) { onRedeem(offer) },
                shape = RoundedCornerShape(50),
                color = if (offer.isRedeemed) UrbanCardSubtle else UrbanNavy
            ) {
                Text(
                    text = if (offer.isRedeemed) "REDEEMED" else "${offer.costPoints} PTS • REDEEM",
                    style = UrbanMicroUppercase.copy(
                        fontSize = 9.sp,
                        color = if (offer.isRedeemed) UrbanTextMuted else UrbanCard,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
