package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmbientGlowBottomRight
import com.example.ui.theme.AmbientGlowCenter
import com.example.ui.theme.AmbientGlowTopLeft
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceSubtle
import com.example.ui.theme.IndigoGlow
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Immersive Frosted Glass background with ambient diffuse glow orbs
 * matching the Slate-950 canvas with blue & indigo ethereal backlighting.
 */
@Composable
fun FrostedGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glow")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateDark950)
    ) {
        // Draw the ambient diffuse light orbs on the dark slate foundation
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-Left Blue Ambient Diffuse Orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AmbientGlowTopLeft.copy(alpha = 0.28f * pulseGlow),
                        AmbientGlowTopLeft.copy(alpha = 0.12f * pulseGlow),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.1f, height * 0.1f),
                    radius = width * 0.85f
                ),
                center = Offset(width * 0.1f, height * 0.1f),
                radius = width * 0.85f
            )

            // Bottom-Right Indigo Ambient Diffuse Orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AmbientGlowBottomRight.copy(alpha = 0.25f * pulseGlow),
                        AmbientGlowBottomRight.copy(alpha = 0.10f * pulseGlow),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.9f, height * 0.85f),
                    radius = width * 0.95f
                ),
                center = Offset(width * 0.9f, height * 0.85f),
                radius = width * 0.95f
            )

            // Center Ambient Cyan Sheen
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AmbientGlowCenter.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, height * 0.45f),
                    radius = width * 0.6f
                ),
                center = Offset(width * 0.5f, height * 0.45f),
                radius = width * 0.6f
            )
        }

        content()
    }
}

/**
 * Premium Frosted Glass Card with translucent blur sheen, subtle specular border,
 * and high-contrast typography.
 */
@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color = GlassBorder,
    backgroundColor: Color = GlassSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.18f),
                        borderColor,
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        color = backgroundColor,
        shape = RoundedCornerShape(cornerRadius),
        content = {
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    )
}

/**
 * Frosted inner metric chip container (black/20 with subtle border)
 */
@Composable
fun FrostedMetricChip(
    label: String,
    value: String,
    unit: String = "",
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary,
    accentBorder: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = if (accentBorder) ElectricBlue.copy(alpha = 0.4f) else GlassBorderSubtle,
                shape = RoundedCornerShape(18.dp)
            ),
        color = GlassSurfaceDark,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label.uppercase(),
                color = TextSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    color = valueColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = unit,
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Tech corner brackets overlay for 3D Viewports and Scanner HUDs
 */
@Composable
fun FrostedTechBrackets(
    modifier: Modifier = Modifier,
    bracketColor: Color = ElectricBlueLight.copy(alpha = 0.65f),
    bracketLength: Dp = 18.dp,
    strokeWidth: Dp = 2.dp,
    showScanLine: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLinePos by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_pos"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val len = bracketLength.toPx()
        val sw = strokeWidth.toPx()
        val r = 6.dp.toPx()

        // Top-Left Bracket
        val tlPath = Path().apply {
            moveTo(0f, len)
            lineTo(0f, r)
            quadraticTo(0f, 0f, r, 0f)
            lineTo(len, 0f)
        }
        drawPath(tlPath, color = bracketColor, style = Stroke(width = sw))

        // Top-Right Bracket
        val trPath = Path().apply {
            moveTo(w - len, 0f)
            lineTo(w - r, 0f)
            quadraticTo(w, 0f, w, r)
            lineTo(w, len)
        }
        drawPath(trPath, color = bracketColor, style = Stroke(width = sw))

        // Bottom-Left Bracket
        val blPath = Path().apply {
            moveTo(0f, h - len)
            lineTo(0f, h - r)
            quadraticTo(0f, h, r, h)
            lineTo(len, h)
        }
        drawPath(blPath, color = bracketColor, style = Stroke(width = sw))

        // Bottom-Right Bracket
        val brPath = Path().apply {
            moveTo(w - len, h)
            lineTo(w - r, h)
            quadraticTo(w, h, w, h - r)
            lineTo(w, h - len)
        }
        drawPath(brPath, color = bracketColor, style = Stroke(width = sw))

        // Optional Central Holographic Scanline
        if (showScanLine) {
            val yPos = h * scanLinePos
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        bracketColor.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.7f),
                        bracketColor.copy(alpha = 0.45f),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, yPos),
                end = Offset(w, yPos),
                strokeWidth = 1.5.dp.toPx()
            )
        }
    }
}
