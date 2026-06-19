package com.example.ui

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.data.database.CharacterProgress
import com.example.data.database.VerseProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Vibrant Palette Colors mapped based on the HTML
val ColorVibrantBackground = Color(0xFFFEF7FF)
val ColorVibrantPurplePrimary = Color(0xFF6750A4)
val ColorVibrantPurpleDark = Color(0xFF21005D)
val ColorVibrantPurpleLight = Color(0xFFEADDFF)

// Coral / Daily Character Colors
val ColorCoralBg = Color(0xFFFFDBCB)
val ColorCoralBorder = Color(0xFFFFB4A2)
val ColorCoralTextDark = Color(0xFF410002)

// Cool Blue / Memory Verse Colors
val ColorBlueBg = Color(0xFFD0E4FF)
val ColorBlueBorder = Color(0xFFA8C8FF)
val ColorBlueTextDark = Color(0xFF001D36)

// Lavender / Quiz Colors
val ColorLavenderBg = Color(0xFFE8DEF8)
val ColorLavenderBorder = Color(0xFFD0BCFF)

// Pale Green / Doctrine Highlight Colors
val ColorGreenBg = Color(0xFFC8F0D5)
val ColorGreenBorder = Color(0xFF91D3A8)
val ColorGreenTextDark = Color(0xFF00210B)
val ColorGreenButton = Color(0xFF006D3B)

