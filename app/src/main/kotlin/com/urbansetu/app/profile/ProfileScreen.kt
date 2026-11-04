package com.urbansetu.app.profile

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.home.AppLanguageManager
import com.urbansetu.app.home.LanguageCardItem
import com.urbansetu.app.ui.components.UrbanPrimaryPillButton
import com.urbansetu.app.ui.theme.*

// ============================================================
// PROFILE & CITIZEN PREFERENCES SCREEN
// Allows citizen to change profile details and app language dynamically
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val s = AppLanguageManager.strings

    // Editable state fields initialized from UserProfileManager
    var editName by remember { mutableStateOf(UserProfileManager.name) }
    var editPhone by remember { mutableStateOf(UserProfileManager.phone) }
    var editEmail by remember { mutableStateOf(UserProfileManager.email) }
    var editWard by remember { mutableStateOf(UserProfileManager.ward) }

    var showSuccessBanner by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    val languages = listOf(
        LanguageCardItem(
            code = "en",
            iconGlyph = "Aa",
            title = "English",
            tag = "DEFAULT"
        ),
        LanguageCardItem(
            code = "kn",
            iconGlyph = "ಕ",
            title = "ಕನ್ನಡ (Kannada)",
            tag = "REGIONAL"
        ),
        LanguageCardItem(
            code = "hi",
            iconGlyph = "अ",
            title = "हिन्दी (Hindi)",
            tag = "NATIONAL"
        ),
        LanguageCardItem(
            code = "ta",
            iconGlyph = "த",
            title = "தமிழ் (Tamil)",
            tag = "REGIONAL"
        ),
        LanguageCardItem(
            code = "te",
            iconGlyph = "తె",
            title = "తెలుగు (Telugu)",
            tag = "REGIONAL"
        ),
        LanguageCardItem(
            code = "ml",
            iconGlyph = "മ",
            title = "മലയാളം (Malayalam)",
            tag = "REGIONAL"
        )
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
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = UrbanTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = s.profileTitle,
                                style = UrbanTitleSans.copy(fontSize = 18.sp, color = UrbanNavy)
                            )
                            Text(
                                text = UserProfileManager.citizenId,
                                style = UrbanMicroUppercase.copy(fontSize = 9.5.sp, color = UrbanTeal, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    // Quick Save Action Pill
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                UserProfileManager.updateProfile(editName, editPhone, editEmail, editWard)
                                successMessage = s.profileUpdatedToast
                                showSuccessBanner = true
                                Toast.makeText(context, s.profileUpdatedToast, Toast.LENGTH_SHORT).show()
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = UrbanNavy
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Save",
                                tint = UrbanCard,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = s.saveDetails,
                                style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = UrbanCard)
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
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Success Feedback Toast / Banner
            AnimatedVisibility(
                visible = showSuccessBanner,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDCFCE7),
                    border = BorderStroke(1.dp, Color(0xFF86EFAC))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = successMessage,
                            style = UrbanBodyBold.copy(fontSize = 13.sp, color = Color(0xFF15803D))
                        )
                    }
                }
            }

            // ----------------------------------------------------
            // HERO CITIZEN CARD
            // ----------------------------------------------------
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = UrbanNavy.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                color = UrbanNavy
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Avatar with edit camera badge
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(UrbanTealLight)
                                    .border(2.5.dp, UrbanTeal, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = editName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").ifEmpty { "AR" },
                                    style = UrbanHeadlineSerif.copy(fontSize = 24.sp, color = UrbanNavy)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(UrbanTeal)
                                    .border(1.5.dp, UrbanCard, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Edit photo",
                                    tint = UrbanCard,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = editName,
                                    style = UrbanTitleSans.copy(fontSize = 20.sp, color = UrbanCard)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Citizen",
                                    tint = UrbanTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = editPhone,
                                style = UrbanBody.copy(fontSize = 12.5.sp, color = UrbanCard.copy(alpha = 0.7f))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = UrbanTeal.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = UserProfileManager.tier,
                                        style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTeal, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "★ ${UserProfileManager.karmaPoints} PTS",
                                    style = UrbanMicroUppercase.copy(fontSize = 9.5.sp, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ----------------------------------------------------
            // SECTION: EDIT CITIZEN DETAILS
            // ----------------------------------------------------
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(UrbanTealLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = UrbanTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = s.editDetails,
                            style = UrbanCardTitle.copy(fontSize = 16.sp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Field 1: Full Name
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(s.fullNameLabel) },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UrbanNavy,
                            unfocusedBorderColor = UrbanBorder,
                            focusedContainerColor = UrbanSurface,
                            unfocusedContainerColor = UrbanSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Field 2: Phone Number
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text(s.phoneLabel) },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(18.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UrbanNavy,
                            unfocusedBorderColor = UrbanBorder,
                            focusedContainerColor = UrbanSurface,
                            unfocusedContainerColor = UrbanSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Field 3: Email Address
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text(s.emailLabel) },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = UrbanNavy, modifier = Modifier.size(18.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UrbanNavy,
                            unfocusedBorderColor = UrbanBorder,
                            focusedContainerColor = UrbanSurface,
                            unfocusedContainerColor = UrbanSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Field 4: Ward / Locality
                    OutlinedTextField(
                        value = editWard,
                        onValueChange = { editWard = it },
                        label = { Text(s.wardLabel) },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UrbanNavy,
                            unfocusedBorderColor = UrbanBorder,
                            focusedContainerColor = UrbanSurface,
                            unfocusedContainerColor = UrbanSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Save Button
                    UrbanPrimaryPillButton(
                        text = s.saveDetails,
                        onClick = {
                            UserProfileManager.updateProfile(editName, editPhone, editEmail, editWard)
                            successMessage = s.profileUpdatedToast
                            showSuccessBanner = true
                            Toast.makeText(context, s.profileUpdatedToast, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ----------------------------------------------------
            // SECTION: APP LANGUAGE SELECTOR (INSTANT RECOMPOSITION)
            // ----------------------------------------------------
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(UrbanTealLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = null,
                                    tint = UrbanTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = s.appLanguageSection,
                                    style = UrbanCardTitle.copy(fontSize = 16.sp)
                                )
                                Text(
                                    text = s.selectLanguagePrompt,
                                    style = UrbanBody.copy(fontSize = 11.5.sp, color = UrbanTextMuted)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 6 Languages Cards
                    languages.forEach { item ->
                        val isSelected = AppLanguageManager.currentLanguage == item.code

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    AppLanguageManager.currentLanguage = item.code
                                    successMessage = s.languageUpdatedToast
                                    showSuccessBanner = true
                                    Toast.makeText(context, "${item.title} selected", Toast.LENGTH_SHORT).show()
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) UrbanTealLight.copy(alpha = 0.5f) else UrbanSurface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) UrbanNavy else UrbanBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) UrbanNavy else UrbanCard),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.iconGlyph,
                                        style = UrbanCardTitle.copy(
                                            fontSize = 15.sp,
                                            color = if (isSelected) UrbanCard else UrbanNavy
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = UrbanCardTitle.copy(
                                            fontSize = 14.5.sp,
                                            color = if (isSelected) UrbanNavy else UrbanTextPrimary
                                        )
                                    )
                                    Text(
                                        text = if (isSelected) "ACTIVE" else item.tag,
                                        style = UrbanMicroUppercase.copy(
                                            fontSize = 9.sp,
                                            color = if (isSelected) UrbanTeal else UrbanTextMuted,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }

                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(UrbanNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = UrbanCard,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, UrbanBorder, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ----------------------------------------------------
            // CIVIC ACTIVITY STATS
            // ----------------------------------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stat 1: Resolved
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${UserProfileManager.resolvedCount}",
                            style = UrbanDisplaySerif.copy(fontSize = 20.sp, color = UrbanNavy)
                        )
                        Text(
                            text = s.statsResolved,
                            style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTextMuted)
                        )
                    }
                }

                // Stat 2: Active
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.PendingActions,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${UserProfileManager.activeCount}",
                            style = UrbanDisplaySerif.copy(fontSize = 20.sp, color = UrbanNavy)
                        )
                        Text(
                            text = s.statsActive,
                            style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTextMuted)
                        )
                    }
                }

                // Stat 3: Upvotes
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = UrbanCard,
                    border = BorderStroke(1.dp, UrbanBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = null,
                            tint = UrbanTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${UserProfileManager.upvotesCount}",
                            style = UrbanDisplaySerif.copy(fontSize = 20.sp, color = UrbanNavy)
                        )
                        Text(
                            text = s.statsUpvotes,
                            style = UrbanMicroUppercase.copy(fontSize = 8.5.sp, color = UrbanTextMuted)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ----------------------------------------------------
            // SECTION: MY CIVIC SURVEY & DEFECT HISTORY (OPTION 2 FORMAT)
            // ----------------------------------------------------
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF047857).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "My Civic Survey & Defect History",
                                    style = UrbanCardTitle.copy(fontSize = 15.sp)
                                )
                                Text(
                                    text = "Clean, impact-focused records synced to Digital Twin",
                                    style = UrbanBody.copy(fontSize = 11.sp, color = UrbanTextMuted)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Survey Item 1
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = UrbanSurface,
                        border = BorderStroke(1.dp, UrbanBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Waterlogged Carriageway Crater",
                                    style = UrbanTitleSans.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UrbanNavy)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF047857).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Citizen-Verified ✓",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF047857),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Location Line
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(13.dp).padding(top = 1.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Location: 12th Main Road, Bannerghatta Arterial, Bengaluru",
                                    style = UrbanBody.copy(fontSize = 10.5.sp, color = UrbanTextPrimary)
                                )
                            }

                            // Environmental Impact Line
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(13.dp).padding(top = 1.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Environmental Impact: Severe commuter deceleration, water stagnation, and vehicle rim damage",
                                    style = UrbanBody.copy(fontSize = 10.5.sp, color = Color(0xFFB45309))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Survey Item 2
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = UrbanSurface,
                        border = BorderStroke(1.dp, UrbanBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sidewalk Solid Waste Black-Spot",
                                    style = UrbanTitleSans.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UrbanNavy)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF047857).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Citizen-Verified ✓",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF047857),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Location Line
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(13.dp).padding(top = 1.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Location: 4th Block, 10th Cross, Jayanagar Commercial Hub",
                                    style = UrbanBody.copy(fontSize = 10.5.sp, color = UrbanTextPrimary)
                                )
                            }

                            // Environmental Impact Line
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(13.dp).padding(top = 1.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Environmental Impact: Leachate ground seepage, odor dispersion, and pedestrian walkway blockage",
                                    style = UrbanBody.copy(fontSize = 10.5.sp, color = Color(0xFFB45309))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
