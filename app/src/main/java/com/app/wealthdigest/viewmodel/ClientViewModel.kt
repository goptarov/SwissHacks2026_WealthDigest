package com.app.wealthdigest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.wealthdigest.data.models.Briefing
import com.app.wealthdigest.data.models.Client
import com.app.wealthdigest.data.models.Interest
import com.app.wealthdigest.data.models.Synthesis
import com.app.wealthdigest.data.repository.ClientRepository
import com.app.wealthdigest.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClientViewModel : ViewModel() {

    private val _client = MutableStateFlow<Client?>(null)
    val client: StateFlow<Client?> = _client

    private val _briefing = MutableStateFlow<Briefing?>(null)
    val briefing: StateFlow<Briefing?> = _briefing

    // Released AI × RM syntheses, newest first. Persists across interest changes / refreshes.
    private val _syntheses = MutableStateFlow<List<Synthesis>>(emptyList())
    val syntheses: StateFlow<List<Synthesis>> = _syntheses

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadClient(id: String) {
        _client.value = ClientRepository.getClientById(id)
        _briefing.value = ClientRepository.getBriefingForClient(id)
        _syntheses.value = ClientRepository.getSynthesisHistory(id)
        // Replace any seeded/mock articles with live EventRegistry news on entry.
        refreshLiveArticles()
    }

    fun refreshBriefing() {
        val clientId = _client.value?.id ?: return
        // Pick up any synthesis the manager released since we last looked, then pull fresh news.
        _syntheses.value = ClientRepository.getSynthesisHistory(clientId)
        refreshLiveArticles()
    }

    /**
     * Pulls fresh live articles and swaps them into the current briefing, preserving its summary /
     * release state. Crucially this never touches the released synthesis history, so the AI × RM
     * synthesis stays visible when the client refreshes or changes interests.
     */
    private fun refreshLiveArticles() {
        val clientId  = _client.value?.id ?: return
        val interests = _client.value?.interests ?: return
        if (interests.isEmpty()) {
            _briefing.value = null
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val articles = NewsRepository.getArticlesForInterests(interests)
                val current  = _briefing.value
                val updated  = current?.copy(articles = articles)
                    ?: Briefing(clientSummary = "", articles = articles)
                ClientRepository.setBriefingForClient(clientId, updated)
                _briefing.value = updated
            } catch (_: Exception) {
                // Keep the previous feed rather than crashing if the refresh fails.
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateInterests(interests: List<Interest>) {
        val clientId = _client.value?.id ?: return
        val previous = _client.value?.interests.orEmpty().toSet()
        ClientRepository.updateInterests(clientId, interests)
        _client.value = ClientRepository.getClientById(clientId)

        // Interests drive the brief: once they change, rebuild it from the new interests. The
        // released synthesis history is untouched, so previous briefings persist.
        if (interests.toSet() != previous) {
            regenerateBriefing()
        }
    }

    /**
     * Rebuilds the working briefing (live articles + a fresh AI draft summary) from the client's
     * current interests. The draft is for the manager to review/release; it does not replace the
     * client's released synthesis history.
     */
    fun regenerateBriefing() {
        val clientId  = _client.value?.id ?: return
        val interests = _client.value?.interests ?: return
        if (interests.isEmpty()) {
            _briefing.value = null
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val generated = NewsRepository.getBriefingForInterests(interests)
                ClientRepository.setBriefingForClient(clientId, generated)
                _briefing.value = generated
            } catch (_: Exception) {
                // Best-effort generation — never crash the UI if it fails.
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Used by the Brief tab to populate the feed the first time there's nothing to show. */
    fun generateNewsBriefing() {
        if (_briefing.value?.articles?.isNotEmpty() == true) return
        refreshLiveArticles()
    }
}
