package com.jules.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jules.app.data.ApiKeyManager

@Composable
fun SettingsScreen(onApiKeySaved: () -> Unit) {
    val context = LocalContext.current
    val apiKeyManager = remember { ApiKeyManager(context) }
    var apiKey by remember { mutableStateOf(apiKeyManager.getApiKey() ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("Jules API Key") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                apiKeyManager.saveApiKey(apiKey)
                onApiKeySaved()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save API Key")
        }
    }
}