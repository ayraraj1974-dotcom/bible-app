package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.*
import com.example.ui.audio.MelodySynth
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

// Defining the Vibrant Palette Color Hexes explicitly for precise matching with user request
object VibrantColor {
    val BG_LAVENDER = Color(0xFFFEF7FF)
    val ACCENT_PURPLE = Color(0xFF6750A4)
    val BTN_LIGHT_PURPLE = Color(0xFFEADDFF)
    val TXT_DARK_PURPLE = Color(0xFF21005D)
    val CARD_PEACH = Color(0xFFFFDBCB)
    val BORDER_PEACH = Color(0xFFFFB4A2)
    val TXT_PEACH_DARK = Color(0xFF410002)
    val CARD_ICE = Color(0xFFD0E4FF)
    val BORDER_ICE = Color(0xFFA8C8FF)
    val TXT_ICE_DARK = Color(0xFF001D36)
    val CARD_LAVENDER = Color(0xFFE8DEF8)
    val BORDER_LAVENDER = Color(0xFFD0BCFF)
    val CARD_MINT = Color(0xFFC8F0D5)
    val BORDER_MINT = Color(0xFF91D3A8)
    val TXT_MINT_DARK = Color(0xFF00210B)
    val BTN_MINT = Color(0xFF006D3B)
    val CARD_RED = Color(0xFFF2B8B5)
    val BORDER_RED = Color(0xFFE46962)
}

class MainActivity : ComponentActivity() {
    private val viewModel: BibleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    MainNavigationHost(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop any active melody track synthesizer playing from hardware
        MelodySynth.stop()
    }
}

@Composable
fun MainNavigationHost(
    viewModel: BibleViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val selectedVerse by viewModel.selectedVerse.collectAsState()
    val selectedCharacter by viewModel.selectedCharacter.collectAsState()
    val selectedDoctrine by viewModel.selectedDoctrine.collectAsState()
    val selectedSong by viewModel.selectedSong.collectAsState()
    val activeQuiz by viewModel.activeQuiz.collectAsState()
    val selectedReel by viewModel.selectedReel.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VibrantColor.BG_LAVENDER)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Screen header matching Lumina design HTML layout
            AppHeader(viewModel = viewModel)

            // Content Area with animated transition based on navigation states
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // If any main entity is active we show detailed interactive overlay mode, otherwise standard tab
                when {
                    activeQuiz != null -> {
                        QuizSessionScreen(viewModel = viewModel)
                    }
                    selectedVerse != null -> {
                        VerseStudyAndReciteLab(viewModel = viewModel)
                    }
                    selectedCharacter != null -> {
                        CharacterDetailView(viewModel = viewModel)
                    }
                    selectedDoctrine != null -> {
                        DoctrineDetailView(viewModel = viewModel)
                    }
                    selectedSong != null -> {
                        SongVisualizerScreen(viewModel = viewModel)
                    }
                    selectedReel != null -> {
                        ReelImmersivePlayerScreen(viewModel = viewModel)
                    }
                    else -> {
                        // Standard tab content
                        when (currentTab) {
                            AppTab.Home -> HomeScreen(viewModel = viewModel)
                            AppTab.Verses -> VersesTabScreen(viewModel = viewModel)
                            AppTab.Characters -> CharactersTabScreen(viewModel = viewModel)
                            AppTab.Journal -> JournalTabScreen(viewModel = viewModel)
                            AppTab.Quizzes -> QuizzesTabScreen(viewModel = viewModel)
                            AppTab.Songs -> SongsTabScreen(viewModel = viewModel)
                            AppTab.Doctrines -> DoctrinesTabScreen(viewModel = viewModel)
                        }
                    }
                }
            }

            // Beautiful Bottom Navigation Bar
            AppBottomNavigation(
                currentTab = currentTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        }
    }
}

