package com.urbansetu.app.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Translate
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

data class LanguageCardItem(
    val code: String,
    val iconGlyph: String,
    val title: String,
    val nativeGreeting: String = "",
    val tag: String
)

// ============================================================
// SCREEN 2: HIGH-END CINEMATIC 6-LANGUAGE SELECTION SCREEN
// ============================================================
@Composable
fun LanguageSelectionScreen(
    onContinue: (String) -> Unit
) {
    var selectedCode by remember { mutableStateOf(AppLanguageManager.currentLanguage) }
    val scrollState = rememberScrollState()

    val languages = listOf(
        LanguageCardItem(
            code = "en",
            iconGlyph = "Aa",
            title = "English",
            nativeGreeting = "Welcome to Bengaluru's smart civic command centre.",
            tag = "DEFAULT"
        ),
        LanguageCardItem(
            code = "kn",
            iconGlyph = "ಕ",
            title = "ಕನ್ನಡ (Kannada)",
            nativeGreeting = "ಸ್ವಾಗತ! ಬೆಂಗಳೂರಿನ ಸ್ಮಾರ್ಟ್ ನಾಗರಿಕ ಕಮಾಂಡ್ ಸೆಂಟರ್.",
            tag = "REGIONAL"
        ),
        LanguageCardItem(
            code = "hi",
            iconGlyph = "अ",
            title = "हिन्दी (Hindi)",
            nativeGreeting = "नमस्ते! बेंगलुरु के स्मार्ट नागरिक कमांड सेंटर में आपका स्वागत है।",
            tag = "NATIONAL"
        ),
        LanguageCardItem(
            code = "ta",
            iconGlyph = "த",
            title = "தமிழ் (Tamil)",
            nativeGreeting = "வணக்கம்! பெங்களூரின் ஸ்மார்ட் குடிமை கட்டளை மையம்.",
            tag = "REGIONAL"
        ),
        LanguageCardItem(
            code = "te",
            iconGlyph = "తె",
            title = "తెలుగు (Telugu)",
            nativeGreeting = "స్వాగతం! బెంగళూరు స్మార్ట్ పౌర కమాండ్ సెంటర్.",
            tag = "REGIONAL"
        ),
        LanguageCardItem(
            code = "ml",
            iconGlyph = "മ",
            title = "മലയാളം (Malayalam)",
            nativeGreeting = "സ്വാഗതം! ബെംഗളൂരുവിന്റെ സ്മാർട്ട് സിവിക് കമാൻഡ് സെന്റർ.",
            tag = "REGIONAL"
        )
    )

    val currentItem = languages.firstOrNull { it.code == selectedCode } ?: languages[0]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UrbanSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp)
                .padding(top = 28.dp, bottom = 96.dp)
        ) {
            // Header: Logo + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.urbansetu_logo),
                        contentDescription = "UrbanSetu",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "UrbanSetu",
                            style = UrbanHeadlineSerif.copy(fontSize = 20.sp, color = UrbanNavy)
                        )
                        Text(
                            text = "CITIZEN PORTAL",
                            style = UrbanMicroUppercase.copy(fontSize = 9.sp, color = UrbanTeal, fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(UrbanTealLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = "Language",
                        tint = UrbanTealDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Heading
            Text(
                text = "Choose your language",
                style = UrbanDisplaySerif.copy(fontSize = 28.sp, color = UrbanNavy)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ / अपनी भाषा चुनें",
                style = UrbanBody.copy(fontSize = 13.5.sp, color = UrbanTextSecondary)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Dynamic Greeting Preview Banner (Clean Light Theme)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = UrbanCard,
                border = BorderStroke(1.dp, UrbanBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(UrbanTeal)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${currentItem.title.uppercase()} PREVIEW",
                            style = UrbanMicroUppercase.copy(fontSize = 9.5.sp, color = UrbanTealDark, fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    AnimatedContent(
                        targetState = currentItem.nativeGreeting,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "GreetingPreview"
                    ) { greeting ->
                        Text(
                            text = greeting,
                            style = UrbanTitleSans.copy(
                                fontSize = 15.sp,
                                color = UrbanNavy,
                                lineHeight = 22.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 6 Language Selection Cards
            languages.forEach { item ->
                val isSelected = selectedCode == item.code

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            selectedCode = item.code
                            AppLanguageManager.currentLanguage = item.code
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) UrbanTealLight.copy(alpha = 0.6f) else UrbanCard,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) UrbanNavy else UrbanBorder
                    ),
                    shadowElevation = if (isSelected) 4.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Leading Glyph Box
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) UrbanNavy else UrbanSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.iconGlyph,
                                style = UrbanHeadlineSerif.copy(
                                    fontSize = 17.sp,
                                    color = if (isSelected) UrbanCard else UrbanNavy
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Title & Badge
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = UrbanCardTitle.copy(
                                    fontSize = 15.5.sp,
                                    color = if (isSelected) UrbanNavy else UrbanTextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isSelected) "SELECTED" else item.tag,
                                style = UrbanMicroUppercase.copy(
                                    fontSize = 9.sp,
                                    color = if (isSelected) UrbanTealDark else UrbanTextMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }

                        // Trailing Checkmark / Radio
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(UrbanNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = UrbanCard,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, UrbanBorder, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Continue Floating Dock
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = UrbanSurface.copy(alpha = 0.96f),
            shadowElevation = 10.dp
        ) {
            Box(modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .clickable {
                            AppLanguageManager.currentLanguage = selectedCode
                            onContinue(selectedCode)
                        },
                    shape = RoundedCornerShape(26.dp),
                    color = UrbanNavy,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppLanguageManager.strings.continueBtn,
                            style = UrbanBodyBold.copy(fontSize = 15.5.sp, color = UrbanCard)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = UrbanCard,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
