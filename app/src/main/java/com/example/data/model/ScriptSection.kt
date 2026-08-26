package com.example.data.model

data class ScriptSection(
    val id: String,
    val type: SectionType,
    val heading: String,
    val text: String,
    val sentences: List<SentenceBlock> = emptyList(),
    val estimatedDurationSeconds: Int = 0
)

enum class SectionType {
    HOOK,
    INTRO,
    MAIN_BODY,
    EXAMPLE,
    CONCLUSION,
    CALL_TO_ACTION,
    CHAPTER
}

data class SentenceBlock(
    val id: String,
    val text: String,
    val startOffsetMs: Long = 0L,
    val durationMs: Long = 0L,
    val isRegenerating: Boolean = false,
    val emphasis: Boolean = false,
    val pauseAfterMs: Int = 300
)
