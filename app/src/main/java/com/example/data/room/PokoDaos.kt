package com.example.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM account WHERE id = 1")
    fun observeAccount(): Flow<AccountEntity?>

    @Query("SELECT * FROM account WHERE id = 1")
    suspend fun getAccount(): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Query("DELETE FROM account")
    suspend fun clear()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<TransactionEntity>)

    @Query("DELETE FROM transactions")
    suspend fun clear()
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY isFavorite DESC, name ASC")
    fun observeAll(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<ContactEntity>)

    @Query("DELETE FROM contacts")
    suspend fun clear()
}

@Dao
interface PocketDao {
    @Query("SELECT * FROM pockets ORDER BY id ASC")
    fun observeAll(): Flow<List<PocketEntity>>

    @Query("SELECT * FROM pockets WHERE id = :id")
    suspend fun getById(id: Int): PocketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pocket: PocketEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<PocketEntity>)

    @Update
    suspend fun update(pocket: PocketEntity)

    @Query("DELETE FROM pockets WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM pockets")
    suspend fun clear()
}
