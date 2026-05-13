package com.kumbarakala.ui.screen.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumbarakala.ui.components.GradientButton
import com.kumbarakala.ui.theme.ClayOrange
import com.kumbarakala.ui.theme.CreamWhite
import com.kumbarakala.ui.theme.DarkCharcoal
import com.kumbarakala.ui.theme.EarthBrown
import com.kumbarakala.ui.theme.SandBeige
import com.kumbarakala.ui.theme.SoftTerracotta
import com.kumbarakala.ui.theme.Terracotta
import com.kumbarakala.ui.theme.WarmAmber
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val description: String,
    val drawIllustration: DrawScope.() -> Unit
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            title = "Every Pot Has A Story",
            description = "Transform traditional pottery into digital visual stories that connect artisans with the world.",
            drawIllustration = { drawPotsIllustration() }
        ),
        OnboardingPage(
            title = "Health Meets Heritage",
            description = "Educate buyers about natural cooling, non-toxic cooking, and eco-friendly living through clay.",
            drawIllustration = { drawHealthIllustration() }
        ),
        OnboardingPage(
            title = "Share Tradition Digitally",
            description = "Generate premium story cards and share them directly on WhatsApp for visual marketing.",
            drawIllustration = { drawShareIllustration() }
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CreamWhite, SandBeige)
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, end = 24.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (pagerState.currentPage < pages.size - 1) {
                    TextButton(onClick = onGetStarted) {
                        Text(
                            "Skip",
                            color = Terracotta,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(pages[page])
            }

            // Bottom section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 32.dp else 10.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "indicator"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(10.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Terracotta else WarmAmber.copy(alpha = 0.4f)
                                )
                        )
                    }
                }

                // Button
                if (pagerState.currentPage == pages.size - 1) {
                    GradientButton(
                        text = "Get Started",
                        onClick = onGetStarted,
                        animated = true
                    )
                } else {
                    GradientButton(
                        text = "Next",
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Illustration
        Canvas(
            modifier = Modifier
                .size(260.dp)
                .padding(16.dp)
        ) {
            page.drawIllustration(this)
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = page.title,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = EarthBrown,
            textAlign = TextAlign.Center,
            lineHeight = 36.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = page.description,
            fontSize = 16.sp,
            color = DarkCharcoal.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

// ─── Canvas Illustrations ─────────────────────────────────────────────────────

private fun DrawScope.drawPotsIllustration() {
    val w = size.width
    val h = size.height
    val cx = w / 2

    // Background circle
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SandBeige.copy(alpha = 0.5f), Color.Transparent),
            center = Offset(cx, h * 0.5f),
            radius = w * 0.45f
        ),
        center = Offset(cx, h * 0.5f),
        radius = w * 0.45f
    )

    // Main large pot
    drawPot(cx, h * 0.45f, w * 0.3f, h * 0.4f, Terracotta, SoftTerracotta)

    // Small pot left
    drawPot(cx - w * 0.28f, h * 0.55f, w * 0.15f, h * 0.22f, ClayOrange, WarmAmber)

    // Small pot right
    drawPot(cx + w * 0.3f, h * 0.58f, w * 0.13f, h * 0.2f, EarthBrown, Terracotta)

    // Decorative stars
    for (i in 0..5) {
        val x = w * (0.1f + i * 0.15f)
        val y = h * (0.1f + (i % 3) * 0.05f)
        drawCircle(color = WarmAmber.copy(alpha = 0.6f), radius = 3f, center = Offset(x, y))
    }
}

