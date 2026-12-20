package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferencesState
import com.example.ui.components.EduTopBar

@Composable
fun SettingsPrivacyScreen(
    prefs: AppPreferencesState,
    isOnline: Boolean,
    offlineLessonCount: Int,
    onSetThemeMode: (Boolean?) -> Unit,
    onSetTtsRate: (Float) -> Unit,
    onSetTanglishDetect: (Boolean) -> Unit,
    onSaveBackendUrl: (String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var backendUrlInput by remember(prefs.aiBackendBaseUrl) { mutableStateOf(prefs.aiBackendBaseUrl) }

    Scaffold(
        topBar = { EduTopBar(title = "Settings & Privacy", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .testTag("settings_privacy_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Network & Offline Status
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(if (isOnline) "Network: Online" else "Network: Offline", style = MaterialTheme.typography.titleMedium)
                            Text("Offline lessons saved: $offlineLessonCount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = if (isOnline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Theme & Voice Settings
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Appearance & Voice", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = prefs.darkThemeOverride == null, onClick = { onSetThemeMode(null) }, label = { Text("System") })
                            FilterChip(selected = prefs.darkThemeOverride == false, onClick = { onSetThemeMode(false) }, label = { Text("Light") })
                            FilterChip(selected = prefs.darkThemeOverride == true, onClick = { onSetThemeMode(true) }, label = { Text("Dark") })
                        }
                        Text("Voice Speaking Speed: ${"%.2f".format(prefs.ttsSpeechRate)}x", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = prefs.ttsSpeechRate,
                            onValueChange = onSetTtsRate,
                            valueRange = 0.6f..1.4f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-Detect Tanglish & Tamil", style = MaterialTheme.typography.titleMedium)
                                Text("Switch seamlessly when speaking Tamil-English", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.tanglishAutoDetect, onCheckedChange = onSetTanglishDetect)
                        }
                    }
                }

                // Pluggable AI Backend Configuration
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Pluggable AI Provider", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Active mode: ${if (prefs.aiBackendBaseUrl.startsWith("https://")) "Verified Server AI Proxy" else "Curriculum Demo Mode (Offline-Safe)"}. API keys are never stored in this Android app.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = backendUrlInput,
                            onValueChange = { backendUrlInput = it },
                            label = { Text("Optional Verified AI Proxy URL (https://...)") },
                            placeholder = { Text("Leave blank for Curriculum Demo Mode") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(onClick = { onSaveBackendUrl(backendUrlInput) }) {
                            Text("Apply Provider Config")
                        }
                    }
                }

                // Child Safety & Privacy Commitment
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Child Safety & Privacy Commitment", style = MaterialTheme.typography.titleLarge)
                        Text("• Zero targeted or behavioral advertising.", style = MaterialTheme.typography.bodyMedium)
                        Text("• Microphone & camera activate only with explicit runtime & parent consent.", style = MaterialTheme.typography.bodyMedium)
                        Text("• Student learning records are strictly scoped to the parent Google account.", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
