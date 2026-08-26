package com.example.data.model

data class SubtitleItem(
    val id: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val speaker: String = "Narrator"
) {
    fun formatTimestamp(): String {
        val startSec = startMs / 1000
        val startMin = startSec / 60
        val startRemSec = startSec % 60
        val startMillis = startMs % 1000

        val endSec = endMs / 1000
        val endMin = endSec / 60
        val endRemSec = endSec % 60
        val endMillis = endMs % 1000

        return String.format(
            "%02d:%02d.%03d -> %02d:%02d.%03d",
            startMin, startRemSec, startMillis,
            endMin, endRemSec, endMillis
        )
    }

    fun toSrtBlock(index: Int): String {
        val startSec = startMs / 1000
        val startHours = startSec / 3600
        val startMin = (startSec % 3600) / 60
        val startRemSec = startSec % 60
        val startMillis = startMs % 1000

        val endSec = endMs / 1000
        val endHours = endSec / 3600
        val endMin = (endSec % 3600) / 60
        val endRemSec = endSec % 60
        val endMillis = endMs % 1000

        val startTime = String.format("%02d:%02d:%02d,%03d", startHours, startMin, startRemSec, startMillis)
        val endTime = String.format("%02d:%02d:%02d,%03d", endHours, endMin, endRemSec, endMillis)

        return "$index\n$startTime --> $endTime\n$text\n"
    }
}

enum class SubtitleStyle {
    YOUTUBE_BOLD_YELLOW,
    CLEAN_WHITE_BOX,
    NEON_CYBER,
    MINIMAL_SHADOW,
    TIKTOK_POP
}
