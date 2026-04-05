package com.presentation.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var userName by rememberSaveable { mutableStateOf("") }
    var motivationStatement by rememberSaveable { mutableStateOf("") }
    var journeyNotes by rememberSaveable { mutableStateOf("") }

    // Populate fields once preferences are loaded
    LaunchedEffect(preferences) {
        preferences?.let { prefs ->
            if (userName.isEmpty() && prefs.userName.isNotEmpty()) userName = prefs.userName
            if (motivationStatement.isEmpty() && prefs.motivationStatement.isNotEmpty()) {
                motivationStatement = prefs.motivationStatement
            }
            if (journeyNotes.isEmpty() && prefs.journeyNotes.isNotEmpty()) journeyNotes = prefs.journeyNotes
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👤 My Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveUserName(userName)
                            viewModel.saveMotivationStatement(motivationStatement)
                            viewModel.saveJourneyNotes(journeyNotes)
                            scope.launch { snackbarHostState.showSnackbar("Profile saved ✓") }
                        }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Personal Info",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { if (it.length <= 50) userName = it },
                            label = { Text("Your Name") },
                            placeholder = { Text("Enter your name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            supportingText = { Text("${userName.length}/50") }
                        )
                    }
                }
            }

            item {
                Text(
                    "Journey",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = motivationStatement,
                            onValueChange = { if (it.length <= 200) motivationStatement = it },
                            label = { Text("My Motivation") },
                            placeholder = { Text("Why are you on this journey?") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            supportingText = { Text("${motivationStatement.length}/200") }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = journeyNotes,
                            onValueChange = { if (it.length <= 500) journeyNotes = it },
                            label = { Text("Journey Notes") },
                            placeholder = { Text("Personal notes about your practice...") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 5,
                            supportingText = { Text("${journeyNotes.length}/500") }
                        )
                    }
                }
            }

            preferences?.let { prefs ->
                if (prefs.totalCheckIns > 0 || prefs.longestStreak > 0) {
                    item {
                        Text(
                            "Statistics",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileStatRow("Total Check-ins", "${prefs.totalCheckIns}")
                                ProfileStatRow("Longest Streak", "${prefs.longestStreak} days")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatRow(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
