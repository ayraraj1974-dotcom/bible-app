package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "verse_progress")
data class VerseProgress(
    @PrimaryKey val verseId: String,
    val isMemorized: Boolean = false,
    val highestUnscrambleScore: Int = 0,
    val studyCount: Int = 0,
    val lastStudied: Long = System.currentTimeMillis()
)

@Entity(tableName = "character_progress")
data class CharacterProgress(
    @PrimaryKey val characterId: String,
    val isRead: Boolean = false,
    val readCount: Int = 0,
    val lastRead: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "quiz_result")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizId: String,
    val quizTitle: String,
    val score: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val storyName: String,
    val noteText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val verseReference: String = ""
)

