package com.domain.model
data class Journal(
    val id: Long = 0,
    val title: String,
    val content: String,
    val date: Long,
    val mood: Mood? = null,
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val wordCount: Int
        get() = content.split("\\s+".toRegex()).size
    
    val readingTimeMinutes: Int
        get() = (wordCount / 200).coerceAtLeast(1) // ~200 words per minute
}