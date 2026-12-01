package com.techvisiondz.snooperstop.help

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class HelpArticle(
    val title: String,
    val content: String
)

val helpArticles = listOf(
    HelpArticle("Getting Started", "SnooperStop monitors lock-screen security events. To start, activate Device Administrator in the Dashboard."),
    HelpArticle("Security Monitoring", "When Device Admin is active, Android notifies SnooperStop whenever an incorrect lock-screen PIN or password is entered."),
    HelpArticle("Device Admin Permission", "Device Administrator privileges allow SnooperStop to receive failed authentication callbacks safely without accessing your PIN."),
    HelpArticle("Evidence Vault", "All captured evidence is encrypted locally using Android Keystore AES-256-GCM keys before saving to private storage."),
    HelpArticle("Location Privacy", "Location snapshots are captured only when you explicitly trigger them. No continuous or background location tracking is used."),
    HelpArticle("Google Account Integration", "Connecting your Google Account is optional and uses OAuth 2.0 incremental authorization with narrow scopes."),
    HelpArticle("Gmail Incident Reporting", "Send formatted security reports using official Gmail REST API (gmail.send scope) after explicit user confirmation."),
    HelpArticle("Google Drive Backup", "Back up encrypted evidence files and manifests to your Google Drive appDataFolder (drive.file scope)."),
    HelpArticle("Privacy & Data Protection", "SnooperStop operates locally. No third-party servers, Firebase analytics, or cloud backends are used."),
    HelpArticle("Troubleshooting", "If protection shows inactive, verify Device Administrator permission is granted in Android system settings.")
)

@Composable
fun HelpCenterScreen() {
    var selectedArticle by remember { mutableStateOf<HelpArticle?>(null) }

    if (selectedArticle != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = { selectedArticle = null }) {
                Text("< Back to Help Topics")
            }

            Text(
                text = selectedArticle!!.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedArticle!!.content,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Help Center & Documentation",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(helpArticles) { article ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedArticle = article },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = article.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }
}
