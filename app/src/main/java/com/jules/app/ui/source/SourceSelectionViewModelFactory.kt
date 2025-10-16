package com.jules.app.ui.source

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SourceSelectionViewModelFactory(private val apiKey: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SourceSelectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SourceSelectionViewModel(apiKey) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}