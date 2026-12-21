package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.room.TransactionEntity
import com.example.data.seed.SeedData
import com.example.domain.MascotMood
import com.example.domain.QrisMerchant
import com.example.domain.TxCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoButton
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.LocalReduceMotion
import com.example.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrisScreen(
    currentBalance: Long,
    onPayMerchant: (String, String, TxCategory, Long, (Result<TransactionEntity>) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val pokoColors = LocalPokoColors.current
    val reduceMotion = LocalReduceMotion.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var useSimulationOnly by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    var scannedMerchant by remember { mutableStateOf<QrisMerchant?>(null) }
    var paidMerchant by remember { mutableStateOf<QrisMerchant?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) useSimulationOnly = true
    }

    val laserPos = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "qris_laser")
        transition.animateFloat(
            initialValue = 0.08f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "laser_y",
        ).value
    } else 0.5f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF120E24)),
    ) {
        // Soft ambient purple tint behind viewfinder
        if (torchOn) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.08f)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                    )
                }
                Text(
                    text = "Bayar QRIS",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                IconButton(onClick = { torchOn = !torchOn }) {
                    Icon(
                        imageVector = if (torchOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = "Lampu kilat",
                        tint = if (torchOn) LimeAccent else Color.White,
                    )
                }
            }

            if (paidMerchant != null) {
                Spacer(Modifier.weight(1f))
                Box(contentAlignment = Alignment.Center) {
                    ConfettiOverlay(modifier = Modifier.size(300.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MascotView(mood = MascotMood.EXCITED, size = 112.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Pembayaran QRIS Sukses!",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${paidMerchant!!.name} • ${formatRupiah(paidMerchant!!.suggestedAmount)}",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = LimeAccent,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                PokoButton(
                    text = "Selesai",
                    useLime = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    onClick = onBack,
                )
            } else if (!hasCameraPermission && !useSimulationOnly) {
                Spacer(Modifier.weight(1f))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    strong = true,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MascotView(mood = MascotMood.HAPPY, size = 84.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.camera_permission_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.camera_permission_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))
                        PokoButton(
                            text = stringResource(R.string.grant_camera),
                            useLime = true,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        )
                        Spacer(Modifier.height(10.dp))
                        PokoButton(
                            text = stringResource(R.string.try_simulated_scan),
                            modifier = Modifier.fillMaxWidth().testTag("qris_sim_skip_perm"),
                            onClick = { useSimulationOnly = true },
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Arahkan kode QRIS ke dalam bingkai",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Mode pemindai simulasi • pilih merchant demo di bawah",
                    style = MaterialTheme.typography.labelSmall,
                    color = LimeAccent,
                )

                Spacer(Modifier.height(26.dp))

                // Animated viewfinder frame
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .clickable { scannedMerchant = SeedData.simulatedMerchants.first() },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        val c = LimeAccent
                        val len = 46f
                        val sw = 10f
                        // Top-left
                        drawLine(c, Offset(0f, 0f), Offset(len, 0f), sw, StrokeCap.Round)
                        drawLine(c, Offset(0f, 0f), Offset(0f, len), sw, StrokeCap.Round)
                        // Top-right
                        drawLine(c, Offset(size.width, 0f), Offset(size.width - len, 0f), sw, StrokeCap.Round)
                        drawLine(c, Offset(size.width, 0f), Offset(size.width, len), sw, StrokeCap.Round)
                        // Bottom-left
                        drawLine(c, Offset(0f, size.height), Offset(len, size.height), sw, StrokeCap.Round)
                        drawLine(c, Offset(0f, size.height), Offset(0f, size.height - len), sw, StrokeCap.Round)
                        // Bottom-right
                        drawLine(c, Offset(size.width, size.height), Offset(size.width - len, size.height), sw, StrokeCap.Round)
                        drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - len), sw, StrokeCap.Round)
                        // Animated laser beam
                        val ly = size.height * laserPos
                        drawLine(
                            color = LimeAccent.copy(alpha = 0.9f),
                            start = Offset(14f, ly),
                            end = Offset(size.width - 14f, ly),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "Pemindai QRIS",
                        tint = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.size(84.dp),
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    text = "Ketuk untuk simulasi hasil scan:",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.Start),
                )
                Spacer(Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 26.dp),
                ) {
                    items(SeedData.simulatedMerchants, key = { it.id }) { merchant ->
                        Surface(
                            modifier = Modifier
                                .width(196.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { scannedMerchant = merchant },
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(22.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = merchant.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                )
                                Text(
                                    text = merchant.area,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = formatRupiah(merchant.suggestedAmount),
                                    style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = LimeAccent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (scannedMerchant != null) {
        val m = scannedMerchant!!
        ModalBottomSheet(
            onDismissRequest = { scannedMerchant = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Konfirmasi QRIS",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${m.name} • ${m.area}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "NMID: ${m.nmid}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = formatRupiah(m.suggestedAmount),
                    style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.ExtraBold),
                    color = if (m.suggestedAmount > currentBalance) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Saldo utama: ${formatRupiah(currentBalance)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                PokoButton(
                    text = "Bayar Sekarang",
                    useLime = true,
                    enabled = m.suggestedAmount <= currentBalance,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onPayMerchant(m.name, m.area, m.category, m.suggestedAmount) { result ->
                            result.onSuccess {
                                paidMerchant = m
                                scannedMerchant = null
                            }
                        }
                    },
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
