package com.jules.app.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jules.app.network.RetrofitClient
import com.jules.app.network.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SessionListViewModel(private val apiKey: String) : ViewModel() {

    private val _sessions = MutableStateFlow<List<Session>>(emptyList())
    val sessions: StateFlow<List<Session>> = _sessions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun fetchSessions() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.instance.getSessions(apiKey)
                _sessions.value = response.sessions
            } catch (e: Exception) {
                _error.value = "Failed to fetch sessions: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createSession(sourceName: String, title: String, prompt: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // Assuming a github source for simplicity. A more robust implementation
                // would store the full source object.
                val request = com.jules.app.network.model.CreateSessionRequest(
                    title = title,
                    prompt = prompt,
                    sourceContext = com.jules.app.network.model.SourceContext(
                        source = sourceName,
                        githubRepoContext = com.jules.app.network.model.GithubRepoContext("main") // Or get from user
                    )
                )
                RetrofitClient.instance.createSession(apiKey, request)
                fetchSessions() // Refresh the list
            } catch (e: Exception) {
                _error.value = "Failed to create session: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}