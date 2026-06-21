package com.app.wealthdigest.data.models

data class Briefing(
    val clientSummary: String,
    val articles: List<NewsArticle>,
    val managerNotes: String = "",
    val isReleasedToClient: Boolean = false,
    val generatedAt: Long = System.currentTimeMillis(),
)
