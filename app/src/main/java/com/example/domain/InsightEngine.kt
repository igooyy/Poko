package com.example.domain

import com.example.data.room.TransactionEntity
import com.example.util.formatCompactRupiah
import com.example.util.formatRupiah
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Mesin insight berbasis aturan sederhana (bukan AI sungguhan).
 * Menganalisis riwayat transaksi lokal untuk membuat ringkasan,
 * grafik, dan komentar ramah dari Poko.
 */
object InsightEngine {

    private val idLocale = Locale.forLanguageTag("id-ID")

    fun compute(
        transactions: List<TransactionEntity>,
        isWeekly: Boolean,
        isNightTime: Boolean,
    ): InsightSummary {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val currentWindowStart = if (isWeekly) today.minusDays(6) else today.withDayOfMonth(1)
        val prevMonthStart = today.minusMonths(1).withDayOfMonth(1)
        val prevMonthEnd = today.withDayOfMonth(1).minusDays(1)

        val currentTx = transactions.filter { tx ->
            val d = Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate()
            !d.isBefore(currentWindowStart) && !d.isAfter(today)
        }
        val prevMonthExpense = transactions
            .filter { tx ->
                val d = Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate()
                tx.type == TransactionType.EXPENSE.name &&
                    !d.isBefore(prevMonthStart) && !d.isAfter(prevMonthEnd)
            }
            .sumOf { it.amount }

        val totalIncome = currentTx
            .filter { it.type == TransactionType.INCOME.name }
            .sumOf { it.amount }
        val expenses = currentTx.filter {
            it.type == TransactionType.EXPENSE.name && it.category != TxCategory.SAVING.name
        }
        val totalExpense = expenses.sumOf { it.amount }
        val totalSaved = currentTx
            .filter { it.category == TxCategory.SAVING.name && it.type == TransactionType.EXPENSE.name }
            .sumOf { it.amount }

        // Monthly delta comparison against previous month
        val monthExpense = transactions
            .filter { tx ->
                val d = Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate()
                tx.type == TransactionType.EXPENSE.name &&
                    tx.category != TxCategory.SAVING.name &&
                    !d.isBefore(today.withDayOfMonth(1))
            }
            .sumOf { it.amount }

        val deltaPercent = if (prevMonthExpense > 0L) {
            (((monthExpense - prevMonthExpense).toDouble() / prevMonthExpense.toDouble()) * 100.0).roundToInt()
        } else 0

        // Breakdown by category
        val grouped = expenses.groupBy { runCatching { TxCategory.valueOf(it.category) }.getOrDefault(TxCategory.FOOD) }
        val breakdown = grouped.entries
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                val pct = if (totalExpense > 0L) (sum.toFloat() / totalExpense.toFloat()) else 0f
                CategoryBreakdown(cat, sum, pct)
            }
            .sortedByDescending { it.amount }

        val topCategory = breakdown.firstOrNull()?.category
        val coffeeCount = expenses.count { it.category == TxCategory.COFFEE.name }
        val coffeeTotal = expenses.filter { it.category == TxCategory.COFFEE.name }.sumOf { it.amount }

