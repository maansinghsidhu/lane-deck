package com.northfield.lanedeck.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LaneDeckDao {
    @Query("SELECT * FROM swim_set_decks ORDER BY isActive DESC, createdAtEpochMs DESC")
    fun observeDecks(): Flow<List<SwimSetDeckEntity>>

    @Query("SELECT * FROM swim_set_decks ORDER BY isActive DESC, createdAtEpochMs DESC")
    suspend fun getAllDecks(): List<SwimSetDeckEntity>

    @Query("SELECT COUNT(*) FROM swim_set_decks")
    suspend fun countDecks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeck(entity: SwimSetDeckEntity)

    @Query("UPDATE swim_set_decks SET isActive = 0")
    suspend fun clearActiveDecks()

    @Query("UPDATE swim_set_decks SET isActive = 1 WHERE id = :deckId")
    suspend fun markDeckActive(deckId: String)

    @Transaction
    suspend fun setActiveDeck(deckId: String) {
        clearActiveDecks()
        markDeckActive(deckId)
    }

    @Query("DELETE FROM swim_set_decks WHERE id = :deckId")
    suspend fun deleteDeck(deckId: String)

    @Query("SELECT * FROM css_tests ORDER BY recordedAtEpochMs DESC LIMIT 200")
    fun observeCssTests(): Flow<List<CssTestEntity>>

    @Query("SELECT * FROM css_tests ORDER BY recordedAtEpochMs DESC LIMIT 200")
    suspend fun getAllCssTests(): List<CssTestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCssTest(entity: CssTestEntity)

    @Query("DELETE FROM css_tests WHERE id = :id")
    suspend fun deleteCssTest(id: String)

    @Query("SELECT * FROM swolf_logs ORDER BY recordedAtEpochMs DESC LIMIT 200")
    fun observeSwolfLogs(): Flow<List<SwolfLogEntity>>

    @Query("SELECT * FROM swolf_logs ORDER BY recordedAtEpochMs DESC LIMIT 200")
    suspend fun getAllSwolfLogs(): List<SwolfLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwolfLog(entity: SwolfLogEntity)

    @Query("DELETE FROM swolf_logs WHERE id = :id")
    suspend fun deleteSwolfLog(id: String)
}
