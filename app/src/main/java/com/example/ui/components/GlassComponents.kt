package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.PokoCoinLight
import com.example.ui.theme.PokoCoinRim
import com.example.util.LocalHapticsEnabled
import com.example.util.LocalReduceMotion
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable glassmorphism surface with translucent tint, subtle top edge highlight,
 * and delicate sparkling border. Keeps text razor sharp on all API levels.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && !reduceMotion) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
        label = "glass_press_scale",
    )

    val fill = if (strong) pokoColors.glassFillStrong else pokoColors.glassFill
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            pokoColors.glassHighlightTop,
            pokoColors.glassBorder,
            pokoColors.glassBorder.copy(alpha = 0.25f),
        ),
    )

    val cardMod = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(fill, shape)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .drawWithContent {
            drawContent()
            // Subtle glossy top highlight rim
            drawLine(
                color = pokoColors.glassHighlightTop.copy(alpha = if (pokoColors.isDark) 0.18f else 0.75f),
                start = Offset(24f, 1.5f),
                end = Offset(size.width - 24f, 1.5f),
                strokeWidth = 2f,
            )
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick,
                )
            } else Modifier
        )

    Box(modifier = cardMod) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Ambient screen backdrop with softly blurred lilac/lime orbs (uses RenderEffect blur on API 31+,
 * soft radial gradient fallback on API <31) and gently floating mini coins & sparkles.
 */
@Composable
fun PokoBackdrop(
    modifier: Modifier = Modifier,
    showFloatingOrnaments: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val bg = MaterialTheme.colorScheme.background
    val reduceMotion = LocalReduceMotion.current

    val floatPhase = if (!reduceMotion && showFloatingOrnaments) {
        val transition = rememberInfiniteTransition(label = "poko_ambient_float")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "float_phase",
        ).value
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg),
    ) {
        // Blurred ambient color orbs behind content (strictly 1 blurred layer for 60fps performance)
        val orbMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier
                .fillMaxSize()
                .blur(radius = 70.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        } else {
            Modifier.fillMaxSize()
        }

        Canvas(modifier = orbMod) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pokoColors.ambientBlobOne, Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.width * 0.72f,
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.12f, size.height * 0.08f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pokoColors.ambientBlobTwo, Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.22f),
                    radius = size.width * 0.62f,
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.92f, size.height * 0.22f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pokoColors.ambientBlobOne.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.88f),
                    radius = size.width * 0.65f,
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.2f, size.height * 0.88f),
            )
        }

        if (showFloatingOrnaments) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dy1 = sin(floatPhase) * 14f
                val dy2 = cos(floatPhase * 0.8f) * 18f
                val dy3 = sin(floatPhase + 1.8f) * 10f

                // Mini coin top-right
                val coinAlpha = if (pokoColors.isDark) 0.16f else 0.28f
                drawCircle(
                    color = PokoCoinLight.copy(alpha = coinAlpha),
                    radius = 18f,
                    center = Offset(size.width * 0.88f, size.height * 0.12f + dy1),
                )
                drawCircle(
                    color = PokoCoinRim.copy(alpha = coinAlpha),
                    radius = 11f,
                    center = Offset(size.width * 0.88f, size.height * 0.12f + dy1),
                    style = Stroke(width = 2.5f),
                )

                // Four-point lime sparkle left-mid
                drawFourPointStar(
                    center = Offset(size.width * 0.08f, size.height * 0.34f + dy2),
                    radius = 15f,
                    color = LimeAccent.copy(alpha = if (pokoColors.isDark) 0.22f else 0.45f),
                )
                // Four-point lilac sparkle top-center
                drawFourPointStar(
                    center = Offset(size.width * 0.64f, size.height * 0.06f + dy3),
                    radius = 10f,
                    color = Color(0xFFB39DFF).copy(alpha = if (pokoColors.isDark) 0.26f else 0.36f),
                )
                // Small floating coin bottom-left
                drawCircle(
                    color = PokoCoinLight.copy(alpha = coinAlpha * 0.7f),
                    radius = 12f,
                    center = Offset(size.width * 0.12f, size.height * 0.78f - dy1),
                )
            }
        }

        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.6f, center.y - inner * 0.6f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.6f, center.y + inner * 0.6f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.6f, center.y + inner * 0.6f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.6f, center.y - inner * 0.6f, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Primary rounded Poko button with spring press scale and optional haptic feedback.
 */
@Composable
fun PokoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    useLime: Boolean = false,
    height: Dp = 56.dp,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val pokoColors = LocalPokoColors.current
    val haptic = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.68f),
        label = "poko_btn_scale",
    )

    val containerColor = if (useLime) pokoColors.lime else MaterialTheme.colorScheme.primary
    val contentColor = if (useLime) pokoColors.onLime else MaterialTheme.colorScheme.onPrimary

    Button(
        onClick = {
            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
