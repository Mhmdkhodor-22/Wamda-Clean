package com.aistudio.wamdasocial.krmqvx.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.aistudio.wamdasocial.krmqvx.core.theme.AmberGold
import androidx.compose.ui.graphics.Color
import com.aistudio.wamdasocial.krmqvx.core.theme.Obsidian

@Composable
fun WamdaGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val scale by animateFloatAsState(if (enabled) 1f else 0.98f, label = "buttonScale")
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (enabled) Brush.horizontalGradient(
                    listOf(
                        Color(0xFFFFB800),
                        Color(0xFFFF8F00),
                        Color(0xFF7C4DFF)
                    )
                ) else Brush.horizontalGradient(
                    listOf(
                        Color(0xFFFFB800).copy(alpha = 0.45f),
                        Color(0xFFFF8F00).copy(alpha = 0.45f),
                        Color(0xFF7C4DFF).copy(alpha = 0.45f)
                    )
                )
            ),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Obsidian,
            disabledContainerColor = AmberGold.copy(alpha = 0.45f)
        )
    ) {
        Text(text = text)
    }
}