// Red Highlight / Detailed Doctrine
val ColorRedBg = Color(0xFFF2B8B5)
val ColorRedBorder = Color(0xFFE46962)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: BibleViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    
    // Detailed bottom sheet or overlay state for single item focuses
    val selectedVerse by viewModel.selectedVerse.collectAsStateWithLifecycle()
    val selectedCharacter by viewModel.selectedCharacter.collectAsStateWithLifecycle()
    val selectedDoctrine by viewModel.selectedDoctrine.collectAsStateWithLifecycle()
    val selectedSong by viewModel.selectedSong.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()

    val verseProgressMap by viewModel.verseProgress.collectAsStateWithLifecycle()
    val characterProgressMap by viewModel.characterProgress.collectAsStateWithLifecycle()
    val quizResults by viewModel.quizResults.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("main_scaffold"),
        containerColor = ColorVibrantBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ColorVibrantPurplePrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📖", fontSize = 20.sp)
                        }
                        Text(
                            text = "Time with GOD",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ColorVibrantPurpleDark,
                                letterSpacing = (-0.5).sp
                            )
                        )
                    }
                },
                actions = {
                    // Statistics badges to make it super interactive
                    val memorizedCount = verseProgressMap.values.count { it.isMemorized }
                    if (memorizedCount > 0) {
                        Badge(
                            containerColor = ColorVibrantPurplePrimary,
                            contentColor = Color.White,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("🎓 $memorizedCount Memorized", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(4.dp))
                        }
                    }
                    val quizCount = quizResults.size
                    if (quizCount > 0) {
                        Badge(
                            containerColor = ColorGreenButton,
                            contentColor = Color.White,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("🏆 $quizCount Quizzes", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(4.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorVibrantBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.height(72.dp)
            ) {
                // Navigation items corresponding directly to the CSS "nav"
                val items = listOf(
                    Triple(AppTab.Home, "🏠", "Home"),
                    Triple(AppTab.Verses, "📜", "Verses"),
                    Triple(AppTab.Characters, "💫", "Stories"),
                    Triple(AppTab.Journal, "✍️", "Journal"),
                    Triple(AppTab.Quizzes, "🎯", "Quizzes"),
                    Triple(AppTab.Doctrines, "🎨", "Doctrines"),
                    Triple(AppTab.Songs, "🎵", "Songs")
                )

                items.forEach { (tab, emoji, label) ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .background(ColorVibrantPurpleLight, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 22.sp)
                                }
                            } else {
                                Text(emoji, fontSize = 20.sp)
                            }
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (isSelected) ColorVibrantPurpleDark else Color.Gray
                                )
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen transition or tab selector
            Crossfade(targetState = currentTab, label = "tab_transition") { tab ->
                when (tab) {
                    AppTab.Home -> HomeScreen(
                        viewModel = viewModel,
                        verseProgress = verseProgressMap,
                        characterProgress = characterProgressMap
                    )
                    AppTab.Verses -> VersesTab(
                        viewModel = viewModel,
                        progressMap = verseProgressMap
                    )
                    AppTab.Characters -> CharactersTab(
                        viewModel = viewModel,
                        progressMap = characterProgressMap
                    )
                    AppTab.Quizzes -> QuizzesTab(
                        viewModel = viewModel,
                        results = quizResults
                    )
                    AppTab.Doctrines -> DoctrinesTab(
                        viewModel = viewModel
                    )
                    AppTab.Songs -> SongsTab(
                        viewModel = viewModel
                    )
                    AppTab.Journal -> com.example.JournalTabScreen(
                        viewModel = viewModel
                    )
                }
            }

            // Modal detailed views (Overlay design to maintain seamless usability)
            selectedVerse?.let { verse ->
                VerseDetailOverlay(
                    verse = verse,
                    progress = verseProgressMap[verse.id],
                    viewModel = viewModel,
                    onDismiss = { viewModel.selectVerse(null) }
                )
            }

            selectedCharacter?.let { character ->
                CharacterDetailOverlay(
                    character = character,
                    progress = characterProgressMap[character.id],
                    viewModel = viewModel,
                    onDismiss = { viewModel.selectCharacter(null) }
                )
            }

            selectedDoctrine?.let { doctrine ->
                DoctrineDetailOverlay(
                    doctrine = doctrine,
                    onDismiss = { viewModel.selectDoctrine(null) }
                )
            }

            selectedSong?.let { song ->
                SongDetailOverlay(
                    song = song,
                    onDismiss = { viewModel.selectSong(null) }
                )
            }

            activeQuiz?.let { quiz ->
                QuizInteractionOverlay(
                    quizSet = quiz,
                    viewModel = viewModel,
                    onDismiss = { viewModel.quitQuiz() }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// HOME SCREEN VIEW
// -------------------------------------------------------------
@Composable
fun HomeScreen(
    viewModel: BibleViewModel,
    verseProgress: Map<String, VerseProgress>,
    characterProgress: Map<String, CharacterProgress>
) {
    val dailyCharacter = viewModel.staticCharacters.first() // Abraham
    val dailyVerse = viewModel.staticVerses.first() // Psalm 23:1
    val isAbrahamFav = characterProgress[dailyCharacter.id]?.isFavorite == true

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Daily Character Banner (Peach block styled matching HTML)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_character_card")
                    .clickable { viewModel.selectCharacter(dailyCharacter) },
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, ColorCoralBorder),
                colors = CardDefaults.cardColors(containerColor = ColorCoralBg)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Daily Character 🤠",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorCoralTextDark,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleCharacterFavorite(dailyCharacter.id) }
                        ) {
                            Text(
                                text = if (isAbrahamFav) "❤️" else "🤍",
                                fontSize = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color.White, RoundedCornerShape(16.dp))
                                .border(1.dp, ColorCoralBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(dailyCharacter.emoji, fontSize = 32.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dailyCharacter.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = ColorCoralTextDark
                                )
                            )
                            Text(
                                text = dailyCharacter.role,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorCoralTextDark.copy(alpha = 0.8f)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = dailyCharacter.storyShort,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ColorCoralTextDark.copy(alpha = 0.9f),
                            lineHeight = 20.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "📖 Tap to read fully • Lesson: ${dailyCharacter.keyLesson.take(35)}...",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ColorCoralTextDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        item {
            // Memory Verse card styled matching HTML (Cool Blue)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_verse_card"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, ColorBlueBorder),
                colors = CardDefaults.cardColors(containerColor = ColorBlueBg)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("💡", fontSize = 20.sp)
                        Text(
                            text = "Memory Verse of the Day",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ColorBlueTextDark
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "\"${dailyVerse.text}\"",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = ColorBlueTextDark,
                            lineHeight = 28.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = dailyVerse.reference,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorBlueTextDark.copy(alpha = 0.7f)
                                )
                            )
                            val isSaved = verseProgress[dailyVerse.id]?.isMemorized == true
                            if (isSaved) {
                                Text(
                                    text = "⭐ Memorized",
                                    color = ColorVibrantPurplePrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.selectVerse(dailyVerse) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "RECITE NOW 🐑",
                                color = ColorBlueTextDark,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            // Interactive split items (Grid layout styled matching "Daily Quiz" & "Grace" box)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Lavender Quiz Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .clickable { viewModel.selectTab(AppTab.Quizzes) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ColorLavenderBorder),
                    colors = CardDefaults.cardColors(containerColor = ColorLavenderBg)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🧠", fontSize = 28.sp)
                        
                        Column {
                            Text(
                                text = "Daily Quiz",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorVibrantPurpleDark
                                )
                            )
                            Text(
                                text = "Test your wisdom",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ColorVibrantPurpleDark.copy(alpha = 0.7f)
                                )
                            )
                        }

                        Button(
                            onClick = { viewModel.selectTab(AppTab.Quizzes) },
                            colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("PLAY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Pale Green Grace / Doctrine Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .clickable { viewModel.selectTab(AppTab.Doctrines) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ColorGreenBorder),
                    colors = CardDefaults.cardColors(containerColor = ColorGreenBg)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🎁", fontSize = 28.sp)

                        Column {
                            Text(
                                text = "Grace & Truth",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorGreenTextDark
                                )
                            )
                            Text(
                                text = "Unearned divine gift",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ColorGreenTextDark.copy(alpha = 0.7f)
                                )
                            )
                        }

                        Button(
                            onClick = { viewModel.selectTab(AppTab.Doctrines) },
                            colors = ButtonDefaults.buttonColors(containerColor = ColorGreenButton),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("LEARN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            // Hot banner at the bottom matching the HTML with Trinity Red
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectTab(AppTab.Doctrines) },
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ColorRedBorder),
                colors = CardDefaults.cardColors(containerColor = ColorRedBg)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔥", fontSize = 24.sp)
                        }

                        Column {
                            Text(
                                text = "Doctrine: The Trinity",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorCoralTextDark
                                )
                            )
                            Text(
                                text = "3 Persons, 1 God. Co-equal, eternal love.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ColorCoralTextDark.copy(alpha = 0.8f)
                                )
                            )
                        }
                    }

                    Text("➡️", fontSize = 20.sp)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// -------------------------------------------------------------
// MEMORY VERSES LIST TAB
// -------------------------------------------------------------
@Composable
fun VersesTab(
    viewModel: BibleViewModel,
    progressMap: Map<String, VerseProgress>
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }

    val allTags = listOf("All", "Comfort", "Trust", "Faith", "Grace", "Growth", "Wisdom")

    val filteredVerses = viewModel.staticVerses.filter { verse ->
        val matchesSearch = verse.text.contains(searchQuery, ignoreCase = true) || 
                            verse.reference.contains(searchQuery, ignoreCase = true)
        val matchesTag = selectedTag == null || selectedTag == "All" || verse.tags.contains(selectedTag)
        matchesSearch && matchesTag
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Scripture Recitation 📜",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = ColorVibrantPurpleDark
            )
        )
        Text(
            text = "Easy memorization through interactive games & hide sliders",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Search Bar styled nicely
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("verse_search_input"),
            placeholder = { Text("Search verses by book, keyword...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ColorVibrantPurplePrimary,
                cursorColor = ColorVibrantPurplePrimary
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tag Filters
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            items(allTags) { tag ->
                val isSelected = (selectedTag == tag) || (selectedTag == null && tag == "All")
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTag = if (tag == "All") null else tag },
                    label = { Text(tag) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ColorVibrantPurplePrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredVerses.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No verses found matching your criteria. ✨", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredVerses) { verse ->
                    val progress = progressMap[verse.id]
                    val isMemorized = progress?.isMemorized == true

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectVerse(verse) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMemorized) ColorGreenBg.copy(alpha = 0.4f) else Color.White
                        ),
                        border = BorderStroke(1.dp, if (isMemorized) ColorGreenBorder else ColorVibrantPurpleLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(verse.themeEmoji, fontSize = 20.sp)
                                    Text(
                                        text = verse.reference,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorVibrantPurpleDark
                                    )
                                }

                                if (isMemorized) {
                                    Box(
                                        modifier = Modifier
                                            .background(ColorGreenButton, CircleShape)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Memorized ⭐", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "\"${verse.text}\"",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontStyle = FontStyle.Italic,
                                    color = if (isMemorized) ColorGreenTextDark else Color.DarkGray
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Tag list inside verse item
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                verse.tags.forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .background(ColorVibrantPurpleLight.copy(alpha = 0.5f), CircleShape)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = tag, color = ColorVibrantPurpleDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// CHARACTERS TAB VIEW
// -------------------------------------------------------------
@Composable
fun CharactersTab(
    viewModel: BibleViewModel,
    progressMap: Map<String, CharacterProgress>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Bible Characters 💫",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = ColorCoralTextDark
            )
        )
        Text(
            text = "Inspiring life-stories, historical contexts, and key wisdom lessons",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.staticCharacters.size) { index ->
                val character = viewModel.staticCharacters[index]
                val progress = progressMap[character.id]
                val isRead = progress?.isRead == true
                val isFavorite = progress?.isFavorite == true

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable { viewModel.selectCharacter(character) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ColorCoralBorder),
                    colors = CardDefaults.cardColors(containerColor = ColorCoralBg.copy(alpha = 0.8f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(character.emoji, fontSize = 20.sp)
                            }

                            // Favorite toggle
                            IconButton(
                                onClick = { viewModel.toggleCharacterFavorite(character.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Text(
                                    text = if (isFavorite) "❤️" else "⬜",
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Column {
                            Text(
                                text = character.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = ColorCoralTextDark
                                )
                            )
                            Text(
                                text = character.role,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ColorCoralTextDark.copy(alpha = 0.7f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = character.era.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorCoralTextDark
                                )
                            )

                            if (isRead) {
                                Text("✅ Read", style = MaterialTheme.typography.labelSmall.copy(color = ColorGreenTextDark, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// QUIZZES TAB VIEW
// -------------------------------------------------------------
@Composable
fun QuizzesTab(
    viewModel: BibleViewModel,
    results: List<com.example.data.database.QuizResult>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Interactive Quizzes 🎯",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = ColorVibrantPurpleDark
            )
        )
        Text(
            text = "Test your depth of scriptural and historical knowledge",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Active selection
        Text(
            text = "Available Quiz Challenges",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(viewModel.staticQuizzes) { quiz ->
                val matchingHistory = results.filter { it.quizId == quiz.id }
                val topScore = matchingHistory.maxOfOrNull { it.score }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.startQuiz(quiz) },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ColorLavenderBorder),
                    colors = CardDefaults.cardColors(containerColor = ColorLavenderBg)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(quiz.emoji, fontSize = 24.sp)
                            }

                            Column {
                                Text(
                                    text = quiz.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ColorVibrantPurpleDark
                                    )
                                )
                                Text(
                                    text = "${quiz.questions.size} Questions • ${quiz.category}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorVibrantPurpleDark.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }

                        // Play CTA or showing top historical score
                        Column(horizontalAlignment = Alignment.End) {
                            if (topScore != null) {
                                Text(
                                    text = "Best: $topScore/${quiz.questions.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ColorGreenTextDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Button(
                                onClick = { viewModel.startQuiz(quiz) },
                                colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                                contentPadding = PaddingValues(12.dp, 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("START", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (results.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Recent Quiz History 🏆",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(results.take(5)) { history ->
                    ListItem(
                        headlineContent = { Text(history.quizTitle, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Score: ${history.score}/${history.total}") },
                        trailingContent = {
                            val percent = (history.score.toFloat() / history.total * 100).toInt()
                            Text(
                                text = "$percent%",
                                color = if (percent >= 70) ColorGreenButton else Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DOCTRINES TAB VIEW
// -------------------------------------------------------------
@Composable
fun DoctrinesTab(viewModel: BibleViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Intellectual Doctrines 🎨",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = ColorGreenTextDark
            )
        )
        Text(
            text = "Rigorous historical insights & simple explanations on core teachings",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.staticDoctrines) { doctrine ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectDoctrine(doctrine) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ColorGreenBorder),
                    colors = CardDefaults.cardColors(containerColor = ColorGreenBg)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(doctrine.emoji, fontSize = 20.sp)
                            }

                            Text(
                                text = doctrine.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorGreenTextDark
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = doctrine.simpleExplanation,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorGreenTextDark.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Key source: ${doctrine.keyVerses.first()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ColorGreenTextDark.copy(alpha = 0.6f)
                                )
                            )

                            Button(
                                onClick = { viewModel.selectDoctrine(doctrine) },
                                colors = ButtonDefaults.buttonColors(containerColor = ColorGreenButton),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("DEEP DIVE 🧠", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// SONGS TAB VIEW (Creative feature for joyful devotionals)
// -------------------------------------------------------------
@Composable
fun SongsTab(viewModel: BibleViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Vibrant Joy Songs 🎵",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = ColorVibrantPurpleDark
            )
        )
        Text(
            text = "Modern Christian pop anthems with a built-in melody synth!",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.staticSongs) { song ->
                val songColor = Color(android.graphics.Color.parseColor(song.themeColorHex))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectSong(song) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, songColor.copy(alpha = 0.8f)),
                    colors = CardDefaults.cardColors(containerColor = songColor.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(song.emoji, fontSize = 24.sp)
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorVibrantPurpleDark
                                    )
                                )
                                Text(
                                    text = "${song.artist} • ${song.album}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorVibrantPurpleDark.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "\"${song.lyricSnippet}\"",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontStyle = FontStyle.Italic,
                                color = ColorVibrantPurpleDark.copy(alpha = 0.9f)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Scripture: ${song.keyScripture.substringBefore(" •")}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorVibrantPurpleDark.copy(alpha = 0.6f)
                                )
                            )

                            Button(
                                onClick = { viewModel.selectSong(song) },
                                colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("DEVOTION & PLAY 🎵", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// MODAL OVERLAY: VERSE MEMORIZATION COMPANION
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseDetailOverlay(
    verse: MemoryVerse,
    progress: VerseProgress?,
    viewModel: BibleViewModel,
    onDismiss: () -> Unit
) {
    val mode by viewModel.verseMode.collectAsStateWithLifecycle()
    val unscrambleWords by viewModel.unscrambleWords.collectAsStateWithLifecycle()
    val userSelectedWords by viewModel.userSelectedWords.collectAsStateWithLifecycle()
    val unscrambleSuccess by viewModel.unscrambleSuccess.collectAsStateWithLifecycle()
    val activeIndices by viewModel.unscrambleActiveIndices.collectAsStateWithLifecycle()

    var sliderValue by remember { mutableFloatStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(16.dp),
        content = {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("verse_detail_overlay"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, ColorBlueBorder),
                colors = CardDefaults.cardColors(containerColor = ColorBlueBg)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize()
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(verse.themeEmoji, fontSize = 24.sp)
                            Text(
                                text = verse.reference,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorBlueTextDark
                                )
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close overlay", tint = ColorBlueTextDark)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // MODE ACTIONS SELECTOR
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setVerseMode(VerseMode.View) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode is VerseMode.View) ColorVibrantPurplePrimary else Color.White
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Read 📖",
                                color = if (mode is VerseMode.View) Color.White else ColorBlueTextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Button(
                            onClick = { viewModel.setVerseMode(VerseMode.PracticeSlider(0.5f)) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode is VerseMode.PracticeSlider) ColorVibrantPurplePrimary else Color.White
                            ),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Slider Mimic 🧭",
                                color = if (mode is VerseMode.PracticeSlider) Color.White else ColorBlueTextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Button(
                            onClick = { viewModel.setVerseMode(VerseMode.Unscramble) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode is VerseMode.Unscramble) ColorVibrantPurplePrimary else Color.White
                            ),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Unscramble 🧩",
                                color = if (mode is VerseMode.Unscramble) Color.White else ColorBlueTextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // THE DYNAMIC VERSE VIEW CONTAINER
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .border(1.dp, ColorBlueBorder.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        when (val activeMode = mode) {
                            is VerseMode.View -> {
                                Column {
                                    Text(
                                        text = "\"${verse.text}\"",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontStyle = FontStyle.Italic,
                                            color = ColorBlueTextDark,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Easy Explanation:",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorBlueTextDark)
                                    )
                                    Text(
                                        text = verse.explanation,
                                        style = MaterialTheme.typography.bodyLarge.copy(color = ColorBlueTextDark.copy(alpha = 0.85f)),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            is VerseMode.PracticeSlider -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Swipe slider to hide words randomly and test your mind memory!",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = ColorBlueTextDark.copy(alpha = 0.7f),
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Render verse with progressive masking
                                        val words = verse.text.split(" ")
                                        val maskThreshold = sliderValue // Between 0.0 and 1.0

                                        Text(
                                            text = words.mapIndexed { idx, word ->
                                                val wordHash = (idx * 31 + word.hashCode()).coerceAtLeast(0)
                                                val percentHash = (wordHash % 100) / 100f
                                                if (percentHash < maskThreshold) "______" else word
                                            }.joinToString(" "),
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontStyle = FontStyle.Italic,
                                                color = ColorBlueTextDark,
                                                textAlign = TextAlign.Center
                                            ),
                                            lineHeight = 32.sp
                                        )
                                    }

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Difficulty level: ${(sliderValue * 100).toInt()}% words hidden",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = ColorBlueTextDark, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        )
                                        Slider(
                                            value = sliderValue,
                                            onValueChange = { sliderValue = it },
                                            modifier = Modifier.fillMaxWidth().testTag("practice_slider"),
                                            colors = SliderDefaults.colors(
                                                thumbColor = ColorVibrantPurplePrimary,
                                                activeTrackColor = ColorVibrantPurplePrimary,
                                                inactiveTrackColor = Color.LightGray
                                            )
                                        )
                                    }
                                }
                            }

                            is VerseMode.Unscramble -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Tap words in sequential order to reconstruct:",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = ColorBlueTextDark.copy(alpha = 0.8f),
                                                fontWeight = FontWeight.Bold
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Constructed words area
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 60.dp)
                                                .background(Color.White, RoundedCornerShape(12.dp))
                                                .border(1.dp, ColorBlueBorder, RoundedCornerShape(12.dp))
                                                .padding(8.dp)
                                        ) {
                                            if (userSelectedWords.isEmpty()) {
                                                Text(
                                                    "Tapped words will appear here...",
                                                    color = Color.LightGray,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            } else {
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    userSelectedWords.forEach { word ->
                                                        Box(
                                                            modifier = Modifier
                                                                .background(ColorVibrantPurpleLight, RoundedCornerShape(8.dp))
                                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Text(
                                                                text = word,
                                                                color = ColorVibrantPurpleDark,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Unscramble Choices Game Board
                                        if (unscrambleSuccess) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text("🎉 Correct! 🌟🧩", fontSize = 28.sp)
                                                Text(
                                                    text = "Excellent memory! You have reconstructed this scripture perfectly and saved your credentials in your records.",
                                                    color = ColorGreenTextDark,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                            }
                                        } else {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                unscrambleWords.forEachIndexed { wordIdx, word ->
                                                    val isSelected = activeIndices.contains(wordIdx)
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                if (isSelected) Color.LightGray.copy(alpha = 0.5f) else Color.White,
                                                                RoundedCornerShape(8.dp)
                                                            )
                                                            .border(
                                                                1.dp,
                                                                if (isSelected) Color.Transparent else ColorBlueBorder,
                                                                RoundedCornerShape(8.dp)
                                                            )
                                                            .clickable(enabled = !isSelected) {
                                                                viewModel.selectUnscrambleWord(wordIdx, word)
                                                            }
                                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = word,
                                                            color = if (isSelected) Color.Gray else ColorBlueTextDark,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.resetUnscrambleGame() },
                                        colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("RESET PUZZLE", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress facts
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Studied", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("${progress?.studyCount ?: 0} times", fontWeight = FontWeight.Bold, color = ColorBlueTextDark)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("High Score", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("${progress?.highestUnscrambleScore ?: 0}%", fontWeight = FontWeight.Bold, color = ColorBlueTextDark)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("State", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                val desc = if (progress?.isMemorized == true) "Saved ⭐" else "Learning"
                                Text(desc, fontWeight = FontWeight.Bold, color = ColorVibrantPurplePrimary)
                            }
                        }
                    }
                }
            }
        }
    )
}

// -------------------------------------------------------------
// MODAL OVERLAY: CHARACTER DISCOVERY STORY
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailOverlay(
    character: BibleCharacter,
    progress: CharacterProgress?,
    viewModel: BibleViewModel,
    onDismiss: () -> Unit
) {
    val isFavorite = progress?.isFavorite == true

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(16.dp),
        content = {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("character_detail_overlay"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, ColorCoralBorder),
                colors = CardDefaults.cardColors(containerColor = ColorCoralBg)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize()
                ) {
                    // Title Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(character.emoji, fontSize = 24.sp)
                            }

                            Column {
                                Text(
                                    text = character.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorCoralTextDark
                                    )
                                )
                                Text(
                                    text = character.role,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ColorCoralTextDark.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.toggleCharacterFavorite(character.id) }) {
                                Text(
                                    text = if (isFavorite) "❤️" else "🤍",
                                    fontSize = 24.sp
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close overlay", tint = ColorCoralTextDark)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Story body
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                            .border(1.dp, ColorCoralBorder.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = "Short Story 📖",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorCoralTextDark
                                    )
                                )
                                Text(
                                    text = character.storyShort,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = ColorCoralTextDark.copy(alpha = 0.9f),
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ColorCoralBg.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "💡 Key Life Lesson:",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ColorCoralTextDark
                                            )
                                        )
                                        Text(
                                            text = character.keyLesson,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = ColorCoralTextDark.copy(alpha = 0.9f),
                                                fontWeight = FontWeight.Medium
                                            ),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "Key Bible Passages",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ColorCoralTextDark
                                    )
                                )
                                Text(
                                    text = character.keyScripture,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ColorVibrantPurpleDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reading count status bar
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Era: ${character.era}",
                                fontWeight = FontWeight.Bold,
                                color = ColorCoralTextDark,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Read count: ${progress?.readCount ?: 1} times",
                                fontWeight = FontWeight.Bold,
                                color = ColorCoralTextDark,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    )
}

// -------------------------------------------------------------
// MODAL OVERLAY: DOCTRINE DETAILED ANSWERS
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctrineDetailOverlay(
    doctrine: Doctrine,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(16.dp),
        content = {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("doctrine_detail_overlay"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, ColorGreenBorder),
                colors = CardDefaults.cardColors(containerColor = ColorGreenBg)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize()
                ) {
                    // Title Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(doctrine.emoji, fontSize = 24.sp)
                            }

                            Text(
                                text = doctrine.title,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = ColorGreenTextDark
                                )
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close overlay", tint = ColorGreenTextDark)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Intellectual description
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                            .border(1.dp, ColorGreenBorder.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = "Intellectual & Theological Answers 🧠",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorGreenTextDark
                                    )
                                )
                                Text(
                                    text = doctrine.deepIntellectualAnswer,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = ColorGreenTextDark.copy(alpha = 0.95f),
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ColorGreenBg.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "📚 Essential Scripture References:",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ColorGreenTextDark
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        doctrine.keyVerses.forEach { verseRef ->
                                            Text(
                                                text = "• $verseRef",
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ColorVibrantPurpleDark
                                                ),
                                                modifier = Modifier.padding(bottom = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ColorGreenButton),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("CLOSE INTELLECTUAL EXPLORER", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

// -------------------------------------------------------------
// MODAL OVERLAY: CCM DEVOTIONAL & MELODY SYNTH PLAYING BOARD
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongDetailOverlay(
    song: CcmSong,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSynthesizing by remember { mutableStateOf(false) }

    val songColor = Color(android.graphics.Color.parseColor(song.themeColorHex))

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(16.dp),
        content = {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("song_detail_overlay"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, songColor),
                colors = CardDefaults.cardColors(containerColor = songColor.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize()
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(song.emoji, fontSize = 24.sp)
                            }
                            Column {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorVibrantPurpleDark
                                    )
                                )
                                Text(
                                    text = song.artist,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = ColorVibrantPurpleDark.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close overlay", tint = ColorVibrantPurpleDark)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mid scroll content
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                            .border(1.dp, songColor.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = "Chorus Lyrics Snippet 🎤",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorVibrantPurpleDark
                                    )
                                )
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = songColor.copy(alpha = 0.1f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = song.lyricSnippet,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            color = ColorVibrantPurpleDark,
                                            lineHeight = 22.sp
                                        ),
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            item {
                                Text(
                                    text = "Sovereign Devotional Backstory Behind the Lyrics 📖",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ColorVibrantPurpleDark
                                    )
                                )
                                Text(
                                    text = song.devotionalBehindSong,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = ColorVibrantPurpleDark.copy(alpha = 0.9f),
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ColorVibrantPurpleLight.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "🎯 Anchor Scripture Guide:",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ColorVibrantPurpleDark
                                            )
                                        )
                                        Text(
                                            text = song.keyScripture,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = ColorVibrantPurpleDark,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // DYNAMIC MELODY SYNTHESIZER (Uses real Android AudioTrack to generate physical tone frequencies!)
                    Button(
                        onClick = {
                            if (!isSynthesizing) {
                                isSynthesizing = true
                                coroutineScope.launch {
                                    synthesizeMelody(song.melodySoundNotes)
                                    isSynthesizing = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                        modifier = Modifier.fillMaxWidth().testTag("play_melody_button"),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isSynthesizing
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (isSynthesizing) "SYNTHESIZING MELODY... ⚡🎼" else "PLAY IN-APP MELODY 🎹", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // External Search Navigation Link
                    val ctxt = LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(song.youtubeUrl))
                                ctxt.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("YouTube 📽️", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(song.spotifyUrl))
                                ctxt.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Spotify 📻", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    )
}

// -------------------------------------------------------------
// SECURE SYNTHESIZER FOR LIVE CCMS
// -------------------------------------------------------------
private suspend fun synthesizeMelody(frequencies: List<Float>) {
    withContext(Dispatchers.Default) {
        val sampleRate = 44100
        val noteLengthMs = 400
        val numSamples = noteLengthMs * sampleRate / 1000
        val sample = DoubleArray(numSamples)
        val generatedSnd = ByteArray(2 * numSamples)

        // Setup AudioTrack for playback
        val audioTrack = try {
            AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                2 * numSamples,
                AudioTrack.MODE_STATIC
            )
        } catch (e: Exception) {
            null
        } ?: return@withContext

        // Synthesize and play each note frequency in sequence
        for (freq in frequencies) {
            for (i in 0 until numSamples) {
                // Generate simple sine wave
                sample[i] = Math.sin(2.0 * Math.PI * i / (sampleRate / freq))
            }
            
            // Convert to 16-bit PCM bytes
            var idx = 0
            for (dVal in sample) {
                // Scale to 16-bit signed integer values
                val valShort = (dVal * 32767).toInt().toShort()
                // Left byte, right byte
                generatedSnd[idx++] = (valShort.toInt() and 0x00ff).toByte()
                generatedSnd[idx++] = ((valShort.toInt() and 0xff00) ushr 8).toByte()
            }

            audioTrack.write(generatedSnd, 0, generatedSnd.size)
            audioTrack.play()
            
            // Sleep the thread for active playing
            try {
                Thread.sleep(noteLengthMs.toLong() + 50)
            } catch (e: InterruptedException) {
                // Handled
            }
            audioTrack.stop()
            audioTrack.flush()
        }
        audioTrack.release()
    }
}

// -------------------------------------------------------------
// MODAL OVERLAY: INTERACTIVE QUIZ PLAYING ENGINE
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizInteractionOverlay(
    quizSet: QuizSet,
    viewModel: BibleViewModel,
    onDismiss: () -> Unit
) {
    val currentIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val selectedAnswerIndex by viewModel.selectedAnswerIndex.collectAsStateWithLifecycle()
    val isAnswerSubmitted by viewModel.isAnswerSubmitted.collectAsStateWithLifecycle()
    val quizScore by viewModel.quizScore.collectAsStateWithLifecycle()
    val quizFinished by viewModel.quizFinished.collectAsStateWithLifecycle()

    val currentQuestion = quizSet.questions.getOrNull(currentIndex)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(16.dp),
        content = {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("quiz_interaction_overlay"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, ColorLavenderBorder),
                colors = CardDefaults.cardColors(containerColor = ColorLavenderBg)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(quizSet.emoji, fontSize = 20.sp)
                            }
                            Text(
                                text = quizSet.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorVibrantPurpleDark
                                )
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close overlay", tint = ColorVibrantPurpleDark)
                        }
                    }

                    if (!quizFinished && currentQuestion != null) {
                        Column {
                            // Progress bar
                            val progressValue = (currentIndex.toFloat() / quizSet.questions.size)
                            LinearProgressIndicator(
                                progress = progressValue,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = ColorVibrantPurplePrimary,
                                trackColor = Color.LightGray.copy(alpha = 0.3f)
                            )

                            Text(
                                text = "Question ${currentIndex + 1} of ${quizSet.questions.size}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = ColorVibrantPurplePrimary,
                                    fontWeight = FontWeight.Black
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Question Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = currentQuestion.questionText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = ColorVibrantPurpleDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Answer Options
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                currentQuestion.options.forEachIndexed { idx, option ->
                                    val isSelected = selectedAnswerIndex == idx
                                    val correctIdx = currentQuestion.correctIndex
                                    
                                    val rowColor = when {
                                        isAnswerSubmitted && idx == correctIdx -> ColorGreenBg
                                        isAnswerSubmitted && isSelected && idx != correctIdx -> ColorRedBg
                                        isSelected -> ColorVibrantPurpleLight
                                        else -> Color.White
                                    }

                                    val borderColor = when {
                                        isAnswerSubmitted && idx == correctIdx -> ColorGreenBorder
                                        isAnswerSubmitted && isSelected && idx != correctIdx -> ColorRedBorder
                                        isSelected -> ColorVibrantPurplePrimary
                                        else -> ColorLavenderBorder.copy(alpha = 0.5f)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(rowColor, RoundedCornerShape(16.dp))
                                            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                            .clickable(enabled = !isAnswerSubmitted) {
                                                viewModel.selectQuizAnswer(idx)
                                            }
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = when (idx) {
                                                    0 -> "🇦"
                                                    1 -> "🇧"
                                                    2 -> "🇨"
                                                    else -> "🇩"
                                                },
                                                fontWeight = FontWeight.Black,
                                                color = ColorVibrantPurpleDark
                                            )
                                            Text(
                                                text = option,
                                                fontWeight = FontWeight.Medium,
                                                color = ColorVibrantPurpleDark,
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (isAnswerSubmitted) {
                                                if (idx == correctIdx) {
                                                    Text("🟢", fontSize = 16.sp)
                                                } else if (isSelected) {
                                                    Text("🔴", fontSize = 16.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Explanation Block
                            if (isAnswerSubmitted) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "💡 Explanation:",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ColorVibrantPurpleDark
                                            )
                                        )
                                        Text(
                                            text = currentQuestion.explanation,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = ColorVibrantPurpleDark.copy(alpha = 0.9f)
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Actions (Submit vs Next)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (!isAnswerSubmitted) {
                                Button(
                                    onClick = { viewModel.submitQuizAnswer() },
                                    enabled = selectedAnswerIndex != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("SUBMIT CHOICE", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.nextQuizQuestion() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorGreenButton),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    val isLast = currentIndex == quizSet.questions.size - 1
                                    Text(if (isLast) "SEE RESULTS 🏆" else "NEXT QUESTION ➡️", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                    } else {
                        // QUIZ FINISHED COMPLETED STATE
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("🎉 Quiz Complete! 🎉", fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$quizScore/${quizSet.questions.size}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = ColorVibrantPurplePrimary
                                    )
                                    Text("CORRECT", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val performanceMessage = when {
                                quizScore == quizSet.questions.size -> "Perfect score! You are a brilliant theologian! 🎓🏆"
                                quizScore >= quizSet.questions.size / 2 -> "Great job! Your scripture knowledge is solid. 🌟"
                                else -> "Good effort! Keep studying scriptures to grow your knowledge! 📚🌿"
                            }

                            Text(
                                text = performanceMessage,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorVibrantPurpleDark,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = ColorVibrantPurplePrimary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("FINISH & LEAVE", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    )
}

// ----------------------------------------------------------------------
// HELPER FLOW LAYOUT COMPOSE API BACKPORT TO REDUCE EXTERNAL DEPENDENCY
// ----------------------------------------------------------------------
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val layoutWidth = constraints.maxWidth
        
        var currentX = 0
        var currentY = 0
        var maxHeightInRow = 0
        
        val itemPositions = mutableListOf<Triple<androidx.compose.ui.layout.Placeable, Int, Int>>()
        
        placeables.forEach { placeable ->
            if (currentX + placeable.width > layoutWidth) {
                // Break row
                currentX = 0
                currentY += maxHeightInRow + verticalArrangement.let { 8.dp.roundToPx() } // Default spacer
                maxHeightInRow = 0
            }
            
            itemPositions.add(Triple(placeable, currentX, currentY))
            currentX += placeable.width + horizontalArrangement.let { 8.dp.roundToPx() } // Default spacer
            if (placeable.height > maxHeightInRow) {
                maxHeightInRow = placeable.height
            }
        }
        
        val totalCalculatedHeight = currentY + maxHeightInRow
        
        layout(layoutWidth, totalCalculatedHeight.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            itemPositions.forEach { (placeable, x, y) ->
                placeable.placeRelative(x, y)
            }
        }
    }
}
