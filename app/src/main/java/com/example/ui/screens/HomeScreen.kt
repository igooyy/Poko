package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.room.AccountEntity
import com.example.data.room.TransactionEntity
import com.example.domain.InsightSummary
import com.example.domain.MascotMood
import com.example.ui.components.AnimatedRupiahText
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TransactionItem
import com.example.ui.theme.CardGradEnd
import com.example.ui.theme.CardGradLimeGlow
import com.example.ui.theme.CardGradMid
import com.example.ui.theme.CardGradStart
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.LocalIsEnglish
import com.example.util.LocalReduceMotion
import com.example.util.formatRupiah
import com.example.util.getTimeGreeting
import com.example.util.maskAccountNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    account: AccountEntity?,
    transactions: List<TransactionEntity>,
    insight: InsightSummary,
    hideBalance: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleBalance: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenQris: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenInsight: () -> Unit,
    onOpenHistory: () -> Unit,
    onTopUp: (Long, String) -> Unit,
    onInspectTransaction: (TransactionEntity) -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val isEnglish = LocalIsEnglish.current
    val (greeting, isNight) = remember(isEnglish) { getTimeGreeting(isEnglish) }
    var showTopUpSheet by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf<String?>(null) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Dynamic greeting header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$greeting,",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = account?.ownerName ?: "Teman Poko",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    MascotView(
                        mood = if (isNight) MascotMood.SLEEPY else insight.mood,
                        size = 56.dp,
                        onClick = {
                            mascotMessage = if (isNight) {
                                "Zzz... jangan lupa istirahat ya!"
                            } else {
                                "Hai! Saldo aman, hati tenang."
                            }
                        },
                    )
                }
                AnimatedVisibility(visible = mascotMessage != null, enter = fadeIn()) {
                    Text(
                        text = mascotMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            // Virtual glass gradient card with 3D touch tilt
            item(key = "virtual_card") {
                VirtualPokoCard(
                    balance = account?.balance ?: 0L,
                    cardLastFour = account?.cardLastFour ?: "4829",
                    hideBalance = hideBalance,
                    onToggleBalance = onToggleBalance,
                    isEnglish = isEnglish,
                )
            }

            // Quick Actions row
            item(key = "quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    QuickActionTile(
                        label = "Transfer",
                        icon = Icons.Rounded.Send,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onOpenTransfer,
                        modifier = Modifier.weight(1f).testTag("action_transfer"),
                    )
                    Spacer(Modifier.width(10.dp))
                    QuickActionTile(
                        label = "Top Up",
                        icon = Icons.Rounded.Add,
                        tint = pokoColors.income,
                        onClick = { showTopUpSheet = true },
                        modifier = Modifier.weight(1f).testTag("action_topup"),
                    )
                    Spacer(Modifier.width(10.dp))
                    QuickActionTile(
                        label = "QRIS",
                        icon = Icons.Rounded.QrCodeScanner,
                        tint = pokoColors.onLime,
                        containerOverride = pokoColors.lime,
                        onClick = onOpenQris,
                        modifier = Modifier.weight(1f).testTag("action_qris"),
                    )
                    Spacer(Modifier.width(10.dp))
                    QuickActionTile(
                        label = "Split Bill",
                        icon = Icons.Rounded.CallSplit,
                        tint = Color(0xFFFF5C93),
                        onClick = onOpenSplitBill,
                        modifier = Modifier.weight(1f).testTag("action_split"),
                    )
                }
            }

            // Poko Insight widget card
            item(key = "insight_widget") {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_insight_card"),
                    onClick = onOpenInsight,
                    strong = true,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MascotView(mood = insight.mood, size = 60.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(pokoColors.lime, RoundedCornerShape(999.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "Poko Insight",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = pokoColors.onLime,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) "This week" else "Minggu ini",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = insight.headlineComment,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${if (isEnglish) "Spent" else "Keluar"}: ${formatRupiah(insight.totalExpense)}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Recent Transactions header
            item(key = "recent_header") {
                SectionHeader(
                    title = if (isEnglish) "Recent Transactions" else "Transaksi Terbaru",
                    actionLabel = if (isEnglish) "See all" else "Lihat semua",
                    onActionClick = onOpenHistory,
                )
            }

            if (transactions.isEmpty()) {
                item(key = "empty_recent") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            MascotView(mood = MascotMood.THINKING, size = 72.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Belum ada transaksi. Coba Top Up atau QRIS!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                item(key = "recent_list_card") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 6.dp, horizontal = 4.dp),
                    ) {
                        transactions.take(5).forEach { tx ->
                            TransactionItem(
                                transaction = tx,
                                isEnglish = isEnglish,
                                onClick = { onInspectTransaction(tx) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTopUpSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTopUpSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        ) {
            TopUpSheetContent(
                onSelectAmount = { amount, source ->
                    onTopUp(amount, source)
                    showTopUpSheet = false
                },
            )
        }
    }
}

@Composable
private fun VirtualPokoCard(
    balance: Long,
    cardLastFour: String,
    hideBalance: Boolean,
    onToggleBalance: () -> Unit,
    isEnglish: Boolean,
) {
    val reduceMotion = LocalReduceMotion.current
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }

    val rotX by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else targetRotX,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "card_tilt_x",
    )
    val rotY by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else targetRotY,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "card_tilt_y",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp)
            .graphicsLayer {
                rotationX = rotX
                rotationY = rotY
                cameraDistance = 12f * density
            }
            .pointerInput(reduceMotion) {
                if (reduceMotion) return@pointerInput
                detectDragGestures(
                    onDragEnd = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDragCancel = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        targetRotY = (targetRotY + dragAmount.x * 0.08f).coerceIn(-10f, 10f)
                        targetRotX = (targetRotX - dragAmount.y * 0.08f).coerceIn(-8f, 8f)
                    },
                )
            }
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CardGradStart, CardGradMid, CardGradEnd),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.12f)),
                ),
                shape = RoundedCornerShape(30.dp),
            ),
    ) {
        // Subtle glossy light orb + lime glow sticker
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CardGradLimeGlow.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                    radius = size.width * 0.45f,
                ),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.92f, size.height * 0.12f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.09f),
                radius = size.width * 0.32f,
                center = Offset(size.width * 0.1f, size.height * 0.95f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(CardGradLimeGlow),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "Poko Main Balance" else "Saldo Utama Poko",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "DEMO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CardGradLimeGlow,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AnimatedRupiahText(
                    targetAmount = balance,
                    hidden = hideBalance,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleBalance,
                    modifier = Modifier.testTag("toggle_balance_button"),
                ) {
                    Icon(
                        imageVector = if (hideBalance) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(R.string.cd_toggle_balance),
                        tint = Color.White,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = maskAccountNumber(cardLastFour),
                    style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    text = "Poko Card",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CardGradLimeGlow,
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerOverride: Color? = null,
) {
    val pokoColors = LocalPokoColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(58.dp),
            shape = RoundedCornerShape(20.dp),
            color = containerOverride ?: pokoColors.glassFillStrong,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
    }
}

@Composable
private fun TopUpSheetContent(
    onSelectAmount: (Long, String) -> Unit,
) {
    val presets = listOf(100_000L, 250_000L, 500_000L, 1_000_000L)
    var selected by remember { mutableStateOf(250_000L) }
    val pokoColors = LocalPokoColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Text(
            text = "Top Up Saldo Demo",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Pilih nominal fiktif untuk langsung menambah saldo utama.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            presets.forEach { amount ->
                val isSelected = selected == amount
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { selected = amount },
                    color = if (isSelected) pokoColors.lime else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (amount >= 1_000_000L) "1jt" else "${amount / 1_000}rb",
                            style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) pokoColors.onLime else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        PokoButton(
            text = "Tambah ${formatRupiah(selected)}",
            useLime = true,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onSelectAmount(selected, "Virtual Account Demo") },
        )
        Spacer(Modifier.height(24.dp))
    }
}
