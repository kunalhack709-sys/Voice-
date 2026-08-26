package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_plans")
data class ContentPlanItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val format: String, // "Long-form 16:9", "Shorts 9:16", "Podcast"
    val targetDate: String, // e.g. "Tomorrow", "Friday", "2026-08-28"
    val topicDescription: String,
    val scriptDraft: String = "",
    val status: String = "Idea", // "Idea", "Scripting", "Voice Ready", "Published"
    val priority: String = "Medium", // "High", "Medium", "Low"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audio_takes")
data class AudioTake(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long,
    val takeName: String,
    val voiceName: String,
    val style: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis()
)
