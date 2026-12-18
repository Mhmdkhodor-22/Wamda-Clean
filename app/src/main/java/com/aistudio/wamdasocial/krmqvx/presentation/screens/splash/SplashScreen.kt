package com.aistudio.wamdasocial.krmqvx.presentation.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import com.aistudio.wamdasocial.krmqvx.core.theme.ElectricViolet
import com.aistudio.wamdasocial.krmqvx.core.theme.Obsidian
import com.aistudio.wamdasocial.krmqvx.core.theme.OffWhite
import com.aistudio.wamdasocial.krmqvx.presentation.screens.auth.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    onNavigate: (loggedIn: Boolean) -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    LaunchedEffect(authState.isAuthChecked) {
        if (authState.isAuthChecked) {
            try {
                delay(com.aistudio.wamdasocial.krmqvx.core.utils.Constants.SPLASH_DELAY_MS)
                onNavigate(authState.currentUser != null)
            } catch (_: Exception) {
                onNavigate(false)
            }
        }
    }
    val pulse = rememberInfiniteTransition(label = "wamdaPulse")
    val glowScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )
    val titleAlpha by pulse.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "titleAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        ElectricViolet.copy(alpha = 0.16f),
                        ElectricViolet.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier.size(136.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(glowScale)
                        .blur(18.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    AmberGold.copy(alpha = 0.58f),
                                    AmberGold.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .scale(glowScale)
                        .background(
                            Brush.linearGradient(
                                listOf(AmberGold, AmberGold, ElectricViolet)
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "W",
                        color = Obsidian,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "ومضة | WAMDA",
                modifier = Modifier.alpha(titleAlpha),
                color = OffWhite,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "لحظة تستحق أن تُرى",
                modifier = Modifier.padding(top = 10.dp),
                color = AmberGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
