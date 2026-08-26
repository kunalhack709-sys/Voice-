package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScriptSection
import com.example.data.model.SectionType
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiAssistantState
import com.example.ui.viewmodel.CreatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptStudioScreen(
    viewModel: CreatorViewModel,
    onNavigateToVoice: () -> Unit
) {
    val projectTitle by viewModel.projectTitle.collectAsState()
    val topicInput by viewModel.topicInput.collectAsState()
    val scriptText by viewModel.scriptText.collectAsState()
    val sections by viewModel.scriptSections.collectAsState()
    val aiState by viewModel.aiAssistantState.collectAsState()
    val generatedHooks by viewModel.generatedHooks.collectAsState()
    val speed by viewModel.speakingSpeed.collectAsState()

    var showHookModal by remember { mutableStateOf(false) }
    var showSectionsTab by remember { mutableStateOf(false) }

    val wordCount = remember(scriptText) {
        scriptText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
    }

    val estimatedDurationSec = remember(wordCount, speed) {
        if (wordCount == 0) 0 else ((wordCount / (140.0 * speed)) * 60).toInt()
    }

    val durationFormatted = remember(estimatedDurationSec) {
        val min = estimatedDurationSec / 60
        val sec = estimatedDurationSec % 60
        String.format("%02d:%02d", min, sec)
    }

    Scaffold(
        containerColor = DarkBg,
        bottomBar = {
            Surface(
                color = DarkSurface,
                tonalElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$wordCount words • ~$durationFormatted min",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "${sections.size} speaking sections",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.saveCurrentProject()
                            onNavigateToVoice()
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("script_proceed_to_voice_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Next: Voice Studio", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
        ) {
            // Project Title Input
            item {
                OutlinedTextField(
                    value = projectTitle,
                    onValueChange = { viewModel.updateProjectTitle(it) },
                    label = { Text("Video Project Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = StudioRed,
                        unfocusedBorderColor = DarkBorder,
                        focusedContainerColor = DarkCard,
                        unfocusedContainerColor = DarkCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // AI Topic to Script Generator Box
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberPurple.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = CyberPurpleLight,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI Script Assistant",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            }
                            Badge(containerColor = CyberPurpleDark, contentColor = TextWhite) {
                                Text("Gemini 3.5", modifier = Modifier.padding(3.dp), style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { viewModel.updateTopicInput(it) },
                                placeholder = { Text("e.g. Explain how smartphones work", color = TextDim) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("topic_input_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    focusedBorderColor = CyberPurple,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedContainerColor = DarkSurface,
                                    unfocusedContainerColor = DarkSurface
                                ),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            Button(
                                onClick = { viewModel.generateScriptFromTopic() },
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("generate_script_topic_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Generate")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Assistant Quick Action Chips
                        Text("AI Power Tools:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.rewriteForSpokenNarration() },
                                    label = { Text("Natural Speech Rewrite", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(labelColor = TextWhite, iconColor = AccentCyan)
                                )
                            }
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.convertToShortsScript() },
                                    label = { Text("Shorts 50s Script", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(labelColor = TextWhite, iconColor = StudioRedLight)
                                )
                            }
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        viewModel.generateHooks()
                                        showHookModal = true
                                    },
                                    label = { Text("5 Viral Hooks", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(labelColor = TextWhite, iconColor = AccentAmber)
                                )
                            }
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.addNaturalPauses() },
                                    label = { Text("Add Natural Pauses", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(labelColor = TextWhite, iconColor = AccentGreen)
                                )
                            }
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.removeRepetitionAndGrammar() },
                                    label = { Text("Clean Repetition", fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(labelColor = TextWhite, iconColor = TextWhite)
                                )
                            }
                        }

                        // AI Loading / Feedback Indicator
                        AnimatedVisibility(visible = aiState !is AiAssistantState.Idle) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                when (val state = aiState) {
                                    is AiAssistantState.Loading -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CyberPurple, strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(state.taskDescription, style = MaterialTheme.typography.bodySmall, color = CyberPurpleLight)
                                        }
                                    }
                                    is AiAssistantState.Success -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(state.message, style = MaterialTheme.typography.bodySmall, color = AccentGreen)
                                        }
                                    }
                                    is AiAssistantState.Error -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StudioRedLight, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(state.errorMessage, style = MaterialTheme.typography.bodySmall, color = StudioRedLight)
                                        }
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }

            // View Switcher: Raw Script Editor vs Section Breakdown
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showSectionsTab) "Section Structure (${sections.size})" else "YouTube Script Editor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(
                            selected = !showSectionsTab,
                            onClick = { showSectionsTab = false },
                            label = { Text("Editor") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                        FilterChip(
                            selected = showSectionsTab,
                            onClick = { showSectionsTab = true },
                            label = { Text("Sections") },
                            leadingIcon = { Icon(Icons.Default.ViewTimeline, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                }
            }

            if (!showSectionsTab) {
                // Large Script Text Editor
                item {
                    OutlinedTextField(
                        value = scriptText,
                        onValueChange = { viewModel.updateScriptText(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 320.dp, max = 550.dp)
                            .testTag("script_editor_textarea"),
                        placeholder = {
                            Text(
                                "Enter or paste your YouTube script here...\n\nTip: Use tags like [HOOK], [INTRO], [CORE EXPLANATION], [CONCLUSION], [CALL TO ACTION] or let the AI Assistant structure it for you!",
                                color = TextDim
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = StudioRed,
                            unfocusedBorderColor = DarkBorder,
                            focusedContainerColor = DarkCard,
                            unfocusedContainerColor = DarkCard
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            } else {
                // Section Breakdown List
                if (sections.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)
                        ) {
                            Text(
                                "Type or generate a script above to see natural speaking section breakdowns.",
                                modifier = Modifier.padding(20.dp),
                                color = TextMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(sections) { sec ->
                        SectionItemCard(section = sec)
                    }
                }
            }
        }

        // 5 Hooks Selection Modal
        if (showHookModal && generatedHooks.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { showHookModal = false },
                title = {
                    Text("Select a Viral Opening Hook", fontWeight = FontWeight.Bold, color = TextWhite)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        generatedHooks.forEachIndexed { idx, hook ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.applyHookToScript(hook)
                                        showHookModal = false
                                    },
                                colors = CardDefaults.cardColors(containerColor = DarkCard)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${idx + 1}.",
                                        fontWeight = FontWeight.Bold,
                                        color = StudioRedLight,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    Text(
                                        hook,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextWhite,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHookModal = false }) {
                        Text("Close", color = TextMuted)
                    }
                },
                containerColor = DarkSurface
            )
        }
    }
}

@Composable
fun SectionItemCard(section: ScriptSection) {
    val badgeColor = when (section.type) {
        SectionType.HOOK -> StudioRed
        SectionType.INTRO -> CyberPurple
        SectionType.MAIN_BODY -> AccentCyan
        SectionType.EXAMPLE -> AccentGreen
        SectionType.CONCLUSION -> AccentAmber
        SectionType.CALL_TO_ACTION -> StudioRedLight
        else -> TextMuted
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(containerColor = badgeColor.copy(alpha = 0.25f), contentColor = badgeColor) {
                    Text(
                        section.heading,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${section.sentences.size} sentences • ~${section.estimatedDurationSeconds}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = section.text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextWhite
            )
        }
    }
}
