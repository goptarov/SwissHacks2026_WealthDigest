package com.app.wealthdigest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.wealthdigest.data.models.Briefing
import com.app.wealthdigest.data.models.Client
import com.app.wealthdigest.data.repository.ClientRepository
import com.app.wealthdigest.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ManagerViewModel : ViewModel() {

    private val _clients = MutableStateFlow<List<Client>>(emptyList())
    val clients: StateFlow<List<Client>> = _clients

    val alertedClients: List<Client>
        get() = _clients.value.filter { it.recentChanges.isNotEmpty() }

    private val _selectedClient = MutableStateFlow<Client?>(null)
    val selectedClient: StateFlow<Client?> = _selectedClient

    private val _selectedBriefing = MutableStateFlow<Briefing?>(null)
    val selectedBriefing: StateFlow<Briefing?> = _selectedBriefing

    private val _isLoadingBriefing = MutableStateFlow(false)
    val isLoadingBriefing: StateFlow<Boolean> = _isLoadingBriefing

    private val _managerNotes = MutableStateFlow("")
    val managerNotes: StateFlow<String> = _managerNotes

    /** The text the client will actually receive — editable by the manager before releasing. */
    private val _editedClientSummary = MutableStateFlow("")
    val editedClientSummary: StateFlow<String> = _editedClientSummary

    fun loadClients() {
        _clients.value = ClientRepository.getAllClients()
    }

    fun selectClient(clientId: String) {
        val client = ClientRepository.getClientById(clientId) ?: return
        _selectedClient.value = client
        val cached = ClientRepository.getBriefingForClient(clientId)
        _selectedBriefing.value = cached
        _managerNotes.value = cached?.managerNotes ?: ""
        _editedClientSummary.value = cached?.clientSummary ?: ""
        // If no briefing has actually been generated yet (empty placeholder), generate a real AI
        // draft from live news rather than presenting a blank — or previously, a hardcoded mock —
        // synthesis. An already-generated/released briefing is left as-is.
        if (cached == null || (cached.clientSummary.isBlank() && cached.articles.isEmpty())) {
            generateBriefingForSelected()
        }
    }

    fun generateBriefingForSelected() {
        val client = _selectedClient.value ?: return
        viewModelScope.launch {
            _isLoadingBriefing.value = true
            try {
                val briefing = NewsRepository.getBriefingForInterests(client.interests)
                ClientRepository.setBriefingForClient(client.id, briefing)
                _selectedBriefing.value = briefing
                _managerNotes.value = ""
                _editedClientSummary.value = briefing.clientSummary
            } catch (_: Exception) {
                // Best-effort generation — never crash the dashboard if it fails.
            } finally {
                _isLoadingBriefing.value = false
            }
        }
    }

    fun updateManagerNotes(notes: String) {
        _managerNotes.value = notes
    }

    fun updateEditedClientSummary(text: String) {
        _editedClientSummary.value = text
    }

    fun releaseBriefingToClient() {
        val clientId = _selectedClient.value?.id ?: return
        ClientRepository.releaseBriefingToClient(
            clientId = clientId,
            managerNotes = _managerNotes.value,
            editedClientSummary = _editedClientSummary.value,
        )
        _selectedBriefing.value = ClientRepository.getBriefingForClient(clientId)
        _clients.value = ClientRepository.getAllClients()
    }
}
