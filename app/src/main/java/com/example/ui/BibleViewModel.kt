package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.database.AppDatabase
import com.example.data.database.CharacterProgress
import com.example.data.database.VerseProgress
import com.example.data.database.JournalEntry
import com.example.data.repository.BibleRepository
import com.example.network.GeminiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AppTab {
    object Home : AppTab
    object Verses : AppTab
    object Characters : AppTab
    object Quizzes : AppTab
    object Doctrines : AppTab
    object Songs : AppTab
    object Journal : AppTab
}

// Memory verse display mode
sealed interface VerseMode {
    object View : VerseMode
    data class PracticeSlider(val hidePercent: Float) : VerseMode
    object Unscramble : VerseMode
}

class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = BibleRepository(database.progressDao())

    // Daily Inspiration Manual Calendar Offset State
    private val sharedPrefs = application.getSharedPreferences("time_with_god_daily_prefs", android.content.Context.MODE_PRIVATE)
    private val _manualDayOffset = MutableStateFlow(sharedPrefs.getInt("manual_day_offset", 0))
    val manualDayOffset: StateFlow<Int> = _manualDayOffset.asStateFlow()

    fun cycleNextDay() {
        val newVal = _manualDayOffset.value + 1
        _manualDayOffset.value = newVal
        sharedPrefs.edit().putInt("manual_day_offset", newVal).apply()
    }

    // Dynamic Custom Generated Daily Content via Gemini API
    private val _customDailyStory = MutableStateFlow<String?>(sharedPrefs.getString("custom_daily_story", null))
    val customDailyStory: StateFlow<String?> = _customDailyStory.asStateFlow()

    private val _isGeneratingCustomDaily = MutableStateFlow(false)
    val isGeneratingCustomDaily: StateFlow<Boolean> = _isGeneratingCustomDaily.asStateFlow()

    private val _customDailyError = MutableStateFlow<String?>(null)
    val customDailyError: StateFlow<String?> = _customDailyError.asStateFlow()

    fun generateNewCustomDaily() {
        _isGeneratingCustomDaily.value = true
        _customDailyError.value = null
        viewModelScope.launch {
            val systemInstruction = "You are a loving Christian companion and creative worship leader. Generate a completely original, historically inspiring, highly readable Story of Faith (e.g. from the Bible, Church History, or a modern servant) and pair/recommend a beautiful Christian Worship/Contemporary song (with title, artist, key scripture, and devotional reflection) that aligns with the story's theme. Always structure clearly in two parts with warm markdown styling and clean layout. Make it uniquely captivating."
            val prompt = """
                Please generate:
                1. A fresh, inspiring Christian Story of Faith (different from standard patriarchal stories). It can be about a courageous biblical figure, a persistent reformer, or a modern servant of God modeling extreme trust and love.
                2. A recommended Christian Contemporary/Worship Song of adoration (e.g. dynamic pop, acoustic ballad, or majestic hymn) that beautifully fits this story, with its lyric snippet, key scripture, and a devotional reflection of peace.
                
                Make sure this is a newly styled, beautifully structured narrative, so that it is completely fresh and unrepeated. Return it in clean, readable markdown format.
            """.trimIndent()

            val result = GeminiService.generateResponse(prompt, systemInstruction)
            result.onSuccess { text ->
                _customDailyStory.value = text
                sharedPrefs.edit().putString("custom_daily_story", text).apply()
                _isGeneratingCustomDaily.value = false
            }.onFailure { exception ->
                _customDailyError.value = exception.message ?: "Could not fetch dynamic daily inspiration."
                _isGeneratingCustomDaily.value = false
            }
        }
    }

    fun clearCustomDaily() {
        _customDailyStory.value = null
        sharedPrefs.edit().remove("custom_daily_story").apply()
    }

    // Tabs
    private val _currentTab = MutableStateFlow<AppTab>(AppTab.Home)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    // Base flows
    val staticVerses = repository.verses
    val staticCharacters = repository.characters
    val staticDoctrines = repository.doctrines
    val staticQuizzes = repository.quizzes
    val staticSongs = repository.songs

    // New Media and Wisdom properties
    val staticReels = WisdomAndMediaData.christianReels
    val staticYouTubeFeeds = WisdomAndMediaData.youtubeFeeds
    val staticScienceArguments = WisdomAndMediaData.scienceGodArguments
    val staticBelievingScientists = WisdomAndMediaData.believingScientists
    val staticMissionariesAndMartyrs = WisdomAndMediaData.missionariesAndMartyrs

    // Live progress flows from database
    val verseProgress: StateFlow<Map<String, VerseProgress>> = repository.verseProgress
        .map { progressList -> progressList.associateBy { it.verseId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val characterProgress: StateFlow<Map<String, CharacterProgress>> = repository.characterProgress
        .map { progressList -> progressList.associateBy { it.characterId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val quizResults = repository.quizResults.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Live journal entries flow
    val journalEntries: StateFlow<List<JournalEntry>> = repository.journalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // Active interactions states
    private val _selectedVerse = MutableStateFlow<MemoryVerse?>(null)
    val selectedVerse: StateFlow<MemoryVerse?> = _selectedVerse.asStateFlow()

    private val _verseMode = MutableStateFlow<VerseMode>(VerseMode.View)
    val verseMode: StateFlow<VerseMode> = _verseMode.asStateFlow()

    private val _selectedCharacter = MutableStateFlow<BibleCharacter?>(null)
    val selectedCharacter: StateFlow<BibleCharacter?> = _selectedCharacter.asStateFlow()

    private val _selectedDoctrine = MutableStateFlow<Doctrine?>(null)
    val selectedDoctrine: StateFlow<Doctrine?> = _selectedDoctrine.asStateFlow()

    private val _selectedSong = MutableStateFlow<CcmSong?>(null)
    val selectedSong: StateFlow<CcmSong?> = _selectedSong.asStateFlow()

    private val _selectedReel = MutableStateFlow<ChristianReel?>(null)
    val selectedReel: StateFlow<ChristianReel?> = _selectedReel.asStateFlow()

    // -------------------------------------------------------------
    // INTERACTIVE MEMORIZATION: WORD UNSCRAMBLE GAME STATE
    // -------------------------------------------------------------
    private val _unscrambleWords = MutableStateFlow<List<String>>(emptyList())
    val unscrambleWords: StateFlow<List<String>> = _unscrambleWords.asStateFlow()

    private val _userSelectedWords = MutableStateFlow<List<String>>(emptyList())
    val userSelectedWords: StateFlow<List<String>> = _userSelectedWords.asStateFlow()

    private val _unscrambleSuccess = MutableStateFlow<Boolean>(false)
    val unscrambleSuccess: StateFlow<Boolean> = _unscrambleSuccess.asStateFlow()

    private val _unscrambleActiveIndices = MutableStateFlow<Set<Int>>(emptySet())
    val unscrambleActiveIndices: StateFlow<Set<Int>> = _unscrambleActiveIndices.asStateFlow()

    // -------------------------------------------------------------
    // INTERACTIVE QUIZ SESSION STATE
    // -------------------------------------------------------------
    private val _activeQuiz = MutableStateFlow<QuizSet?>(null)
    val activeQuiz: StateFlow<QuizSet?> = _activeQuiz.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    // Navigation and UI interactions
    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
        // Reset selected sub-elements to keep main state clean
        _selectedVerse.value = null
        _selectedCharacter.value = null
        _selectedDoctrine.value = null
        _selectedSong.value = null
        _activeQuiz.value = null
        _selectedReel.value = null
    }

    // Journal Entry Actions
    fun saveJournal(title: String, storyName: String, noteText: String, verseRef: String = "") {
        viewModelScope.launch {
            repository.saveJournalEntry(title, storyName, noteText, verseRef)
        }
    }

    fun deleteJournal(id: Int) {
        viewModelScope.launch {
            repository.deleteJournalEntry(id)
        }
    }


    fun selectSong(song: CcmSong?) {
        _selectedSong.value = song
        clearAIState()
    }

    fun selectReel(reel: ChristianReel?) {
        _selectedReel.value = reel
        clearAIState()
    }

    fun selectVerse(verse: MemoryVerse?) {
        _selectedVerse.value = verse
        _verseMode.value = VerseMode.View
        _unscrambleSuccess.value = false
        _userSelectedWords.value = emptyList()
        _unscrambleActiveIndices.value = emptySet()
        clearAIState()
        if (verse != null) {
            viewModelScope.launch {
                repository.incrementVerseStudyCount(verse.id)
            }
        }
    }

    fun setVerseMode(mode: VerseMode) {
        _verseMode.value = mode
        if (mode is VerseMode.Unscramble) {
            initUnscrambleGame()
        }
    }

    fun selectCharacter(character: BibleCharacter?) {
        _selectedCharacter.value = character
        clearAIState()
        if (character != null) {
            viewModelScope.launch {
                repository.markCharacterRead(character.id)
            }
        }
    }

    fun toggleCharacterFavorite(characterId: String) {
        viewModelScope.launch {
            repository.toggleCharacterFavorite(characterId)
        }
    }

    fun selectDoctrine(doctrine: Doctrine?) {
        _selectedDoctrine.value = doctrine
        clearAIState()
    }

    // -------------------------------------------------------------
    // UNSCRAMBLE GAME LOGIC
    // -------------------------------------------------------------
    private fun initUnscrambleGame() {
        val verse = _selectedVerse.value ?: return
        // Split text into individual clean words
        val cleanWords = verse.text
            .split(" ")
            .map { it.trim().replace(Regex("[^a-zA-Z;:,\\.']"), "") }
            .filter { it.isNotEmpty() }

        _unscrambleWords.value = cleanWords.shuffled()
        _userSelectedWords.value = emptyList()
        _unscrambleActiveIndices.value = emptySet()
        _unscrambleSuccess.value = false
    }

    fun selectUnscrambleWord(wordIndex: Int, word: String) {
        if (_unscrambleActiveIndices.value.contains(wordIndex) || _unscrambleSuccess.value) return

        val updatedIndices = _unscrambleActiveIndices.value + wordIndex
        _unscrambleActiveIndices.value = updatedIndices

        val updatedSelections = _userSelectedWords.value + word
        _userSelectedWords.value = updatedSelections

        checkUnscrambleCompletion(updatedSelections)
    }

    fun resetUnscrambleGame() {
        initUnscrambleGame()
    }

    private fun checkUnscrambleCompletion(selections: List<String>) {
        val originalVerseClean = _selectedVerse.value?.text ?: return
        val originalWords = originalVerseClean
            .split(" ")
            .map { it.trim().replace(Regex("[^a-zA-Z;:,\\.']"), "") }
            .filter { it.isNotEmpty() }

        if (selections.size == originalWords.size) {
            // Check if match
            var isCorrect = true
            for (i in originalWords.indices) {
                if (!originalWords[i].equals(selections[i], ignoreCase = true)) {
                    isCorrect = false
                    break
                }
            }

            if (isCorrect) {
                _unscrambleSuccess.value = true
                viewModelScope.launch {
                    _selectedVerse.value?.let {
                        repository.saveVerseProgress(it.id, isMemorized = true, score = 100)
                    }
                }
            } else {
                // Let user try again with simple reset after delay or click reset
            }
        }
    }

    // -------------------------------------------------------------
    // QUIZ SESSION LOGIC
    // -------------------------------------------------------------
    fun startQuiz(quiz: QuizSet) {
        _activeQuiz.value = quiz
        _currentQuestionIndex.value = 0
        _selectedAnswerIndex.value = null
        _isAnswerSubmitted.value = false
        _quizScore.value = 0
        _quizFinished.value = false
    }

    fun selectQuizAnswer(index: Int) {
        if (_isAnswerSubmitted.value) return
        _selectedAnswerIndex.value = index
    }

    fun submitQuizAnswer() {
        val answerIndex = _selectedAnswerIndex.value ?: return
        val currentQuiz = _activeQuiz.value ?: return
        val question = currentQuiz.questions[_currentQuestionIndex.value]

        _isAnswerSubmitted.value = true
        if (answerIndex == question.correctIndex) {
            _quizScore.value += 1
        }
    }

    fun nextQuizQuestion() {
        val currentQuiz = _activeQuiz.value ?: return
        val nextIndex = _currentQuestionIndex.value + 1

        if (nextIndex < currentQuiz.questions.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswerIndex.value = null
            _isAnswerSubmitted.value = false
        } else {
            // Quiz completed
            _quizFinished.value = true
            viewModelScope.launch {
                repository.saveCompletedQuizResult(
                    quizId = currentQuiz.id,
                    quizTitle = currentQuiz.title,
                    score = _quizScore.value,
                    total = currentQuiz.questions.size
                )
            }
        }
    }

    fun quitQuiz() {
        _activeQuiz.value = null
    }

    // -------------------------------------------------------------
    // DYNAMIC AI INQUIRY (GEMINI API) STATE
    // -------------------------------------------------------------
    private val _aiExplanation = MutableStateFlow<String?>(null)
    val aiExplanation: StateFlow<String?> = _aiExplanation.asStateFlow()

    private val _isGeneratingAI = MutableStateFlow(false)
    val isGeneratingAI: StateFlow<Boolean> = _isGeneratingAI.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    fun clearAIState() {
        _aiExplanation.value = null
        _isGeneratingAI.value = false
        _aiError.value = null
    }

    fun askAiAbout(topicName: String, contextDescription: String, contextType: String) {
        _isGeneratingAI.value = true
        _aiError.value = null
        _aiExplanation.value = null

        viewModelScope.launch {
            val systemInstruction = "You are an elite Christian theologian and scientific apologist. Your answers are deeply intellectual, academically rigorous, beautifully structured with clear titles, markdown highlights, and formatting, fully respectful of Christian orthodoxy. Keep responses extremely high quality, engaging, inspiring, and clear. Do not provide brief answers; give extensive, comprehensive, and scholarly explanations."

            val prompt = when (contextType) {
                "character" -> """
                    Provide a beautifully styled, comprehensive, and high-quality theological biography of the Bible character: "$topicName".
                    Context of their story: $contextDescription.
                    
                    Please structure your response with:
                    1. 📜 Chronological Narrative of their life
                    2. 🎓 Theological & Spiritual Significance (how they reflect God's larger covenant/plan)
                    3. 🏺 Historical and Archaeological context or scholarly findings
                    4. 🌱 Practical Life Applications & Faith lessons for contemporary believers
                """.trimIndent()
                
                "doctrine" -> """
                    Provide a complete, academically rigorous, yet devotionally warm deep dive into the theological doctrine: "$topicName".
                    Summary description: $contextDescription.
                    
                    Please structure your response with:
                    1. 📖 Full Scriptural Foundations (Old and New Testament citations and exegetical significance)
                    2. 🏛️ Historic Development & Evolution (How saints, reformers, and councils defined this over church history)
                    3. ⚖️ Rational & Scientific Harmonization (How this truth aligns with rational frameworks, modern science, and reason)
                    4. ✝️ Devotional and Daily Practice (How understanding this doctrine changes our active faith journey)
                """.trimIndent()

                "science_argument" -> """
                    Provide an exquisite, complete, and intellectually robust expansion of this apologetics proof for God: "$topicName".
                    Base argument concept: $contextDescription.
                    
                    Please structure your response with:
                    1. 🔬 Scientific Foundations (The precise scientific observations, e.g., fine-tuning, thermodynamics, cosmology, information theory)
                    2. 🛡️ Philosophical Rigor & Formulation (The logical steps of the argument parsed beautifully)
                    3. 💬 Answering Popular Secular Objections (Direct, respectful, and academically sound counters to atheist/agnostic criticisms)
                    4. 💡 Harmony of Reason & Faith (How this elevates our cosmic appreciation of God as Creator)
                """.trimIndent()

                "scientist" -> """
                    Provide a beautiful and academically comprehensive biography of the legendary believing scientist: "$topicName".
                    Their main contribution: $contextDescription.
                    
                    Please structure your response with:
                    1. ⚡ Scientific Discoveries & Historical Impact
                    2. ⛪ Personal Devotion & Christian Theology (How they practiced their faith and served local churches/communities)
                    3. 🌿 Harmonizing 'Two Books' (How they viewed the Book of Nature in perfect alignment with the Book of Scripture)
                    4. 🎓 Ultimate Legacy for Modern Believers facing the secular world
                """.trimIndent()

                "missionary" -> """
                    Provide a deep, moving, and academically complete historical biography of the Christian missionary: "$topicName".
                    Summary context: $contextDescription.
                    
                    Please structure your response with:
                    1. 🗺️ Historic Context and the Mission Field (Challenges of their targeted geography/era)
                    2. ⚔️ Devout Exploits and Trials (What they endured, how God protected them, or details of their martyrdom)
                    3. 📖 Eternal Legacy & Ultimate Spiritual Impact in that nation or globally
                    4. 🔥 Igniting Our Faith (Direct inspiring lessons of extreme devotion and selflessness)
                """.trimIndent()

                "verse" -> """
                    Provide a comprehensive scholarly and devotional commentary on this memory verse: "$topicName".
                    Verse Text: $contextDescription.
                    
                    Please structure your response with:
                    1. 🔍 Original Linguistic & Historical Context (Key Greek/Hebrew nuances, authorial intent, audience)
                    2. 💡 Explaining the Core Theological Concepts inside this verse
                    3. 🔗 Cross-References & Scriptural Synthesis (How it ties to other parts of God's Word)
                    4. 🎯 Practical & Devotional Applications (How to live out this truth daily)
                """.trimIndent()

                else -> "Explain $topicName ($contextDescription) from an enriching theological and scientific perspective."
            }

            val result = GeminiService.generateResponse(prompt, systemInstruction)
            result.onSuccess { text ->
                _aiExplanation.value = text
                _isGeneratingAI.value = false
            }.onFailure { exception ->
                _aiError.value = exception.message ?: "Failed to generate dynamic AI content."
                _isGeneratingAI.value = false
            }
        }
    }
}
