package com.urbansetu.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ============================================================
// URBANSETU DESIGN SYSTEM TYPOGRAPHY TOKENS (uxpilot-export)
// ============================================================

val UrbanSerifFamily = FontFamily.Serif
val UrbanSansFamily = FontFamily.SansSerif

// Display Serif - Used for "UrbanSetu", "Hello, Arjun", "Reported!", "Did we fix it?"
val UrbanDisplaySerif = TextStyle(
    fontFamily = UrbanSerifFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 30.sp,
    lineHeight = 36.sp,
    color = UrbanTextPrimary
)

val UrbanHeadlineSerif = TextStyle(
    fontFamily = UrbanSerifFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    color = UrbanTextPrimary
)

val UrbanTitleSans = TextStyle(
    fontFamily = UrbanSansFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    color = UrbanTextPrimary
)

val UrbanCardTitle = TextStyle(
    fontFamily = UrbanSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 20.sp,
    color = UrbanTextPrimary
)

val UrbanBody = TextStyle(
    fontFamily = UrbanSansFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    color = UrbanTextSecondary
)

val UrbanBodyBold = TextStyle(
    fontFamily = UrbanSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    color = UrbanTextPrimary
)

// Letter-spaced tracking uppercase style (e.g. "BUILT FOR BENGALURU", "GPS VERIFIED", "CURRENT STATUS")
val UrbanMicroUppercase = TextStyle(
    fontFamily = UrbanSansFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.2.sp,
    color = UrbanTextSecondary
)

val UrbanTypography = Typography(
    displayLarge = UrbanDisplaySerif,
    headlineMedium = UrbanHeadlineSerif,
    titleMedium = UrbanTitleSans,
    bodyMedium = UrbanBody,
    labelSmall = UrbanMicroUppercase
)
