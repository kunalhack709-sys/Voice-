package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val topic: String = "",
    val scriptText: String,
    val voiceId: String = "kore",
    val language: String = "English (United States)",
    val accent: String = "US English",
    val style: String = "Conversational",
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
    val emotion: String = "Neutral",
    val pauseBetweenSentencesMs: Int = 350,
    val audioFilePath: String = "",
    val audioDurationMs: Long = 0L,
    val videoTemplateName: String = "Tech Minimal",
    val videoUri: String = "",
    val aspectRatio: String = "16:9", // "16:9", "9:16", "1:1"
    val backgroundMusicPreset: String = "Lo-Fi Chill",
    val voiceVolume: Float = 1.0f,
    val bgmVolume: Float = 0.25f,
    val subtitlesJson: String = "[]",
    val metadataJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val exportStatus: String = "Draft" // "Draft", "Voice Generated", "Video Synced", "Exported"
)
