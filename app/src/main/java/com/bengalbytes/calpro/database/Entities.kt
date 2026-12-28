package com.bengalbytes.calpro.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tape_entries",
    indices = [Index("timestamp"), Index("isPinned")]
)
data class TapeEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String? = null,
    val isPinned: Boolean = false,
    val sourceTool: String? = null
)

@Entity(
    tableName = "tasks",
    indices = [Index("status"), Index("dueDate")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: String? = null,
    val currency: String? = "USD",
    val dueDate: String? = null,
    val dueTime: String? = null,
    val repeatRule: String = "NONE", // NONE, WEEKLY, MONTHLY, YEARLY
    val category: String = "BILL",  // BILL, PAYMENT, RENEWAL, WARRANTY, TASK
    val source: String = "Typed",
    val status: String = "OPEN"     // OPEN, DONE, SNOOZED
)

@Entity(tableName = "currency_rates")
data class CurrencyRateEntity(
    @PrimaryKey val code: String,
    val rate: String,
    val baseCurrency: String = "USD",
    val rateDate: String,
    val lastUpdatedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_solutions")
data class SavedSolutionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val solutionType: String,
    val title: String,
    val inputJson: String,
    val resultJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