// -------------------------------------------------------------
// REUSABLE UPPER APPBAR HEADER
// -------------------------------------------------------------
@Composable
fun AppHeader(viewModel: BibleViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val selectedVerse by viewModel.selectedVerse.collectAsState()
    val selectedCharacter by viewModel.selectedCharacter.collectAsState()
    val selectedDoctrine by viewModel.selectedDoctrine.collectAsState()
    val selectedSong by viewModel.selectedSong.collectAsState()
    val activeQuiz by viewModel.activeQuiz.collectAsState()

    val isDetailActive = selectedVerse != null || selectedCharacter != null ||
            selectedDoctrine != null || selectedSong != null || activeQuiz != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isDetailActive) {
            // Back button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        when {
                            activeQuiz != null -> viewModel.quitQuiz()
                            selectedVerse != null -> viewModel.selectVerse(null)
                            selectedCharacter != null -> viewModel.selectCharacter(null)
                            selectedDoctrine != null -> viewModel.selectDoctrine(null)
                            selectedSong != null -> viewModel.selectSong(null)
                        }
                    }
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Text("⬅️", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Back to list",
                    color = VibrantColor.TXT_DARK_PURPLE,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        } else {
            // Normal Icon & Brand Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(VibrantColor.ACCENT_PURPLE, shape = CircleShape)
                        .shadow(4.dp, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📖",
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        text = "Time with GOD",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            fontSize = 22.sp
                        )
                    )
                    Text(
                        text = "Your Bible Companion",
                        color = VibrantColor.ACCENT_PURPLE,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Fast Quick Stats Pill
        Box(
            modifier = Modifier
                .background(VibrantColor.BTN_LIGHT_PURPLE, shape = RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("🔥", fontSize = 14.sp)
                Text(
                    text = "Daily Joy",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VibrantColor.TXT_DARK_PURPLE
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 1: HOME DASHBOARD (EXACTLY MATCHING VIBRANT PALETTE SCENE)
// -------------------------------------------------------------
@Composable
fun HomeScreen(viewModel: BibleViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    val manualOffset by viewModel.manualDayOffset.collectAsState()
    val customDailyStory by viewModel.customDailyStory.collectAsState()
    val isGeneratingCustomDaily by viewModel.isGeneratingCustomDaily.collectAsState()
    val customDailyError by viewModel.customDailyError.collectAsState()

    val baseEpochDays = (System.currentTimeMillis() / (1000L * 60 * 60 * 24)).toInt()
    val epochDays = java.lang.Math.abs(baseEpochDays + manualOffset)

    val sdf = java.text.SimpleDateFormat("EEEE, MMMM dd, yyyy", java.util.Locale.getDefault())
    val dateStr = sdf.format(java.util.Date(System.currentTimeMillis() + (manualOffset * 24L * 60L * 60L * 1000L)))

    // Grab daily elements safely to present in physical templates
    val dailyCharacter = if (viewModel.staticCharacters.isNotEmpty()) viewModel.staticCharacters[epochDays % viewModel.staticCharacters.size] else viewModel.staticCharacters.first()
    val dailyVerse = if (viewModel.staticVerses.isNotEmpty()) viewModel.staticVerses[epochDays % viewModel.staticVerses.size] else viewModel.staticVerses.first()
    val dailySong = if (viewModel.staticSongs.isNotEmpty()) viewModel.staticSongs[epochDays % viewModel.staticSongs.size] else viewModel.staticSongs.first()

    val scienceArguments = viewModel.staticScienceArguments
    val scientists = viewModel.staticBelievingScientists
    val heroes = viewModel.staticMissionariesAndMartyrs
    val reels = viewModel.staticReels
    val channels = viewModel.staticYouTubeFeeds

    var selectedArg by remember { mutableStateOf<ScienceGodArgument?>(null) }
    var selectedScientist by remember { mutableStateOf<BelievingScientist?>(null) }
    var selectedHero by remember { mutableStateOf<MissionaryMartyr?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 48.dp)
        ) {
            // Welcome and Intro header card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(VibrantColor.BTN_LIGHT_PURPLE, Color(0xFFF5EEFF))
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Welcome to Time with GOD! ✨",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = VibrantColor.TXT_DARK_PURPLE
                        )
                        Text(
                            text = "Purify your daily screen time. Dive into scripture recitation, dynamic sermon shorts, believing science, and courageous historical testimonies!",
                            fontSize = 13.sp,
                            color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.85f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // 📅 DAILY DATE & ACTIVE DEVOTION CONTROLS (TIME-MACHINE CONTROL)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.2.dp, VibrantColor.BORDER_PEACH.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "📅 Today's Devotional Theme",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = dateStr,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = VibrantColor.TXT_DARK_PURPLE
                                )
                            }
                            
                            // Cycle / Skip Day button
                            Button(
                                onClick = { viewModel.cycleNextDay() },
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_LIGHT_PURPLE),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🔀", fontSize = 12.sp)
                                    Text("CYCLE NEXT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VibrantColor.TXT_DARK_PURPLE)
                                }
                            }
                        }

                        HorizontalDivider(color = VibrantColor.BORDER_PEACH.copy(alpha = 0.5f))

                        if (customDailyStory != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(VibrantColor.CARD_LAVENDER.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("✨", fontSize = 16.sp)
                                        Text("AI Custom Inspiration", fontSize = 12.sp, fontWeight = FontWeight.Black, color = VibrantColor.TXT_DARK_PURPLE)
                                    }
                                    
                                    Text(
                                        text = "CLEAR AI ✖️",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Red,
                                        modifier = Modifier.clickable { viewModel.clearCustomDaily() }
                                    )
                                }

                                Text(
                                    text = customDailyStory!!,
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                
                                Button(
                                    onClick = { viewModel.generateNewCustomDaily() },
                                    colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_LIGHT_PURPLE.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("RE-GENERATE CUSTOM 🔄", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VibrantColor.TXT_DARK_PURPLE)
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "💡 Want infinite non-repeated content?",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "Generate a completely personalized, never-seen-before daily story and devotional song recommendation using Gemini API!",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    lineHeight = 15.sp
                                )
                                
                                if (isGeneratingCustomDaily) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(VibrantColor.BTN_LIGHT_PURPLE.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = VibrantColor.ACCENT_PURPLE, strokeWidth = 2.dp)
                                            Text("Crafting your unique blessing... ✨", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VibrantColor.TXT_DARK_PURPLE)
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.generateNewCustomDaily() },
                                        colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("GENERATE FRESH STORY & SONG 🕊️", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                                
                                customDailyError?.let { err ->
                                    Text(err, color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 🎥 HORIZONTAL SERMON REELS (LATEST UPLOADS)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎥 Sermon Short-Reels",
                            fontWeight = FontWeight.Black,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            fontSize = 16.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(VibrantColor.BTN_LIGHT_PURPLE, RoundedCornerShape(8.dp))
                                .clickable { viewModel.selectTab(AppTab.Songs) }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("VIEW ALL ➡️", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VibrantColor.TXT_DARK_PURPLE)
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(reels) { reel ->
                            Card(
                                modifier = Modifier
                                    .width(180.dp)
                                    .clickable { viewModel.selectReel(reel) },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .background(Color(0xFF1E1B24), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                            Text(reel.avatar, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("▶️ tap to play", fontSize = 9.sp, color = Color.White.copy(0.7f), fontWeight = FontWeight.Bold)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .align(Alignment.BottomEnd)
                                                .background(Color.Black.copy(0.6f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(reel.duration, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = reel.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = VibrantColor.TXT_DARK_PURPLE,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Speaker: ${reel.creatorName}",
                                            fontSize = 9.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Memory Verse Card (Blue Accent) - Highlight Study
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_ICE),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_ICE),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💡", fontSize = 18.sp)
                                Text(
                                    text = "Daily Memory Verse",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = VibrantColor.TXT_ICE_DARK
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("STUDIO", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = VibrantColor.TXT_ICE_DARK)
                            }
                        }

                        Text(
                            text = "\"${dailyVerse.text}\"",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = VibrantColor.TXT_ICE_DARK,
                            lineHeight = 22.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${dailyVerse.reference} ${dailyVerse.themeEmoji}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantColor.TXT_ICE_DARK.copy(alpha = 0.7f)
                            )
                            Button(
                                onClick = { viewModel.selectVerse(dailyVerse) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("home_recite_button")
                            ) {
                                Text(
                                    text = "RECITE NOW 📜",
                                    color = VibrantColor.TXT_ICE_DARK,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            // 🔬 FEATURED COSMIC APOLOGETICS (SCIENCE & GOD) CARD
            item {
                val featuredArg = if (scienceArguments.isNotEmpty()) scienceArguments[epochDays % scienceArguments.size] else scienceArguments.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                    border = BorderStroke(1.2.dp, Color(0xFFC0D3FF)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedArg = featuredArg }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE4EBFF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "⚡ APOLOGETICS FOCUS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E56C5)
                                )
                            }
                            Text("🔬", fontSize = 18.sp)
                        }

                        Text(
                            text = featuredArg.title,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFF001A4E)
                        )

                        Text(
                            text = featuredArg.summary,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dr. John Lennox's defense series",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E56C5)
                            )

                            Box(
                                modifier = Modifier
                                    .background(Color.White, CircleShape)
                                    .border(1.dp, Color(0xFFCAD8FA), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "READ ARGUMENT 💡",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1E56C5)
                                )
                            }
                        }
                    }
                }
            }

            // 👨‍🔬 BELIEVING SCIENTISTS SLIDER (TAP TO READ STORY INMODAL)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "👨‍🔬 Famous Believing Scientists",
                            fontWeight = FontWeight.Black,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "TAP TO READ",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Gray
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(scientists) { scientist ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE6E2F0)),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { selectedScientist = scientist }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(Color(0xFFF6F3FD), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(scientist.emoji, fontSize = 20.sp)
                                    }
                                    Column {
                                        Text(
                                            text = scientist.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = VibrantColor.TXT_DARK_PURPLE
                                        )
                                        Text(
                                            text = scientist.field,
                                            fontSize = 9.sp,
                                            color = Color.Gray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Character Card (Salmon Accent)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_PEACH),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectCharacter(dailyCharacter) }
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "TODAY'S DAILY CHARACTER",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_PEACH_DARK,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text("⭐", fontSize = 16.sp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color.White, shape = RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(dailyCharacter.emoji, fontSize = 34.sp)
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dailyCharacter.name,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    color = VibrantColor.TXT_PEACH_DARK
                                )
                                Text(
                                    text = dailyCharacter.storyShort,
                                    fontSize = 13.sp,
                                    color = VibrantColor.TXT_PEACH_DARK.copy(alpha = 0.8f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            // ⛵ HEROES OF THE FAITH CAROUSEL (MISSIONARIES & MARTYRS SHIELD)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✝️ Courageous Heroes of Faith",
                            fontWeight = FontWeight.Black,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "EXPLORE SACRIFICE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = VibrantColor.ACCENT_PURPLE
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(heroes) { hero ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (hero.isMartyr) Color(0xFFFFF2F0) else Color(0xFFF4FAF5)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (hero.isMartyr) Color(0xFFFFD4D2) else Color(0xFFD4ECD5)
                                ),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .width(230.dp)
                                    .clickable { selectedHero = hero }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(hero.emoji, fontSize = 20.sp)
                                        Box(
                                            modifier = Modifier
                                                .background(Color.White.copy(0.7f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (hero.isMartyr) "MARTYR" else "PIONEER",
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hero.isMartyr) Color(0xFFD32F2F) else Color(0xFF388E3C)
                                            )
                                        }
                                    }
                                    Text(
                                        text = hero.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (hero.isMartyr) Color(0xFF5C0006) else Color(0xFF003006),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hero.region,
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Pop Christian Song Card (CCM hit)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_LAVENDER),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_LAVENDER),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectSong(dailySong) }
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(Color.White, shape = RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(dailySong.emoji, fontSize = 32.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TODAY'S CCM HIT HIGHLIGHT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantColor.TXT_DARK_PURPLE,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = dailySong.title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = VibrantColor.TXT_DARK_PURPLE
                            )
                            Text(
                                text = "${dailySong.artist} • ${dailySong.album}",
                                fontSize = 12.sp,
                                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.75f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(VibrantColor.ACCENT_PURPLE, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎵", fontSize = 18.sp)
                        }
                    }
                }
            }

            // Grid Split: Daily Quiz & Grace Insight
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quiz Box
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(VibrantColor.CARD_LAVENDER, shape = RoundedCornerShape(28.dp))
                            .border(1.dp, VibrantColor.BORDER_LAVENDER, shape = RoundedCornerShape(28.dp))
                            .padding(16.dp)
                            .height(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🧠", fontSize = 24.sp)
                            Column {
                                Text(
                                    text = "Daily Quiz",
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_DARK_PURPLE,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Test scripture wisdom.",
                                    fontSize = 11.sp,
                                    color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.7f)
                                )
                            }
                            Button(
                                onClick = { viewModel.selectTab(AppTab.Quizzes) },
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .testTag("play_quiz_button"),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("PLAY", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Grace Box
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(VibrantColor.CARD_MINT, shape = RoundedCornerShape(28.dp))
                            .border(1.dp, VibrantColor.BORDER_MINT, shape = RoundedCornerShape(28.dp))
                            .padding(16.dp)
                            .height(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🎁", fontSize = 24.sp)
                            Column {
                                Text(
                                    text = "Grace Doctrine",
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_MINT_DARK,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Free unearned favor.",
                                    fontSize = 11.sp,
                                    color = VibrantColor.TXT_MINT_DARK.copy(alpha = 0.7f)
                                )
                            }
                            Button(
                                onClick = {
                                    val grace = viewModel.staticDoctrines.find { it.id == "d2" }
                                    if (grace != null) {
                                        viewModel.selectDoctrine(grace)
                                    } else {
                                        viewModel.selectTab(AppTab.Doctrines)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_MINT),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .testTag("learn_doctrine_button"),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("LEARN", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 📡 ALGORITHM PURIFYING YOUTUBE CHANNELS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "📡 Purify Your Algorithm Feeds",
                        fontWeight = FontWeight.Black,
                        color = VibrantColor.TXT_DARK_PURPLE,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Curated uplifting YouTube channels for your spiritual diet:",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    channels.take(2).forEach { channel ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFEFEAF9)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(VibrantColor.CARD_ICE, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(channel.emoji, fontSize = 18.sp)
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = channel.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = VibrantColor.TXT_DARK_PURPLE
                                    )
                                    Text(
                                        text = channel.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFCF1322)
                                    )
                                }

                                Button(
                                    onClick = { uriHandler.openUri(channel.url) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_MINT),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("VISIT 🌐", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom horizontal slider of all available doctrines for beautiful exploration
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Explore Core Doctrines 🕊️",
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.TXT_DARK_PURPLE,
                        fontSize = 16.sp
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(viewModel.staticDoctrines) { doctrine ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_RED),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, VibrantColor.BORDER_RED),
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { viewModel.selectDoctrine(doctrine) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(doctrine.emoji, fontSize = 24.sp)
                                    Column {
                                        Text(
                                            text = doctrine.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = VibrantColor.TXT_PEACH_DARK
                                        )
                                        Text(
                                            text = doctrine.simpleExplanation,
                                            fontSize = 11.sp,
                                            color = VibrantColor.TXT_PEACH_DARK.copy(alpha = 0.75f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // IN-SCREEN POPUP OVERLAYS directly on HomeScreen for seamless experience!
        // -------------------------------------------------------------
        selectedArg?.let { arg ->
            ScienceArgumentOverlay(viewModel = viewModel, argument = arg, onDismiss = { selectedArg = null })
        }

        selectedScientist?.let { scientist ->
            ScientistBiographyOverlay(viewModel = viewModel, scientist = scientist, onDismiss = { selectedScientist = null })
        }

        selectedHero?.let { hero ->
            MissionaryMartyrBiographyOverlay(viewModel = viewModel, hero = hero, onDismiss = { selectedHero = null })
        }
    }
}

// -------------------------------------------------------------
// TAB 2: VERSES SCREEN (WITH PROGRESS TRAIL & LAB ACCESS)
// -------------------------------------------------------------
@Composable
fun VersesTabScreen(viewModel: BibleViewModel) {
    val verses = viewModel.staticVerses
    val progressMap by viewModel.verseProgress.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Memory Verse Studio 📜",
                fontWeight = FontWeight.Black,
                color = VibrantColor.TXT_DARK_PURPLE,
                fontSize = 20.sp
            )
            Text(
                text = "Recite & check. Boost memory with customizable hide sliders!",
                fontSize = 13.sp,
                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.75f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(verses) { verse ->
                val progress = progressMap[verse.id]
                val isMemorized = progress?.isMemorized == true

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectVerse(verse) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMemorized) VibrantColor.CARD_MINT else VibrantColor.CARD_ICE
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isMemorized) VibrantColor.BORDER_MINT else VibrantColor.BORDER_ICE
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = verse.reference,
                                fontWeight = FontWeight.Bold,
                                color = if (isMemorized) VibrantColor.TXT_MINT_DARK else VibrantColor.TXT_ICE_DARK,
                                fontSize = 15.sp
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(0.6f), shape = RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isMemorized) "Memorized ✨" else "Learning 📝",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMemorized) VibrantColor.TXT_MINT_DARK else VibrantColor.TXT_ICE_DARK
                                )
                            }
                        }

                        Text(
                            text = "\"${verse.text}\"",
                            fontSize = 15.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = if (isMemorized) VibrantColor.TXT_MINT_DARK else VibrantColor.TXT_ICE_DARK
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            verse.tags.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(0.3f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 9.sp,
                                        color = if (isMemorized) VibrantColor.TXT_MINT_DARK else VibrantColor.TXT_ICE_DARK
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Subview: Immersive Memory Lab for Recitation (Sliders & Unscramble game!)
@Composable
fun VerseStudyAndReciteLab(viewModel: BibleViewModel) {
    val verse = viewModel.selectedVerse.collectAsState().value ?: return
    val mode by viewModel.verseMode.collectAsState()
    val progressMap by viewModel.verseProgress.collectAsState()
    val isMemorized = progressMap[verse.id]?.isMemorized == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Lab Badge Header
        Box(
            modifier = Modifier
                .background(VibrantColor.CARD_ICE, shape = RoundedCornerShape(16.dp))
                .border(1.dp, VibrantColor.BORDER_ICE, shape = RoundedCornerShape(16.dp))
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(verse.themeEmoji, fontSize = 24.sp)
                Column {
                    Text(
                        text = "RECITE & MEMORIZE LAB",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.TXT_ICE_DARK
                    )
                    Text(
                        text = verse.reference,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = VibrantColor.TXT_ICE_DARK
                    )
                }
            }
        }

        // Segment selector tabs for study mode
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(0.5f), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Tab 1: Classic view
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (mode is VerseMode.View) VibrantColor.ACCENT_PURPLE else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { viewModel.setVerseMode(VerseMode.View) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Insight 💡",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (mode is VerseMode.View) Color.White else VibrantColor.TXT_DARK_PURPLE
                )
            }

            // Tab 2: Sliding hide tester
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .background(
                        if (mode is VerseMode.PracticeSlider) VibrantColor.ACCENT_PURPLE else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { viewModel.setVerseMode(VerseMode.PracticeSlider(0.3f)) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Progressive Hide 🫣",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (mode is VerseMode.PracticeSlider) Color.White else VibrantColor.TXT_DARK_PURPLE
                )
            }

            // Tab 3: Word unscramble
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .background(
                        if (mode is VerseMode.Unscramble) VibrantColor.ACCENT_PURPLE else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { viewModel.setVerseMode(VerseMode.Unscramble) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Unscramble 🧩",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (mode is VerseMode.Unscramble) Color.White else VibrantColor.TXT_DARK_PURPLE
                )
            }
        }

        // Subview dependent on active mode
        when (val activeMode = mode) {
            is VerseMode.View -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Scripture Verse",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = VibrantColor.TXT_PEACH_DARK
                        )
                        Text(
                            text = "\"${verse.text}\"",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            lineHeight = 28.sp
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_PEACH),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Easy Explanation 📚",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = VibrantColor.TXT_PEACH_DARK
                        )
                        Text(
                            text = verse.explanation,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = VibrantColor.TXT_PEACH_DARK.copy(0.9f)
                        )
                    }
                }
            }

            is VerseMode.PracticeSlider -> {
                var sliderValue by remember { mutableStateOf(activeMode.hidePercent) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_ICE),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Practice Challenge: Recite out loud!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = VibrantColor.TXT_ICE_DARK,
                            letterSpacing = 1.sp
                        )

                        // Render the verse text where words are hidden depending on slider value
                        val words = verse.text.split(" ")
                        val totalWordsToHide = (words.size * sliderValue).toInt()
                        // Random indices to hide
                        val indicesToHide = remember(sliderValue) {
                            val list = words.indices.toList()
                            list.shuffled().take(totalWordsToHide).toSet()
                        }

                        val renderedWords = words.mapIndexed { index, word ->
                            if (indicesToHide.contains(index)) {
                                "____"
                            } else {
                                word
                            }
                        }.joinToString(" ")

                        Text(
                            text = renderedWords,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Column {
                            Text(
                                text = "Difficulty (Drag to hide words): ${(sliderValue * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VibrantColor.TXT_DARK_PURPLE
                            )

                            Slider(
                                value = sliderValue,
                                onValueChange = { sliderValue = it },
                                colors = SliderDefaults.colors(
                                    thumbColor = VibrantColor.ACCENT_PURPLE,
                                    activeTrackColor = VibrantColor.ACCENT_PURPLE
                                )
                            )
                        }

                        Button(
                            onClick = {
                                // Mark as memorized manually on slider practice completion
                                viewModel.selectVerse(null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("I Memorized It! ✨")
                        }
                    }
                }
            }

            is VerseMode.Unscramble -> {
                val unscrambleWords by viewModel.unscrambleWords.collectAsState()
                val userSelectedWords by viewModel.userSelectedWords.collectAsState()
                val activeIndices by viewModel.unscrambleActiveIndices.collectAsState()
                val success by viewModel.unscrambleSuccess.collectAsState()

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_LAVENDER),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Unscramble puzzle: Click words in order!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = VibrantColor.TXT_DARK_PURPLE
                        )

                        // Current User Choice progress
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VibrantColor.BG_LAVENDER, RoundedCornerShape(12.dp))
                                .border(1.dp, VibrantColor.BORDER_LAVENDER, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .heightIn(min = 50.dp)
                        ) {
                            if (userSelectedWords.isEmpty()) {
                                Text(
                                    "Your assembly will appear here...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontStyle = FontStyle.Italic,
                                        color = VibrantColor.ACCENT_PURPLE.copy(alpha = 0.5f)
                                    )
                                )
                            } else {
                                Text(
                                    text = userSelectedWords.joinToString(" "),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_DARK_PURPLE
                                )
                            }
                        }

                        if (success) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(VibrantColor.CARD_MINT, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "🎉 Perfect Match! Recited successfully and progress saved is 100%! Excellent work!",
                                    color = VibrantColor.TXT_MINT_DARK,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Button(
                                onClick = { viewModel.selectVerse(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_MINT),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CONGRATULATIONS!")
                            }
                        } else {
                            // Render list of word bubbles to tap
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                unscrambleWords.forEachIndexed { idx, word ->
                                    val isPicked = activeIndices.contains(idx)
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isPicked) Color.LightGray.copy(0.4f) else VibrantColor.CARD_LAVENDER,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable(!isPicked) {
                                                viewModel.selectUnscrambleWord(idx, word)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = word,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPicked) Color.Gray else VibrantColor.TXT_DARK_PURPLE,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.resetUnscrambleGame() },
                                    colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.CARD_RED),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reset 🔄", color = VibrantColor.TXT_PEACH_DARK)
                                }
                            }
                        }
                    }
                }
            }
        }

        GeminiInquiryLayout(
            viewModel = viewModel,
            topicName = "Memory Verse: ${verse.reference}",
            contextDescription = verse.text + " (Explanation: " + verse.explanation + ")",
            contextType = "verse"
        )
    }
}

