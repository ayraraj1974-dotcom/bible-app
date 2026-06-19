package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM verse_progress")
    fun getVerseProgressList(): Flow<List<VerseProgress>>

    @Query("SELECT * FROM verse_progress WHERE verseId = :verseId")
    suspend fun getVerseProgress(verseId: String): VerseProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVerseProgress(progress: VerseProgress)

    @Query("SELECT * FROM character_progress")
    fun getCharacterProgressList(): Flow<List<CharacterProgress>>

    @Query("SELECT * FROM character_progress WHERE characterId = :characterId")
    suspend fun getCharacterProgress(characterId: String): CharacterProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCharacterProgress(progress: CharacterProgress)

    @Query("SELECT * FROM quiz_result ORDER BY timestamp DESC")
    fun getQuizResults(): Flow<List<QuizResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQuizResult(result: QuizResult)

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun getJournalEntries(): Flow<List<JournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveJournalEntry(entry: JournalEntry)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalEntry(id: Int)
}
