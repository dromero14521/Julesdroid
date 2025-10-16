package com.jules.app.ui.source

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jules.app.data.ApiKeyManager
import com.jules.app.navigation.Screen

@Composable
fun SourceSelectionScreen(navController: NavController) {
    val context = LocalContext.current
    val apiKeyManager = ApiKeyManager(context)
    val apiKey = apiKeyManager.getApiKey() ?: ""

    val viewModel: SourceSelectionViewModel = viewModel(
        factory = SourceSelectionViewModelFactory(apiKey)
    )

    val sources by viewModel.sources.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Select a Source") })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (error != null) {
                Text(
                    text = error!!,
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(sources) { source ->
                        ListItem(
                            headlineContent = { Text(source.githubRepo?.repo ?: source.id) },
                            supportingContent = { Text(source.githubRepo?.owner ?: source.name) },
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.SessionList.createRoute(source.name))
                            },
                            trailingContent = {
                                Icon(
                                    Icons.Filled.ArrowForward,
                                    contentDescription = "Select Source"
                                )
                            }
                        )
                        Divider()
                    }
                }
            }
        }
    }
}