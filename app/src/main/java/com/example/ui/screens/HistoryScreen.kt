package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.room.TransactionEntity
import com.example.domain.MascotMood
import com.example.domain.TxCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.components.TransactionItem
import com.example.ui.theme.LocalPokoColors
import com.example.util.LocalIsEnglish
import com.example.util.formatDayHeader
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private enum class DateRangeFilter(val label: String) {
    ALL("Semua"),
    WEEK("7 Hari"),
    MONTH("Bulan Ini"),
}

@Composable
fun HistoryScreen(
    transactions: List<TransactionEntity>,
    onInspectTransaction: (TransactionEntity) -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val isEnglish = LocalIsEnglish.current

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TxCategory?>(null) }
    var dateFilter by remember { mutableStateOf(DateRangeFilter.ALL) }

    val grouped by remember(transactions, query, selectedCategory, dateFilter, isEnglish) {
        derivedStateOf {
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            transactions.filter { tx ->
                val matchesQuery = query.isBlank() ||
                    tx.title.contains(query, ignoreCase = true) ||
                    tx.subtitle.contains(query, ignoreCase = true) ||
                    tx.note.contains(query, ignoreCase = true)
                val matchesCat = selectedCategory == null || tx.category == selectedCategory!!.name
                val d = Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate()
                val matchesDate = when (dateFilter) {
                    DateRangeFilter.ALL -> true
                    DateRangeFilter.WEEK -> !d.isBefore(today.minusDays(6))
                    DateRangeFilter.MONTH -> d.month == today.month && d.year == today.year
                }
                matchesQuery && matchesCat && matchesDate
            }.groupBy { formatDayHeader(it.timestamp, isEnglish) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hist_header") {
            Text(
                text = if (isEnglish) "History" else "Riwayat",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item(key = "hist_search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (isEnglish) "Search transactions..." else "Cari transaksi, catatan...") },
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

        item(key = "hist_date_filters") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateRangeFilter.entries.forEach { df ->
                    FilterChip(
                        selected = dateFilter == df,
                        onClick = { dateFilter = df },
                        label = { Text(df.label) },
                    )
                }
            }
        }

        item(key = "hist_cat_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Semua") },
                    )
                }
                items(TxCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label(isEnglish)) },
                    )
                }
            }
        }

        if (grouped.isEmpty()) {
            item(key = "hist_empty") {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MascotView(mood = MascotMood.THINKING, size = 80.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Nggak ketemu transaksi yang cocok.",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Coba ubah filter kategori atau tanggal ya.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            grouped.forEach { (dayLabel, list) ->
                item(key = "day_$dayLabel") {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
                    ) {
                        list.forEach { tx ->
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
}
