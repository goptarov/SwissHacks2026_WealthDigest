package com.app.wealthdigest.data.repository

import com.app.wealthdigest.data.api.LLMService
import com.app.wealthdigest.data.api.RetrofitClient
import com.app.wealthdigest.data.models.Briefing
import com.app.wealthdigest.data.models.ImpactType
import com.app.wealthdigest.data.models.Interest
import com.app.wealthdigest.data.models.NewsArticle
import java.time.Duration
import java.time.Instant

object NewsRepository {

    private const val EVENT_REGISTRY_KEY = "90194a96-d038-4147-8d4e-7f5475c95344"

    // Fetches live articles for the given interests, without invoking the LLM.
    suspend fun getArticlesForInterests(interests: List<Interest>): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()

        for (interest in interests) {
            try {
                val response = RetrofitClient.eventRegistry.getArticles(
                    keyword = queryFor(interest),
                    apiKey  = EVENT_REGISTRY_KEY,
                )
                val mapped = response.articles?.results.orEmpty()
                    .filter { !it.title.isNullOrBlank() && !it.body.isNullOrBlank() }
                    .filterNot { isBoilerplate(it.title!!) }
                    .take(2)
                    .map {
                        val (impactType, impactLabel) = impactFromSentiment(it.sentiment)
                        NewsArticle(
                            title             = it.title!!.trim(),
                            summary           = it.body!!.trim().take(500),
                            source            = it.source?.get("title") ?: "",
                            url               = it.url ?: "",
                            relevantInterests = listOf(interest),
                            publishedAt       = relativeTime(it.dateTime ?: it.date),
                            impactLabel       = impactLabel,
                            impactType        = impactType,
                        )
                    }
                // Live-only: if an interest returns nothing usable, it simply contributes no
                // articles. We deliberately do NOT substitute mock content here — that previously
                // caused obviously-fake "briefings" to surface intermittently.
                articles.addAll(mapped)
            } catch (_: Exception) {
            }
        }
        return articles
    }

    suspend fun getBriefingForInterests(interests: List<Interest>): Briefing {
        val articles = getArticlesForInterests(interests)
        return LLMService.generateBriefing(articles, interests)
    }

    //focused for search keywords
    private fun queryFor(interest: Interest): String = when (interest) {
        Interest.TRADING        -> "stock market"
        Interest.CRYPTO         -> "cryptocurrency"
        Interest.REAL_ESTATE    -> "real estate"
        Interest.TRAVEL         -> "luxury travel"
        Interest.SUSTAINABILITY -> "sustainable investing"
        Interest.TECHNOLOGY     -> "artificial intelligence"
        Interest.ART            -> "art auction"
        Interest.PHILANTHROPY   -> "philanthropy"
    }


    private fun isBoilerplate(title: String): Boolean {
        val t = title.lowercase()
        return BOILERPLATE_MARKERS.any { it in t }
    }

    private val BOILERPLATE_MARKERS = listOf(
        "conditions of use", "terms of use", "terms of service", "terms and conditions",
        "privacy policy", "cookie policy", "cookie notice", "sign in", "subscribe to",
        "advertise with", "contact us", "about us",
    )

    private fun impactFromSentiment(sentiment: Double?): Pair<ImpactType, String> = when {
        sentiment == null      -> ImpactType.NEUTRAL  to "Update"
        sentiment >=  0.20      -> ImpactType.POSITIVE to "Positive"
        sentiment <= -0.20      -> ImpactType.NEGATIVE to "Risk"
        else                    -> ImpactType.WATCH    to "Watch"
    }

    private fun relativeTime(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return try {
            val then = if (raw.contains('T')) Instant.parse(if (raw.endsWith("Z")) raw else "${raw}Z")
                       else Instant.parse("${raw}T00:00:00Z")
            val minutes = Duration.between(then, Instant.now()).toMinutes().coerceAtLeast(0)
            when {
                minutes < 1      -> "just now"
                minutes < 60     -> "${minutes}m ago"
                minutes < 1_440  -> "${minutes / 60}h ago"
                minutes < 10_080 -> "${minutes / 1_440}d ago"
                else             -> "${minutes / 10_080}w ago"
            }
        } catch (_: Exception) {
            raw
        }
    }
}
