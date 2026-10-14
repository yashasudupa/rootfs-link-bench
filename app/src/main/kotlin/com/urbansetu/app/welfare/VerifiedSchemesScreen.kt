package com.urbansetu.app.welfare

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.home.AppLanguageManager
import com.urbansetu.app.ui.components.UrbanCategoryChip
import com.urbansetu.app.ui.theme.*

data class SchemeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val tagCategory: String,
    val sourceLabel: String,
    val benefitLabel: String,
    val benefitValue: String,
    val requiredDocs: List<String> = emptyList(),
    val eligibilitySummary: String = "",
    val howToApply: String = "",
    val accentColor: Color = UrbanNavy
)

// ============================================================
// SCREEN 10: VERIFIED SCHEMES / WELFARE WITH LIVE FILTERING & AI
// Complete repository of Karnataka & National Citizen Schemes
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifiedSchemesScreen(
    onBack: () -> Unit = {},
    onCheckEligibility: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = AppLanguageManager.strings
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedSchemeForAi by remember { mutableStateOf<SchemeItem?>(null) }

    // Complete comprehensive database of Karnataka Guarantee & Central Citizen Welfare Schemes
    val schemes = remember {
        listOf(
            // 1. Gruha Jyothi
            SchemeItem(
                id = "gruha_jyothi",
                title = "Gruha Jyothi Scheme (ಗೃಹ ಜ್ಯೋತಿ)",
                subtitle = "Up to 200 units of free residential electricity monthly for all domestic consumers in Karnataka.",
                tagCategory = "ELECTRICITY",
                sourceLabel = "GOVT OF KARNATAKA • SEVA SINDHU",
                benefitLabel = "FREE POWER BENEFIT",
                benefitValue = "200 Units / Month",
                requiredDocs = listOf("Aadhaar Card", "Electricity Consumer ID (BESCOM/HESCOM)", "Rental Agreement / Voter ID"),
                eligibilitySummary = "Available to all residential households in Karnataka whose average consumption is within 200 units per month.",
                howToApply = "Apply online on the Seva Sindhu portal or visit Karnataka One / Grama One centers with your BESCOM Consumer ID.",
                accentColor = Color(0xFFD97706)
            ),
            // 2. Gruha Lakshmi
            SchemeItem(
                id = "gruha_lakshmi",
                title = "Gruha Lakshmi Scheme (ಗೃಹ ಲಕ್ಷ್ಮಿ)",
                subtitle = "Direct monthly financial support of ₹2,000 deposited into bank accounts of female heads of households.",
                tagCategory = "WOMEN & FAMILY",
                sourceLabel = "WOMEN & CHILD DEPT • KARNATAKA",
                benefitLabel = "MONTHLY DIRECT TRANSFER",
                benefitValue = "₹2,000 / Month (₹24,000/yr)",
                requiredDocs = listOf("Woman Head Aadhaar", "Husband's Aadhaar", "APL/BPL/AAY Ration Card", "Bank Account (Aadhaar Seeded)"),
                eligibilitySummary = "Women designated as family head on APL/BPL/Antyodaya ration cards whose family members do not pay income tax.",
                howToApply = "Register at nearest Bangalore One, Grama One, or Bapu Seva Kendra with Aadhaar and Ration Card.",
                accentColor = Color(0xFFDB2777)
            ),
            // 3. Shakti Scheme
            SchemeItem(
                id = "shakti_scheme",
                title = "Shakti Scheme (ಶಕ್ತಿ ಯೋಜನೆ)",
                subtitle = "100% free bus travel for all women, students, and transgender persons in state transport buses across Karnataka.",
                tagCategory = "WOMEN & TRANSPORT",
                sourceLabel = "KSRTC / BMTC / NWKRTC / KKRTC",
                benefitLabel = "BUS TRAVEL SUBSIDY",
                benefitValue = "100% Free Travel",
                requiredDocs = listOf("Karnataka Domicile Proof (Aadhaar, Voter ID, Driving License)"),
                eligibilitySummary = "All female residents and domicile women in Karnataka travelling within state borders.",
                howToApply = "Show any valid Karnataka address photo ID proof to the bus conductor to receive zero-fare ticket.",
                accentColor = Color(0xFF7C3AED)
            ),
            // 4. Yuva Nidhi
            SchemeItem(
                id = "yuva_nidhi",
                title = "Yuva Nidhi Scheme (ಯುವ ನಿಧಿ)",
                subtitle = "Monthly financial support for educated unemployed youth: ₹3,000 for graduates and ₹1,500 for diploma holders.",
                tagCategory = "YOUTH & EDUCATION",
                sourceLabel = "KARNATAKA SKILL DEV CORP",
                benefitLabel = "UNEMPLOYMENT STIPEND",
                benefitValue = "Up to ₹3,000 / Month",
                requiredDocs = listOf("Degree/Diploma Certificate", "Aadhaar Card", "Income Certificate", "Domicile Certificate"),
                eligibilitySummary = "Graduates and diploma holders passing out in recent batches who remain unemployed after 6 months of graduation.",
                howToApply = "Enroll via Seva Sindhu or the Yuva Nidhi dedicated portal with marks card and Aadhaar authentication.",
                accentColor = Color(0xFF2563EB)
            ),
            // 5. Annabhagya
            SchemeItem(
                id = "annabhagya",
                title = "Annabhagya Scheme (ಅನ್ನಭಾಗ್ಯ)",
                subtitle = "10 kg of food grains per person per month to BPL and Antyodaya families (includes direct cash equivalent for additional 5kg).",
                tagCategory = "FOOD & RATION",
                sourceLabel = "FOOD & CIVIL SUPPLIES • KARNATAKA",
                benefitLabel = "FOODGRAINS ENTITLEMENT",
                benefitValue = "10 kg Free / ₹170 Cash",
                requiredDocs = listOf("BPL / Antyodaya Ration Card", "Aadhaar Linked Bank Account"),
                eligibilitySummary = "All holders of BPL (Below Poverty Line) and AAY (Antyodaya Anna Yojana) cards in Karnataka.",
                howToApply = "Automatic entitlement via local Fair Price (ration) shops using biometric Aadhaar authentication.",
                accentColor = Color(0xFF059669)
            ),
            // 6. PM-SVANidhi for Auto Drivers & Street Vendors
            SchemeItem(
                id = "pm_svanidhi",
                title = "PM-SVANidhi (Drivers & Street Vendors)",
                subtitle = "Collateral-free working capital loan up to ₹50,000 with 7% interest subsidy for auto drivers, vendors, and micro-entrepreneurs.",
                tagCategory = "DRIVERS & VENDORS",
                sourceLabel = "MOHUA • BBMP APPROVED",
                benefitLabel = "MICRO-CREDIT FACILITY",
                benefitValue = "₹10,000 to ₹50,000 Loan",
                requiredDocs = listOf("Vending Certificate / Auto Badge", "Aadhaar Card", "Bank Account Passbook"),
                eligibilitySummary = "Urban street vendors, auto drivers, and daily micro-business owners operating in municipal limits.",
                howToApply = "Apply via PM-SVANidhi portal, BBMP Ward Office, or Common Service Centers (CSC).",
                accentColor = Color(0xFFD97706)
            ),
            // 7. Karnataka Motor Transport Workers Welfare
            SchemeItem(
                id = "transport_workers",
                title = "Motor Transport Workers Welfare Scheme",
                subtitle = "Comprehensive social security, accidental cover up to ₹5 Lakhs, and children's education scholarships for auto and cab drivers.",
                tagCategory = "DRIVERS & VENDORS",
                sourceLabel = "KARNATAKA LABOUR BOARD",
                benefitLabel = "ACCIDENT & EDUCATION AID",
                benefitValue = "₹5 Lakh Cover + Aid",
                requiredDocs = listOf("Commercial Driving License", "Vehicle RC Card", "Labour Welfare Board ID", "Aadhaar"),
                eligibilitySummary = "All registered commercial auto-rickshaw, taxi, and goods vehicle drivers in Karnataka.",
                howToApply = "Register at the Karnataka State Labour Welfare Board or Transport Dept Commissionerate.",
                accentColor = Color(0xFF0284C7)
            ),
            // 8. Ayushman Bharat - Arogya Karnataka
            SchemeItem(
                id = "ayushman_bharat",
                title = "Ayushman Bharat PM-JAY / Arogya Karnataka",
                subtitle = "Free cashless health insurance cover up to ₹5,00,000 per family per year for secondary and tertiary hospitalization.",
                tagCategory = "HEALTHCARE",
                sourceLabel = "NHA & HEALTH DEPT APPROVED",
                benefitLabel = "MEDICAL COVER CAP",
                benefitValue = "₹5,00,000 / Family/Yr",
                requiredDocs = listOf("Aadhaar Card", "Ration Card (BPL/APL)", "ABHA Health Account ID"),
                eligibilitySummary = "BPL families get 100% cashless coverage up to ₹5 Lakh; APL families get 30% co-payment package.",
                howToApply = "Visit any empanelled government or private hospital helpdesk with your Ration Card and Aadhaar.",
                accentColor = Color(0xFF2563EB)
            ),
            // 9. PM-KISAN & Raitha Siri
            SchemeItem(
                id = "pm_kisan",
                title = "PM-KISAN & Raitha Siri Support",
                subtitle = "Direct income support of ₹10,000 per year (₹6,000 PM-KISAN + ₹4,000 Karnataka bonus) credited directly to farmer bank accounts.",
                tagCategory = "FARMERS",
                sourceLabel = "MINISTRY OF AGRICULTURE • PMKISAN",
                benefitLabel = "ANNUAL FARM AID",
                benefitValue = "₹10,000 / Year",
                requiredDocs = listOf("Aadhaar Card", "Land Record (Pahani/RTC)", "Bank Account (e-KYC Verified)"),
                eligibilitySummary = "Landholding farmer families with cultivable land in Karnataka.",
                howToApply = "Enroll via pmkisan.gov.in or visit the nearest Raitha Samparka Kendra with land records.",
                accentColor = Color(0xFF16A34A)
            ),
            // 10. PMAY Urban Housing
            SchemeItem(
                id = "pmay_urban",
                title = "PMAY - Urban Pucca Housing",
                subtitle = "Up to ₹2.67 Lakhs interest subsidy on home loans and financial assistance for pucca house construction in BBMP wards.",
                tagCategory = "HOUSING",
                sourceLabel = "MOHUA • BBMP HOUSING BOARD",
                benefitLabel = "INTEREST SUBSIDY",
                benefitValue = "Up to ₹2.67 Lakhs",
                requiredDocs = listOf("Income Certificate (EWS/LIG)", "Aadhaar Card", "Property Site Khata", "Bank Sanction Letter"),
                eligibilitySummary = "Urban families with annual household income up to ₹3 Lakhs (EWS) or ₹6 Lakhs (LIG) who do not own a pucca house.",
                howToApply = "Apply online at pmaymis.gov.in or visit Karnataka Slum Development Board / BBMP Housing Cell.",
                accentColor = Color(0xFF4F46E5)
            ),
            // 11. Indira Canteen
            SchemeItem(
                id = "indira_canteen",
                title = "Indira Canteen Urban Food Security",
                subtitle = "Nutritious, hygienic breakfast at ₹5 and wholesome lunch and dinner at ₹10 across all BBMP wards.",
                tagCategory = "FOOD & RATION",
                sourceLabel = "BBMP CIVIC SERVICES",
                benefitLabel = "SUBSIDIZED MEALS",
                benefitValue = "₹5 Breakfast | ₹10 Meals",
                requiredDocs = listOf("No Documents Required (Universal Citizen Access)"),
                eligibilitySummary = "Open to every citizen, auto driver, student, daily wage worker, and visitor in Bengaluru.",
                howToApply = "Walk into any of the 198 Indira Canteen ward outlets across Bengaluru.",
                accentColor = Color(0xFFEA580C)
            ),
            // 12. PM Vishwakarma Scheme
            SchemeItem(
                id = "pm_vishwakarma",
                title = "PM Vishwakarma Artisan Support",
                subtitle = "Free toolkit incentive of ₹15,000, 5% subsidized loans up to ₹3 Lakhs, and skill training for traditional artisans and craftspersons.",
                tagCategory = "ARTISANS & CRAFTS",
                sourceLabel = "MINISTRY OF MSME • GOI",
                benefitLabel = "TOOLKIT + CHEAP CREDIT",
                benefitValue = "₹15,000 Kit + ₹3L Loan",
                requiredDocs = listOf("Aadhaar Card", "Artisan Trade Proof", "Bank Passbook"),
                eligibilitySummary = "Traditional artisans in 18 trades (carpenters, blacksmiths, barbers, tailors, cobblers, masons, etc.).",
                howToApply = "Register at any Common Service Center (CSC) with trade verification.",
                accentColor = Color(0xFF9333EA)
            )
        )
    }

    // Dynamic, responsive filtering by Category and Search Text
    val filteredSchemes = remember(selectedFilter, searchQuery) {
        schemes.filter { scheme ->
            val matchesCategory = if (selectedFilter == "ALL") true else scheme.tagCategory.equals(selectedFilter, ignoreCase = true)
            val matchesSearch = if (searchQuery.isBlank()) true else {
                scheme.title.contains(searchQuery, ignoreCase = true) ||
                scheme.subtitle.contains(searchQuery, ignoreCase = true) ||
                scheme.tagCategory.contains(searchQuery, ignoreCase = true) ||
                scheme.benefitValue.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    val categories = listOf(
        "ALL",
        "WOMEN & FAMILY",
        "DRIVERS & VENDORS",
        "HEALTHCARE",
        "ELECTRICITY",
        "FOOD & RATION",
        "FARMERS",
        "YOUTH & EDUCATION",
        "HOUSING",
        "ARTISANS & CRAFTS"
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    // Header Bar with Back and Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(UrbanSurface)
                                    .border(1.dp, UrbanBorder, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = UrbanNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = s.schemesTitle,
                                    style = UrbanTitleSans.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${filteredSchemes.size} Verified Schemes Active",
                                    style = UrbanBody.copy(fontSize = 11.5.sp, color = UrbanTealDark, fontWeight = FontWeight.Medium)
                                )
                            }
                        }

                        // Top Quick AI Assistant Pill
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onCheckEligibility("What welfare schemes am I eligible for in Karnataka?") },
                            shape = RoundedCornerShape(20.dp),
                            color = UrbanNavy
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = UrbanCard, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Ask AI", style = UrbanBodyBold.copy(fontSize = 11.sp, color = UrbanCard))
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Search Field
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = UrbanSurface,
                        border = BorderStroke(1.dp, UrbanBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = UrbanTealDark, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text("Search schemes (e.g. electricity, driver, women)...", style = UrbanBody.copy(color = UrbanTextMuted, fontSize = 13.sp))
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    textStyle = UrbanBody.copy(color = UrbanTextPrimary, fontSize = 13.sp),
                                    cursorBrush = SolidColor(UrbanTeal),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = UrbanTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Category Filter Chips Row (Multi-Category with Live Feedback)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedFilter == cat
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedFilter = cat },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) UrbanNavy else UrbanSurface,
                                border = BorderStroke(1.dp, if (isSelected) UrbanNavy else UrbanBorder)
                            ) {
                                Text(
                                    text = if (cat == "ALL") "All Schemes (${schemes.size})" else cat,
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        color = if (isSelected) UrbanCard else UrbanTextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero AI Advice Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanNavy
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(UrbanTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = UrbanCard, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Ask AI Scheme Advisor", style = UrbanBodyBold.copy(fontSize = 14.sp, color = UrbanCard))
                                Text("Instant eligibility check in your language", style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTeal))
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Not sure what government benefits you qualify for? Tap any scheme below to check eligibility or chat live with UrbanSetu AI.",
                            style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextMuted, lineHeight = 17.sp)
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = { onCheckEligibility("Help me find all Karnataka government welfare schemes I qualify for based on my family profile.") },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = UrbanCard, contentColor = UrbanNavy),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Find My Eligible Schemes", style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanNavy))
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            // Zero-State if filters yield no results
            if (filteredSchemes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FilterListOff, contentDescription = null, tint = UrbanTextMuted, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No Schemes Found", style = UrbanTitleSans.copy(fontSize = 16.sp))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "No schemes match '$searchQuery' in $selectedFilter. Tap 'All Schemes' to see all 12 benefits.",
                                style = UrbanBody.copy(fontSize = 12.sp, color = UrbanTextSecondary),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedFilter = "ALL"
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Reset Filters", style = UrbanBodyBold.copy(fontSize = 12.sp))
                            }
                        }
                    }
                }
            }

            // Filtered Schemes List
            items(filteredSchemes) { scheme ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { selectedSchemeForAi = scheme },
                    shape = RoundedCornerShape(20.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Category Icon + Source Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = scheme.accentColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = scheme.tagCategory,
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        color = scheme.accentColor,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = UrbanTealDark, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = scheme.sourceLabel,
                                    style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTealDark, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Title & Subtitle
                        Text(text = scheme.title, style = UrbanCardTitle.copy(fontSize = 15.sp, color = UrbanNavy))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = scheme.subtitle,
                            style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextSecondary, lineHeight = 17.sp)
                        )

                        Spacer(Modifier.height(12.dp))

                        // Benefit Highlight Box
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = UrbanSurface,
                            border = BorderStroke(1.dp, UrbanBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = scheme.benefitLabel,
                                    style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTextMuted)
                                )
                                Text(
                                    text = scheme.benefitValue,
                                    style = UrbanBodyBold.copy(fontSize = 13.sp, color = scheme.accentColor)
                                )
                            }
                        }

                        // Required Documents Chips
                        if (scheme.requiredDocs.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "DOCUMENTS REQUIRED:",
                                style = UrbanMicroUppercase.copy(fontSize = 8.sp, color = UrbanTextMuted, fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                scheme.requiredDocs.forEach { doc ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = UrbanSurface,
                                        border = BorderStroke(1.dp, UrbanBorder)
                                    ) {
                                        Text(
                                            text = "📄 $doc",
                                            style = UrbanBody.copy(fontSize = 10.sp, color = UrbanTextSecondary),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Dual Action Buttons: Ask AI & View Details
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Button 1: Ask AI Eligibility directly
                            Button(
                                onClick = {
                                    onCheckEligibility("Can you explain the detailed eligibility criteria, required documents, and benefits for ${scheme.title}?")
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UrbanNavy,
                                    contentColor = UrbanCard
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = UrbanCard, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ask AI Eligibility", style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = UrbanCard))
                                }
                            }

                            // Button 2: Direct AI Step-by-Step Guide
                            OutlinedButton(
                                onClick = {
                                    onCheckEligibility("Please provide the complete step-by-step application process and official procedure to apply for ${scheme.title}.")
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, UrbanBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = UrbanNavy),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Apply Steps", style = UrbanBodyBold.copy(fontSize = 11.5.sp))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    // ====================================================
    // INTERACTIVE AI SCHEME ADVISOR BOTTOM SHEET
    // Pops up when citizen taps "Ask AI Eligibility" on any scheme
    // ====================================================
    if (selectedSchemeForAi != null) {
        val activeScheme = selectedSchemeForAi!!
        ModalBottomSheet(
            onDismissRequest = { selectedSchemeForAi = null },
            containerColor = UrbanSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(activeScheme.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = UrbanCard, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("AI Scheme Advisor", style = UrbanHeadlineSerif.copy(fontSize = 18.sp, color = UrbanNavy))
                            Text(activeScheme.sourceLabel, style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTealDark))
                        }
                    }

                    IconButton(
                        onClick = { selectedSchemeForAi = null },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(UrbanCard)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = UrbanTextSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(activeScheme.title, style = UrbanCardTitle.copy(fontSize = 16.sp))
                Spacer(Modifier.height(4.dp))
                Text(activeScheme.subtitle, style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextSecondary))

                Spacer(Modifier.height(14.dp))

                // Section 1: Eligibility
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = UrbanMint, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WHO IS ELIGIBLE?", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanNavy, fontWeight = FontWeight.Bold))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(activeScheme.eligibilitySummary, style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextPrimary, lineHeight = 18.sp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Section 2: How to Apply
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Assignment, contentDescription = null, tint = activeScheme.accentColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("HOW TO APPLY", style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanNavy, fontWeight = FontWeight.Bold))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(activeScheme.howToApply, style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanTextPrimary, lineHeight = 18.sp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Live AI Chat Action
                Button(
                    onClick = {
                        val query = "I want to apply for ${activeScheme.title}. What are the exact requirements and step by step guidance?"
                        selectedSchemeForAi = null
                        onCheckEligibility(query)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = UrbanNavy, contentColor = UrbanCard)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = UrbanCard, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Chat with AI About This Scheme", style = UrbanBodyBold.copy(fontSize = 13.5.sp, color = UrbanCard))
                    }
                }
            }
        }
    }
}
