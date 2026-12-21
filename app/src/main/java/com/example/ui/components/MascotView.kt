package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MascotMood
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.PokoCheek
import com.example.ui.theme.PokoCoinLight
import com.example.ui.theme.PokoCoinMid
import com.example.ui.theme.PokoCoinRim
import com.example.ui.theme.PokoOutline
import com.example.util.LocalReduceMotion
import kotlinx.coroutines.delay

/**
 * Animated coin mascot "Poko" rendered with pure Compose Canvas.
 * Supports idle breathing, periodic blinking, tap bounce, and 7 expressive moods.
 */
@Composable
fun MascotView(
    mood: MascotMood = MascotMood.HAPPY,
    size: Dp = 88.dp,
    modifier: Modifier = Modifier,
    showSparkle: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    var isBlinking by remember { mutableStateOf(false) }
    var bounceCount by remember { mutableIntStateOf(0) }

    val cd = stringResource(R.string.cd_poko_mascot)

    // Subtle idle breathing scale + float
    val breath = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "poko_breath")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "breath_val",
        ).value
    } else 0.5f

    // Periodic blinking loop
    LaunchedEffect(mood, reduceMotion) {
        if (reduceMotion || mood == MascotMood.SLEEPY) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3400L)
            isBlinking = true
            delay(140L)
            isBlinking = false
        }
    }

    val tapBounce by animateFloatAsState(
        targetValue = if (bounceCount % 2 == 1) 1.09f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "poko_tap_bounce",
    )

    LaunchedEffect(bounceCount) {
        if (bounceCount % 2 == 1) {
            delay(220L)
            bounceCount++
        }
    }

    val scaleY = if (reduceMotion) 1f else (0.97f + breath * 0.05f) * tapBounce
    val scaleX = if (reduceMotion) 1f else (1.015f - breath * 0.025f) * tapBounce
    val offsetY = if (reduceMotion) 0f else -breath * 6f

    val interactiveMod = if (onClick != null) {
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) {
            bounceCount++
            onClick()
        }
    } else modifier

    Canvas(
        modifier = interactiveMod
            .size(size)
            .semantics { contentDescription = "$cd (${mood.name.lowercase()})" }
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
                this.translationY = offsetY
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.54f
        val radius = minOf(w, h) * 0.39f
        val stroke = radius * 0.11f

        // Soft floor shadow
        drawOval(
            color = Color(0x284B32B0),
            topLeft = Offset(cx - radius * 0.72f, cy + radius * 0.94f),
            size = Size(radius * 1.44f, radius * 0.22f),
        )

        // Coin rim back thickness for tactile 3D look
        drawCircle(
            color = PokoCoinRim,
            radius = radius + stroke * 0.45f,
            center = Offset(cx, cy + stroke * 0.35f),
        )

        // Main outline
        drawCircle(
            color = PokoOutline,
            radius = radius + stroke * 0.6f,
            center = Offset(cx, cy),
        )

        // Warm golden coin body gradient
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF0AE), PokoCoinLight, PokoCoinMid),
                center = Offset(cx - radius * 0.3f, cy - radius * 0.3f),
                radius = radius * 1.4f,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )

        // Inner coin embossed ring
        drawCircle(
            color = PokoCoinRim.copy(alpha = 0.55f),
            radius = radius * 0.80f,
            center = Offset(cx, cy),
            style = Stroke(width = radius * 0.06f),
        )

        // Rosy cheeks
        val cheekAlpha = if (mood == MascotMood.SHOCKED) 0.5f else 0.78f
        drawOval(
            color = PokoCheek.copy(alpha = cheekAlpha),
            topLeft = Offset(cx - radius * 0.66f, cy + radius * 0.05f),
            size = Size(radius * 0.34f, radius * 0.20f),
        )
        drawOval(
            color = PokoCheek.copy(alpha = cheekAlpha),
            topLeft = Offset(cx + radius * 0.32f, cy + radius * 0.05f),
            size = Size(radius * 0.34f, radius * 0.20f),
        )

        val eyeY = cy - radius * 0.12f
        val leftEyeX = cx - radius * 0.31f
        val rightEyeX = cx + radius * 0.31f
        val eyeStroke = Stroke(width = radius * 0.11f, cap = StrokeCap.Round)

        // Eyes by mood
        when {
            mood == MascotMood.SLEEPY || isBlinking -> {
                // Closed calm eyelids
                drawArc(
                    color = PokoOutline,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(leftEyeX - radius * 0.13f, eyeY - radius * 0.06f),
                    size = Size(radius * 0.26f, radius * 0.18f),
                    style = eyeStroke,
                )
                drawArc(
                    color = PokoOutline,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(rightEyeX - radius * 0.13f, eyeY - radius * 0.06f),
                    size = Size(radius * 0.26f, radius * 0.18f),
                    style = eyeStroke,
                )
            }
            mood == MascotMood.HAPPY || mood == MascotMood.PROUD || mood == MascotMood.EXCITED -> {
                // Curved smiling eyes
                drawArc(
                    color = PokoOutline,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(leftEyeX - radius * 0.14f, eyeY - radius * 0.10f),
                    size = Size(radius * 0.28f, radius * 0.22f),
                    style = eyeStroke,
                )
                drawArc(
                    color = PokoOutline,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(rightEyeX - radius * 0.14f, eyeY - radius * 0.10f),
                    size = Size(radius * 0.28f, radius * 0.22f),
                    style = eyeStroke,
                )
            }
            mood == MascotMood.SHOCKED -> {
                drawCircle(color = PokoOutline, radius = radius * 0.13f, center = Offset(leftEyeX, eyeY))
                drawCircle(color = Color.White, radius = radius * 0.05f, center = Offset(leftEyeX - radius * 0.03f, eyeY - radius * 0.04f))
                drawCircle(color = PokoOutline, radius = radius * 0.13f, center = Offset(rightEyeX, eyeY))
                drawCircle(color = Color.White, radius = radius * 0.05f, center = Offset(rightEyeX - radius * 0.03f, eyeY - radius * 0.04f))
            }
            mood == MascotMood.WINK -> {
                drawCircle(color = PokoOutline, radius = radius * 0.11f, center = Offset(leftEyeX, eyeY))
                drawCircle(color = Color.White, radius = radius * 0.04f, center = Offset(leftEyeX - radius * 0.03f, eyeY - radius * 0.04f))
                drawArc(
                    color = PokoOutline,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(rightEyeX - radius * 0.13f, eyeY - radius * 0.08f),
                    size = Size(radius * 0.26f, radius * 0.20f),
                    style = eyeStroke,
                )
            }
            else -> { // THINKING
                drawCircle(color = PokoOutline, radius = radius * 0.10f, center = Offset(leftEyeX, eyeY - radius * 0.03f))
                drawCircle(color = PokoOutline, radius = radius * 0.10f, center = Offset(rightEyeX, eyeY - radius * 0.03f))
                drawCircle(color = Color.White, radius = radius * 0.035f, center = Offset(leftEyeX + radius * 0.03f, eyeY - radius * 0.06f))
                drawCircle(color = Color.White, radius = radius * 0.035f, center = Offset(rightEyeX + radius * 0.03f, eyeY - radius * 0.06f))
            }
        }

        // Mouth by mood
        val mouthY = cy + radius * 0.10f
        when (mood) {
            MascotMood.SHOCKED -> {
                drawRoundRect(
                    color = PokoOutline,
                    topLeft = Offset(cx - radius * 0.10f, mouthY - radius * 0.04f),
                    size = Size(radius * 0.20f, radius * 0.22f),
                    cornerRadius = CornerRadius(radius * 0.10f, radius * 0.10f),
                )
            }
            MascotMood.SLEEPY -> {
                drawCircle(
                    color = PokoOutline,
                    radius = radius * 0.065f,
                    center = Offset(cx, mouthY + radius * 0.06f),
                )
            }
            MascotMood.THINKING -> {
                drawLine(
                    color = PokoOutline,
                    start = Offset(cx - radius * 0.14f, mouthY + radius * 0.08f),
                    end = Offset(cx + radius * 0.12f, mouthY + radius * 0.03f),
                    strokeWidth = radius * 0.09f,
                    cap = StrokeCap.Round,
                )
            }
            MascotMood.EXCITED -> {
                val smilePath = Path().apply {
                    moveTo(cx - radius * 0.22f, mouthY - radius * 0.01f)
                    quadraticTo(cx, mouthY + radius * 0.34f, cx + radius * 0.22f, mouthY - radius * 0.01f)
                    close()
                }
                drawPath(smilePath, color = PokoOutline)
                drawArc(
                    color = Color(0xFFFF7A9A),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = true,
                    topLeft = Offset(cx - radius * 0.11f, mouthY + radius * 0.06f),
                    size = Size(radius * 0.22f, radius * 0.16f),
                )
            }
            else -> {
                drawArc(
                    color = PokoOutline,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - radius * 0.18f, mouthY - radius * 0.06f),
                    size = Size(radius * 0.36f, radius * 0.26f),
                    style = Stroke(width = radius * 0.095f, cap = StrokeCap.Round),
                )
            }
        }

        // Cute floating lime sparkle (brand signature!)
        if (showSparkle) {
            val sx = cx + radius * 0.80f
            val sy = cy - radius * 0.72f
            val sr = radius * (if (mood == MascotMood.EXCITED || mood == MascotMood.PROUD) 0.42f else 0.34f)
            val inner = sr * 0.28f
            val starPath = Path().apply {
                moveTo(sx, sy - sr)
                quadraticTo(sx + inner * 0.6f, sy - inner * 0.6f, sx + sr, sy)
                quadraticTo(sx + inner * 0.6f, sy + inner * 0.6f, sx, sy + sr)
                quadraticTo(sx - inner * 0.6f, sy + inner * 0.6f, sx - sr, sy)
                quadraticTo(sx - inner * 0.6f, sy - inner * 0.6f, sx, sy - sr)
                close()
            }
            drawPath(starPath, color = LimeAccent)
            drawPath(starPath, color = PokoOutline, style = Stroke(width = radius * 0.075f))
        }

        // Tiny Zzz bubble when sleepy
        if (mood == MascotMood.SLEEPY) {
            val zx = cx + radius * 0.72f
            val zy = cy - radius * 0.65f
            val zStroke = Stroke(width = radius * 0.07f, cap = StrokeCap.Round)
            val zPath = Path().apply {
                moveTo(zx - radius * 0.12f, zy - radius * 0.10f)
                lineTo(zx + radius * 0.10f, zy - radius * 0.10f)
                lineTo(zx - radius * 0.12f, zy + radius * 0.10f)
                lineTo(zx + radius * 0.10f, zy + radius * 0.10f)
            }
            drawPath(zPath, color = PokoOutline.copy(alpha = 0.7f), style = zStroke)
        }
    }
}
