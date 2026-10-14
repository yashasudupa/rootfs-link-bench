package com.urbansetu.app.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbansetu.app.R
import com.urbansetu.app.ui.components.UrbanPrimaryPillButton
import com.urbansetu.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ============================================================
// SCREEN 1: PRISTINE WHITE / LIGHT THEME ENTRY SPLASH
// Clean, luminous, and elegant light theme matching user request
// ============================================================
@Composable
fun SplashScreen(onFinish: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.80f) }
    val contentAlpha = remember { Animatable(0f) }
    val contentOffsetY = remember { Animatable(25f) }
    val chipsAlpha = remember { Animatable(0f) }
    val buttonAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Step 1: Logo Fade & Spring Zoom
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        delay(350)

        // Step 2: Content Reveal
        launch {
            contentAlpha.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
        launch {
            contentOffsetY.animateTo(0f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }

        delay(300)

        // Step 3: Feature Badges Reveal
        launch {
            chipsAlpha.animateTo(1f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        }

        delay(200)

        // Step 4: Button Reveal
        launch {
            buttonAlpha.animateTo(1f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UrbanSurface)
            .clickable(onClick = onFinish)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        // Subtle decorative background soft light glow
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-60).dp)
                .size(300.dp)
                .alpha(0.35f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            UrbanTealLight,
                            Color(0xFFE0E7FF),
                            Color.Transparent
                        )
                    )
                )
        )

        // Main Brand Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Official UrbanSetu Emblem in Elevated Card
            Surface(
                modifier = Modifier
                    .size(150.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .shadow(12.dp, RoundedCornerShape(32.dp), spotColor = UrbanNavy.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(32.dp),
                color = UrbanCard,
                border = BorderStroke(1.5.dp, UrbanBorder)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.urbansetu_logo),
                        contentDescription = "UrbanSetu",
                        modifier = Modifier
                            .size(126.dp)
                            .clip(RoundedCornerShape(26.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Brand Title
            Text(
                text = "UrbanSetu",
                style = UrbanDisplaySerif.copy(
                    fontSize = 38.sp,
                    color = UrbanNavy,
                    letterSpacing = 0.5.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(contentAlpha.value)
                    .offset(y = contentOffsetY.value.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Sub-headline Badge
            Surface(
                modifier = Modifier
                    .alpha(contentAlpha.value)
                    .offset(y = contentOffsetY.value.dp),
                shape = RoundedCornerShape(20.dp),
                color = UrbanTealLight,
                border = BorderStroke(1.dp, UrbanTeal.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "CITIZEN COMMAND CENTRE · BENGALURU",
                    style = UrbanMicroUppercase.copy(
                        fontSize = 9.5.sp,
                        color = UrbanTealDark,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tagline
            Text(
                text = "Governance Redefined.\nEmpowering every citizen to shape a smarter city.",
                style = UrbanBody.copy(
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = UrbanTextSecondary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(contentAlpha.value)
                    .offset(y = contentOffsetY.value.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Feature Badges Row
            Row(
                modifier = Modifier
                    .alpha(chipsAlpha.value)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Pair(Icons.Default.Verified, "BBMP 3.0"),
                    Pair(Icons.Default.AutoAwesome, "UrbanSetu AI"),
                    Pair(Icons.Default.ViewInAr, "3D Twin")
                ).forEach { (icon, label) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = UrbanCard,
                        border = BorderStroke(1.dp, UrbanBorder),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = UrbanTeal, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(label, style = UrbanMicroUppercase.copy(fontSize = 9.5.sp, color = UrbanNavy, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Primary Dark Navy Pill Button: "Get Started ->"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(buttonAlpha.value)
                    .padding(horizontal = 16.dp)
            ) {
                UrbanPrimaryPillButton(
                    text = "Get Started",
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth(),
                    showArrow = true
                )
            }
        }

        // Bottom Footer
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CITIZEN GRID OPERATIONAL · WARD 112",
                    style = UrbanMicroUppercase.copy(
                        fontSize = 9.sp,
                        letterSpacing = 1.5.sp,
                        color = UrbanTextMuted
                    )
                )
            }
        }
    }
}
