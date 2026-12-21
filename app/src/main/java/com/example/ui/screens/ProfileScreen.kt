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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.preferences.UserPreferences
import com.example.data.room.AccountEntity
import com.example.domain.AppLanguage
import com.example.domain.MascotMood
import com.example.domain.ThemeMode
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.PokoButton
import com.example.ui.theme.LocalPokoColors

@Composable
fun ProfileScreen(
    account: AccountEntity?,
    prefs: UserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onUpdatePin: (String) -> Unit,
    onResetDemoData: () -> Unit,
    onLockApp: () -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val isEnglish = prefs.language == AppLanguage.EN

    var showChangePinDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = if (isEnglish) "Profile" else "Profil",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // User identity card + clear demo notice
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (account?.ownerName ?: "NP").split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = account?.ownerName ?: "Nadia Putri",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "Rekening Demo: ${account?.accountNumber ?: "9012 4401 4829"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .background(pokoColors.lime, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.demo_disclaimer),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = pokoColors.onLime,
                            )
                        }
                    }
                }
            }
        }

        // Theme selector
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEnglish) "Appearance Theme" else "Tema Tampilan",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.label(isEnglish)) },
                        )
                    }
                }
            }
        }

        // Language selector
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEnglish) "Display Language" else "Bahasa Tampilan",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = prefs.language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.label) },
                        )
                    }
                }
            }
        }

        // Motion & Haptics
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SettingToggleRow(
                    title = if (isEnglish) "Reduce Animations" else "Kurangi Animasi",
                    subtitle = "Cocok untuk tampilan lebih tenang & hemat baterai",
                    checked = prefs.reduceMotion,
                    onCheckedChange = onReduceMotionChange,
                )
                Spacer(Modifier.height(12.dp))
                SettingToggleRow(
                    title = if (isEnglish) "Haptic Feedback" else "Getaran Sentuh (Haptic)",
                    subtitle = "Getar halus saat menekan tombol & keypad",
                    checked = prefs.hapticsEnabled,
                    onCheckedChange = onHapticsChange,
                )
            }
        }

        // Security & Demo Actions
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showChangePinDialog = true }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ganti PIN Demo", style = MaterialTheme.typography.titleSmall)
                        Text("PIN aktif saat ini: ${prefs.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showResetDialog = true }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reset Data Demo", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                        Text("Kembalikan saldo, kantong, & riwayat awal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showAboutDialog = true },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MascotView(mood = MascotMood.HAPPY, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Tentang Poko", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "Versi 1.0 • Prototipe demo lokal tanpa transaksi asli",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            PokoButton(
                text = "Kunci Aplikasi",
                modifier = Modifier.fillMaxWidth(),
                onClick = onLockApp,
            )
        }
    }

    if (showChangePinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text("Ganti PIN Demo") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter(Char::isDigit).take(6) },
                    label = { Text("PIN 6 digit baru") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
            },
            confirmButton = {
                PokoButton(
                    text = "Simpan",
                    useLime = true,
                    enabled = newPin.length == 6,
                    onClick = {
                        onUpdatePin(newPin)
                        showChangePinDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) { Text("Batal") }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Data Demo?") },
            text = { Text("Semua perubahan saldo, transaksi baru, dan kantong tambahan akan dikembalikan ke data awal.") },
            confirmButton = {
                PokoButton(
                    text = "Ya, Reset",
                    onClick = {
                        onResetDemoData()
                        showResetDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Batal") }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Poko • Dompet Demo") },
            text = {
                Text(
                    "Poko adalah prototipe aplikasi dompet digital dan bank untuk anak muda Indonesia. " +
                        "Semua saldo, kontak, transaksi, pemindaian QRIS, dan bukti transfer bersifat fiktif " +
                        "serta disimpan lokal di perangkat (Room & DataStore) tanpa koneksi jaringan."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Tutup") }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
