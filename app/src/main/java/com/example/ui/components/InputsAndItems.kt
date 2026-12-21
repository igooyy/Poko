package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.room.TransactionEntity
import com.example.domain.TransactionType
import com.example.domain.TxCategory
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.LocalHapticsEnabled
import com.example.util.LocalReduceMotion
import com.example.util.formatRupiah
import com.example.util.formatTimeOnly
import kotlin.math.roundToInt

/**
 * Animated 6-digit PIN dots indicator with spring scale and horizontal error shake.
 */
@Composable
fun PinDots(
    filledCount: Int,
    totalCount: Int = 6,
    isError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val shakeX = remember { Animatable(0f) }

    LaunchedEffect(isError) {
        if (isError && !reduceMotion) {
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                shakeX.animateTo(target, tween(45))
            }
        }
    }

    Row(
        modifier = modifier.offset { IntOffset(shakeX.value.roundToInt(), 0) },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(totalCount) { index ->
            val filled = index < filledCount
            val scale by animateFloatAsState(
                targetValue = if (filled) 1.2f else 1f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium),
                label = "pin_dot_$index",
            )
            val dotColor by animateColorAsState(
                targetValue = when {
                    isError -> MaterialTheme.colorScheme.error
                    filled -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                },
                label = "pin_dot_color_$index",
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(if (filled || isError) dotColor else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = dotColor,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

/**
 * Custom tactile numeric keypad shared by PIN login and Transfer amount input.
 */
@Composable
fun AmountKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    showTripleZero: Boolean = true,
    bottomLeftContent: (@Composable () -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current

    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { digit ->
                    KeypadButton(
                        label = digit,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("key_$digit"),
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDigit(digit)
                        },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    bottomLeftContent != null -> bottomLeftContent()
                    showTripleZero -> KeypadButton(
                        label = "000",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDigit("000")
                        },
                    )
                }
            }
            KeypadButton(
                label = "0",
                modifier = Modifier
                    .weight(1f)
                    .testTag("key_0"),
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDigit("0")
                },
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                    ) {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackspace()
                    }
                    .testTag("key_backspace"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Hapus angka",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pokoColors = LocalPokoColors.current
    Surface(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            ),
        color = pokoColors.glassFill,
        shape = RoundedCornerShape(22.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.tabular().copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (label.length > 1) 18.sp else 23.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

/**
 * Smoothly counts up a Rupiah value when entering or updating balance.
 */
@Composable
fun AnimatedRupiahText(
    targetAmount: Long,
    hidden: Boolean,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    var displayed by remember { mutableLongStateOf(if (reduceMotion) targetAmount else 0L) }
    val anim = remember { Animatable(if (reduceMotion) targetAmount.toFloat() else 0f) }

    LaunchedEffect(targetAmount, reduceMotion) {
        if (reduceMotion) {
            displayed = targetAmount
        } else {
            anim.animateTo(
                targetValue = targetAmount.toFloat(),
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            ) {
                displayed = value.roundToLong()
            }
        }
    }

    Text(
        text = if (hidden) "Rp •••••••" else formatRupiah(displayed),
        style = style.tabular(),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/**
 * Single transaction row displaying category icon, merchant/contact title, subtitle, and formatted amount.
 */
@Composable
fun TransactionItem(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false,
) {
    val pokoColors = LocalPokoColors.current
    val category = remember(transaction.category) {
        runCatching { TxCategory.valueOf(transaction.category) }.getOrDefault(TxCategory.FOOD)
    }
    val isIncome = transaction.type == TransactionType.INCOME.name

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(category.color.copy(alpha = if (pokoColors.isDark) 0.22f else 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.label(isEnglish),
                tint = category.color,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (transaction.sticker.isNotBlank()) "${transaction.title} ${transaction.sticker}" else transaction.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${category.label(isEnglish)} • ${formatTimeOnly(transaction.timestamp)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = formatRupiah(transaction.amount, showSign = true, isIncome = isIncome),
            style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
            color = if (isIncome) pokoColors.income else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun Float.roundToLong(): Long = kotlin.math.round(this.toDouble()).toLong()
