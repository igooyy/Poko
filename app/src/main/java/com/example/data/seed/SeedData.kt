package com.example.data.seed

import com.example.data.room.AccountEntity
import com.example.data.room.ContactEntity
import com.example.data.room.PocketEntity
import com.example.data.room.TransactionEntity
import com.example.domain.PocketTheme
import com.example.domain.QrisMerchant
import com.example.domain.TransactionType
import com.example.domain.TxCategory
import java.time.LocalDate
import java.time.ZoneId

object SeedData {

    fun defaultAccount(): AccountEntity = AccountEntity(
        id = 1,
        ownerName = "Nadia Putri",
        cardLastFour = "4829",
        balance = 4_850_000L,
        accountNumber = "9012 4401 4829",
    )

    fun defaultContacts(): List<ContactEntity> = listOf(
        ContactEntity(name = "Raka Pratama", handle = "@rakapratama", bankName = "Poko", avatarColorHex = 0xFF7048FF, initials = "RP", isFavorite = true),
        ContactEntity(name = "Nisa Amelia", handle = "@nisa.am", bankName = "Poko", avatarColorHex = 0xFFFF5C93, initials = "NA", isFavorite = true),
        ContactEntity(name = "Bima Santoso", handle = "@bimasan", bankName = "Bank Sentra", avatarColorHex = 0xFF28B5E1, initials = "BS", isFavorite = true),
        ContactEntity(name = "Tari Kusuma", handle = "@tarikusuma", bankName = "Poko", avatarColorHex = 0xFF14B88A, initials = "TK", isFavorite = false),
        ContactEntity(name = "Dito Mahendra", handle = "@ditom", bankName = "NusaBank", avatarColorHex = 0xFFF2B705, initials = "DM", isFavorite = false),
        ContactEntity(name = "Clara Wijaya", handle = "@clarawj", bankName = "Poko", avatarColorHex = 0xFFFF7A59, initials = "CW", isFavorite = true),
        ContactEntity(name = "Fajar Hidayat", handle = "@fajarh", bankName = "Bank Karya", avatarColorHex = 0xFF9A66FF, initials = "FH", isFavorite = false),
        ContactEntity(name = "Salma Nur", handle = "@salmanur", bankName = "Poko", avatarColorHex = 0xFF57C983, initials = "SN", isFavorite = false),
    )

    fun defaultPockets(): List<PocketEntity> = listOf(
        PocketEntity(
            name = "Liburan Bali",
            themeKey = PocketTheme.TRAVEL.name,
            targetAmount = 5_000_000L,
            currentAmount = 3_450_000L,
            targetDateLabel = "Agustus 2027",
        ),
        PocketEntity(
            name = "Upgrade Gadget",
            themeKey = PocketTheme.GADGET.name,
            targetAmount = 8_500_000L,
            currentAmount = 2_900_000L,
            targetDateLabel = "Desember 2027",
        ),
        PocketEntity(
            name = "Dana Darurat",
            themeKey = PocketTheme.EMERGENCY.name,
            targetAmount = 10_000_000L,
            currentAmount = 6_200_000L,
            targetDateLabel = "Target Tenang",
        ),
        PocketEntity(
            name = "Konser Akhir Tahun",
            themeKey = PocketTheme.FUN.name,
            targetAmount = 1_500_000L,
            currentAmount = 1_350_000L,
            targetDateLabel = "November 2027",
        ),
    )

    val simulatedMerchants: List<QrisMerchant> = listOf(
        QrisMerchant("m1", "Kopi Tuku Kemang", "Jakarta Selatan", TxCategory.COFFEE, 32_000L, "ID102003948101"),
        QrisMerchant("m2", "Bakmi GM Blok M", "Jakarta Selatan", TxCategory.FOOD, 58_000L, "ID102003948222"),
        QrisMerchant("m3", "Gramedia Matraman", "Jakarta Timur", TxCategory.SHOPPING, 125_000L, "ID102003948333"),
        QrisMerchant("m4", "KRL Commuter Line", "Stasiun Sudirman", TxCategory.TRANSPORT, 15_000L, "ID102003948444"),
    )

    fun defaultTransactions(): List<TransactionEntity> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        fun at(daysAgo: Long, hour: Int, minute: Int): Long {
            return today.minusDays(daysAgo)
                .atTime(hour, minute)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()
        }

