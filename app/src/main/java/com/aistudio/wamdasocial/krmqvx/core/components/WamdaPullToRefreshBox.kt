package com.aistudio.wamdasocial.krmqvx.core.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PullToRefreshBox
import androidx.compose.material3.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

private val WamdaIndigo = androidx.compose.ui.graphics.Color(0xFF4F46E5)
private val WamdaAmber = androidx.compose.ui.graphics.Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WamdaPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val state = rememberPullToRefreshState()
    val fraction = state.distanceFraction.coerceIn(0f, 1f)
    val iconColor = lerp(WamdaIndigo, WamdaAmber, fraction)
    val dragScale = 0.82f + fraction * 0.28f
    val dragRotation = -12f + fraction * 24f
    val transition = rememberInfiniteTransition(label = "wamdaRefreshPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wamdaRefreshScale"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wamdaRefreshGlow"
    )
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = state,
        modifier = modifier,
        indicator = {
            val scale = if (isRefreshing) pulse else dragScale
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 8.dp)
                    .size(48.dp)
                    .scale(scale)
                    .shadow(
                        elevation = if (isRefreshing) 12.dp else (fraction * 8f).dp,
                        shape = CircleShape,
                        ambientColor = WamdaAmber.copy(alpha = if (isRefreshing) glowAlpha else fraction * 0.35f),
                        spotColor = WamdaIndigo.copy(alpha = if (isRefreshing) glowAlpha else fraction * 0.35f)
                    )
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(WamdaIndigo, WamdaAmber)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = if (isRefreshing) WamdaAmber else iconColor,
                    modifier = Modifier
                        .size(25.dp)
                        .scale(if (isRefreshing) pulse else dragScale)
                )
            }
        },
        content = content
    )
}
