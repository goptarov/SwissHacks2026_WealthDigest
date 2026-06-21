package com.app.wealthdigest.data.api

import com.app.wealthdigest.data.models.Briefing
import com.app.wealthdigest.data.models.ImpactType
import com.app.wealthdigest.data.models.Interest
import com.app.wealthdigest.data.models.NewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object LLMService {
    private val httpClient = OkHttpClient()
    private const val OLLAMA_URL = "http://10.0.2.2:11434/api/chat"

    suspend fun generateBriefing(
        articles: List<NewsArticle>,
        interests: List<Interest>,
    ): Briefing = withContext(Dispatchers.IO) {
        val interestLabels = interests.joinToString(", ") { it.label }
        // Give the model each article's interest tag and sentiment-derived tone so it can judge where
        // the client sits, not just summarise.
        val articleText = articles.joinToString("\n") {
            val tag = it.relevantInterests.firstOrNull()?.label ?: "General"
            "- [$tag · ${it.impactType.name.lowercase()}] ${it.title}: ${it.summary}"
        }

        val prompt = """
            You are a senior wealth adviser at Julius Baer writing a short morning briefing directly to
            a private client. The client follows these themes: $interestLabels.

            Using ONLY the news below, write 4–6 sentences that:
            1. Tell the client plainly where they sit today — across their themes, is the news broadly
               constructive, mixed, or cautious, and why. Reference specific developments.
            2. Name the single most important opportunity and the single most important risk for someone
               with their interests.
            3. End with two concrete things they should raise with their relationship manager on their
               next call — be specific (e.g. "ask whether X warrants trimming your Y exposure"), not
               generic.

            Be warm, direct and jargon-free. Write in the second person ("you", "your portfolio"). Do NOT
            tell them to "read the articles below" — synthesise the substance for them yourself.
            Respond with only the briefing text, no headers or labels.

            News:
            $articleText
        """.trimIndent()

        val requestBody = JSONObject().apply {
            put("model", "llama3.2")
            put("stream", false)
            put("messages", JSONArray().put(
                JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                }
            ))
        }.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(OLLAMA_URL)
            .post(requestBody)
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "Ollama error: ${response.code} ${response.body?.string()}" }
                val clientSummary = JSONObject(response.body!!.string())
                    .getJSONObject("message")
                    .getString("content")
                    .trim()

                Briefing(
                    clientSummary = clientSummary.ifBlank { fallbackSummary(articles, interestLabels) },
                    articles      = articles,
                )
            }
        } catch (_: Exception) {
            Briefing(
                clientSummary = fallbackSummary(articles, interestLabels),
                articles      = articles,
            )
        }
    }

    private fun fallbackSummary(articles: List<NewsArticle>, interestLabels: String): String {
        if (articles.isEmpty()) {
            return "It's a quiet morning across your themes ($interestLabels) — nothing in today's flow " +
                "calls for action. A good use of your next call with your relationship manager is to confirm " +
                "your current allocation still matches your goals and risk appetite rather than reacting to noise."
        }

        fun NewsArticle.theme() = relevantInterests.firstOrNull()?.label ?: "your portfolio"
        fun String.headline() = trim().trimEnd('.', '…')

        val positives = articles.filter { it.impactType == ImpactType.POSITIVE }
        val risks     = articles.filter { it.impactType == ImpactType.NEGATIVE }
        val watch     = articles.filter { it.impactType == ImpactType.WATCH }

        val tone = when {
            positives.size > risks.size + watch.size -> "broadly constructive"
            risks.size + watch.size > positives.size -> "on the cautious side"
            else                                     -> "mixed"
        }

        val lead        = articles.first()
        val opportunity = positives.firstOrNull()
        val risk        = risks.firstOrNull() ?: watch.firstOrNull()

        val sb = StringBuilder()

        sb.append("Across your themes — $interestLabels — today's news is $tone. ")
        sb.append("The development most relevant to you is \"${lead.title.headline()}\" (${lead.source}), ")
        sb.append("which bears on your ${lead.theme()} exposure. ")

        if (opportunity != null && opportunity != lead) {
            sb.append("On the opportunity side, \"${opportunity.title.headline()}\" suggests potential upside in ${opportunity.theme()}. ")
        }
        if (risk != null && risk != lead) {
            sb.append("The main thing to keep an eye on is \"${risk.title.headline()}\", which could weigh on ${risk.theme()}. ")
        }

        val points = buildList {
            if (risk != null) add("how the ${risk.theme()} development affects your plans there, and whether any adjustment is warranted")
            if (opportunity != null) add("whether it's worth acting on the opening in ${opportunity.theme()} while conditions are favourable")
            if (isEmpty()) add("whether your current positioning still fits your goals given how these themes are moving")
        }.take(2)

        sb.append("\n\nWorth raising with your relationship manager: ")
        sb.append(points.mapIndexed { i, p -> "(${i + 1}) $p" }.joinToString("; "))
        sb.append(".")

        return sb.toString()
    }
}