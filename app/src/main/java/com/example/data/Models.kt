package com.example.data

data class MemoryVerse(
    val id: String,
    val reference: String,
    val text: String,
    val explanation: String,
    val themeEmoji: String,
    val tags: List<String>
)

data class BibleCharacter(
    val id: String,
    val name: String,
    val role: String,
    val era: String,
    val emoji: String,
    val storyShort: String,
    val keyLesson: String,
    val keyScripture: String
)

data class Doctrine(
    val id: String,
    val title: String,
    val emoji: String,
    val simpleExplanation: String,     // Intellectual yet easy-to-understand main summary
    val deepIntellectualAnswer: String,  // The 'intellectual' answers to Trinity, Grace, etc.
    val keyVerses: List<String>
)

data class QuizQuestion(
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizSet(
    val id: String,
    val title: String,
    val category: String,
    val emoji: String,
    val questions: List<QuizQuestion>
)

data class CcmSong(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val emoji: String,
    val themeColorHex: String,
    val lyricSnippet: String,
    val devotionalBehindSong: String,
    val keyScripture: String,
    val spotifyUrl: String,
    val youtubeUrl: String,
    val melodySoundNotes: List<Float> // Frequencies for our custom audio synth (e.g. [261.63f, 293.66f, 329.63f])
)
