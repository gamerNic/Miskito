package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MiskitoDao {
    // --- Translation History ---
    @Query("SELECT * FROM translation_history ORDER BY timestamp DESC")
    fun observeHistory(): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT * FROM translation_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun observeFavoriteTranslations(): Flow<List<TranslationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: TranslationHistoryEntity): Long

    @Query("UPDATE translation_history SET isFavorite = :favorite WHERE id = :id")
    suspend fun setTranslationFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM translation_history WHERE isFavorite = 0")
    suspend fun clearNonFavoriteHistory()

    @Query("DELETE FROM translation_history")
    suspend fun clearAllHistory()

    // --- Dictionary ---
    @Query("SELECT * FROM dictionary_entries ORDER BY miskitoWord COLLATE NOCASE ASC")
    fun observeAllDictionary(): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT * FROM dictionary_entries ORDER BY miskitoWord COLLATE NOCASE ASC")
    suspend fun getAllDictionaryOnce(): List<DictionaryEntryEntity>

    @Query("SELECT * FROM dictionary_entries WHERE isFavorite = 1 ORDER BY miskitoWord COLLATE NOCASE ASC")
    fun observeFavoriteWords(): Flow<List<DictionaryEntryEntity>>

    @Query("SELECT COUNT(*) FROM dictionary_entries")
    suspend fun countDictionaryEntries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDictionaryEntry(entry: DictionaryEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDictionaryEntries(entries: List<DictionaryEntryEntity>)

    @Update
    suspend fun updateDictionaryEntry(entry: DictionaryEntryEntity)

    @Query("UPDATE dictionary_entries SET isFavorite = :favorite WHERE id = :id")
    suspend fun setDictionaryFavorite(id: Long, favorite: Boolean)

    @Query(
        "UPDATE dictionary_entries SET validationStatus = :status, validatedBy = :validator, " +
            "sourceNote = :note, updatedAt = :updatedAt WHERE id = :id"
    )
    suspend fun updateValidation(
        id: Long,
        status: String,
        validator: String,
        note: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM dictionary_entries WHERE id = :id")
    suspend fun deleteDictionaryEntryById(id: Long)
}
