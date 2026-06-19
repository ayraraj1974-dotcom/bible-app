package com.example.data.repository

import com.example.data.*
import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class BibleRepository(private val progressDao: ProgressDao) {

    // Exposure of static assets
    val verses: List<MemoryVerse> = StaticData.memoryVerses
    val characters: List<BibleCharacter> = StaticData.characters
    val doctrines: List<Doctrine> = StaticData.doctrines
    val quizzes: List<QuizSet> = StaticData.quizzes
    val songs: List<CcmSong> = StaticData.songs

    // Exposure of local progress/scores from database
    val verseProgress: Flow<List<VerseProgress>> = progressDao.getVerseProgressList()
    val characterProgress: Flow<List<CharacterProgress>> = progressDao.getCharacterProgressList()
    val quizResults: Flow<List<QuizResult>> = progressDao.getQuizResults()

    suspend fun saveVerseProgress(verseId: String, isMemorized: Boolean, score: Int) {
        val currentProgress = progressDao.getVerseProgress(verseId)
        val highestScore = if (score > (currentProgress?.highestUnscrambleScore ?: 0)) {
            score
        } else {
            currentProgress?.highestUnscrambleScore ?: 0
        }
        val studyCount = (currentProgress?.studyCount ?: 0) + 1

        val newProgress = VerseProgress(
            verseId = verseId,
            isMemorized = isMemorized || (currentProgress?.isMemorized ?: false),
            highestUnscrambleScore = highestScore,
            studyCount = studyCount,
            lastStudied = System.currentTimeMillis()
        )
        progressDao.saveVerseProgress(newProgress)
    }

    suspend fun incrementVerseStudyCount(verseId: String) {
        val currentProgress = progressDao.getVerseProgress(verseId)
        val newProgress = VerseProgress(
            verseId = verseId,
            isMemorized = currentProgress?.isMemorized ?: false,
            highestUnscrambleScore = currentProgress?.highestUnscrambleScore ?: 0,
            studyCount = (currentProgress?.studyCount ?: 0) + 1,
            lastStudied = System.currentTimeMillis()
        )
        progressDao.saveVerseProgress(newProgress)
    }

    suspend fun markCharacterRead(characterId: String) {
        val currentProgress = progressDao.getCharacterProgress(characterId)
        val readCount = (currentProgress?.readCount ?: 0) + 1

        val newProgress = CharacterProgress(
            characterId = characterId,
            isRead = true,
            readCount = readCount,
            lastRead = System.currentTimeMillis(),
            isFavorite = currentProgress?.isFavorite ?: false
        )
        progressDao.saveCharacterProgress(newProgress)
    }

    suspend fun toggleCharacterFavorite(characterId: String) {
        val currentProgress = progressDao.getCharacterProgress(characterId)
        val isFavorite = !(currentProgress?.isFavorite ?: false)

        val newProgress = CharacterProgress(
            characterId = characterId,
            isRead = currentProgress?.isRead ?: false,
            readCount = currentProgress?.readCount ?: 0,
            lastRead = currentProgress?.lastRead ?: System.currentTimeMillis(),
            isFavorite = isFavorite
        )
        progressDao.saveCharacterProgress(newProgress)
    }

    suspend fun saveCompletedQuizResult(quizId: String, quizTitle: String, score: Int, total: Int) {
        val result = QuizResult(
            quizId = quizId,
            quizTitle = quizTitle,
            score = score,
            total = total,
            timestamp = System.currentTimeMillis()
        )
        progressDao.saveQuizResult(result)
    }

    // Journal persistence APIs
    val journalEntries: Flow<List<JournalEntry>> = progressDao.getJournalEntries()

    suspend fun saveJournalEntry(title: String, storyName: String, noteText: String, verseReference: String = "") {
        val entry = JournalEntry(
            title = title,
            storyName = storyName,
            noteText = noteText,
            timestamp = System.currentTimeMillis(),
            verseReference = verseReference
        )
        progressDao.saveJournalEntry(entry)
    }

    suspend fun deleteJournalEntry(id: Int) {
        progressDao.deleteJournalEntry(id)
    }
}