        // Weekly bars (last 7 days)
        val weeklyBars = (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, idLocale).take(3)
            val sum = transactions
                .filter { tx ->
                    tx.type == TransactionType.EXPENSE.name &&
                        tx.category != TxCategory.SAVING.name &&
                        Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate() == date
                }
                .sumOf { it.amount }
            BarChartPoint(label, sum)
        }

        // Monthly bars (4 week buckets of current month)
        val monthlyBars = (0..3).map { weekIdx ->
            val startDay = (weekIdx * 7) + 1
            val endDay = if (weekIdx == 3) today.lengthOfMonth() else startDay + 6
            val sum = transactions
                .filter { tx ->
                    val d = Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate()
                    tx.type == TransactionType.EXPENSE.name &&
                        tx.category != TxCategory.SAVING.name &&
                        d.month == today.month &&
                        d.year == today.year &&
                        d.dayOfMonth in startDay..endDay
                }
                .sumOf { it.amount }
            BarChartPoint("M${weekIdx + 1}", sum)
        }

        // Mascot mood & witty Indonesian microcopy
        val (headline, mood) = when {
            isNightTime && totalExpense == 0L ->
                "Sudah malam, saldo aman. Saatnya istirahat bareng Poko." to MascotMood.SLEEPY
            coffeeCount >= 3 ->
                "Kopi ke-$coffeeCount minggu ini. Poko mencatat, bukan menghakimi." to MascotMood.SHOCKED
            deltaPercent <= -10 ->
                "Hemat ${kotlin.math.abs(deltaPercent)}% dari bulan lalu. Saldo aman, hati tenang." to MascotMood.PROUD
            totalSaved >= 250_000L ->
                "Nabung ${formatCompactRupiah(totalSaved)}! Poko ikut senyum lebar nih." to MascotMood.HAPPY
            deltaPercent >= 18 ->
                "Pengeluaran naik $deltaPercent% dibanding bulan lalu. Yuk rem tipis-tipis!" to MascotMood.SHOCKED
            isNightTime ->
                "Hari panjang ya? Cek pengeluaran sebentar lalu tidur nyenyak." to MascotMood.SLEEPY
            else ->
                "Saldo aman, hati tenang. Ritme jajanmu masih terkendali." to MascotMood.HAPPY
        }

        // 3 rule-based advices from Poko
        val advices = mutableListOf<PokoAdvice>()
        if (coffeeTotal > 0L) {
            advices += PokoAdvice(
                title = "Jajan Kopi Terdeteksi",
                body = "Kamu sudah menghabiskan ${formatRupiah(coffeeTotal)} di kategori Kopi & Snack. Coba seduh di rumah 2x seminggu untuk hemat ~${formatRupiah((coffeeTotal * 0.35).toLong())}.",
                tag = "Kopi & Snack",
                mood = if (coffeeCount >= 3) MascotMood.SHOCKED else MascotMood.WINK,
            )
        } else {
            advices += PokoAdvice(
                title = "Bebas Impulse Coffee!",
                body = "Belum ada transaksi kopi di periode ini. Kalau memang tidak butuh, alihkan Rp35.000 ke Kantong Liburan yuk.",
                tag = "Hemat",
                mood = MascotMood.PROUD,
            )
        }

        if (topCategory != null) {
            val topAmount = breakdown.first().amount
            val topPct = (breakdown.first().percent * 100).roundToInt()
            advices += PokoAdvice(
                title = "Kategori Terbesar: ${topCategory.labelId}",
                body = "${formatRupiah(topAmount)} ($topPct% dari total keluar) lari ke ${topCategory.labelId}. Tetapkan batas mingguan biar kantong tetap napas lega.",
                tag = "Fokus",
                mood = MascotMood.THINKING,
            )
        } else {
            advices += PokoAdvice(
                title = "Mulai Catat Arus Kas",
                body = "Coba transaksi QRIS atau Transfer demo agar Poko bisa menyusun strategi hemat otomatis buatmu.",
                tag = "Tips",
                mood = MascotMood.HAPPY,
            )
        }

        if (totalSaved > 0L) {
            advices += PokoAdvice(
                title = "Ritme Nabung Keren!",
                body = "Total ${formatRupiah(totalSaved)} sudah masuk ke Kantong tabunganmu. Pertahankan kebiasaan sisihkan dana di awal minggu.",
                tag = "Kantong",
                mood = MascotMood.EXCITED,
            )
        } else {
            val suggested = ((totalIncome * 0.15).toLong()).coerceAtLeast(50_000L)
            advices += PokoAdvice(
                title = "Sisihkan 15% Sekarang",
                body = "Coba pindahkan ${formatRupiah(suggested)} ke Kantong Dana Darurat. Kecil di awal, super lega di akhir bulan.",
                tag = "Tabungan",
                mood = MascotMood.HAPPY,
            )
        }

        return InsightSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            prevMonthExpense = prevMonthExpense,
            deltaPercent = deltaPercent,
            topCategory = topCategory,
            headlineComment = headline,
            mood = mood,
            categoryBreakdown = breakdown,
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            advices = advices.take(3),
        )
    }
}
