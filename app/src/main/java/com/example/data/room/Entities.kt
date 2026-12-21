package com.example.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account")
data class AccountEntity(
    @PrimaryKey val id: Int = 1,
    val ownerName: String,
    val cardLastFour: String,
    val balance: Long,
    val accountNumber: String,
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val type: String, // INCOME | EXPENSE
    val category: String, // TxCategory name
    val timestamp: Long,
    val note: String = "",
    val sticker: String = "",
    val refId: String = "",
    val counterparty: String = "",
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val handle: String,
    val bankName: String,
    val avatarColorHex: Long,
    val initials: String,
    val isFavorite: Boolean = false,
)

@Entity(tableName = "pockets")
data class PocketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val themeKey: String, // PocketTheme name
    val targetAmount: Long,
    val currentAmount: Long,
    val targetDateLabel: String,
)
