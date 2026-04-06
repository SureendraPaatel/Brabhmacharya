package com.presentation.screen.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.presentation.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAchievements: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val importState by viewModel.importState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }

    val importFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importData(context, it) }
    }

    val reminderHour = preferences?.reminderTimeHour ?: 20
    val reminderMinute = preferences?.reminderTimeMinute ?: 0
    val formattedTime = String.format("%02d:%02d", reminderHour, reminderMinute)

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = reminderHour,
            initialMinute = reminderMinute
        )
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Set Reminder Time") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.setReminderTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("Set") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("⚙️ Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Profile", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("My Profile", style = MaterialTheme.typography.titleSmall)
                            val name = preferences?.userName?.takeIf { it.isNotEmpty() } ?: "Set your name"
                            Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Open Profile")
                        }
                    }
                }
            }

            item {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleSmall)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Light", "Dark", "System").forEach { theme ->
                                FilterChip(
                                    selected = preferences?.themeMode?.name == theme.uppercase(),
                                    onClick = { viewModel.setThemeMode(theme) },
                                    label = { Text(theme) }
                                )
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Dynamic Colors", style = MaterialTheme.typography.titleSmall)
                                Text("Use Material You colors", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = preferences?.useDynamicColors ?: false,
                                onCheckedChange = { viewModel.setUseDynamicColors(it) }
                            )
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Dark Mode Schedule", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (preferences?.darkModeScheduleEnabled == true)
                                        "Auto-dark ${preferences?.darkModeStartHour ?: 20}:00 → ${preferences?.darkModeEndHour ?: 7}:00"
                                    else "Disabled",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = preferences?.darkModeScheduleEnabled ?: false,
                                onCheckedChange = { enabled ->
                                    viewModel.setDarkModeSchedule(
                                        enabled,
                                        preferences?.darkModeStartHour ?: 20,
                                        preferences?.darkModeEndHour ?: 7
                                    )
                                }
                            )
                        }
                        if (preferences?.darkModeScheduleEnabled == true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Dark from", style = MaterialTheme.typography.labelSmall)
                                    var showDarkStart by remember { mutableStateOf(false) }
                                    if (showDarkStart) {
                                        val tps = rememberTimePickerState(initialHour = preferences?.darkModeStartHour ?: 20, initialMinute = 0)
                                        androidx.compose.material3.AlertDialog(
                                            onDismissRequest = { showDarkStart = false },
                                            title = { Text("Dark mode starts at") },
                                            text = { Column(horizontalAlignment = Alignment.CenterHorizontally) { TimePicker(state = tps) } },
                                            confirmButton = {
                                                Button(onClick = {
                                                    viewModel.setDarkModeSchedule(true, tps.hour, preferences?.darkModeEndHour ?: 7)
                                                    showDarkStart = false
                                                }) { Text("Set") }
                                            },
                                            dismissButton = { TextButton(onClick = { showDarkStart = false }) { Text("Cancel") } }
                                        )
                                    }
                                    TextButton(onClick = { showDarkStart = true }) {
                                        Text("${preferences?.darkModeStartHour ?: 20}:00")
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Light from", style = MaterialTheme.typography.labelSmall)
                                    var showDarkEnd by remember { mutableStateOf(false) }
                                    if (showDarkEnd) {
                                        val tpe = rememberTimePickerState(initialHour = preferences?.darkModeEndHour ?: 7, initialMinute = 0)
                                        androidx.compose.material3.AlertDialog(
                                            onDismissRequest = { showDarkEnd = false },
                                            title = { Text("Light mode starts at") },
                                            text = { Column(horizontalAlignment = Alignment.CenterHorizontally) { TimePicker(state = tpe) } },
                                            confirmButton = {
                                                Button(onClick = {
                                                    viewModel.setDarkModeSchedule(true, preferences?.darkModeStartHour ?: 20, tpe.hour)
                                                    showDarkEnd = false
                                                }) { Text("Set") }
                                            },
                                            dismissButton = { TextButton(onClick = { showDarkEnd = false }) { Text("Cancel") } }
                                        )
                                    }
                                    TextButton(onClick = { showDarkEnd = true }) {
                                        Text("${preferences?.darkModeEndHour ?: 7}:00")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Notifications", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Daily Reminders", style = MaterialTheme.typography.titleSmall)
                                Text("Get reminded to check in", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = preferences?.notificationsEnabled ?: true,
                                onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                            )
                        }
                        if (preferences?.notificationsEnabled == true) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Reminder Time", style = MaterialTheme.typography.titleSmall)
                                    Text(formattedTime, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                TextButton(onClick = { showTimePicker = true }) { Text("Change") }
                            }
                        }
                    }
                }
            }

            item {
                Text("Security", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("App Lock", style = MaterialTheme.typography.titleSmall)
                            Text("Require authentication to open", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = preferences?.appLockEnabled ?: false,
                            onCheckedChange = { viewModel.setAppLockEnabled(it) }
                        )
                    }
                }
            }

            item {
                Text("Data", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Backup & Export", style = MaterialTheme.typography.titleSmall)
                        Text("Export your data to a JSON file", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { viewModel.exportData(context) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Export Data")
                        }
                        exportState?.let { message ->
                            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedButton(
                            onClick = { importFilePicker.launch(arrayOf("application/json")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("📥 Import / Restore Backup")
                        }
                        importState?.let { message ->
                            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                Text("About", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("App Version", style = MaterialTheme.typography.titleSmall)
                            Text("1.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = { onNavigateToAchievements() },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("🏆 View Achievements") }
                        OutlinedButton(
                            onClick = { viewModel.shareApp(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("📤 Share App") }
                        Button(
                            onClick = { viewModel.rateApp(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("⭐ Rate on Play Store") }
                    }
                }
            }
        }
    }
}
