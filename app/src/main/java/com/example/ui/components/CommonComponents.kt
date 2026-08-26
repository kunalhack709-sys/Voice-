package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScriptSection
import com.example.data.model.SectionType
import com.example.data.model.SentenceBlock
import com.example.data.model.VoicePersona
import com.example.ui.theme.*

@Composable
fun WaveformVisualizer(
    amplitudes: List<Float>,
    currentPositionMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (totalDurationMs > 0) {
        (currentPositionMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
    } else 0f

    // Animated glow pulse when playing
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .pointerInput(totalDurationMs) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                    onSeek((ratio * totalDurationMs).toLong())
                }
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            val defaultPeaks = if (amplitudes.isEmpty()) {
                List(60) { 0.2f + (kotlin.math.sin(it * 0.5f).toFloat() * 0.15f) }
            } else amplitudes

            val barCount = defaultPeaks.size
            val barSpacing = width / barCount
            val barWidth = (barSpacing * 0.65f).coerceAtLeast(2f)

            defaultPeaks.forEachIndexed { index, amp ->
                val x = index * barSpacing + (barSpacing / 2f)
                val barProgress = index.toFloat() / barCount
                val isPlayed = barProgress <= progress

                val barHeight = (height * 0.85f * amp).coerceAtLeast(4f)
                val top = centerY - (barHeight / 2f)

                val barColor = when {
                    isPlayed -> StudioRed
                    else -> TextDim
                }

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x - barWidth / 2f, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                )
            }

            // Draw current playhead line
            val playheadX = width * progress
            drawLine(
                color = StudioRedLight,
                start = Offset(playheadX, 0f),
                end = Offset(playheadX, height),
                strokeWidth = 3.dp.toPx()
            )

            // Playhead indicator head
            drawCircle(
                color = StudioRed,
                radius = 6.dp.toPx() * (if (isPlaying) pulseAlpha else 1f),
                center = Offset(playheadX, centerY)
            )
        }
    }
}

@Composable
fun ProgressBarStep(
    currentStage: String,
    progressPercent: Float,
    modifier: Modifier = Modifier
) {
    val stages = listOf("Preparing Script", "Analyzing Sections", "Synthesizing Voice", "Processing Waveform", "Ready")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .border(1.dp, StudioRed.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    progress = { progressPercent },
                    modifier = Modifier.size(24.dp),
                    color = StudioRed,
                    trackColor = DarkBorder,
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = currentStage,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = "${(progressPercent * 100).toInt()}% completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Badge(
                containerColor = StudioRedDark,
                contentColor = TextWhite
            ) {
                Text(
                    text = "AI Voice Engine",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { progressPercent },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = StudioRed,
            trackColor = DarkDivider
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEachIndexed { index, st ->
                val isReached = (progressPercent >= (index.toFloat() / (stages.size - 1)))
                Text(
                    text = st.substringBefore(" "),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isReached) StudioRedLight else TextDim,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun VoicePersonaCard(
    persona: VoicePersona,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) StudioRed else DarkBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onSelect() }
            .testTag("voice_card_${persona.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DarkCardElevated else DarkCard
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        if (persona.gender == "Female") CyberPurple else StudioRed,
                                        if (persona.gender == "Female") StudioRedLight else CyberPurpleDark
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (persona.gender == "Female") Icons.Default.RecordVoiceOver else Icons.Default.Mic,
                            contentDescription = persona.name,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = persona.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "${persona.gender} • ${persona.accent}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onPreview,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = StudioRed.copy(alpha = 0.15f),
                        contentColor = StudioRedLight
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Preview voice sample",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = persona.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text(persona.style, style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = DarkBorder,
                        labelColor = TextWhite
                    ),
                    modifier = Modifier.height(26.dp)
                )
                AssistChip(
                    onClick = {},
                    label = { Text("SSML Ready", style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = CyberPurple.copy(alpha = 0.2f),
                        labelColor = CyberPurpleLight
                    ),
                    modifier = Modifier.height(26.dp)
                )
            }
        }
    }
}

@Composable
fun SafeGuardBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = Color(0xFF1E1712),
        border = androidx.compose.foundation.BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Content Safeguards",
                tint = AccentAmber,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Content Integrity & Safeguards",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AccentAmber
                )
                Text(
                    text = "AI-generated narration strictly prohibits unauthorized impersonation or deceptive deepfakes. Ensure you hold rights or permission for all uploaded media.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}
