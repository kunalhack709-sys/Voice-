package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.model.SentenceBlock
import com.example.ui.components.WaveformVisualizer
import com.example.ui.theme.*
import com.example.ui.viewmodel.CreatorViewModel
import java.io.File

@Composable
fun AudioWaveformPlayerScreen(
    viewModel: CreatorViewModel,
    onNavigateToVideo: () -> Unit,
    onNavigateToSubtitles: () -> Unit
) {
    val context = LocalContext.current
    val isPlaying by viewModel.playerController.isPlaying.collectAsState()
    val currentPositionMs by viewModel.playerController.currentPositionMs.collectAsState()
    val totalDurationMs by viewModel.playerController.totalDurationMs.collectAsState()
    val waveformPeaks by viewModel.waveformPeaks.collectAsState()
    val audioPath by viewModel.audioFilePath.collectAsState()
    val selectedVoice by viewModel.selectedVoice.collectAsState()
    val sections by viewModel.scriptSections.collectAsState()
    val title by viewModel.projectTitle.collectAsState()

    val currentSentenceId = remember(currentPositionMs, sections) {
        var foundId: String? = null
        for (sec in sections) {
            for (sent in sec.sentences) {
                if (currentPositionMs in sent.startOffsetMs..(sent.startOffsetMs + sent.durationMs)) {
                    foundId = sent.id
                    break
                }
            }
            if (foundId != null) break
        }
        foundId
    }

    val elapsedFormatted = formatMillis(currentPositionMs)
    val totalFormatted = formatMillis(totalDurationMs)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Player Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Voice: ${selectedVoice.name} • High-Definition Studio Track",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }

                        IconButton(
                            onClick = {
                                if (audioPath.isNotBlank()) {
                                    val file = File(audioPath)
                                    if (file.exists()) {
                                        try {
                                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "audio/wav"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Voiceover Audio"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Audio file saved at: ${file.name}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share audio", tint = TextWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Waveform Display
                    WaveformVisualizer(
                        amplitudes = waveformPeaks,
                        currentPositionMs = currentPositionMs,
                        totalDurationMs = totalDurationMs,
                        isPlaying = isPlaying,
                        onSeek = { viewModel.playerController.seekTo(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Timers & Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(elapsedFormatted, style = MaterialTheme.typography.bodySmall, color = StudioRedLight, fontWeight = FontWeight.Bold)
                        Text(totalFormatted, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Media Playback Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.playerController.jumpBackward5s() },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Replay5, contentDescription = "Back 5s", tint = TextWhite)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(StudioRed)
                                .clickable { viewModel.playerController.togglePlayPause() }
                                .testTag("audio_player_play_pause_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        IconButton(
                            onClick = { viewModel.playerController.jumpForward5s() },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Forward5, contentDescription = "Forward 5s", tint = TextWhite)
                        }
                    }
                }
            }
        }

        // Quick Navigation Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigateToVideo,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkCardElevated),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(18.dp), tint = CyberPurpleLight)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync Video", color = TextWhite)
                }

                Button(
                    onClick = onNavigateToSubtitles,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkCardElevated),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ClosedCaption, contentDescription = null, modifier = Modifier.size(18.dp), tint = AccentAmber)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Subtitles", color = TextWhite)
                }
            }
        }

        // Synchronized Sentence-Level Timeline
        item {
            Text(
                text = "Live Sentence Synchronization",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
        }

        val allSentences = sections.flatMap { it.sentences }
        if (allSentences.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Text(
                        text = "Generate voiceover to track synchronized sentences.",
                        modifier = Modifier.padding(16.dp),
                        color = TextMuted
                    )
                }
            }
        } else {
            items(allSentences) { sentence ->
                val isCurrent = sentence.id == currentSentenceId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) StudioRed else DarkBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            viewModel.playerController.seekTo(sentence.startOffsetMs)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) DarkCardElevated else DarkCard
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatMillis(sentence.startOffsetMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCurrent) StudioRedLight else TextDim,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(50.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = sentence.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCurrent) TextWhite else TextMuted,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.regenerateSentence(sentence.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Regenerate Sentence",
                                tint = if (isCurrent) StudioRedLight else TextDim,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatMillis(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%02d:%02d", min, sec)
}