// Simple FlowRow helper for layout
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // Basic flex-row container utilizing Row + wrapping logic can be simulated beautifully
    // For general sizing, standard Box or simple horizontal grids do marvelously
    // Here we wrap standard elements nicely within a Box with flow
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                // A simplified rendering grid that behaves well for medium layouts
                var count = 0
                val total = 10
                Row(horizontalArrangement = horizontalArrangement) {
                    content()
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 3: CHARACTERS CATALOG (DAILY HERO STORIES)
// -------------------------------------------------------------
@Composable
fun CharactersTabScreen(viewModel: BibleViewModel) {
    val characters = viewModel.staticCharacters
    val dbProgress by viewModel.characterProgress.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Bible Character Chronicles 🌾",
                fontWeight = FontWeight.Black,
                color = VibrantColor.TXT_DARK_PURPLE,
                fontSize = 20.sp
            )
            Text(
                text = "Uncover courageous journeys. Click to read deep-dives!",
                fontSize = 13.sp,
                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.75f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(characters) { character ->
                val stats = dbProgress[character.id]
                val isRead = stats?.isRead == true
                val isFav = stats?.isFavorite == true

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectCharacter(character) },
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_PEACH),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color.White, shape = RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(character.emoji, fontSize = 28.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = character.name,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = VibrantColor.TXT_PEACH_DARK
                                )
                                if (isFav) Text("❤️", fontSize = 12.sp)
                            }
                            Text(
                                text = character.role,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantColor.ACCENT_PURPLE
                            )
                            Text(
                                text = character.storyShort,
                                fontSize = 12.sp,
                                color = VibrantColor.TXT_PEACH_DARK.copy(0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Done Indicator
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (isRead) VibrantColor.BTN_MINT else Color.White.copy(0.5f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isRead) {
                                Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("📖", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterDetailView(viewModel: BibleViewModel) {
    val character = viewModel.selectedCharacter.collectAsState().value ?: return
    val dbProgress by viewModel.characterProgress.collectAsState()
    val isFav = dbProgress[character.id]?.isFavorite == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Visual Card
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_PEACH),
            border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH),
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = character.era,
                        color = VibrantColor.TXT_PEACH_DARK.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = { viewModel.toggleCharacterFavorite(character.id) }
                    ) {
                        Text(
                            text = if (isFav) "❤️" else "🖤",
                            fontSize = 20.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.White, shape = CircleShape)
                        .shadow(4.dp, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(character.emoji, fontSize = 42.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = character.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = VibrantColor.TXT_PEACH_DARK
                )

                Text(
                    text = character.role,
                    fontSize = 14.sp,
                    color = VibrantColor.ACCENT_PURPLE,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Full short story card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "His/Her Story 📖",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = VibrantColor.TXT_DARK_PURPLE
                )
                Text(
                    text = character.storyShort,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.85f)
                )
            }
        }

        // Actionable / Key Lesson Card
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_MINT),
            border = BorderStroke(1.dp, VibrantColor.BORDER_MINT),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💡", fontSize = 18.sp)
                    Text(
                        text = "Key Lesson for Today",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.TXT_MINT_DARK
                    )
                }
                Text(
                    text = character.keyLesson,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = VibrantColor.TXT_MINT_DARK.copy(0.9f)
                )
            }
        }

        // Scripture pointers
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_ICE),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Key Scripture Pointers 🎯",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VibrantColor.TXT_ICE_DARK
                )
                Text(
                    text = character.keyScripture,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VibrantColor.TXT_ICE_DARK
                )
            }
        }

        GeminiInquiryLayout(
            viewModel = viewModel,
            topicName = character.name,
            contextDescription = character.storyShort + " Key Lesson: " + character.keyLesson + " Scripture: " + character.keyScripture,
            contextType = "character"
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// -------------------------------------------------------------
// TAB 4: INTERACTIVE SCRIPTURE QUIZZES
// -------------------------------------------------------------
@Composable
fun QuizzesTabScreen(viewModel: BibleViewModel) {
    val quizSets = viewModel.staticQuizzes
    val results by viewModel.quizResults.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Scripture Quiz Room 🎯",
                fontWeight = FontWeight.Black,
                color = VibrantColor.TXT_DARK_PURPLE,
                fontSize = 20.sp
            )
            Text(
                text = "Keep your scripture knowledge sharp! Complete real-time tasks.",
                fontSize = 13.sp,
                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.75f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            // General Active quizzes
            items(quizSets) { quiz ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_LAVENDER),
                    border = BorderStroke(1.dp, VibrantColor.BORDER_LAVENDER),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.White, shape = RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(quiz.emoji, fontSize = 26.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quiz.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = VibrantColor.TXT_DARK_PURPLE
                            )
                            Text(
                                text = "${quiz.questions.size} Multiple-choice questions",
                                fontSize = 12.sp,
                                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.8f)
                            )
                        }

                        Button(
                            onClick = { viewModel.startQuiz(quiz) },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("start_quiz_${quiz.id}")
                        ) {
                            Text("Solve", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Historical scorecard logs
            if (results.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your High Scores 🏆",
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.TXT_DARK_PURPLE,
                        fontSize = 15.sp
                    )
                }

                items(results) { res ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, shape = RoundedCornerShape(16.dp))
                            .border(1.dp, VibrantColor.BORDER_LAVENDER, shape = RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = res.quizTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = VibrantColor.TXT_DARK_PURPLE
                                )
                                Text(
                                    text = "Completed in local time",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(VibrantColor.CARD_MINT, shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Score: ${res.score}/${res.total}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = VibrantColor.TXT_MINT_DARK
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Subview: Immersive Quiz execution flow
@Composable
fun QuizSessionScreen(viewModel: BibleViewModel) {
    val quiz = viewModel.activeQuiz.collectAsState().value ?: return
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnsIndex by viewModel.selectedAnswerIndex.collectAsState()
    val isSubmitted by viewModel.isAnswerSubmitted.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val finished by viewModel.quizFinished.collectAsState()

    val currentQuestion = quiz.questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ProgressBar / Progress Indicator
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = quiz.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = VibrantColor.TXT_DARK_PURPLE
                )
                Text(
                    text = "Question ${currentIndex + 1} of ${quiz.questions.size}",
                    fontSize = 12.sp,
                    color = VibrantColor.ACCENT_PURPLE,
                    fontWeight = FontWeight.Bold
                )
            }

            LinearProgressIndicator(
                progress = (currentIndex + 1).toFloat() / quiz.questions.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = VibrantColor.ACCENT_PURPLE,
                trackColor = Color.LightGray.copy(0.4f)
            )
        }

        if (finished) {
            // Congrats summary
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_MINT),
                border = BorderStroke(1.dp, VibrantColor.BORDER_MINT),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🎉", fontSize = 54.sp)
                    Text(
                        text = "Quiz Completed!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = VibrantColor.TXT_MINT_DARK
                    )
                    Text(
                        text = "Fantastic effort! You scored ${score} out of ${quiz.questions.size}.",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = VibrantColor.TXT_MINT_DARK.copy(0.85f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.quitQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_MINT),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Lobby ➡️")
                    }
                }
            }
        } else {
            // Active Question Prompt Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, VibrantColor.BORDER_LAVENDER),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentQuestion.questionText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.TXT_DARK_PURPLE,
                        lineHeight = 22.sp
                    )
                }
            }

            // Options List
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                currentQuestion.options.forEachIndexed { optIdx, optionText ->
                    val isSelected = selectedAnsIndex == optIdx

                    val itemColor = when {
                        isSubmitted && optIdx == currentQuestion.correctIndex -> VibrantColor.CARD_MINT
                        isSubmitted && isSelected && optIdx != currentQuestion.correctIndex -> VibrantColor.CARD_RED
                        isSelected -> VibrantColor.CARD_ICE
                        else -> Color.White
                    }

                    val borderColor = when {
                        isSubmitted && optIdx == currentQuestion.correctIndex -> VibrantColor.BORDER_MINT
                        isSubmitted && isSelected && optIdx != currentQuestion.correctIndex -> VibrantColor.BORDER_RED
                        isSelected -> VibrantColor.BORDER_ICE
                        else -> Color.LightGray.copy(0.5f)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(itemColor, shape = RoundedCornerShape(16.dp))
                            .border(1.dp, borderColor, shape = RoundedCornerShape(16.dp))
                            .clickable(!isSubmitted) { viewModel.selectQuizAnswer(optIdx) }
                            .padding(14.dp)
                            .testTag("option_$optIdx")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (optIdx) {
                                    0 -> "🇦"
                                    1 -> "🇧"
                                    2 -> "🇨"
                                    else -> "🇩"
                                },
                                fontSize = 16.sp
                            )
                            Text(
                                text = optionText,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = VibrantColor.TXT_DARK_PURPLE
                            )
                        }
                    }
                }
            }

            // Explanation & Submit control flow
            if (isSubmitted) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedAnsIndex == currentQuestion.correctIndex) VibrantColor.CARD_MINT else VibrantColor.CARD_RED
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (selectedAnsIndex == currentQuestion.correctIndex) "Excellent! Correct! 🎉" else "Almost! Correct answer was Option ${currentQuestion.correctIndex + 1}.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = VibrantColor.TXT_DARK_PURPLE
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentQuestion.explanation,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.9f)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (currentIndex + 1 < quiz.questions.size) "Next question ➡️" else "Finish Result 🏆",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.submitQuizAnswer() },
                    enabled = selectedAnsIndex != null,
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_answer_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Submit Answer 🚀", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// -------------------------------------------------------------
// TAB: JOURNAL / REFLECTIONS COMPANION
// -------------------------------------------------------------
@Composable
fun JournalTabScreen(viewModel: BibleViewModel) {
    val journalEntries by viewModel.journalEntries.collectAsState()
    val manualOffset by viewModel.manualDayOffset.collectAsState()

    val baseEpochDays = (System.currentTimeMillis() / (1000L * 60 * 60 * 24)).toInt()
    val epochDays = java.lang.Math.abs(baseEpochDays + manualOffset)
    val dailyCharacter = if (viewModel.staticCharacters.isNotEmpty()) viewModel.staticCharacters[epochDays % viewModel.staticCharacters.size] else null
    val dailyVerse = if (viewModel.staticVerses.isNotEmpty()) viewModel.staticVerses[epochDays % viewModel.staticVerses.size] else null

    var titleText by remember { mutableStateOf("") }
    var storyNameText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var verseText by remember { mutableStateOf("") }

    val context = androidx.compose.ui.platform.LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // HEADER TITLE WITH EXCELLENT SPACING
        item {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = "✍️ Spiritual Journal",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = VibrantColor.TXT_DARK_PURPLE
                )
                Text(
                    text = "Harvest your thoughts & preserve the daily footprints of God's love on your life.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // FORM TO WRITE NEW REFLECTION
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.2.dp, VibrantColor.BORDER_PEACH.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "✨ Log Today's Reflection",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = VibrantColor.TXT_DARK_PURPLE
                    )

                    // Helper button to prefill today's data!
                    if (dailyCharacter != null || dailyVerse != null) {
                        Button(
                            onClick = {
                                titleText = "Reflection on ${dailyCharacter?.name}"
                                storyNameText = dailyCharacter?.name ?: ""
                                verseText = dailyVerse?.reference ?: ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_LIGHT_PURPLE),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🪄", fontSize = 14.sp)
                                Text(
                                    text = "AUTO-FILL TODAY'S DAILY THEME",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.TXT_DARK_PURPLE
                                )
                            }
                        }
                    }

                    // 1. Note Title TextField
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("Reflection Title (e.g. Joy in Trial)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VibrantColor.ACCENT_PURPLE,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    // 2. Topic/Story Reference TextField
                    OutlinedTextField(
                        value = storyNameText,
                        onValueChange = { storyNameText = it },
                        label = { Text("Daily Story / Character (e.g. Esther)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VibrantColor.ACCENT_PURPLE,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    // 3. Verse Reference TextField
                    OutlinedTextField(
                        value = verseText,
                        onValueChange = { verseText = it },
                        label = { Text("Scripture Verse Reference (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VibrantColor.ACCENT_PURPLE,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    // 4. Detailed Spiritual Note Reflection TextField
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Spiritual Reflection & Prayer Thoughts...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VibrantColor.ACCENT_PURPLE,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Button(
                        onClick = {
                            if (titleText.trim().isEmpty() || noteText.trim().isEmpty()) {
                                Toast.makeText(context, "Please enter a Title and Reflection!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveJournal(
                                    title = titleText.trim(),
                                    storyName = storyNameText.trim(),
                                    noteText = noteText.trim(),
                                    verseRef = verseText.trim()
                                )
                                // Clear input form on successful save
                                titleText = ""
                                storyNameText = ""
                                noteText = ""
                                verseText = ""
                                Toast.makeText(context, "🕊️ Saved to your spiritual milestones!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💾", fontSize = 16.sp)
                            Text("SAVE TO SACRED JOURNAL", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
            }
        }

        // JOURNAL HISTORY TITLE
        item {
            Text(
                text = "📜 Recorded Journal Footprints (${journalEntries.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = VibrantColor.TXT_DARK_PURPLE,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // LIST OF ENTRIES OR EMPTY STATE
        if (journalEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_PEACH.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🌱", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your Sacred Journal is Empty",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = VibrantColor.TXT_PEACH_DARK
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Write your very first spiritual milestone above to cultivate your progression in faith!",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        } else {
            items(journalEntries.size) { index ->
                val entry = journalEntries[index]
                val sdf = java.text.SimpleDateFormat("MMM dd, yyyy • hh:mm a", java.util.Locale.getDefault())
                val formattedDate = sdf.format(java.util.Date(entry.timestamp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEFEBF6)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = VibrantColor.TXT_DARK_PURPLE
                                )
                                Text(
                                    text = "📅 $formattedDate",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            IconButton(
                                onClick = {
                                    viewModel.deleteJournal(entry.id)
                                    Toast.makeText(context, "Removed entry from journal.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Text("🗑️", fontSize = 14.sp)
                            }
                        }

                        if (entry.storyName.isNotEmpty() || entry.verseReference.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (entry.storyName.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .background(VibrantColor.CARD_LAVENDER.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "📖 ${entry.storyName}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VibrantColor.TXT_DARK_PURPLE
                                        )
                                    }
                                }
                                if (entry.verseReference.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .background(VibrantColor.CARD_ICE.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "📜 ${entry.verseReference}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VibrantColor.TXT_ICE_DARK
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = Color(0xFFF1EEF5), thickness = 1.dp)

                        Text(
                            text = entry.noteText,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 5: WISDOM, APOLOGETICS & HEROES OF FAITH
// -------------------------------------------------------------
@Composable
fun DoctrinesTabScreen(viewModel: BibleViewModel) {
    val doctrines = viewModel.staticDoctrines
    val scienceArguments = viewModel.staticScienceArguments
    val scientists = viewModel.staticBelievingScientists
    val heroes = viewModel.staticMissionariesAndMartyrs

    var activeSubTab by remember { mutableStateOf(0) } // 0: Doctrines, 1: Science & God, 2: Scientists, 3: Heroes
    var selectedArg by remember { mutableStateOf<ScienceGodArgument?>(null) }
    var selectedScientist by remember { mutableStateOf<BelievingScientist?>(null) }
    var selectedHero by remember { mutableStateOf<MissionaryMartyr?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Aesthetic Section Header
        Column {
            Text(
                text = "Wisdom & Reason 💡",
                fontWeight = FontWeight.Black,
                color = VibrantColor.TXT_DARK_PURPLE,
                fontSize = 20.sp
            )
            Text(
                text = "Unifying intellectual theology, cosmic science, and courageous history.",
                fontSize = 13.sp,
                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.75f)
            )
        }

        // Horizontal Scrollable Sub-Tab Pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf(
                Pair("🎨 Doctrines", 0),
                Pair("🔬 Science & God", 1),
                Pair("👨‍🔬 Scientists", 2),
                Pair("✝️ Heroes of Faith", 3)
            )
            items(tabs) { (label, index) ->
                val isSelected = activeSubTab == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) VibrantColor.BTN_LIGHT_PURPLE else Color.Transparent)
                        .clickable { activeSubTab = index }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSelected) VibrantColor.TXT_DARK_PURPLE else Color.Gray
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeSubTab) {
                0 -> {
                    // TAB 0: ORIGINAL BIBLICAL DOCTRINES
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(doctrines) { doc ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectDoctrine(doc) },
                                colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_MINT),
                                border = BorderStroke(1.dp, VibrantColor.BORDER_MINT),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(Color.White, shape = RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(doc.emoji, fontSize = 24.sp)
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = doc.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = VibrantColor.TXT_MINT_DARK
                                        )
                                        Text(
                                            text = doc.simpleExplanation,
                                            fontSize = 12.sp,
                                            color = VibrantColor.TXT_MINT_DARK.copy(0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Text("➡️", fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // TAB 1: SCIENCE & GOD APOLOGETICS (ANSWERING ATHEISM & NO GOD BUT SCIENCE DILEMMA)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                                border = BorderStroke(1.dp, Color(0xFFC0D3FF)),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "⚡ Faith & Science Connection",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF002266)
                                    )
                                    Text(
                                        text = "Are Science & God at war? No! Many modern minds think 'no god but science.' But pure science assumes order, mathematics, and natural laws. Explore Dr. John Lennox's rational insights proving physical laws call directly for a Creator Mind.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF003399),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }

                        items(scienceArguments) { arg ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedArg = arg },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE0E6F0)),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(Color(0xFFEFF3FF), shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(arg.emoji, fontSize = 24.sp)
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = arg.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF001A4E)
                                        )
                                        Text(
                                            text = arg.category,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1E56C5)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = arg.summary,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 14.sp
                                        )
                                    }

                                    Text("💡", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // TAB 2: FAMOUS BELIEVING SCIENTISTS
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(scientists) { scientist ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedScientist = scientist },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFDCD6EE)),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(Color(0xFFF3EEFF), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(scientist.emoji, fontSize = 20.sp)
                                            }

                                            Column {
                                                Text(
                                                    text = scientist.name,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp,
                                                    color = VibrantColor.TXT_DARK_PURPLE
                                                )
                                                Text(
                                                    text = "${scientist.field} • ${scientist.era}",
                                                    fontSize = 11.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }

                                        Text("📖", fontSize = 16.sp)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFFFFAF0), RoundedCornerShape(12.dp))
                                            .border(0.5.dp, Color(0xFFFFE0B2), RoundedCornerShape(12.dp))
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "\"${scientist.quote}\"",
                                            fontSize = 11.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = Color(0xFFD84315),
                                            lineHeight = 15.sp
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Contribution: ${scientist.contribution}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.DarkGray
                                        )
                                        Text(
                                            text = "Read faith files ➡️",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = VibrantColor.ACCENT_PURPLE
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // TAB 3: MISSIONARIES & MARTYRS STORIES
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(heroes) { hero ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedHero = hero },
                                colors = CardDefaults.cardColors(containerColor = if (hero.isMartyr) Color(0xFFFFF1F0) else Color(0xFFF2FBF4)),
                                border = BorderStroke(1.dp, if (hero.isMartyr) Color(0xFFFFCCC7) else Color(0xFFD3F9D8)),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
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
                                                Text(hero.emoji, fontSize = 20.sp)
                                            }

                                            Column {
                                                Text(
                                                    text = hero.name,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp,
                                                    color = if (hero.isMartyr) Color(0xFF820014) else Color(0xFF135200)
                                                )
                                                Text(
                                                    text = "Era: ${hero.era} • Region: ${hero.region}",
                                                    fontSize = 11.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (hero.isMartyr) Color(0xFFFFF1F0) else Color(0xFFF2FBF4),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (hero.isMartyr) Color(0xFFFF4D4F) else Color(0xFF52C41A),
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (hero.isMartyr) "MARTYR 🪨" else "MISSIONARY ⛵",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hero.isMartyr) Color(0xFFCF1322) else Color(0xFF389E0D)
                                            )
                                        }
                                    }

                                    Text(
                                        text = hero.summary,
                                        fontSize = 11.sp,
                                        color = Color.DarkGray,
                                        lineHeight = 15.sp
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "READ SACRIFICE HISTORY 📜",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (hero.isMartyr) Color(0xFFCF1322) else Color(0xFF389E0D)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // INTERACTIVE MODAL OVERLAYS IN-SCREEN
    selectedArg?.let { arg ->
        ScienceArgumentOverlay(viewModel = viewModel, argument = arg, onDismiss = { selectedArg = null })
    }

    selectedScientist?.let { scientist ->
        ScientistBiographyOverlay(viewModel = viewModel, scientist = scientist, onDismiss = { selectedScientist = null })
    }

    selectedHero?.let { hero ->
        MissionaryMartyrBiographyOverlay(viewModel = viewModel, hero = hero, onDismiss = { selectedHero = null })
    }
}

// -------------------------------------------------------------
// DYNAMIC AI STUDY INQUIRY WITH VICO-STRENGTH RICH CARDS (GEMINI API)
// -------------------------------------------------------------
@Composable
fun GeminiInquiryLayout(
    viewModel: BibleViewModel,
    topicName: String,
    contextDescription: String,
    contextType: String
) {
    val aiExplanation by viewModel.aiExplanation.collectAsState()
    val isGeneratingAI by viewModel.isGeneratingAI.collectAsState()
    val aiError by viewModel.aiError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (aiExplanation == null && !isGeneratingAI && aiError == null) {
            Button(
                onClick = { viewModel.askAiAbout(topicName, contextDescription, contextType) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6F35A5)),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✨", fontSize = 16.sp)
                    Text(
                        text = "Inquire with Divine AI Scholars",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        } else if (isGeneratingAI) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF7FF)),
                border = BorderStroke(1.2.dp, Color(0xFFDCD0FF)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF6F35A5),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Synthesizing dynamic AI response...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF6F35A5)
                    )
                    Text(
                        text = "Weaving complete, high-quality, scientifically sound notes. This may take up to 10 seconds of reflection.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                }
            }
        } else if (aiExplanation != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6FE)),
                border = BorderStroke(1.5.dp, Color(0xFFE2D5F9)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("✨", fontSize = 16.sp)
                            Text(
                                text = "Dynamic AI Theological Insights",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = Color(0xFF4A148C)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE2D5F9), RoundedCornerShape(10.dp))
                                .clickable { viewModel.clearAIState() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Reset", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2D5F9))

                    val paragraphs = aiExplanation!!.split("\n")
                    paragraphs.forEach { para ->
                        if (para.trim().isNotEmpty()) {
                            val cleanPara = para.trim()
                            
                            val isHeader = cleanPara.startsWith("#") || cleanPara.startsWith("1.") || cleanPara.startsWith("2.") || cleanPara.startsWith("3.") || cleanPara.startsWith("4.")
                            val isBullet = cleanPara.startsWith("•") || cleanPara.startsWith("-") || cleanPara.startsWith("*")
                            
                            Text(
                                text = cleanPara.replace("**", "").replace("#", "").replace("*", ""),
                                fontSize = if (isHeader) 13.sp else 12.sp,
                                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                                color = if (isHeader) Color(0xFF4A148C) else Color.DarkGray,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(
                                    start = if (isBullet) 8.dp else 0.dp,
                                    top = if (isHeader) 6.dp else 2.dp,
                                    bottom = 2.dp
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "🔒 Security Warning: This explanation is dynamically synthesized by the advanced gemini-3.5-flash AI model in real-time. Verify findings with trusted local church elders and scholars.",
                        fontSize = 9.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.Gray,
                        lineHeight = 13.sp
                    )
                }
            }
        } else if (aiError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2F0)),
                border = BorderStroke(1.dp, Color(0xFFFFCCC7)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Generation Hindered ⚠️",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFCF1322),
                        fontSize = 13.sp
                    )
                    Text(
                        text = aiError!!,
                        fontSize = 11.sp,
                        color = Color(0xFFCF1322),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { viewModel.askAiAbout(topicName, contextDescription, contextType) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCF1322)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Retry", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// OVERLAY VIEWS
// -------------------------------------------------------------
@Composable
fun ScienceArgumentOverlay(viewModel: BibleViewModel, argument: ScienceGodArgument, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.6f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* prevent bubble up */ }
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, Color(0xFFC0D3FF))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE4EBFF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = argument.category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E56C5)
                            )
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Text("❌", fontSize = 14.sp)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFFF0F4FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(argument.emoji, fontSize = 28.sp)
                    }
                    Text(
                        text = argument.title,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color(0xFF001D56)
                    )
                }

                HorizontalDivider(color = Color(0xFFE4E8F0))

                // The Dilemma vs The Proof
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "🔬 Scientific Summary",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF001D56)
                    )
                    Text(
                        text = argument.summary,
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp
                    )
                }

                // DR JOHN LENNOX INSIGHT
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FF)),
                    border = BorderStroke(1.dp, Color(0xFFCAD8FA)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🎓", fontSize = 14.sp)
                            Text(
                                text = "Dr. John Lennox's Explanatory Insight",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Color(0xFF1E56C5)
                            )
                        }
                        Text(
                            text = argument.johnLennoxInsight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF001A4E),
                            lineHeight = 18.sp
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "🌌 Crucial Scientific Discovery",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF001D56)
                    )
                    Text(
                        text = argument.keyDiscovery,
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF6FBF7)),
                    border = BorderStroke(1.dp, Color(0xFF91D3A8).copy(0.4f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📖", fontSize = 18.sp)
                        Column {
                            Text(
                                text = "Scripture Unification",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFF00441B)
                            )
                            Text(
                                text = argument.scriptureHook,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF006D3B)
                            )
                        }
                    }
                }

                // Integration of Dynamic AI Generation Button
                GeminiInquiryLayout(
                    viewModel = viewModel,
                    topicName = argument.title,
                    contextDescription = argument.summary + " Dr. John Lennox Insight: " + argument.johnLennoxInsight + " scripture hook: " + argument.scriptureHook,
                    contextType = "science_argument"
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E56C5)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ABSORB KNOWLEDGE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ScientistBiographyOverlay(viewModel: BibleViewModel, scientist: BelievingScientist, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.6f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* prevent bubble up */ }
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, Color(0xFFDCD6EE))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF3EEFF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = scientist.field,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = VibrantColor.TXT_DARK_PURPLE
                            )
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Text("❌", fontSize = 14.sp)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFFF7F4FD), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(scientist.emoji, fontSize = 30.sp)
                    }
                    Column {
                        Text(
                            text = scientist.name,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = VibrantColor.TXT_DARK_PURPLE
                        )
                        Text(
                            text = "Historical Era: ${scientist.era}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFEFEBF6))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "🔬 Greatest Science Contribution",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = VibrantColor.TXT_DARK_PURPLE
                    )
                    Text(
                        text = scientist.contribution,
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }

                // HISTORIC FAITH TESTIMONY
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBFA)),
                    border = BorderStroke(1.dp, Color(0xFFFFE5D9)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🧬", fontSize = 14.sp)
                            Text(
                                text = "How He Connected Science With God",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Color(0xFFC84B31)
                            )
                        }
                        Text(
                            text = scientist.faithStory,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF3D0C02),
                            lineHeight = 18.sp
                        )
                    }
                }

                // FAMOUS SCIENTIST QUOTE
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF4F0FC), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Famous Words of Faith:", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = VibrantColor.TXT_DARK_PURPLE)
                        Text(
                            text = "\"${scientist.quote}\"",
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = VibrantColor.TXT_DARK_PURPLE,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Integration of Dynamic AI Generation Button
                GeminiInquiryLayout(
                    viewModel = viewModel,
                    topicName = scientist.name,
                    contextDescription = scientist.contribution + " faith story: " + scientist.faithStory + " personal quote of faith: " + scientist.quote,
                    contextType = "scientist"
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_MINT),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("HONOR SCIENTIST STORY 🍎", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MissionaryMartyrBiographyOverlay(viewModel: BibleViewModel, hero: MissionaryMartyr, onDismiss: () -> Unit) {
    val themeColor = if (hero.isMartyr) Color(0xFFCF1322) else Color(0xFF389E0D)
    val cardBgColor = if (hero.isMartyr) Color(0xFFFFF1F0) else Color(0xFFF2FBF4)
    val borderCol = if (hero.isMartyr) Color(0xFFFFD8D6) else Color(0xFFD4E6D2)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.6f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* prevent bubble up */ }
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, borderCol)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .background(cardBgColor, RoundedCornerShape(8.dp))
                                .border(1.dp, themeColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (hero.isMartyr) "MARTYRED 🪨" else "MISSIONARY PIONEER ⛵",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = themeColor
                              )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Text("❌", fontSize = 14.sp)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(cardBgColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(hero.emoji, fontSize = 28.sp)
                    }
                    Column {
                        Text(
                            text = hero.name,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = themeColor
                        )
                        Text(
                            text = "Era: ${hero.era} • Field of Service: ${hero.region}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                HorizontalDivider(color = borderCol.copy(0.5f))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "🌱 Brief Call Summary",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.Black
                    )
                    Text(
                        text = hero.summary,
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp
                    )
                }

                // DETAILED FAITH NARRATIVE BIOGRAPHY
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(1.dp, borderCol),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("⏳", fontSize = 14.sp)
                            Text(
                                text = "Full Life Story of Sacrifice",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = themeColor
                            )
                        }
                        Text(
                            text = hero.fullStory,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 18.sp
                        )
                    }
                }

                // REVELATION / PROPHECY LEGACY CARD
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFDF2), RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFFFFF0B3), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "⭐ CORE SPIRITUAL LEGACY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFB78103)
                        )
                        Text(
                            text = hero.coreLegacy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6B4B01),
                            lineHeight = 15.sp
                        )
                    }
                }

                // Integration of Dynamic AI Generation Button
                GeminiInquiryLayout(
                    viewModel = viewModel,
                    topicName = hero.name,
                    contextDescription = hero.summary + " Full Story: " + hero.fullStory + " Core spiritual legacy: " + hero.coreLegacy,
                    contextType = "missionary"
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("HONOR SACRIFICE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun DoctrineDetailView(viewModel: BibleViewModel) {
    val doctrine = viewModel.selectedDoctrine.collectAsState().value ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Badge
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_MINT),
            border = BorderStroke(1.dp, VibrantColor.BORDER_MINT),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.White, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(doctrine.emoji, fontSize = 34.sp)
                }

                Column {
                    Text(
                        text = doctrine.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = VibrantColor.TXT_MINT_DARK
                    )
                    Text(
                        text = "Intellectual & Short Insights",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.BTN_MINT
                    )
                }
            }
        }

        // Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, VibrantColor.BORDER_MINT),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Core Summary 📝",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = VibrantColor.TXT_DARK_PURPLE
                )
                Text(
                    text = doctrine.simpleExplanation,
                    fontSize = 14.sp,
                    color = VibrantColor.TXT_DARK_PURPLE,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Deep intellectual discussion explainer
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFBF7)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color.LightGray.copy(0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Intellectual Study Deep-Dive 🧠",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = VibrantColor.TXT_DARK_PURPLE
                )

                Text(
                    text = doctrine.deepIntellectualAnswer,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = VibrantColor.TXT_DARK_PURPLE,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }

        // Key Scripture Pointers
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_ICE),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🛡️", fontSize = 14.sp)
                    Text(
                        text = "Anchor Scripture Passages",
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.TXT_ICE_DARK,
                        fontSize = 13.sp
                    )
                }

                doctrine.keyVerses.forEach { verse ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(0.5f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = verse,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = VibrantColor.TXT_ICE_DARK
                        )
                    }
                }
            }
        }

        GeminiInquiryLayout(
            viewModel = viewModel,
            topicName = doctrine.title,
            contextDescription = doctrine.simpleExplanation + " Deep-Dive: " + doctrine.deepIntellectualAnswer,
            contextType = "doctrine"
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// -------------------------------------------------------------
// MEDIA & FEED TAB SCREEN
// -------------------------------------------------------------
@Composable
fun SongsTabScreen(viewModel: BibleViewModel) {
    val songs = viewModel.staticSongs
    val reels = viewModel.staticReels
    val channels = viewModel.staticYouTubeFeeds
    var activeSubTab by remember { mutableStateOf(1) } // Default to Christian Shorts & Channels
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Aesthetic Section Header
        Column {
            Text(
                text = "Christian Media & Feed 🎬",
                fontWeight = FontWeight.Black,
                color = VibrantColor.TXT_DARK_PURPLE,
                fontSize = 20.sp
            )
            Text(
                text = "Feed your spirit with uplifting music, sermonic short-reels, and channels.",
                fontSize = 13.sp,
                color = VibrantColor.TXT_DARK_PURPLE.copy(alpha = 0.75f)
            )
        }

        // Custom High-Quality Top Sub-Tab Swapper
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("📹 Shorts & Feed", "🎵 Worship Songs").forEachIndexed { index, label ->
                val isSelected = (index == 0 && activeSubTab == 1) || (index == 1 && activeSubTab == 0)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) VibrantColor.BTN_LIGHT_PURPLE else Color.Transparent)
                        .clickable { activeSubTab = if (index == 0) 1 else 0 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSelected) VibrantColor.TXT_DARK_PURPLE else Color.Gray
                    )
                }
            }
        }

        if (activeSubTab == 0) {
            // WORSHIP SONGS TAB (The original CCM interactive player list)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(songs) { song ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectSong(song) },
                        colors = CardDefaults.cardColors(containerColor = Color(android.graphics.Color.parseColor(song.themeColorHex))),
                        border = BorderStroke(1.dp, VibrantColor.BORDER_PEACH.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(14.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(Color.White, shape = RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(song.emoji, fontSize = 26.sp)
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = VibrantColor.TXT_PEACH_DARK
                                )
                                Text(
                                    text = song.artist,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantColor.ACCENT_PURPLE
                                )
                                Text(
                                    text = song.album,
                                    fontSize = 10.sp,
                                    color = VibrantColor.TXT_PEACH_DARK.copy(0.7f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color.White, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🎧", fontSize = 14.sp)
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VibrantColor.CARD_ICE, shape = RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "💡 Tap any song to open our premium Interactive Lyric slides and play real synthesized melodies on your phone speaker!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = VibrantColor.TXT_ICE_DARK,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // CHRISTIAN SHORTS & RECOMMENDED CHANNELS FEED
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Horizontal Reels Feed Row
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎥 Uplifting Sermon Reels",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = VibrantColor.TXT_DARK_PURPLE
                            )
                            Box(
                                modifier = Modifier
                                    .background(VibrantColor.BTN_LIGHT_PURPLE, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("INTERACTIVE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = VibrantColor.TXT_DARK_PURPLE)
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(reels) { reel ->
                                Card(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .clickable { viewModel.selectReel(reel) },
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6FC)),
                                    border = BorderStroke(1.5.dp, VibrantColor.BORDER_PEACH),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Fake thumbnail overlay
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(90.dp)
                                                .background(
                                                    color = Color(0xFF1E1B24),
                                                    shape = RoundedCornerShape(12.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                Text(reel.avatar, fontSize = 32.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.White.copy(alpha = 0.3f), CircleShape)
                                                        .size(28.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("▶️", fontSize = 12.sp)
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .padding(6.dp)
                                                    .align(Alignment.BottomEnd)
                                                    .background(Color.Black.copy(0.7f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text(reel.duration, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = reel.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = VibrantColor.TXT_DARK_PURPLE,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                lineHeight = 15.sp
                                            )
                                            Text(
                                                text = "Speaker: ${reel.creatorName}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Superb YouTube Channels Feed
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "📡 Curated Christian YouTube Feed",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VibrantColor.TXT_DARK_PURPLE
                        )
                        Text(
                            text = "Subscribe to these stellar channels to purify your daily algorithm feed!",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            channels.forEach { channel ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE4DDF4)),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .background(VibrantColor.CARD_ICE, shape = CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(channel.emoji, fontSize = 18.sp)
                                                }
                                                Column {
                                                    Text(
                                                        text = channel.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = VibrantColor.TXT_DARK_PURPLE
                                                    )
                                                    Text(
                                                        text = channel.handle,
                                                        fontSize = 11.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFFFEAEE), shape = RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = channel.category,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFC00021)
                                                )
                                            }
                                        }

                                        Text(
                                            text = channel.description,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            lineHeight = 15.sp
                                        )

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF7F5FC), RoundedCornerShape(8.dp))
                                                .padding(6.dp)
                                        ) {
                                            Text(
                                                text = "🔥 Top Series: ${channel.topVideoTitle}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VibrantColor.TXT_DARK_PURPLE
                                            )
                                        }

                                        Button(
                                            onClick = { uriHandler.openUri(channel.url) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.BTN_MINT),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("VISIT CHANNEL 🌐", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White)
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
}

@Composable
fun ReelImmersivePlayerScreen(viewModel: BibleViewModel) {
    val reel = viewModel.selectedReel.collectAsState().value ?: return
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    var currentSubtitleIndex by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }

    // Automatic caption stepper simulation mimicking video stream
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                kotlinx.coroutines.delay(4500)
                currentSubtitleIndex = (currentSubtitleIndex + 1) % reel.subTitles.size
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF16131D)) // Sophisticated pitch dark theme for video focus
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. TOP HEADER WITH SPEAKER AVATAR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(reel.avatar, fontSize = 22.sp)
                }

                Column {
                    Text(
                        text = reel.creatorName,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Christian Short • ${reel.duration}",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(
                onClick = { viewModel.selectReel(null) },
                modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Text("❌", fontSize = 14.sp, color = Color.White)
            }
        }

        // 2. MIDDLE VIDEO INTERACTIVE SIMULATION WINDOW
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 16.dp)
                .background(Color(0xFF0F0C14), shape = RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFF6750A4).copy(alpha = 0.6f), shape = RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Visual waveform simulation
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Topic tag
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFFB4A2).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = reel.title,
                        color = Color(0xFFFFDBCB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // SUBTITLE TEXT IN MIDDLE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = "💬 AUDIO SUBTITLES",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Text(
                        text = reel.subTitles[currentSubtitleIndex],
                        color = Color(0xFFFFEADD),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }

                // TIMELINE & CAPTION MANUAL CONTROLS
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Simulated timeline bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color.White.copy(0.2f), RoundedCornerShape(2.dp))
                    ) {
                        val fraction = (currentSubtitleIndex + 1).toFloat() / reel.subTitles.size
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(Color(0xFFD0BCFF), RoundedCornerShape(2.dp))
                        )
                    }

                    // Stepper Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (currentSubtitleIndex > 0) {
                                    currentSubtitleIndex--
                                } else {
                                    currentSubtitleIndex = reel.subTitles.size - 1
                                }
                            }
                        ) {
                            Text("⏮️", fontSize = 18.sp)
                        }

                        Button(
                            onClick = { isPlaying = !isPlaying },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = CircleShape,
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Text(if (isPlaying) "⏸️ PAUSE" else "▶️ PLAY", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = {
                                currentSubtitleIndex = (currentSubtitleIndex + 1) % reel.subTitles.size
                            }
                        ) {
                            Text("⏭️", fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        // 3. BOTTOM TAKEAWAY & DETAILED ACTION BAR
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF262130)),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "💡 Core Godly Takeaway",
                        color = Color(0xFFFFDBCB),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = reel.coreTakeaway,
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { uriHandler.openUri(reel.youtubeShortsUrl) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC00021)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("WATCH ON YOUTUBE 📺", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { viewModel.selectReel(null) },
                        border = BorderStroke(1.dp, Color.White.copy(0.3f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("CLOSE", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Subview: Immersive Pop Song Visualizer with hardware synth audio generator!
@Composable
fun SongVisualizerScreen(viewModel: BibleViewModel) {
    val song = viewModel.selectedSong.collectAsState().value ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSynthPlaying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero visual track cover
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(android.graphics.Color.parseColor(song.themeColorHex))),
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Spinning discs styled card
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(Color.White, shape = CircleShape)
                        .shadow(6.dp, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(song.emoji, fontSize = 60.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = song.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = VibrantColor.TXT_PEACH_DARK,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = song.artist,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantColor.ACCENT_PURPLE,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Album: ${song.album}",
                        fontSize = 11.sp,
                        color = VibrantColor.TXT_PEACH_DARK.copy(0.7f)
                    )
                }

                // Play / Stop Synthesizer button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                isSynthPlaying = true
                                Toast.makeText(context, "Playing synthesized melody notes...", Toast.LENGTH_SHORT).show()
                                MelodySynth.playNotes(song.melodySoundNotes)
                                isSynthPlaying = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantColor.ACCENT_PURPLE),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("play_melody_synth")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(if (isSynthPlaying) "Playing..." else "Play Synth Notes 🔊")
                        }
                    }

                    if (isSynthPlaying) {
                        CircularProgressIndicator(
                            color = VibrantColor.ACCENT_PURPLE,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
        }

        // Scripture connection
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_ICE),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Anchor Scripture 📖",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VibrantColor.TXT_ICE_DARK
                )
                Text(
                    text = song.keyScripture,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = VibrantColor.TXT_ICE_DARK
                )
            }
        }

        // Shared lyrics card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, VibrantColor.BORDER_LAVENDER),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Inspiring Lyric Snippet 📜",
                    fontWeight = FontWeight.Bold,
                    color = VibrantColor.TXT_DARK_PURPLE,
                    fontSize = 14.sp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF9FAFF), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = song.lyricSnippet,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp,
                        color = VibrantColor.TXT_DARK_PURPLE,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Devotional Insight Card
        Card(
            colors = CardDefaults.cardColors(containerColor = VibrantColor.CARD_MINT),
            border = BorderStroke(1.dp, VibrantColor.BORDER_MINT),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Song Devotional Insight 🌿",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = VibrantColor.TXT_MINT_DARK
                )

                Text(
                    text = song.devotionalBehindSong,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = VibrantColor.TXT_MINT_DARK.copy(0.9f)
                )
            }
        }

        // Deep links row for external listening on real streaming devices (No mocks!)
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Stream original tracks directly:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = VibrantColor.TXT_DARK_PURPLE
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(song.youtubeUrl))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0000)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_youtube")
                ) {
                    Text("YouTube 🎬", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(song.spotifyUrl))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_spotify")
                ) {
                    Text("Spotify 🍏", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

// -------------------------------------------------------------
// NAVIGATION BAR - MATCHING USER VIBRANT PALETTE
// -------------------------------------------------------------
@Composable
fun AppBottomNavigation(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCAC4D0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabsList = listOf(
                NavigationItem(AppTab.Home, "🏠", "Home"),
                NavigationItem(AppTab.Verses, "📜", "Verses"),
                NavigationItem(AppTab.Characters, "👤", "Stories"),
                NavigationItem(AppTab.Journal, "✍️", "Journal"),
                NavigationItem(AppTab.Quizzes, "🎯", "Quizzes"),
                NavigationItem(AppTab.Songs, "🎬", "Media"),
                NavigationItem(AppTab.Doctrines, "💡", "Wisdom")
            )

            tabsList.forEach { item ->
                val isActive = currentTab == item.tab

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onTabSelected(item.tab) }
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isActive) VibrantColor.BTN_LIGHT_PURPLE else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(text = item.emoji, fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = item.label,
                            fontSize = 8.sp,
                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isActive) VibrantColor.TXT_DARK_PURPLE else Color(0xFF49454F),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val tab: AppTab,
    val emoji: String,
    val label: String
)
