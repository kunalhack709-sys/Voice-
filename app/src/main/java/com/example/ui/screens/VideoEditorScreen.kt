package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubtitleItem
import com.example.data.model.SubtitleStyle
import com.example.ui.components.SafeGuardBanner
import com.example.ui.theme.*
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun VideoEditorScreen(
    viewModel: CreatorViewModel,
    onNavigateToSeo: () -> Unit
) {
    val context = LocalContext.current
    val isPlaying by viewModel.playerController.isPlaying.collectAsState()
    val currentPositionMs by viewModel.playerController.currentPositionMs.collectAsState()
    val totalDurationMs by viewModel.playerController.totalDurationMs.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val videoTemplate by viewModel.videoTemplate.collectAsState()
    val bgmPreset by viewModel.bgmPreset.collectAsState()
    val voiceVol by viewModel.playerController.voiceVolume.collectAsState()
    val bgmVol by viewModel.playerController.bgmVolume.collectAsState()
    val isBgmEnabled by viewModel.playerController.isBgmEnabled.collectAsState()
    val subtitles by viewModel.subtitles.collectAsState()
    val subtitleStyle by viewModel.subtitleStyle.collectAsState()
    val title by viewModel.projectTitle.collectAsState()

    var showExportDialog by remember { mutableStateOf(false) }

    val activeSubtitle = remember(currentPositionMs, subtitles) {
        subtitles.find { currentPositionMs in it.startMs..it.endMs }
    }

    val templates = listOf(
        "Tech Minimal" to listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
        "Studio Bokeh" to listOf(Color(0xFF2E0813), Color(0xFF160824)),
        "Cyber Neon" to listOf(Color(0xFF1F0B38), Color(0xFF051C3B)),
        "Lo-Fi Chill" to listOf(Color(0xFF1E262B), Color(0xFF2B1D28)),
        "Space Horizon" to listOf(Color(0xFF050711), Color(0xFF0C192E))
    )

    val bgmTracks = listOf(
        "Lo-Fi Chill",
        "Epic Tech",
        "Documentary Ambient",
        "Upbeat YouTube",
        "Synthwave Beats"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Video Preview Canvas
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Aspect ratio switcher chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Aspect Ratio:", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("16:9" to "YouTube 16:9", "9:16" to "Shorts 9:16", "1:1" to "Square 1:1").forEach { (ratio, label) ->
                                FilterChip(
                                    selected = aspectRatio == ratio,
                                    onClick = { viewModel.setAspectRatio(ratio) },
                                    label = { Text(label, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StudioRed,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Video Frame
                    val currentColors = templates.find { it.first == videoTemplate }?.second
                        ?: listOf(Color(0xFF0F172A), Color(0xFF1E293B))

                    val frameHeight = when (aspectRatio) {
                        "9:16" -> 320.dp
                        "1:1" -> 220.dp
                        else -> 190.dp
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(frameHeight)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.radialGradient(currentColors))
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Title Overlay
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(16.dp)
                        )

                        // Subtitle Overlay (Live Synced!)
                        if (activeSubtitle != null) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 20.dp, start = 16.dp, end = 16.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = when (subtitleStyle) {
                                    SubtitleStyle.CLEAN_WHITE_BOX -> Color.Black.copy(alpha = 0.8f)
                                    SubtitleStyle.YOUTUBE_BOLD_YELLOW -> Color(0xFF111111).copy(alpha = 0.85f)
                                    SubtitleStyle.NEON_CYBER -> Color(0xFF1A0B2E).copy(alpha = 0.9f)
                                    else -> Color.Black.copy(alpha = 0.7f)
                                }
                            ) {
                                Text(
                                    text = activeSubtitle.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when (subtitleStyle) {
                                        SubtitleStyle.YOUTUBE_BOLD_YELLOW -> Color(0xFFFFEB3B)
                                        SubtitleStyle.NEON_CYBER -> CyberPurpleLight
                                        else -> Color.White
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Floating Play Button
                        IconButton(
                            onClick = { viewModel.playerController.togglePlayPause() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Media Slider
                    Slider(
                        value = if (totalDurationMs > 0) currentPositionMs.toFloat() / totalDurationMs else 0f,
                        onValueChange = { ratio ->
                            viewModel.playerController.seekTo((ratio * totalDurationMs).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = StudioRed,
                            activeTrackColor = StudioRed,
                            inactiveTrackColor = DarkDivider
                        )
                    )
                }
            }
        }

        // Motion Background Presets
        item {
            Text(
                text = "Motion Background Templates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(templates) { (name, colors) ->
                    Card(
                        modifier = Modifier
                            .width(130.dp)
                            .height(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (videoTemplate == name) 2.dp else 1.dp,
                                color = if (videoTemplate == name) StudioRed else DarkBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.setVideoTemplate(name) },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(colors))
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Multi-Track Timeline Audio Mixer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = CyberPurpleLight)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Audio Timeline Mixer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Badge(containerColor = DarkBorder, contentColor = TextWhite) {
                            Text("Ducking Active", modifier = Modifier.padding(3.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Track 1: Voiceover Track
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = StudioRedLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Voiceover Track Volume", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        }
                        Text("${(voiceVol * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Slider(
                        value = voiceVol,
                        onValueChange = { viewModel.playerController.setVoiceVolume(it) },
                        colors = SliderDefaults.colors(thumbColor = StudioRed, activeTrackColor = StudioRed)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Track 2: Background Music Track
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = CyberPurpleLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("BGM Track: $bgmPreset", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        }
                        Switch(
                            checked = isBgmEnabled,
                            onCheckedChange = { viewModel.playerController.toggleBgm(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = StudioRed)
                        )
                    }

                    if (isBgmEnabled) {
                        Slider(
                            value = bgmVol,
                            onValueChange = { viewModel.playerController.setBgmVolume(it) },
                            colors = SliderDefaults.colors(thumbColor = CyberPurple, activeTrackColor = CyberPurple)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(bgmTracks) { track ->
                                FilterChip(
                                    selected = bgmPreset == track,
                                    onClick = { viewModel.setBgmPreset(track) },
                                    label = { Text(track, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Export Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showExportDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("export_video_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export YouTube Video", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNavigateToSeo,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("navigate_seo_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("YouTube SEO", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            SafeGuardBanner()
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Text("Export YouTube Package", fontWeight = FontWeight.Bold, color = TextWhite)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Format: MP4 (H.264 / AAC 320kbps)", color = TextMuted)
                    Text("Resolution: 1080p Full HD • $aspectRatio", color = TextWhite)
                    Text("Audio: Synchronized Voice + Subtitles + BGM", color = TextWhite)
                    Text("Ready for direct YouTube upload.", color = AccentGreen, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentProject()
                        showExportDialog = false
                        Toast.makeText(context, "Video package saved & export ready!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioRed)
                ) {
                    Text("Download Video")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}
