package com.aistudio.wamdasocial.krmqvx.core.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.min

private val WamdaIndigo = Color(0xFF4F46E5)
private val WamdaAmber = Color(0xFFF59E0B)

@Composable
fun WamdaPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val scope = rememberCoroutineScope()
    val thresholdPx = with(density) { 88.dp.toPx() }
    var pullDistance by remember { mutableFloatStateOf(0f) }
    val fraction = (pullDistance / thresholdPx).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = if (isRefreshing) 1f else fraction,
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "wamdaPullFraction"
    )

    val nestedScrollConnection = remember(isRefreshing, thresholdPx) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset,
                available: androidx.compose.ui.geometry.Offset,
                source: NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                if (!isRefreshing && available.y > 0f) {
                    val previous = pullDistance
                    pullDistance = min(thresholdPx * 1.5f, previous + available.y * 0.55f)
                    return androidx.compose.ui.geometry.Offset(0f, pullDistance - previous)
                }
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override fun onPreScroll(
                available: androidx.compose.ui.geometry.Offset,
                source: NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                if (available.y < 0f && pullDistance > 0f) {
                    val previous = pullDistance
                    pullDistance = (previous + available.y).coerceAtLeast(0f)
                    return androidx.compose.ui.geometry.Offset(0f, pullDistance - previous)
                }
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!isRefreshing && pullDistance >= thresholdPx) {
                    pullDistance = 0f
                    onRefresh()
                } else if (pullDistance > 0f) {
                    pullDistance = 0f
                }
                return Velocity.Zero
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "wamdaRefreshPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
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
    val iconScale by animateFloatAsState(
        targetValue = if (isRefreshing) pulse else 0.82f + animatedFraction * 0.28f,
        animationSpec = tween(120),
        label = "wamdaBoltScale"
    )
    val iconRotation by animateFloatAsState(
        targetValue = if (isRefreshing) 0f else -12f + animatedFraction * 24f,
        animationSpec = tween(120),
        label = "wamdaBoltRotation"
    )
    val indicatorOffset = with(density) {
        if (isRefreshing) 10.dp else (8.dp + (animatedFraction * 68f).dp)
    }

    Box(
        modifier = modifier.nestedScroll(nestedScrollConnection),
        content = {
            content()
        if (isRefreshing || pullDistance > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = indicatorOffset)
                    .size(48.dp)
                    .scale(if (isRefreshing) pulse else iconScale)
                    .shadow(
                        elevation = if (isRefreshing) 12.dp else (animatedFraction * 8f).dp,
                        shape = CircleShape,
                        ambientColor = WamdaAmber.copy(alpha = if (isRefreshing) glowAlpha else animatedFraction * 0.35f),
                        spotColor = WamdaIndigo.copy(alpha = if (isRefreshing) glowAlpha else animatedFraction * 0.35f)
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
                    tint = lerp(WamdaIndigo, WamdaAmber, if (isRefreshing) 1f else animatedFraction),
                    modifier = Modifier
                        .size(25.dp)
                        .scale(iconScale)
                        .rotate(iconRotation)
                )
            }
        }
        }
    )
}
