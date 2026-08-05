package com.qdpay.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animated QR Scan Icon with a glowing moving laser line and pulse scale.
 */
@Composable
fun AnimatedQrScanIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    laserColor: Color = Color(0xFF2FE0C4),
    size: Dp = 26.dp
) {
    val transition = rememberInfiniteTransition(label = "QrIconAnim")
    
    // Scale pulse
    val scalePulse by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scalePulse"
    )

    // Vertical Laser Sweep
    val laserYRatio by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserYRatio"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scalePulse),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.QrCodeScanner,
            contentDescription = "Quét QR",
            tint = tint,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Moving Laser Sweep Line
        Canvas(modifier = Modifier.fillMaxSize()) {
            val yPos = size.toPx() * laserYRatio
            val strokeWidth = 2.dp.toPx()

            // Glowing line
            drawLine(
                color = laserColor,
                start = Offset(x = size.toPx() * 0.2f, y = yPos),
                end = Offset(x = size.toPx() * 0.8f, y = yPos),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Full Scanner Box with animated Laser beam, pulsing corners and radar sweep.
 */
@Composable
fun AnimatedScannerBox(
    modifier: Modifier = Modifier,
    boxSize: Dp = 270.dp,
    accentColor: Color = Color(0xFF0288D1),
    laserColor: Color = Color(0xFF2FE0C4),
    content: @Composable (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "ScannerBoxAnim")

    // Laser Beam Y offset (0f to 1f)
    val scanProgress by transition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanProgress"
    )

    // Radar pulse alpha
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .size(boxSize)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Radar Glow Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = pulseAlpha * 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Custom Child Content inside scan box (e.g. Logo)
        content?.invoke()

        // Canvas for 4 Animated Corner Brackets + Moving Laser Beam
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val bracketLength = 36.dp.toPx()
            val bracketStroke = 4.dp.toPx()
            val cornerRadius = 16.dp.toPx()

            // 1. Top-Left Corner
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, bracketLength)
                    lineTo(0f, cornerRadius)
                    quadraticTo(0f, 0f, cornerRadius, 0f)
                    lineTo(bracketLength, 0f)
                },
                color = accentColor,
                style = Stroke(width = bracketStroke, cap = StrokeCap.Round)
            )

            // 2. Top-Right Corner
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(width - bracketLength, 0f)
                    lineTo(width - cornerRadius, 0f)
                    quadraticTo(width, 0f, width, cornerRadius)
                    lineTo(width, bracketLength)
                },
                color = accentColor,
                style = Stroke(width = bracketStroke, cap = StrokeCap.Round)
            )

            // 3. Bottom-Right Corner
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(width, height - bracketLength)
                    lineTo(width, height - cornerRadius)
                    quadraticTo(width, height, width - cornerRadius, height)
                    lineTo(width - bracketLength, height)
                },
                color = accentColor,
                style = Stroke(width = bracketStroke, cap = StrokeCap.Round)
            )

            // 4. Bottom-Left Corner
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(bracketLength, height)
                    lineTo(cornerRadius, height)
                    quadraticTo(0f, height, 0f, height - cornerRadius)
                    lineTo(0f, height - bracketLength)
                },
                color = accentColor,
                style = Stroke(width = bracketStroke, cap = StrokeCap.Round)
            )

            // 5. Moving Laser Line & Gradient Beam Tail
            val laserY = height * scanProgress
            val laserHeight = 24.dp.toPx()

            // Laser Trail Glow Gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        laserColor.copy(alpha = 0f),
                        laserColor.copy(alpha = 0.35f)
                    ),
                    startY = laserY - laserHeight,
                    endY = laserY
                ),
                topLeft = Offset(x = 12.dp.toPx(), y = laserY - laserHeight),
                size = Size(width = width - 24.dp.toPx(), height = laserHeight)
            )

            // Solid Laser Line
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        laserColor.copy(alpha = 0.2f),
                        laserColor,
                        Color.White,
                        laserColor,
                        laserColor.copy(alpha = 0.2f)
                    )
                ),
                start = Offset(x = 12.dp.toPx(), y = laserY),
                end = Offset(x = width - 12.dp.toPx(), y = laserY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Pulsing Ring effect behind central buttons (e.g. Bottom Nav QR Button).
 */
@Composable
fun AnimatedPulseRing(
    modifier: Modifier = Modifier,
    pulseColor: Color = Color(0xFF0288D1),
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "PulseRingAnim")

    val ringScale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringScale"
    )

    val ringAlpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAlpha"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Expanding pulse aura ring
        Box(
            modifier = Modifier
                .size(50.dp)
                .scale(ringScale)
                .clip(CircleShape)
                .background(pulseColor.copy(alpha = ringAlpha))
        )

        content()
    }
}

/**
 * Glowing pulsing live badge dot for ONLINE status or notifications.
 */
@Composable
fun AnimatedLiveBadge(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF10B981),
    size: Dp = 10.dp
) {
    val transition = rememberInfiniteTransition(label = "LiveBadgeAnim")

    val pulseScale by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val pulseAlpha by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer pulsing ring
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(color.copy(alpha = pulseAlpha))
        )

        // Inner solid dot
        Box(
            modifier = Modifier
                .size(size * 0.75f)
                .clip(CircleShape)
                .background(color)
        )
    }
}
