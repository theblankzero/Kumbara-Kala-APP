package com.kumbarakala.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kumbarakala.ui.theme.SandBeige
import com.kumbarakala.ui.theme.WarmAmber

@Composable
fun ShimmerEffect(
    modifier: Modifier = Modifier,
    widthFraction: Float = 1f,
    height: Dp = 16.dp,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp)
) {
    val shimmerColors = listOf(
        SandBeige.copy(alpha = 0.6f),
        WarmAmber.copy(alpha = 0.3f),
        SandBeige.copy(alpha = 0.6f)
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 500f, translateAnim - 500f),
        end = Offset(translateAnim, translateAnim)
    )

    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun SkeletonCardLoader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SandBeige.copy(alpha = 0.3f))
            .padding(16.dp)
    ) {
        ShimmerEffect(height = 160.dp, shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(12.dp))
        ShimmerEffect(widthFraction = 0.7f, height = 20.dp)
        Spacer(modifier = Modifier.height(8.dp))
        ShimmerEffect(widthFraction = 0.5f, height = 14.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Row {
            ShimmerEffect(
                modifier = Modifier.size(32.dp),
                height = 32.dp,
                shape = RoundedCornerShape(50)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                ShimmerEffect(widthFraction = 0.4f, height = 12.dp)
                Spacer(modifier = Modifier.height(4.dp))
                ShimmerEffect(widthFraction = 0.3f, height = 10.dp)
            }
        }
    }
}
