package com.aistudio.wamdasocial.krmqvx.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aistudio.wamdasocial.krmqvx.core.theme.CoolBorder
import com.aistudio.wamdasocial.krmqvx.core.theme.PureWhite

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    borderColor: Color = CoolBorder,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        color = PureWhite,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
        content = content
    )
}
