package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.room.AccountEntity
import com.example.data.room.ContactEntity
import com.example.data.room.PocketEntity
import com.example.data.room.PokoDatabase
import com.example.data.room.TransactionEntity
import com.example.data.seed.SeedData
import com.example.domain.PocketTheme
import com.example.domain.TransactionType
import com.example.domain.TxCategory
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class PokoRepository(private val db: PokoDatabase) {

    val accountFlow: Flow<AccountEntity?> = db.accountDao().observeAccount()
    val transactionsFlow: Flow<List<TransactionEntity>> = db.transactionDao().observeAll()
    val contactsFlow: Flow<List<ContactEntity>> = db.contactDao().observeAll()
    val pocketsFlow: Flow<List<PocketEntity>> = db.pocketDao().observeAll()

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (db.accountDao().getAccount() == null) {
                db.accountDao().upsert(SeedData.defaultAccount())
                db.contactDao().insertAll(SeedData.defaultContacts())
                db.pocketDao().insertAll(SeedData.defaultPockets())
                db.transactionDao().insertAll(SeedData.defaultTransactions())
            }
        }
    }

    suspend fun resetDemoData() {
        db.withTransaction {
            db.accountDao().clear()
            db.transactionDao().clear()
            db.contactDao().clear()
            db.pocketDao().clear()
            db.accountDao().upsert(SeedData.defaultAccount())
            db.contactDao().insertAll(SeedData.defaultContacts())
            db.pocketDao().insertAll(SeedData.defaultPockets())
            db.transactionDao().insertAll(SeedData.defaultTransactions())
        }
    }

    private fun generateRefId(): String = "PKO${Random.nextInt(10000, 99999)}"

    suspend fun executeTransfer(
        contact: ContactEntity,
        amount: Long,
        note: String,
        sticker: String,
    ): Result<TransactionEntity> {
        return try {
            var createdTx: TransactionEntity? = null
            db.withTransaction {
                val acc = db.accountDao().getAccount() ?: error("Akun demo tidak ditemukan")
                if (amount <= 0L) error("Nominal tidak valid")
                if (amount > acc.balance) error("Saldo utama tidak cukup")

                db.accountDao().upsert(acc.copy(balance = acc.balance - amount))
                val tx = TransactionEntity(
                    title = "Transfer ke ${contact.name}",
                    subtitle = "${contact.bankName} • ${contact.handle}",
                    amount = amount,
                    type = TransactionType.EXPENSE.name,
                    category = TxCategory.TRANSFER.name,
                    timestamp = System.currentTimeMillis(),
                    note = note.ifBlank { "Transfer cepat lewat Poko" },
                    sticker = sticker,
                    refId = generateRefId(),
                    counterparty = contact.name,
                )
                val id = db.transactionDao().insert(tx)
                createdTx = tx.copy(id = id.toInt())
            }
            Result.success(createdTx!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun executeTopUp(amount: Long, source: String = "Virtual Account Demo"): Result<TransactionEntity> {
        return try {
            var createdTx: TransactionEntity? = null
            db.withTransaction {
                val acc = db.accountDao().getAccount() ?: error("Akun demo tidak ditemukan")
                if (amount <= 0L) error("Nominal tidak valid")
                db.accountDao().upsert(acc.copy(balance = acc.balance + amount))
                val tx = TransactionEntity(
                    title = "Top Up Saldo",
                    subtitle = source,
                    amount = amount,
                    type = TransactionType.INCOME.name,
                    category = TxCategory.TOP_UP.name,
                    timestamp = System.currentTimeMillis(),
                    note = "Top up simulasi berhasil",
                    sticker = "⚡",
                    refId = generateRefId(),
                    counterparty = source,
                )
                val id = db.transactionDao().insert(tx)
                createdTx = tx.copy(id = id.toInt())
            }
            Result.success(createdTx!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun executeQrisPayment(
        merchantName: String,
        merchantArea: String,
        category: TxCategory,
        amount: Long,
    ): Result<TransactionEntity> {
        return try {
            var createdTx: TransactionEntity? = null
            db.withTransaction {
                val acc = db.accountDao().getAccount() ?: error("Akun demo tidak ditemukan")
                if (amount <= 0L) error("Nominal tidak valid")
                if (amount > acc.balance) error("Saldo utama tidak cukup")

                db.accountDao().upsert(acc.copy(balance = acc.balance - amount))
                val tx = TransactionEntity(
                    title = merchantName,
                    subtitle = "QRIS • $merchantArea",
                    amount = amount,
                    type = TransactionType.EXPENSE.name,
                    category = category.name,
                    timestamp = System.currentTimeMillis(),
                    note = "Pembayaran QRIS simulasi",
                    sticker = if (category == TxCategory.COFFEE) "☕" else "📲",
                    refId = generateRefId(),
                    counterparty = merchantName,
                )
                val id = db.transactionDao().insert(tx)
                createdTx = tx.copy(id = id.toInt())
            }
            Result.success(createdTx!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun depositToPocket(pocketId: Int, amount: Long): Result<Boolean> {
        return try {
            var hitTarget = false
            db.withTransaction {
                val acc = db.accountDao().getAccount() ?: error("Akun tidak ditemukan")
                val pocket = db.pocketDao().getById(pocketId) ?: error("Kantong tidak ditemukan")
                if (amount <= 0L) error("Nominal tidak valid")
                if (amount > acc.balance) error("Saldo utama tidak cukup")

                val wasComplete = pocket.currentAmount >= pocket.targetAmount
                val newPocketAmount = pocket.currentAmount + amount
                hitTarget = !wasComplete && newPocketAmount >= pocket.targetAmount

                db.accountDao().upsert(acc.copy(balance = acc.balance - amount))
                db.pocketDao().update(pocket.copy(currentAmount = newPocketAmount))
                db.transactionDao().insert(
                    TransactionEntity(
                        title = "Isi ${pocket.name}",
                        subtitle = "Saldo Utama → Kantong",
                        amount = amount,
                        type = TransactionType.EXPENSE.name,
                        category = TxCategory.SAVING.name,
                        timestamp = System.currentTimeMillis(),
                        note = if (hitTarget) "Target tercapai! Keren banget!" else "Nabung pelan-pelan pasti sampai",
                        sticker = if (hitTarget) "🎉" else "🌱",
                        refId = generateRefId(),
                        counterparty = pocket.name,
                    )
                )
            }
            Result.success(hitTarget)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun withdrawFromPocket(pocketId: Int, amount: Long): Result<Unit> {
        return try {
            db.withTransaction {
                val acc = db.accountDao().getAccount() ?: error("Akun tidak ditemukan")
                val pocket = db.pocketDao().getById(pocketId) ?: error("Kantong tidak ditemukan")
                if (amount <= 0L) error("Nominal tidak valid")
                if (amount > pocket.currentAmount) error("Saldo kantong tidak cukup")

                db.accountDao().upsert(acc.copy(balance = acc.balance + amount))
                db.pocketDao().update(pocket.copy(currentAmount = pocket.currentAmount - amount))
                db.transactionDao().insert(
                    TransactionEntity(
                        title = "Tarik ${pocket.name}",
                        subtitle = "Kantong → Saldo Utama",
                        amount = amount,
                        type = TransactionType.INCOME.name,
                        category = TxCategory.SAVING.name,
                        timestamp = System.currentTimeMillis(),
                        note = "Dana ditarik ke saldo utama",
                        sticker = "💸",
                        refId = generateRefId(),
                        counterparty = pocket.name,
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPocket(name: String, theme: PocketTheme, targetAmount: Long) {
        db.pocketDao().insert(
            PocketEntity(
                name = name.trim(),
                themeKey = theme.name,
                targetAmount = targetAmount.coerceAtLeast(50_000L),
                currentAmount = 0L,
                targetDateLabel = "Fleksibel",
            )
        )
    }

    suspend fun deletePocket(pocketId: Int) {
        db.withTransaction {
            val pocket = db.pocketDao().getById(pocketId) ?: return@withTransaction
            if (pocket.currentAmount > 0L) {
                val acc = db.accountDao().getAccount()
                if (acc != null) {
                    db.accountDao().upsert(acc.copy(balance = acc.balance + pocket.currentAmount))
                }
            }
            db.pocketDao().deleteById(pocketId)
        }
    }
}
