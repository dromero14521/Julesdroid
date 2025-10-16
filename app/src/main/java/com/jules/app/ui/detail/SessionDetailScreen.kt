package com.jules.app.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jules.app.data.ApiKeyManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(navController: NavController, sessionId: String) {
    val context = LocalContext.current
    val apiKeyManager = ApiKeyManager(context)
    val apiKey = apiKeyManager.getApiKey() ?: ""

    val viewModel: SessionDetailViewModel = viewModel(
        factory = SessionDetailViewModelFactory(apiKey, sessionId)
    )

    val activities by viewModel.activities.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var message by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Session Details") })
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Send a message") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (message.isNotBlank()) {
                            viewModel.sendMessage(message)
                            message = ""
                        }
                    },
                    enabled = message.isNotBlank()
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Send")
                }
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    reverseLayout = true
                ) {
                    items(activities.reversed()) { activity ->
                        // Basic representation of an activity
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "Origin: ${activity.originator}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                activity.progressUpdated?.let {
                                    Text(it.title)
                                    it.description?.let { desc -> Text(desc) }
                                }
                                activity.planGenerated?.let {
                                    Text("Plan Generated:")
                                    it.plan.steps.forEach { step ->
                                        Text("- ${step.title}")
                                    }
                                    // A simple check to see if the plan is not yet approved.
                                    // A more robust solution would be to check the activities
                                    // for a corresponding `planApproved` event.
                                    if (activities.none { act -> act.planApproved?.planId == it.plan.id }) {
                                        Button(
                                            onClick = { viewModel.approvePlan() },
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Text("Approve Plan")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}