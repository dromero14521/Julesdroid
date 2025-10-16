package com.jules.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SessionDetailViewModelFactory(private val apiKey: String, private val sessionId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SessionDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SessionDetailViewModel(apiKey, sessionId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}