package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SafeGuardBanner
import com.example.ui.theme.*

@Composable
fun SettingsScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Text(
                text = "Studio Settings & Compliance",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
        }

        // Gemini AI Engine Status
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberPurpleLight)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Gemini 3.5 Flash Model", fontWeight = FontWeight.Bold, color = TextWhite)
                            Text("Active for Scriptwriting, Hooks, Pauses & YouTube SEO", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                        color = DarkSurface
                    ) {
                        Text(
                            text = "Configured via secure Secrets Panel (BuildConfig.GEMINI_API_KEY). Offline fallback active for uninterrupted local voice rendering.",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Voice Engine Status
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = StudioRedLight)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Neural Voice Synthesis Engine", fontWeight = FontWeight.Bold, color = TextWhite)
                            Text("WAV Audio Generation & Android TTS Integration", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "9 High-Fidelity Voice Personas • Multi-Accent • Speed & Pitch Modulation • Sentence-Level Timecoding",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // Content Ethics & Safeguard Policy
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Gavel, contentDescription = null, tint = AccentAmber)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("AI Voice Safeguards & YouTube Rules", fontWeight = FontWeight.Bold, color = AccentAmber)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "1. Impersonation Protection: ScriptVoice AI strictly prohibits attempting to synthesize or impersonate living persons, public figures, or celebrities without verified authorization.\n\n" +
                                "2. Deepfake Prevention: Synthetic media created with this application must comply with YouTube's Altered/Synthetic Content disclosure policies.\n\n" +
                                "3. Copyright Ownership: You retain full commercial ownership of your authored scripts and generated voiceover files.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            SafeGuardBanner()
        }
    }
}
