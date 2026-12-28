package com.bengalbytes.calpro.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TapeEntryDao {
    @Query("SELECT * FROM tape_entries ORDER BY isPinned DESC, timestamp DESC")
    fun getAllTapeEntries(): Flow<List<TapeEntryEntity>>

    @Query("SELECT * FROM tape_entries WHERE expression LIKE '%' || :query || '%' OR result LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchTapeEntries(query: String): Flow<List<TapeEntryEntity>>

    @Query("SELECT * FROM tape_entries ORDER BY timestamp DESC LIMIT 5")
    fun getRecentTapeEntries(): Flow<List<TapeEntryEntity>>

    @Query("SELECT * FROM tape_entries ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestTapeEntry(): TapeEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TapeEntryEntity): Long

    @Update
    suspend fun update(entry: TapeEntryEntity)

    @Delete
    suspend fun delete(entry: TapeEntryEntity)

    @Query("DELETE FROM tape_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM tape_entries")
    suspend fun deleteAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY status ASC, dueDate ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status = 'OPEN' ORDER BY dueDate ASC")
    fun getOpenTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}

@Dao
interface CurrencyRateDao {
    @Query("SELECT * FROM currency_rates")
    fun getAllRates(): Flow<List<CurrencyRateEntity>>

    @Query("SELECT * FROM currency_rates WHERE code = :code")
    suspend fun getRate(code: String): CurrencyRateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: List<CurrencyRateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rate: CurrencyRateEntity)
}

@Dao
interface SavedSolutionDao {
    @Query("SELECT * FROM saved_solutions ORDER BY timestamp DESC")
    fun getAllSavedSolutions(): Flow<List<SavedSolutionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(solution: SavedSolutionEntity): Long

    @Delete
    suspend fun delete(solution: SavedSolutionEntity)
}

@Dao
interface FieldProfileDao {
    @Query("SELECT * FROM field_profiles ORDER BY name ASC")
    fun getAllFields(): Flow<List<FieldProfileEntity>>

    @Query("SELECT * FROM field_profiles WHERE id = :id")
    suspend fun getFieldById(id: Long): FieldProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(field: FieldProfileEntity): Long

    @Delete
    suspend fun delete(field: FieldProfileEntity)
}

@Dao
interface FarmLogDao {
    @Query("SELECT * FROM farm_log_entries ORDER BY timestamp DESC")
    fun getAllLogEntries(): Flow<List<FarmLogEntity>>

    @Query("SELECT * FROM farm_log_entries WHERE fieldId = :fieldId ORDER BY timestamp DESC")
    fun getLogsForField(fieldId: Long): Flow<List<FarmLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FarmLogEntity): Long

    @Delete
    suspend fun delete(log: FarmLogEntity)
}
