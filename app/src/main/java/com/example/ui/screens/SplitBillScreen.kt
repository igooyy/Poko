package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.room.ContactEntity
import com.example.domain.MascotMood
import com.example.domain.SplitItemRow
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoBackdrop
import com.example.ui.components.PokoButton
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.formatRupiah

@Composable
fun SplitBillScreen(
    contacts: List<ContactEntity>,
    onSendReminder: (Int, String) -> Unit,
    onBack: () -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    var byItemMode by remember { mutableStateOf(false) }
    var totalInput by remember { mutableStateOf("240000") }
    val selectedIds = remember { mutableStateListOf<Int>() }
    val itemsList = remember {
        mutableStateListOf(
            SplitItemRow(1, "Ramen & Gyoza", 95_000L, null),
            SplitItemRow(2, "Matcha Latte x2", 78_000L, null),
        )
    }
    var newItemName by remember { mutableStateOf("") }
    var newItemPrice by remember { mutableStateOf("") }

    val selectedContacts = contacts.filter { selectedIds.contains(it.id) }
    val participantCount = selectedContacts.size + 1 // + user ("Kamu")

    val totalAmount = if (byItemMode) {
        itemsList.sumOf { it.price }
    } else {
        totalInput.toLongOrNull() ?: 0L
    }

    val perPersonEven = if (participantCount > 0) totalAmount / participantCount else 0L

    PokoBackdrop(showFloatingOrnaments = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Split Bill",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !byItemMode,
                            onClick = { byItemMode = false },
                            label = { Text("Bagi Rata") },
                        )
                        FilterChip(
                            selected = byItemMode,
                            onClick = { byItemMode = true },
                            label = { Text("Per Item") },
                        )
                    }
                }

                if (!byItemMode) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Total Tagihan (Rp)", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = totalInput,
                                onValueChange = { totalInput = it.filter(Char::isDigit).take(9) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    items(itemsList, key = { it.id }) { row ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(row.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = formatRupiah(row.price),
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(onClick = { itemsList.remove(row) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus item")
                                }
                            }
                        }
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Tambah Item", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newItemName,
                                    onValueChange = { newItemName = it },
                                    placeholder = { Text("Nama menu") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f),
                                )
                                OutlinedTextField(
                                    value = newItemPrice,
                                    onValueChange = { newItemPrice = it.filter(Char::isDigit).take(8) },
                                    placeholder = { Text("Harga") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val price = newItemPrice.toLongOrNull() ?: 0L
                                        if (newItemName.isNotBlank() && price > 0L) {
                                            val nextId = (itemsList.maxOfOrNull { it.id } ?: 0) + 1
                                            itemsList.add(SplitItemRow(nextId, newItemName.trim(), price, null))
                                            newItemName = ""
                                            newItemPrice = ""
                                        }
                                    },
                                color = pokoColors.lime,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = pokoColors.onLime, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah", color = pokoColors.onLime, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Pilih Teman Patungan (${selectedIds.size} dipilih + Kamu)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                items(contacts, key = { "sp_${it.id}" }) { contact ->
                    val checked = selectedIds.contains(contact.id)
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            if (checked) selectedIds.remove(contact.id) else selectedIds.add(contact.id)
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(contact.avatarColorHex)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(contact.initials, color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.titleSmall)
                                Text(contact.handle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (checked) pokoColors.lime else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (checked) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Dipilih", tint = pokoColors.onLime, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Result summary card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MascotView(mood = MascotMood.WINK, size = 60.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total: ${formatRupiah(totalAmount)} • $participantCount orang",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${formatRupiah(perPersonEven)} / orang",
                                    style = MaterialTheme.typography.headlineMedium.tabular().copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Hitungan santai, pertemanan tetap aman.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            PokoButton(
                text = "Tagih Sekarang (Simulasi)",
                useLime = true,
                enabled = selectedIds.isNotEmpty() && totalAmount > 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                onClick = {
                    onSendReminder(selectedIds.size, "${formatRupiah(perPersonEven)}/orang")
                    onBack()
                },
            )
        }
    }
}
