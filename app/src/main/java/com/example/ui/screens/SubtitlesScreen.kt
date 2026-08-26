package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.data.model.SubtitleItem
import com.example.data.model.SubtitleStyle
import com.example.ui.theme.*
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun SubtitlesScreen(
    viewModel: CreatorViewModel,
    onNavigateToVideo: () -> Unit
) {
    val context = LocalContext.current
    val subtitles by viewModel.subtitles.collectAsState()
    val subtitleStyle by viewModel.subtitleStyle.collectAsState()

    val styles = listOf(
        SubtitleStyle.YOUTUBE_BOLD_YELLOW to "YouTube Yellow",
        SubtitleStyle.CLEAN_WHITE_BOX to "White Box",
        SubtitleStyle.NEON_CYBER to "Neon Cyber",
        SubtitleStyle.MINIMAL_SHADOW to "Minimal Shadow"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Subtitle Style Customizer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Subtitle Visual Preset",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(styles) { (style, name) ->
                            FilterChip(
                                selected = subtitleStyle == style,
                                onClick = { viewModel.setSubtitleStyle(style) },
                                label = { Text(name, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when (style) {
                                        SubtitleStyle.YOUTUBE_BOLD_YELLOW -> Color(0xFFFFEB3B)
                                        SubtitleStyle.NEON_CYBER -> CyberPurple
                                        else -> StudioRed
                                    },
                                    selectedLabelColor = if (style == SubtitleStyle.YOUTUBE_BOLD_YELLOW) Color.Black else Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Action Toolbar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Timed Captions (${subtitles.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            val srt = viewModel.exportSubtitlesSrt()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("SRT Subtitles", srt)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "SRT subtitles copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = DarkCardElevated),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy SRT", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onNavigateToVideo,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Preview Video", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (subtitles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Text(
                        text = "Subtitles will be generated automatically when you synthesize voice in the Voice Studio.",
                        modifier = Modifier.padding(24.dp),
                        color = TextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            itemsIndexed(subtitles) { index, item ->
                SubtitleItemRow(
                    index = index,
                    item = item,
                    onTextChange = { newText -> viewModel.updateSubtitleText(index, newText) }
                )
            }
        }
    }
}

@Composable
fun SubtitleItemRow(
    index: Int,
    item: SubtitleItem,
    onTextChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(containerColor = DarkBorder, contentColor = StudioRedLight) {
                    Text("#${index + 1}", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                }

                Text(
                    text = item.formatTimestamp(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = item.text,
                onValueChange = onTextChange,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = StudioRed,
                    unfocusedBorderColor = DarkBorder,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}
