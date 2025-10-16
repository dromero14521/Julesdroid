package com.jules.app.ui.session

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jules.app.data.ApiKeyManager
import com.jules.app.navigation.Screen
import com.jules.app.network.model.CreateSessionRequest
import com.jules.app.network.model.GithubRepoContext
import com.jules.app.network.model.SourceContext

@Composable
fun SessionListScreen(navController: NavController, sourceName: String) {
    val context = LocalContext.current
    val apiKeyManager = ApiKeyManager(context)
    val apiKey = apiKeyManager.getApiKey() ?: ""

    val viewModel: SessionListViewModel = viewModel(
        factory = SessionListViewModelFactory(apiKey)
    )

    val sessions by viewModel.sessions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchSessions()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Sessions for $sourceName") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "New Session")
            }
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
                    items(sessions) { session ->
                        ListItem(
                            headlineContent = { Text(session.title) },
                            supportingContent = { Text(session.prompt) },
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.SessionDetail.createRoute(session.id))
                            }
                        )
                        Divider()
                    }
                }
            }
            if (showDialog) {
                CreateSessionDialog(
                    onDismiss = { showDialog = false },
                    onCreate = { title, prompt ->
                        viewModel.createSession(sourceName, title, prompt)
                        showDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun CreateSessionDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Session") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Initial Prompt") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, prompt) },
                enabled = title.isNotBlank() && prompt.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}