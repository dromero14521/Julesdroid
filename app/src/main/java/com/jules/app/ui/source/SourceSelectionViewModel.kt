package com.jules.app.ui.source

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jules.app.network.RetrofitClient
import com.jules.app.network.model.Source
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SourceSelectionViewModel(private val apiKey: String) : ViewModel() {

    private val _sources = MutableStateFlow<List<Source>>(emptyList())
    val sources: StateFlow<List<Source>> = _sources

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchSources()
    }

    fun fetchSources() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.instance.getSources(apiKey)
                _sources.value = response.sources
            } catch (e: Exception) {
                _error.value = "Failed to fetch sources: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}