private fun DrawScope.drawPot(cx: Float, cy: Float, potWidth: Float, potHeight: Float, mainColor: Color, highlightColor: Color) {
    val path = Path().apply {
        moveTo(cx - potWidth * 0.4f, cy - potHeight * 0.3f)
        cubicTo(
            cx - potWidth * 0.8f, cy,
            cx - potWidth * 0.7f, cy + potHeight * 0.5f,
            cx - potWidth * 0.4f, cy + potHeight * 0.5f
        )
        lineTo(cx + potWidth * 0.4f, cy + potHeight * 0.5f)
        cubicTo(
            cx + potWidth * 0.7f, cy + potHeight * 0.5f,
            cx + potWidth * 0.8f, cy,
            cx + potWidth * 0.4f, cy - potHeight * 0.3f
        )
        close()
    }
    drawPath(path, brush = Brush.verticalGradient(
        colors = listOf(highlightColor, mainColor),
        startY = cy - potHeight * 0.3f,
        endY = cy + potHeight * 0.5f
    ), style = Fill)

    // Rim
    drawRoundRect(
        color = mainColor,
        topLeft = Offset(cx - potWidth * 0.45f, cy - potHeight * 0.35f),
        size = Size(potWidth * 0.9f, potHeight * 0.1f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawHealthIllustration() {
    val w = size.width
    val h = size.height
    val cx = w / 2

    // Background circle
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SandBeige.copy(alpha = 0.4f), Color.Transparent),
            center = Offset(cx, h * 0.5f),
            radius = w * 0.45f
        ),
        center = Offset(cx, h * 0.5f),
        radius = w * 0.45f
    )

    // Clay bowl
    val bowlPath = Path().apply {
        moveTo(cx - w * 0.3f, h * 0.4f)
        cubicTo(
            cx - w * 0.35f, h * 0.65f,
            cx + w * 0.35f, h * 0.65f,
            cx + w * 0.3f, h * 0.4f
        )
        lineTo(cx + w * 0.32f, h * 0.38f)
        cubicTo(
            cx + w * 0.32f, h * 0.36f,
            cx - w * 0.32f, h * 0.36f,
            cx - w * 0.32f, h * 0.38f
        )
        close()
    }
    drawPath(bowlPath, brush = Brush.verticalGradient(
        colors = listOf(Terracotta, EarthBrown)
    ), style = Fill)

    // Health icons as circles with plus signs
    val iconPositions = listOf(
        Offset(cx - w * 0.25f, h * 0.2f),
        Offset(cx + w * 0.25f, h * 0.2f),
        Offset(cx, h * 0.15f),
        Offset(cx - w * 0.15f, h * 0.75f),
        Offset(cx + w * 0.15f, h * 0.75f)
    )
    val iconColors = listOf(
        Color(0xFF4A7C59), Color(0xFF3D7A7A), SoftTerracotta,
        ClayOrange, Color(0xFF4A7C59)
    )
    iconPositions.forEachIndexed { index, pos ->
        drawCircle(color = iconColors[index].copy(alpha = 0.2f), radius = 24f, center = pos)
        drawCircle(color = iconColors[index], radius = 16f, center = pos)
        // Plus icon
        drawLine(iconColors[index].copy(alpha = 0.8f),
            start = Offset(pos.x - 6f, pos.y), end = Offset(pos.x + 6f, pos.y), strokeWidth = 3f)
        drawLine(iconColors[index].copy(alpha = 0.8f),
            start = Offset(pos.x, pos.y - 6f), end = Offset(pos.x, pos.y + 6f), strokeWidth = 3f)
    }

    // Leaf decoration
    val leafPath = Path().apply {
        moveTo(cx, h * 0.28f)
        cubicTo(cx + 20f, h * 0.2f, cx + 35f, h * 0.25f, cx + 15f, h * 0.32f)
        cubicTo(cx + 5f, h * 0.35f, cx - 5f, h * 0.32f, cx, h * 0.28f)
    }
    drawPath(leafPath, color = Color(0xFF4A7C59).copy(alpha = 0.7f), style = Fill)
}

private fun DrawScope.drawShareIllustration() {
    val w = size.width
    val h = size.height
    val cx = w / 2

    // Background circle
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SandBeige.copy(alpha = 0.4f), Color.Transparent)
        ),
        center = Offset(cx, h * 0.5f),
        radius = w * 0.45f
    )

    // Phone outline
    val phoneLeft = cx - w * 0.15f
    val phoneTop = h * 0.15f
    val phoneWidth = w * 0.3f
    val phoneHeight = h * 0.6f

    drawRoundRect(
        color = EarthBrown,
        topLeft = Offset(phoneLeft, phoneTop),
        size = Size(phoneWidth, phoneHeight),
        cornerRadius = CornerRadius(20f, 20f)
    )
    drawRoundRect(
        color = CreamWhite,
        topLeft = Offset(phoneLeft + 6f, phoneTop + 30f),
        size = Size(phoneWidth - 12f, phoneHeight - 60f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Card inside phone
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Terracotta, ClayOrange),
            startY = phoneTop + 50f,
            endY = phoneTop + phoneHeight * 0.5f
        ),
        topLeft = Offset(phoneLeft + 14f, phoneTop + 40f),
        size = Size(phoneWidth - 28f, phoneHeight * 0.35f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Share arrows going outward
    val arrowStarts = listOf(
        Offset(cx + w * 0.18f, h * 0.35f),
        Offset(cx + w * 0.2f, h * 0.5f),
        Offset(cx - w * 0.18f, h * 0.4f)
    )
    val arrowEnds = listOf(
        Offset(cx + w * 0.38f, h * 0.2f),
        Offset(cx + w * 0.4f, h * 0.5f),
        Offset(cx - w * 0.38f, h * 0.25f)
    )

    arrowStarts.forEachIndexed { i, start ->
        drawLine(
            color = Terracotta.copy(alpha = 0.6f),
            start = start,
            end = arrowEnds[i],
            strokeWidth = 3f
        )
        // Arrow head
        drawCircle(
            color = Terracotta.copy(alpha = 0.8f),
            radius = 8f,
            center = arrowEnds[i]
        )
    }

    // WhatsApp icon circle
    drawCircle(
        color = Color(0xFF25D366),
        radius = 22f,
        center = Offset(cx + w * 0.35f, h * 0.75f)
    )
    drawCircle(
        color = Color.White,
        radius = 10f,
        center = Offset(cx + w * 0.35f, h * 0.75f)
    )
}
