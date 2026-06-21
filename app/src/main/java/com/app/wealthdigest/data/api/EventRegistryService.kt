package com.app.wealthdigest.data.api

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Source countries the news feed is restricted to — Switzerland plus the major English-language
 * Western finance hubs. EventRegistry identifies locations by their Wikipedia URL.
 */
val WESTERN_FINANCE_SOURCE_LOCATIONS = listOf(
    "http://en.wikipedia.org/wiki/Switzerland",
    "http://en.wikipedia.org/wiki/United_States",
    "http://en.wikipedia.org/wiki/United_Kingdom",
)

interface EventRegistryService {

    @GET("api/v1/article/getArticles")
    suspend fun getArticles(
        @Query("keyword") keyword: String,
        @Query("lang") lang: String = "eng",
        @Query("articlesSortBy") sortBy: String = "date",
        @Query("count") count: Int = 8,
        // Relevance filters — without these, a bare keyword like "Trading" matched NBA trade rumours,
        // content-farm spam, and even publishers' "Conditions of Use" pages.
        //  - keywordLoc=title       → the keyword must appear in the HEADLINE, not just buried in body
        //                             boilerplate, so results are actually about the topic.
        //  - dataType=news          → drop press releases / blogs.
        //  - isDuplicateFilter      → collapse near-identical re-syndications.
        //  - source rank percentile → 0..20 keeps only top-ranked, reputable outlets (Reuters, BBC,
        //                             Bloomberg, FT…) and filters out low-quality / junk sources.
        @Query("keywordLoc") keywordLoc: String = "title",
        @Query("dataType") dataType: String = "news",
        @Query("isDuplicateFilter") isDuplicateFilter: String = "skipDuplicates",
        @Query("startSourceRankPercentile") startSourceRankPercentile: Int = 0,
        @Query("endSourceRankPercentile") endSourceRankPercentile: Int = 20,
        // Geo-restrict to Swiss / Western finance media (Reuters, Bloomberg, FT, WSJ, CNBC, NZZ…) so
        // the feed suits a Julius Bär client. Without this the "stock market" feed skewed heavily to
        // Indian outlets (mint, Economic Times). Retrofit repeats this query param once per entry.
        @Query("sourceLocationUri") sourceLocations: List<String> = WESTERN_FINANCE_SOURCE_LOCATIONS,
        // Ask EventRegistry to include the sentiment score so each article can be tagged with a
        // green/amber/red/grey impact marker (see NewsRepository.impactFromSentiment).
        @Query("includeArticleSentiment") includeSentiment: Boolean = true,
        @Query("apiKey") apiKey: String = "90194a96-d038-4147-8d4e-7f5475c95344"
    ): ArticlesResponse
}

data class ArticlesResponse(val articles: ArticleResults?)
data class ArticleResults(val results: List<RawArticle>?)
data class RawArticle(
    val title: String? = null,
    val body: String? = null,
    val url: String? = null,
    val date: String? = null,
    val dateTime: String? = null,
    val sentiment: Double? = null,
    val source: Map<String, String>? = null,
)
