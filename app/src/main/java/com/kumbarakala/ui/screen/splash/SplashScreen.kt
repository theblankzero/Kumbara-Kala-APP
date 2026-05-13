package com.kumbarakala.ui.screen.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumbarakala.ui.theme.ClayOrange
import com.kumbarakala.ui.theme.EarthBrown
import com.kumbarakala.ui.theme.SandBeige
import com.kumbarakala.ui.theme.SoftTerracotta
import com.kumbarakala.ui.theme.Terracotta
import com.kumbarakala.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onNavigateNext: () -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.8f) }
    val subtitleAlpha = remember { Animatable(0f) }

    // Floating particles animation
    val infiniteTransition = rememberInfiniteTransition(label = "splashParticles")
    val particleOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleRotation"
    )
    val gradientShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientShift"
    )

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
        scaleAnim.animateTo(1f, animationSpec = tween(1000, easing = FastOutSlowInEasing))
        subtitleAlpha.animateTo(1f, animationSpec = tween(800, delayMillis = 200))
        delay(1500)
        onNavigateNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EarthBrown,
                        Terracotta.copy(alpha = 0.9f + gradientShift * 0.1f),
                        ClayOrange
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Floating particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val particleCount = 20
            for (i in 0 until particleCount) {
                val angle = (particleOffset + i * (360f / particleCount)) * (PI / 180f)
                val radius = 150f + i * 25f
                val x = centerX + (radius * cos(angle)).toFloat()
                val y = centerY + (radius * sin(angle)).toFloat()
                val particleSize = (3f + (i % 5) * 1.5f)
                val alpha = 0.15f + (i % 3) * 0.1f
                drawCircle(
                    color = SandBeige.copy(alpha = alpha),
                    radius = particleSize,
                    center = Offset(x, y)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alphaAnim.value)
                .scale(scaleAnim.value)
        ) {
            // Clay pot illustration drawn with Canvas
            Canvas(
                modifier = Modifier.size(160.dp)
            ) {
                drawClayPotIllustration(this)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App name
            Text(
                text = "Kumbara-Kala",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                color = SandBeige,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle
            Text(
                text = "Reviving Tradition Through Stories",
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = WarmAmber.copy(alpha = subtitleAlpha.value),
                letterSpacing = 1.sp
            )
        }
    }
}

private fun drawClayPotIllustration(drawScope: DrawScope) {
    with(drawScope) {
        val w = size.width
        val h = size.height
        val centerX = w / 2

        // Main pot body
        val potPath = Path().apply {
            moveTo(centerX - w * 0.15f, h * 0.3f)
            // Left side curve
            cubicTo(
                centerX - w * 0.35f, h * 0.45f,
                centerX - w * 0.38f, h * 0.7f,
                centerX - w * 0.25f, h * 0.85f
            )
            // Bottom curve
            cubicTo(
                centerX - w * 0.15f, h * 0.92f,
                centerX + w * 0.15f, h * 0.92f,
                centerX + w * 0.25f, h * 0.85f
            )
            // Right side curve
            cubicTo(
                centerX + w * 0.38f, h * 0.7f,
                centerX + w * 0.35f, h * 0.45f,
                centerX + w * 0.15f, h * 0.3f
            )
            close()
        }

        // Pot body fill
        drawPath(
            path = potPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    SoftTerracotta,
                    Terracotta.copy(alpha = 0.9f),
                    EarthBrown.copy(alpha = 0.8f)
                )
            ),
            style = Fill
        )

        // Pot rim
        val rimPath = Path().apply {
            moveTo(centerX - w * 0.18f, h * 0.28f)
            cubicTo(
                centerX - w * 0.18f, h * 0.22f,
                centerX + w * 0.18f, h * 0.22f,
                centerX + w * 0.18f, h * 0.28f
            )
            cubicTo(
                centerX + w * 0.15f, h * 0.32f,
                centerX - w * 0.15f, h * 0.32f,
                centerX - w * 0.18f, h * 0.28f
            )
            close()
        }
        drawPath(
            path = rimPath,
            brush = Brush.verticalGradient(
                colors = listOf(ClayOrange, Terracotta)
            ),
            style = Fill
        )

        // Decorative bands
        val bandY1 = h * 0.5f
        drawLine(
            color = WarmAmber.copy(alpha = 0.6f),
            start = Offset(centerX - w * 0.32f, bandY1),
            end = Offset(centerX + w * 0.32f, bandY1),
            strokeWidth = 3f
        )
        val bandY2 = h * 0.55f
        drawLine(
            color = WarmAmber.copy(alpha = 0.4f),
            start = Offset(centerX - w * 0.34f, bandY2),
            end = Offset(centerX + w * 0.34f, bandY2),
            strokeWidth = 2f
        )

        // Decorative pattern - small diamond shapes
        val patternY = h * 0.65f
        for (i in -3..3) {
            val px = centerX + i * w * 0.08f
            val diamondSize = 6f
            val diamond = Path().apply {
                moveTo(px, patternY - diamondSize)
                lineTo(px + diamondSize, patternY)
                lineTo(px, patternY + diamondSize)
                lineTo(px - diamondSize, patternY)
                close()
            }
            drawPath(
                path = diamond,
                color = WarmAmber.copy(alpha = 0.5f),
                style = Fill
            )
        }

        // Highlight reflection
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = Offset(centerX - w * 0.1f, h * 0.45f),
                radius = w * 0.12f
            ),
            center = Offset(centerX - w * 0.1f, h * 0.45f),
            radius = w * 0.12f
        )
    }
}