        return listOf(
            // Today
            TransactionEntity(
                title = "Kopi Kenangan Senopati",
                subtitle = "QRIS • Kopi & Snack",
                amount = 34_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.COFFEE.name,
                timestamp = at(0, 10, 15),
                note = "Es kopi susu mantan less sugar",
                sticker = "☕",
                refId = "PKO90412",
                counterparty = "Kopi Kenangan",
            ),
            TransactionEntity(
                title = "Warteg Bahari Modern",
                subtitle = "QRIS • Makan",
                amount = 28_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.FOOD.name,
                timestamp = at(0, 12, 42),
                note = "Makan siang komplit",
                sticker = "🍱",
                refId = "PKO90418",
                counterparty = "Warteg Bahari",
            ),
            // Yesterday
            TransactionEntity(
                title = "Matcha Latte Fore",
                subtitle = "QRIS • Kopi & Snack",
                amount = 41_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.COFFEE.name,
                timestamp = at(1, 16, 20),
                note = "Nugas sore biar fokus",
                sticker = "🍵",
                refId = "PKO90371",
                counterparty = "Fore Coffee",
            ),
            TransactionEntity(
                title = "Transfer dari Raka Pratama",
                subtitle = "Split bill ramen kemarin",
                amount = 85_000L,
                type = TransactionType.INCOME.name,
                category = TxCategory.TRANSFER.name,
                timestamp = at(1, 19, 5),
                note = "Makasih ya udah talangin!",
                sticker = "🍜",
                refId = "PKO90380",
                counterparty = "Raka Pratama",
            ),
            TransactionEntity(
                title = "Ojek Online",
                subtitle = "Pulang kantor",
                amount = 24_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.TRANSPORT.name,
                timestamp = at(1, 20, 10),
                note = "Macet tipis Sudirman",
                sticker = "🛵",
                refId = "PKO90392",
                counterparty = "Transport Online",
            ),
            // 2-5 days ago
            TransactionEntity(
                title = "Es Kopi Susu Tuku",
                subtitle = "QRIS • Kopi & Snack",
                amount = 26_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.COFFEE.name,
                timestamp = at(2, 9, 30),
                note = "Ngopi pagi sebelum rapat",
                sticker = "☕",
                refId = "PKO90295",
                counterparty = "Kopi Tuku",
            ),
            TransactionEntity(
                title = "Isi Kantong Liburan Bali",
                subtitle = "Setoran otomatis",
                amount = 300_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.SAVING.name,
                timestamp = at(2, 11, 0),
                note = "Selangkah lebih dekat ke Ubud!",
                sticker = "🌴",
                refId = "PKO90299",
                counterparty = "Kantong Liburan Bali",
            ),
            TransactionEntity(
                title = "Bioskop XXI Grand Indo",
                subtitle = "2 tiket nonton weekend",
                amount = 110_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.FUN.name,
                timestamp = at(3, 18, 45),
                note = "Self reward akhir pekan",
                sticker = "🎬",
                refId = "PKO90211",
                counterparty = "XXI Cinema",
            ),
            TransactionEntity(
                title = "Transfer ke Nisa Amelia",
                subtitle = "Kado ultah bareng",
                amount = 150_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.TRANSFER.name,
                timestamp = at(4, 14, 10),
                note = "Patungan kue & kado",
                sticker = "🎁",
                refId = "PKO90144",
                counterparty = "Nisa Amelia",
            ),
            TransactionEntity(
                title = "Gaji & Uang Saku Demo",
                subtitle = "Top Up Bulanan",
                amount = 4_500_000L,
                type = TransactionType.INCOME.name,
                category = TxCategory.TOP_UP.name,
                timestamp = at(5, 8, 5),
                note = "Saldo awal bulan fiktif",
                sticker = "✨",
                refId = "PKO90101",
                counterparty = "Poko Payroll Demo",
            ),
            TransactionEntity(
                title = "Paket Data & Internet",
                subtitle = "Tagihan Bulanan",
                amount = 149_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.BILLS.name,
                timestamp = at(6, 13, 25),
                note = "Kuota 50GB aman sebulan",
                sticker = "📱",
                refId = "PKO90088",
                counterparty = "Telko Demo",
            ),
            TransactionEntity(
                title = "Uniqlo Pondok Indah",
                subtitle = "Belanja baju santai",
                amount = 299_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.SHOPPING.name,
                timestamp = at(9, 17, 40),
                note = "Kaos basic diskon!",
                sticker = "🛍️",
                refId = "PKO89912",
                counterparty = "Uniqlo Demo",
            ),
            TransactionEntity(
                title = "Listrik & Token Kos",
                subtitle = "Tagihan Bulanan",
                amount = 200_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.BILLS.name,
                timestamp = at(12, 10, 0),
                note = "Biar AC tetap dingin",
                sticker = "⚡",
                refId = "PKO89801",
                counterparty = "Listrik Demo",
            ),
            TransactionEntity(
                title = "Sushi Tei Bareng Tim",
                subtitle = "Makan malam",
                amount = 165_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.FOOD.name,
                timestamp = at(14, 20, 15),
                note = "Abis sprint selesai",
                sticker = "🍣",
                refId = "PKO89742",
                counterparty = "Sushi Tei",
            ),
            // Previous month (for comparison chart)
            TransactionEntity(
                title = "Belanja Skincare",
                subtitle = "Bulan lalu",
                amount = 420_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.SHOPPING.name,
                timestamp = at(32, 15, 20),
                note = "Restock bulanan",
                sticker = "🧴",
                refId = "PKO88101",
                counterparty = "Sociolla Demo",
            ),
            TransactionEntity(
                title = "Makan & Nongkrong",
                subtitle = "Bulan lalu",
                amount = 540_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.FOOD.name,
                timestamp = at(36, 19, 30),
                note = "Akumulasi makan luar",
                sticker = "🍔",
                refId = "PKO88076",
                counterparty = "Kuliner Demo",
            ),
            TransactionEntity(
                title = "Transport & Parkir",
                subtitle = "Bulan lalu",
                amount = 210_000L,
                type = TransactionType.EXPENSE.name,
                category = TxCategory.TRANSPORT.name,
                timestamp = at(39, 8, 50),
                note = "KRL & ojek online",
                sticker = "🚆",
                refId = "PKO88015",
                counterparty = "Transport Demo",
            ),
        )
    }
}
