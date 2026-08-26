package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StudioRed
import com.example.ui.theme.StudioRedLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.CreatorViewModel

enum class NavigationTab(val title: String, val icon: ImageVector, val tag: String) {
    DASHBOARD("Dashboard", Icons.Default.Dashboard, "tab_dashboard"),
    SCRIPT("Script", Icons.Default.EditNote, "tab_script"),
    VOICE("Voice", Icons.Default.Mic, "tab_voice"),
    PLAYER("Audio", Icons.Default.GraphicEq, "tab_player"),
    VIDEO("Video", Icons.Default.Movie, "tab_video"),
    SUBTITLES("Captions", Icons.Default.ClosedCaption, "tab_subtitles"),
    SEO("YouTube SEO", Icons.Default.AutoAwesome, "tab_seo"),
    PLANNER("Planner", Icons.Default.CalendarMonth, "tab_planner"),
    PROJECTS("Library", Icons.Default.FolderCopy, "tab_projects"),
    SETTINGS("Settings", Icons.Default.Settings, "tab_settings")
}

class MainActivity : ComponentActivity() {

    private val creatorViewModel: CreatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(darkTheme = true) {
                MainAppContent(viewModel = creatorViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: CreatorViewModel) {
    val activeTabStr by viewModel.activeTab.collectAsState()

    val currentTab = remember(activeTabStr) {
        NavigationTab.values().find { it.title.equals(activeTabStr, ignoreCase = true) } ?: NavigationTab.DASHBOARD
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (currentTab) {
                                NavigationTab.DASHBOARD -> "Creator Dashboard"
                                NavigationTab.SCRIPT -> "Script Studio"
                                NavigationTab.VOICE -> "Voice Studio"
                                NavigationTab.PLAYER -> "Audio Waveform Studio"
                                NavigationTab.VIDEO -> "Video Sync Studio"
                                NavigationTab.SUBTITLES -> "Subtitle Captions"
                                NavigationTab.SEO -> "YouTube SEO Package"
                                NavigationTab.PLANNER -> "Content Planner"
                                NavigationTab.PROJECTS -> "Projects & Audio Takes"
                                NavigationTab.SETTINGS -> "Settings & Safeguards"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface,
                    titleContentColor = TextWhite
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp
            ) {
                val mainTabs = listOf(
                    NavigationTab.DASHBOARD,
                    NavigationTab.SCRIPT,
                    NavigationTab.VOICE,
                    NavigationTab.PLAYER,
                    NavigationTab.VIDEO,
                    NavigationTab.SEO
                )

                mainTabs.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.setActiveTab(tab.title) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = StudioRed,
                            selectedTextColor = StudioRedLight,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBg)
        ) {
            when (currentTab) {
                NavigationTab.DASHBOARD -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateTab = { tabName -> viewModel.setActiveTab(tabName) }
                )
                NavigationTab.SCRIPT -> ScriptStudioScreen(
                    viewModel = viewModel,
                    onNavigateToVoice = { viewModel.setActiveTab("Voice") }
                )
                NavigationTab.VOICE -> VoiceStudioScreen(
                    viewModel = viewModel,
                    onNavigateToPlayer = { viewModel.setActiveTab("Audio") }
                )
                NavigationTab.PLAYER -> AudioWaveformPlayerScreen(
                    viewModel = viewModel,
                    onNavigateToVideo = { viewModel.setActiveTab("Video") },
                    onNavigateToSubtitles = { viewModel.setActiveTab("Captions") }
                )
                NavigationTab.VIDEO -> VideoEditorScreen(
                    viewModel = viewModel,
                    onNavigateToSeo = { viewModel.setActiveTab("YouTube SEO") }
                )
                NavigationTab.SUBTITLES -> SubtitlesScreen(
                    viewModel = viewModel,
                    onNavigateToVideo = { viewModel.setActiveTab("Video") }
                )
                NavigationTab.SEO -> YouTubeSeoScreen(
                    viewModel = viewModel
                )
                NavigationTab.PLANNER -> ContentPlannerScreen(
                    viewModel = viewModel,
                    onSendToScript = { viewModel.setActiveTab("Script") }
                )
                NavigationTab.PROJECTS -> ProjectsLibraryScreen(
                    viewModel = viewModel,
                    onOpenProject = { viewModel.setActiveTab("Script") }
                )
                NavigationTab.SETTINGS -> SettingsScreen()
            }
        }
    }
}
