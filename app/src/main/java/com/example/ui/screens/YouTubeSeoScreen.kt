package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.YouTubeMetadata
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiAssistantState
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun YouTubeSeoScreen(
    viewModel: CreatorViewModel
) {
    val context = LocalContext.current
    val metadata by viewModel.youtubeMetadata.collectAsState()
    val aiState by viewModel.aiAssistantState.collectAsState()
    val projectTitle by viewModel.projectTitle.collectAsState()

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Master Generator Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioRed.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "YouTube Metadata Assistant",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "AI-optimized titles, descriptions, chapters, tags & CTR hooks",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.generateYouTubeMetadata() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_youtube_metadata_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (aiState is AiAssistantState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating SEO Package...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Full YouTube SEO Package", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (metadata.titles.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                val fullPackage = buildString {
                                    append("=== YOUTUBE VIDEO PACKAGE ===\n\n")
                                    append("TOP TITLE SUGGESTION:\n${metadata.titles.firstOrNull() ?: ""}\n\n")
                                    append("DESCRIPTION & CHAPTERS:\n${metadata.description}\n\n")
                                    if (metadata.chapters.isNotEmpty()) {
                                        append("TIMESTAMPS:\n")
                                        metadata.chapters.forEach { append("${it.timestamp} - ${it.title}\n") }
                                        append("\n")
                                    }
                                    append("TAGS:\n${metadata.tags.joinToString(", ")}\n\n")
                                    append("HASHTAGS:\n${metadata.hashtags.joinToString(" ")}\n\n")
                                    append("PINNED COMMENT:\n${metadata.pinnedComment}\n")
                                }
                                copyToClipboard("Complete YouTube Package", fullPackage)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPurpleLight),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberPurple),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Complete YouTube Package")
                        }
                    }
                }
            }
        }

        // Section 1: High CTR Title Suggestions
        if (metadata.titles.isNotEmpty()) {
            item {
                Text(
                    text = "High-CTR Title Suggestions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            }

            items(metadata.titles) { title ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .clickable { copyToClipboard("Title", title) },
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { copyToClipboard("Title", title) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy title", tint = StudioRedLight, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Section 2: Thumbnail Text Hooks
        if (metadata.thumbnailHooks.isNotEmpty()) {
            item {
                Text(
                    text = "Thumbnail Text Concepts (Punchy & Short)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(metadata.thumbnailHooks) { hook ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { copyToClipboard("Thumbnail Text", hook) },
                            color = Color(0xFF2E1015),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StudioRed)
                        ) {
                            Text(
                                text = hook,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = StudioRedLight
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Description & Chapters
        if (metadata.description.isNotBlank()) {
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
                            Text(
                                text = "YouTube Description & Chapters",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            IconButton(onClick = { copyToClipboard("Description", metadata.description) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy description", tint = TextWhite)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = metadata.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        if (metadata.chapters.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = DarkBorder)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Chapter Markers:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextWhite)
                            Spacer(modifier = Modifier.height(6.dp))
                            metadata.chapters.forEach { c ->
                                Text(
                                    text = "${c.timestamp} - ${c.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioRedLight
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Tags & Keywords
        if (metadata.tags.isNotEmpty()) {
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
                            Text(
                                text = "Tags & SEO Keywords",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Button(
                                onClick = { copyToClipboard("Tags", metadata.tags.joinToString(", ")) },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkCardElevated),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Copy All (${metadata.tags.size})", fontSize = 11.sp, color = TextWhite)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(metadata.tags) { tag ->
                                AssistChip(
                                    onClick = { copyToClipboard("Tag", tag) },
                                    label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                                    colors = AssistChipDefaults.assistChipColors(containerColor = DarkSurface, labelColor = TextWhite)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Pinned Comment Starter
        if (metadata.pinnedComment.isNotBlank()) {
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
                            Text(
                                text = "Pinned Comment Idea",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            IconButton(onClick = { copyToClipboard("Pinned Comment", metadata.pinnedComment) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy comment", tint = AccentAmber)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = metadata.pinnedComment,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextWhite
                        )
                    }
                }
            }
        }
    }
}
