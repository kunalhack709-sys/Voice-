package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.AudioTake
import com.example.data.model.Project
import com.example.ui.theme.*
import com.example.ui.viewmodel.CreatorViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProjectsLibraryScreen(
    viewModel: CreatorViewModel,
    onOpenProject: () -> Unit
) {
    val context = LocalContext.current
    val projects by viewModel.allProjects.collectAsState()
    val audioTakes by viewModel.allAudioTakes.collectAsState()

    var selectedTab by remember { mutableStateOf("Projects") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Project & Audio Archive",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedTab == "Projects",
                        onClick = { selectedTab = "Projects" },
                        label = { Text("Projects (${projects.size})") }
                    )
                    FilterChip(
                        selected = selectedTab == "Audio Takes",
                        onClick = { selectedTab = "Audio Takes" },
                        label = { Text("Takes (${audioTakes.size})") }
                    )
                }
            }
        }

        if (selectedTab == "Projects") {
            if (projects.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Text(
                            text = "No saved projects yet. Start by generating a script in the Script Studio.",
                            modifier = Modifier.padding(24.dp),
                            color = TextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(projects) { project ->
                    ProjectDetailCard(
                        project = project,
                        onOpen = {
                            viewModel.loadProject(project)
                            onOpenProject()
                        },
                        onDelete = {
                            viewModel.deleteProject(project)
                            Toast.makeText(context, "Project deleted", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        } else {
            // Audio Takes Library
            if (audioTakes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Text(
                            text = "No audio takes generated yet. Synthesize voices to build your library.",
                            modifier = Modifier.padding(24.dp),
                            color = TextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(audioTakes) { take ->
                    AudioTakeCard(
                        take = take,
                        onPlay = {
                            val file = File(take.filePath)
                            if (file.exists()) {
                                viewModel.playerController.loadAudioFile(file, take.durationMs)
                                viewModel.playerController.play()
                                Toast.makeText(context, "Playing ${take.takeName}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectDetailCard(
    project: Project,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(project.updatedAt))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .clickable { onOpen() },
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(
                        containerColor = if (project.exportStatus.contains("Ready") || project.exportStatus.contains("Generated")) AccentGreen.copy(alpha = 0.2f) else DarkBorder,
                        contentColor = if (project.exportStatus.contains("Ready") || project.exportStatus.contains("Generated")) AccentGreen else TextWhite
                    ) {
                        Text(project.exportStatus, modifier = Modifier.padding(4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = project.aspectRatio,
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioRedLight
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = TextDim, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = project.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = project.scriptText.take(120) + "...",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dateStr, style = MaterialTheme.typography.labelSmall, color = TextDim)
                TextButton(onClick = onOpen) {
                    Text("Load & Edit", color = StudioRedLight, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = StudioRedLight)
                }
            }
        }
    }
}

@Composable
fun AudioTakeCard(
    take: AudioTake,
    onPlay: () -> Unit
) {
    val sec = (take.durationMs / 1000)
    val durStr = String.format("%02d:%02d", sec / 60, sec % 60)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = onPlay,
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = StudioRed.copy(alpha = 0.2f), contentColor = StudioRedLight)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play take")
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(take.takeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextWhite)
                Text("Voice: ${take.voiceName} • Style: ${take.style} • $durStr", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    }
}
