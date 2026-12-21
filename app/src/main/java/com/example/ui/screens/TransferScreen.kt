package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.room.ContactEntity
import com.example.data.room.TransactionEntity
import com.example.domain.MascotMood
import com.example.ui.components.AmountKeypad
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoBackdrop
import com.example.ui.components.PokoButton
import com.example.ui.theme.CatCoffee
import com.example.ui.theme.CatFood
import com.example.ui.theme.CatShopping
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.LocalReduceMotion
import com.example.util.ReceiptShareHelper
import com.example.util.formatFullDateTime
import com.example.util.formatRupiah

private enum class TransferStep {
    PICK_CONTACT,
    ENTER_AMOUNT,
    CONFIRM,
    SUCCESS,
}

@Composable
fun TransferScreen(
    contacts: List<ContactEntity>,
    currentBalance: Long,
    onExecuteTransfer: (ContactEntity, Long, String, String, (Result<TransactionEntity>) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val pokoColors = LocalPokoColors.current

    var step by remember { mutableStateOf(TransferStep.PICK_CONTACT) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedContact by remember { mutableStateOf<ContactEntity?>(null) }
    var amountDigits by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedSticker by remember { mutableStateOf("✨") }
    var completedTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val amountValue = amountDigits.toLongOrNull() ?: 0L
    val favorites by remember(contacts) { derivedStateOf { contacts.filter { it.isFavorite } } }
    val filteredContacts by remember(contacts, searchQuery) {
        derivedStateOf {
            if (searchQuery.isBlank()) contacts
            else contacts.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.handle.contains(searchQuery, ignoreCase = true) ||
                    it.bankName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val stickers = listOf("✨", "☕", "🍜", "🎁", "🙌", "🚗")

    PokoBackdrop(showFloatingOrnaments = step == TransferStep.SUCCESS) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        when (step) {
                            TransferStep.PICK_CONTACT, TransferStep.SUCCESS -> onBack()
                            TransferStep.ENTER_AMOUNT -> step = TransferStep.PICK_CONTACT
                            TransferStep.CONFIRM -> step = TransferStep.ENTER_AMOUNT
                        }
                    },
                    modifier = Modifier.testTag("transfer_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = when (step) {
                        TransferStep.PICK_CONTACT -> "Transfer"
                        TransferStep.ENTER_AMOUNT -> "Masukkan Nominal"
                        TransferStep.CONFIRM -> "Konfirmasi"
                        TransferStep.SUCCESS -> "Bukti Transfer"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            AnimatedContent(
                targetState = step,
                label = "transfer_step",
                modifier = Modifier.weight(1f),
            ) { currentStep ->
                when (currentStep) {
                    TransferStep.PICK_CONTACT -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 28.dp),
                        ) {
                            item {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Cari nama, @handle, atau bank") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(22.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = pokoColors.glassFillStrong,
                                        unfocusedContainerColor = pokoColors.glassFill,
                                        unfocusedBorderColor = pokoColors.glassBorder,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (favorites.isNotEmpty() && searchQuery.isBlank()) {
                                item {
                                    Text(
                                        text = "Favorit",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(favorites, key = { it.id }) { contact ->
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .clickable {
                                                        selectedContact = contact
                                                        step = TransferStep.ENTER_AMOUNT
                                                    }
                                                    .padding(6.dp),
                                            ) {
                                                ContactAvatar(contact, sizeDp = 54)
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = contact.name.substringBefore(" "),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Text(
                                    text = "Semua Kontak",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            items(filteredContacts, key = { "c_${it.id}" }) { contact ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(14.dp),
                                    onClick = {
                                        selectedContact = contact
                                        step = TransferStep.ENTER_AMOUNT
                                    },
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ContactAvatar(contact, sizeDp = 46)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = contact.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "${contact.bankName} • ${contact.handle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    TransferStep.ENTER_AMOUNT -> {
                        val contact = selectedContact ?: return@AnimatedContent
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(14.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ContactAvatar(contact, sizeDp = 44)
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(contact.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${contact.bankName} • Saldo: ${formatRupiah(currentBalance)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = formatRupiah(amountValue),
                                    style = MaterialTheme.typography.displayLarge.tabular().copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (amountValue > currentBalance) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (errorText != null) {
                                    Text(
                                        text = errorText.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                // Quick amount chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(25_000L, 50_000L, 100_000L, 250_000L).forEach { preset ->
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable {
                                                    amountDigits = preset.toString()
                                                    errorText = null
                                                },
                                            color = pokoColors.glassFillStrong,
                                            shape = RoundedCornerShape(999.dp),
                                        ) {
                                            Text(
                                                text = formatRupiah(preset),
                                                style = MaterialTheme.typography.labelMedium.tabular(),
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = note,
                                    onValueChange = { if (it.length <= 40) note = it },
                                    placeholder = { Text("Tulis catatan santai (opsional)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Stiker:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    stickers.forEach { emoji ->
                                        val selected = selectedSticker == emoji
                                        Surface(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .clickable { selectedSticker = emoji },
                                            color = if (selected) pokoColors.lime else pokoColors.glassFill,
                                            shape = CircleShape,
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(text = emoji)
                                            }
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                                AmountKeypad(
                                    onDigit = { d ->
                                        val candidate = (amountDigits + d).trimStart('0')
                                        if (candidate.length <= 9) {
                                            amountDigits = candidate
                                            errorText = null
                                        }
                                    },
                                    onBackspace = {
                                        amountDigits = amountDigits.dropLast(1)
                                        errorText = null
                                    },
                                )
                                Spacer(Modifier.height(12.dp))
                                PokoButton(
                                    text = "Lanjut Konfirmasi",
                                    enabled = amountValue >= 1_000L && amountValue <= currentBalance,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("transfer_continue"),
                                    onClick = {
                                        when {
                                            amountValue < 1_000L -> errorText = "Minimal transfer Rp1.000 ya."
                                            amountValue > currentBalance -> errorText = "Saldo belum cukup untuk nominal ini."
                                            else -> step = TransferStep.CONFIRM
                                        }
                                    },
                                )
                            }
                        }
                    }

                    TransferStep.CONFIRM -> {
                        val contact = selectedContact ?: return@AnimatedContent
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 24.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    MascotView(mood = MascotMood.THINKING, size = 76.dp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Cek lagi sebelum meluncur", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = formatRupiah(amountValue),
                                        style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    ConfirmRow("Penerima", contact.name)
                                    ConfirmRow("Tujuan", "${contact.bankName} • ${contact.handle}")
                                    ConfirmRow("Biaya Admin", "Gratis!")
                                    ConfirmRow("Catatan", if (note.isBlank()) "-" else "$note $selectedSticker")
                                }
                            }

                            PokoButton(
                                text = "Kirim Sekarang",
                                useLime = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("transfer_send"),
                                onClick = {
                                    onExecuteTransfer(contact, amountValue, note, selectedSticker) { result ->
                                        result.onSuccess { tx ->
                                            completedTx = tx
                                            step = TransferStep.SUCCESS
                                        }
                                    }
                                },
                            )
                        }
                    }

                    TransferStep.SUCCESS -> {
                        val tx = completedTx
                        val contact = selectedContact
                        Box(modifier = Modifier.fillMaxSize()) {
                            ConfettiOverlay(modifier = Modifier.fillMaxSize())
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(Modifier.height(12.dp))
                                    MascotView(mood = MascotMood.EXCITED, size = 112.dp)
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "Meluncur Sukses! $selectedSticker",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = formatRupiah(tx?.amount ?: amountValue),
                                        style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                                        ConfirmRow("Penerima", contact?.name.orEmpty())
                                        ConfirmRow("Waktu", formatFullDateTime(tx?.timestamp ?: System.currentTimeMillis()))
                                        ConfirmRow("ID Ref", tx?.refId.orEmpty())
                                        ConfirmRow("Catatan", tx?.note.orEmpty().ifBlank { "-" })
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PokoButton(
                                        text = "Bagikan Bukti",
                                        useLime = true,
                                        leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                        modifier = Modifier.fillMaxWidth().testTag("share_receipt_button"),
                                        onClick = {
                                            if (tx != null && contact != null) {
                                                ReceiptShareHelper.shareTransferReceipt(
                                                    context = context,
                                                    recipientName = contact.name,
                                                    recipientHandle = "${contact.bankName} ${contact.handle}",
                                                    amount = tx.amount,
                                                    note = tx.note,
                                                    sticker = tx.sticker,
                                                    refId = tx.refId,
                                                    timestampMillis = tx.timestamp,
                                                )
                                            }
                                        },
                                    )
                                    PokoButton(
                                        text = "Kembali ke Beranda",
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = onBack,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactAvatar(contact: ContactEntity, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color(contact.avatarColorHex)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = contact.initials,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}

@Composable
private fun ConfirmRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1700, easing = LinearEasing))
    }
    val colors = remember { listOf(LimeAccent, CatFood, CatCoffee, CatShopping, Color(0xFF28B5E1)) }
    val seeds = remember { List(26) { i -> Triple((i * 37 % 100) / 100f, (i * 19 % 100) / 100f, i % colors.size) } }
    Canvas(modifier = modifier) {
        val t = progress.value
        val alpha = (1f - t).coerceIn(0f, 1f)
        seeds.forEach { (sx, sy, cIdx) ->
            val x = sx * size.width
            val y = (sy * 0.25f + t * 0.85f) * size.height
            drawCircle(
                color = colors[cIdx].copy(alpha = alpha),
                radius = 7f,
                center = Offset(x, y),
            )
        }
    }
}
