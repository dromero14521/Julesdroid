package com.jules.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jules.app.network.RetrofitClient
import com.jules.app.network.model.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SessionDetailViewModel(private val apiKey: String, private val sessionId: String) : ViewModel() {

    private val _activities = MutableStateFlow<List<Activity>>(emptyList())
    val activities: StateFlow<List<Activity>> = _activities

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchActivities()
    }

    fun fetchActivities() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.instance.getActivities(apiKey, sessionId)
                _activities.value = response.activities
            } catch (e: Exception) {
                _error.value = "Failed to fetch activities: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendMessage(prompt: String) {
        viewModelScope.launch {
            _error.value = null
            try {
                val request = com.jules.app.network.model.SendMessageRequest(prompt)
                RetrofitClient.instance.sendMessage(apiKey, sessionId, request)
                // The response is empty, so we need to poll for the new activity.
                // For simplicity, we'll just refresh the whole list. A more advanced
                // implementation could use websockets or long polling.
                fetchActivities()
            } catch (e: Exception) {
                _error.value = "Failed to send message: ${e.message}"
            }
        }
    }

    fun approvePlan() {
        viewModelScope.launch {
            _error.value = null
            try {
                RetrofitClient.instance.approvePlan(apiKey, sessionId)
                // Refresh to show the updated plan status
                fetchActivities()
            } catch (e: Exception) {
                _error.value = "Failed to approve plan: ${e.message}"
            }
        }
    }
}