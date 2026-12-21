package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.MascotMood
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoBackdrop
import com.example.ui.components.PokoButton
import com.example.ui.theme.CardGradEnd
import com.example.ui.theme.CardGradStart
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalPokoColors
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val badge: String,
    val title: String,
    val subtitle: String,
    val mood: MascotMood,
)

private val pages = listOf(
    OnboardingPage(
        badge = "Dompet Ramah",
        title = "Keuangan anak muda\ntanpa drama kaku",
        subtitle = "Transfer, bayar QRIS, dan patungan bareng teman jadi ringan bareng Poko.",
        mood = MascotMood.HAPPY,
    ),
    OnboardingPage(
        badge = "Kantong Impian",
        title = "Nabung seru lewat\nKantong bertema",
        subtitle = "Pisahkan uang Liburan, Gadget, dan Dana Darurat biar nggak tercampur jajan kopi.",
        mood = MascotMood.PROUD,
    ),
    OnboardingPage(
        badge = "Poko Insight",
        title = "Poko mencatat,\nbukan menghakimi",
        subtitle = "Lihat grafik mingguan dan tips santai berbasis kebiasaan transaksimu. Semua data demo & aman!",
        mood = MascotMood.WINK,
    ),
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val pokoColors = LocalPokoColors.current

    PokoBackdrop(showFloatingOrnaments = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Poko",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip"),
                ) {
                    Text(
                        text = "Lewati",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Decorative Canvas illustration frame + animated Poko mascot
                    Box(
                        modifier = Modifier.size(250.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            when (pageIndex) {
                                0 -> {
                                    // Soft card backdrop behind mascot
                                    drawRoundRect(
                                        brush = Brush.linearGradient(listOf(CardGradStart, CardGradEnd)),
                                        topLeft = Offset(size.width * 0.1f, size.height * 0.25f),
                                        size = Size(size.width * 0.8f, size.height * 0.5f),
                                        cornerRadius = CornerRadius(48f, 48f),
                                    )
                                    drawCircle(
                                        color = LimeAccent.copy(alpha = 0.85f),
                                        radius = 36f,
                                        center = Offset(size.width * 0.82f, size.height * 0.22f),
                                    )
                                }
                                1 -> {
                                    // Floating savings ring
                                    drawCircle(
                                        color = Color(0xFF9F7BFF).copy(alpha = 0.22f),
                                        radius = size.minDimension * 0.44f,
                                        center = center,
                                    )
                                    drawCircle(
                                        color = LimeAccent.copy(alpha = 0.5f),
                                        radius = 28f,
                                        center = Offset(size.width * 0.18f, size.height * 0.72f),
                                    )
                                }
                                else -> {
                                    // Mini bar chart silhouette
                                    val barColors = listOf(Color(0xFFB39DFF), LimeAccent, Color(0xFFFF9BD2), CardGradStart)
                                    val heights = listOf(0.32f, 0.58f, 0.42f, 0.70f)
                                    heights.forEachIndexed { idx, h ->
                                        val bw = size.width * 0.13f
                                        val x = size.width * 0.16f + idx * (bw + 20f)
                                        drawRoundRect(
                                            color = barColors[idx].copy(alpha = 0.4f),
                                            topLeft = Offset(x, size.height * (0.85f - h * 0.55f)),
                                            size = Size(bw, size.height * h * 0.55f),
                                            cornerRadius = CornerRadius(22f, 22f),
                                        )
                                    }
                                }
                            }
                        }
                        MascotView(
                            mood = page.mood,
                            size = 148.dp,
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Box(
                        modifier = Modifier
                            .background(pokoColors.lime, RoundedCornerShape(999.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = page.badge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = pokoColors.onLime,
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(12.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                    ) {
                        Text(
                            text = page.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Page indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(if (selected) 28.dp else 8.dp, label = "dot_w")
                    val color by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        label = "dot_c",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            val isLast = pagerState.currentPage == pages.lastIndex
            PokoButton(
                text = if (isLast) "Mulai Pakai Poko" else "Lanjut",
                useLime = isLast,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_next_button"),
                onClick = {
                    if (isLast) {
                        onFinish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
