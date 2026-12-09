package com.example.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun StudyFlowSplashScreen(
    onFinished: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    var revealed by remember { mutableStateOf(reducedMotion) }

    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.78f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_logo_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(520, easing = FastOutSlowInEasing),
        label = "splash_alpha"
    )
    val infiniteGlow = rememberInfiniteTransition(label = "splash_glow")
    val glowPulse by infiniteGlow.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(Unit) {
        revealed = true
        delay(if (reducedMotion) 320L else 980L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PrismViolet.copy(alpha = glowPulse * 0.45f),
                        CyberMint.copy(alpha = glowPulse * 0.14f),
                        ObsidianCanvas
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(contentAlpha)
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .scale(logoScale)
                    .clip(RoundedCornerShape(30.dp))
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(listOf(PrismVioletBright, CyberMint, PrismViolet)),
                        shape = RoundedCornerShape(30.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = R.drawable.studyflow_app_icon_1796804239078,
                    contentDescription = "StudyFlow Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "STUDYFLOW",
                style = MaterialTheme.typography.displayLarge.copy(
                    letterSpacing = 5.sp
                ),
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = PrismVioletBright
            )
            Spacer(Modifier.height(18.dp))
            OfflineStatusPill(label = "100% OFFLINE STUDIO")
        }
    }
}
