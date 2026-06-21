package com.app.wealthdigest.data.repository

import com.app.wealthdigest.data.models.Briefing
import com.app.wealthdigest.data.models.Client
import com.app.wealthdigest.data.models.Interest
import com.app.wealthdigest.data.models.NewsArticle
import com.app.wealthdigest.data.models.Synthesis

object ClientRepository {

    private val clients = mutableListOf(
        Client(
            id            = "1",
            name          = "Alexandre Dumas",
            interests     = listOf(Interest.PHILANTHROPY, Interest.ART, Interest.TRAVEL),
            recentChanges = listOf(Interest.CRYPTO),
        ),
        Client(
            id            = "2",
            name          = "Sofia Andersen",
            interests     = listOf(Interest.REAL_ESTATE, Interest.SUSTAINABILITY),
            recentChanges = emptyList(),
        ),
    )

    private val briefings = mutableMapOf<String, Briefing>(
        "1" to Briefing(clientSummary = "", articles = emptyList<NewsArticle>(), isReleasedToClient = false),
        "2" to Briefing(clientSummary = "", articles = emptyList<NewsArticle>(), isReleasedToClient = false),
    )

    private val synthesisHistory = mutableMapOf<String, MutableList<Synthesis>>()

    fun getSynthesisHistory(clientId: String): List<Synthesis> =
        synthesisHistory[clientId]?.toList() ?: emptyList()

    fun getLatestSynthesis(clientId: String): Synthesis? =
        synthesisHistory[clientId]?.firstOrNull()

    fun getAllClients(): List<Client> = clients

    fun getClientById(id: String): Client? = clients.find { it.id == id }

    fun updateInterests(clientId: String, newInterests: List<Interest>) {
        val index = clients.indexOfFirst { it.id == clientId }
        if (index != -1) {
            val old   = clients[index]
            val added = newInterests.filter { it !in old.interests }
            clients[index] = old.copy(interests = newInterests, recentChanges = added)
        }
    }

    fun getBriefingForClient(clientId: String): Briefing? = briefings[clientId]

    fun getReleasedBriefingForClient(clientId: String): Briefing? =
        briefings[clientId]?.takeIf { it.isReleasedToClient }

    fun setBriefingForClient(clientId: String, briefing: Briefing) {
        briefings[clientId] = briefing
    }

    fun releaseBriefingToClient(clientId: String, managerNotes: String, editedClientSummary: String) {
        briefings[clientId]?.let {
            val finalSummary = editedClientSummary.ifBlank { it.clientSummary }
            briefings[clientId] = it.copy(
                clientSummary      = finalSummary,
                managerNotes       = managerNotes,
                isReleasedToClient = true,
            )

            synthesisHistory.getOrPut(clientId) { mutableListOf() }.add(
                0,
                Synthesis(
                    clientSummary = finalSummary,
                    managerNotes  = managerNotes,
                    interests     = getClientById(clientId)?.interests ?: emptyList(),
                ),
            )
        }
    }
}
