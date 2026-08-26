package com.example.data.model

data class YouTubeMetadata(
    val titles: List<String> = emptyList(),
    val description: String = "",
    val chapters: List<ChapterMark> = emptyList(),
    val tags: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val thumbnailHooks: List<String> = emptyList(),
    val shortDescription: String = "",
    val pinnedComment: String = ""
)

data class ChapterMark(
    val timestamp: String,
    val title: String
)
