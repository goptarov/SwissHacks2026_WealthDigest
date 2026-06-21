package com.app.wealthdigest.data.models

enum class ImpactType(val symbol: String) {
    POSITIVE("▲"),
    NEGATIVE("▼"),
    WATCH("◆"),
    NEUTRAL("→"),
}

data class NewsArticle(
    val title: String,
    val summary: String,
    val source: String,
    val url: String,
    val relevantInterests: List<Interest> = emptyList(),
    val publishedAt: String = "",
    val keyFigure: String? = null,
    val impactLabel: String = "",
    val impactType: ImpactType = ImpactType.NEUTRAL,
)
