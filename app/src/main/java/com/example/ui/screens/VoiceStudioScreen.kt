package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoiceCatalog
import com.example.data.model.VoicePersona
import com.example.ui.components.ProgressBarStep
import com.example.ui.components.SafeGuardBanner
import com.example.ui.components.VoicePersonaCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.CreatorViewModel
import com.example.ui.viewmodel.SynthesisUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceStudioScreen(
    viewModel: CreatorViewModel,
    onNavigateToPlayer: () -> Unit
) {
    val selectedVoice by viewModel.selectedVoice.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val selectedAccent by viewModel.selectedAccent.collectAsState()
    val selectedStyle by viewModel.selectedStyle.collectAsState()
    val speed by viewModel.speakingSpeed.collectAsState()
    val pitch by viewModel.speakingPitch.collectAsState()
    val selectedEmotion by viewModel.selectedEmotion.collectAsState()
    val pauseMs by viewModel.pauseBetweenSentencesMs.collectAsState()
    val synthesisState by viewModel.synthesisState.collectAsState()
    val scriptText by viewModel.scriptText.collectAsState()

    var activeGenderFilter by remember { mutableStateOf("All") }
    var expandedLangDropdown by remember { mutableStateOf(false) }

    val filteredVoices = remember(activeGenderFilter) {
        when (activeGenderFilter) {
            "Female" -> VoiceCatalog.allVoices.filter { it.gender == "Female" }
            "Male" -> VoiceCatalog.allVoices.filter { it.gender == "Male" }
            else -> VoiceCatalog.allVoices
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Voice Generation Status or Error Banner
        if (synthesisState is SynthesisUiState.Progress) {
            val prog = synthesisState as SynthesisUiState.Progress
            item {
                ProgressBarStep(
                    currentStage = prog.stageName,
                    progressPercent = prog.percent
                )
            }
        } else if (synthesisState is SynthesisUiState.Success) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AccentGreen.copy(alpha = 0.15f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreen)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentGreen)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Voice Synthesis Complete!", fontWeight = FontWeight.Bold, color = TextWhite)
                                Text("Audio waveform generated & ready for preview.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                        Button(
                            onClick = onNavigateToPlayer,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Open Player", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (synthesisState is SynthesisUiState.Error) {
            val err = synthesisState as SynthesisUiState.Error
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = StudioRed.copy(alpha = 0.15f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioRed)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StudioRedLight)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(err.message, color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Section 1: Voice Persona Selection
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1. Select AI Voice Persona",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                // Gender Filters
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("All", "Female", "Male").forEach { g ->
                        FilterChip(
                            selected = activeGenderFilter == g,
                            onClick = { activeGenderFilter = g },
                            label = { Text(g, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        items(filteredVoices) { persona ->
            VoicePersonaCard(
                persona = persona,
                isSelected = selectedVoice.id == persona.id,
                onSelect = { viewModel.setVoice(persona) },
                onPreview = { viewModel.playVoicePreview(persona) }
            )
        }

        // Section 2: Language & Accent
        item {
            Text(
                text = "2. Language & Regional Accent",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expandedLangDropdown,
                onExpandedChange = { expandedLangDropdown = it }
            ) {
                OutlinedTextField(
                    value = selectedLanguage,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Language") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLangDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = StudioRed,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = DarkCard,
                        unfocusedContainerColor = DarkCard
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = expandedLangDropdown,
                    onDismissRequest = { expandedLangDropdown = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    VoiceCatalog.languages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang, color = TextWhite) },
                            onClick = {
                                viewModel.setLanguage(lang)
                                expandedLangDropdown = false
                            }
                        )
                    }
                }
            }
        }

        // Section 3: Speech Pacing & Audio Modulation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "3. Vocal Modulation & Pacing",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Speed Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Speaking Speed", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        Badge(containerColor = DarkCardElevated, contentColor = StudioRedLight) {
                            Text("${String.format("%.2f", speed)}x", modifier = Modifier.padding(4.dp))
                        }
                    }
                    Slider(
                        value = speed,
                        onValueChange = { viewModel.setSpeed(it) },
                        valueRange = 0.6f..1.6f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = StudioRed,
                            activeTrackColor = StudioRed,
                            inactiveTrackColor = DarkDivider
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pitch Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pitch Offset", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        Badge(containerColor = DarkCardElevated, contentColor = CyberPurpleLight) {
                            Text("${String.format("%.2f", pitch)}x", modifier = Modifier.padding(4.dp))
                        }
                    }
                    Slider(
                        value = pitch,
                        onValueChange = { viewModel.setPitch(it) },
                        valueRange = 0.7f..1.3f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = CyberPurple,
                            activeTrackColor = CyberPurple,
                            inactiveTrackColor = DarkDivider
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pause between sentences
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pause Between Sentences", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        Badge(containerColor = DarkCardElevated, contentColor = AccentAmber) {
                            Text("${pauseMs}ms", modifier = Modifier.padding(4.dp))
                        }
                    }
                    Slider(
                        value = pauseMs.toFloat(),
                        onValueChange = { viewModel.setPauseBetweenSentences(it.toInt()) },
                        valueRange = 150f..800f,
                        steps = 12,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentAmber,
                            activeTrackColor = AccentAmber,
                            inactiveTrackColor = DarkDivider
                        )
                    )
                }
            }
        }

        // Section 4: Emotion & Tone Styles
        item {
            Text(
                text = "4. Emotion & Narration Style",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VoiceCatalog.emotions) { emo ->
                    FilterChip(
                        selected = selectedEmotion == emo,
                        onClick = { viewModel.setEmotion(emo) },
                        label = { Text(emo) },
                        leadingIcon = if (selectedEmotion == emo) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Action: Generate Voice Button
        item {
            Button(
                onClick = { viewModel.generateVoiceover() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("generate_voice_master_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = StudioRed),
                shape = RoundedCornerShape(14.dp),
                enabled = synthesisState !is SynthesisUiState.Progress
            ) {
                if (synthesisState is SynthesisUiState.Progress) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Generating Voiceover...", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                } else {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate AI Voiceover", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        item {
            SafeGuardBanner()
        }
    }
}
