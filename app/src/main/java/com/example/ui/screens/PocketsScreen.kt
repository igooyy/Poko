package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.room.PocketEntity
import com.example.domain.MascotMood
import com.example.domain.PocketTheme
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoButton
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.LocalIsEnglish
import com.example.util.LocalReduceMotion
import com.example.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketsScreen(
    pockets: List<PocketEntity>,
    mainBalance: Long,
    onDeposit: (Int, String, Long, (Boolean) -> Unit) -> Unit,
    onWithdraw: (Int, String, Long) -> Unit,
    onCreatePocket: (String, PocketTheme, Long) -> Unit,
    onDeletePocket: (Int) -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val isEnglish = LocalIsEnglish.current
    val totalSaved = remember(pockets) { pockets.sumOf { it.currentAmount } }

    var activePocket by remember { mutableStateOf<PocketEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var celebratedPocket by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "pockets_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (isEnglish) "Pockets" else "Kantong",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isEnglish) "Save with friends or for goals" else "Pisahkan tabungan biar nggak kepakai",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { showCreateDialog = true }
                        .testTag("add_pocket_button"),
                    color = pokoColors.lime,
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Buat kantong baru",
                            tint = pokoColors.onLime,
                        )
                    }
                }
            }
        }

        item(key = "pockets_summary") {
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "Total Saved" else "Total Tabungan Kantong",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatRupiah(totalSaved),
                            style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${pockets.size} kantong aktif",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    MascotView(
                        mood = if (pockets.any { it.currentAmount >= it.targetAmount }) MascotMood.EXCITED else MascotMood.PROUD,
                        size = 76.dp,
                    )
                }
            }
        }

        if (pockets.isEmpty()) {
            item(key = "pockets_empty") {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MascotView(mood = MascotMood.THINKING, size = 80.dp)
                        Spacer(Modifier.height(8.dp))
                        Text("Belum ada kantong. Yuk bikin satu target seru!")
                    }
                }
            }
        } else {
            items(pockets, key = { it.id }) { pocket ->
                PocketCard(
                    pocket = pocket,
                    onClick = { activePocket = pocket },
                )
            }
        }
    }

    if (activePocket != null) {
        val pocket = pockets.firstOrNull { it.id == activePocket!!.id } ?: activePocket!!
        ModalBottomSheet(
            onDismissRequest = { activePocket = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        ) {
            PocketActionSheet(
                pocket = pocket,
                mainBalance = mainBalance,
                onDeposit = { amt ->
                    onDeposit(pocket.id, pocket.name, amt) { hitTarget ->
                        if (hitTarget) celebratedPocket = pocket.name
                    }
                    activePocket = null
                },
                onWithdraw = { amt ->
                    onWithdraw(pocket.id, pocket.name, amt)
                    activePocket = null
                },
                onDelete = {
                    onDeletePocket(pocket.id)
                    activePocket = null
                },
            )
        }
    }

    if (showCreateDialog) {
        CreatePocketDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, theme, target ->
                onCreatePocket(name, theme, target)
                showCreateDialog = false
            },
        )
    }

    if (celebratedPocket != null) {
        AlertDialog(
            onDismissRequest = { celebratedPocket = null },
            confirmButton = {
                PokoButton(text = "Keren!", useLime = true, onClick = { celebratedPocket = null })
            },
            title = { Text("Target Tercapai! 🎉", textAlign = TextAlign.Center) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    MascotView(mood = MascotMood.EXCITED, size = 100.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Kantong \"$celebratedPocket\" sudah 100%! Poko bangga banget sama konsistensimu.",
                        textAlign = TextAlign.Center,
                    )
                }
            },
        )
    }
}

@Composable
private fun PocketCard(
    pocket: PocketEntity,
    onClick: () -> Unit,
) {
    val theme = remember(pocket.themeKey) {
        runCatching { PocketTheme.valueOf(pocket.themeKey) }.getOrDefault(PocketTheme.TRAVEL)
    }
    val reduceMotion = LocalReduceMotion.current
    val rawProgress = if (pocket.targetAmount > 0L) {
        (pocket.currentAmount.toFloat() / pocket.targetAmount.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = if (reduceMotion) tween(0) else tween(700, easing = FastOutSlowInEasing),
        label = "pocket_progress_${pocket.id}",
    )
    val isDone = rawProgress >= 1f
    val pct = (rawProgress * 100).toInt()

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = theme.color.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = theme.color,
                        startAngle = -90f,
                        sweepAngle = progress * 360f,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Icon(
                    imageVector = theme.icon,
                    contentDescription = theme.label,
                    tint = theme.color,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pocket.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                if (isDone) LocalPokoColors.current.lime else theme.color.copy(alpha = 0.14f),
                                RoundedCornerShape(999.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = if (isDone) "100% 🎉" else "$pct%",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                            color = if (isDone) LocalPokoColors.current.onLime else theme.color,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${formatRupiah(pocket.currentAmount)} / ${formatRupiah(pocket.targetAmount)}",
                    style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${theme.label} • ${pocket.targetDateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PocketActionSheet(
    pocket: PocketEntity,
    mainBalance: Long,
    onDeposit: (Long) -> Unit,
    onWithdraw: (Long) -> Unit,
    onDelete: () -> Unit,
) {
    val presets = listOf(100_000L, 250_000L, 500_000L)
    var selected by remember { mutableStateOf(100_000L) }
    val pokoColors = LocalPokoColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = pocket.name,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus kantong",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
        Text(
            text = "Terkumpul ${formatRupiah(pocket.currentAmount)} dari ${formatRupiah(pocket.targetAmount)}",
            style = MaterialTheme.typography.bodyMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { amt ->
                val active = selected == amt
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selected = amt },
                    color = if (active) pokoColors.lime else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = formatRupiah(amt),
                            style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
                            color = if (active) pokoColors.onLime else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { onWithdraw(selected) },
                enabled = pocket.currentAmount >= selected,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.weight(1f).height(52.dp),
            ) {
                Text("Tarik")
            }
            PokoButton(
                text = "Isi Saldo",
                useLime = true,
                enabled = mainBalance >= selected,
                onClick = { onDeposit(selected) },
                modifier = Modifier.weight(1f),
                height = 52.dp,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CreatePocketDialog(
    onDismiss: () -> Unit,
    onCreate: (String, PocketTheme, Long) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("1000000") }
    var theme by remember { mutableStateOf(PocketTheme.TRAVEL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kantong Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Nama kantong") },
                    placeholder = { Text("Misal: Trip Bandung") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter(Char::isDigit).take(9) },
                    label = { Text("Target (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PocketTheme.entries.forEach { item ->
                        val selected = theme == item
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (selected) item.color else item.color.copy(alpha = 0.16f))
                                .clickable { theme = item },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (selected) Color.White else item.color,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            PokoButton(
                text = "Buat",
                useLime = true,
                enabled = name.isNotBlank() && (targetText.toLongOrNull() ?: 0L) >= 50_000L,
                onClick = { onCreate(name, theme, targetText.toLongOrNull() ?: 500_000L) },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
