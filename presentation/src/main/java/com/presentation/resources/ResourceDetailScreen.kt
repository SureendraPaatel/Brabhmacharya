package com.presentation.resources

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourceDetailScreen(
    resourceId: String,
    onNavigateBack: () -> Unit,
    viewModel: ResourcesViewModel = hiltViewModel()
) {
    val resources by viewModel.resources.collectAsState()
    val resource = resources.find { it.id == resourceId }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resource") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        resource?.let {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = it.icon,
                    style = MaterialTheme.typography.displayMedium
                )
                
                Text(
                    text = it.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Row {
                    AssistChip(
                        onClick = {},
                        label = { Text(it.category.displayName) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AssistChip(
                        onClick = {},
                        label = { Text("${it.readTimeMinutes} min read") }
                    )
                }
                
                Divider()
                
                Text(
                    text = it.content,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
