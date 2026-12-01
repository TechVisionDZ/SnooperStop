package com.techvisiondz.snooperstop.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrivacyDashboardScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("< Back to Settings")
        }

        Text(
            text = "Privacy Dashboard & Disclosures",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PrivacyDisclosureCard(
                    title = "Local-First Architecture",
                    description = "SnooperStop processes security events and evidence locally on your device. No data is sent to external servers unless explicitly initiated by you.",
                    accentColor = Color(0xFF4CAF50)
                )
            }
            item {
                PrivacyDisclosureCard(
                    title = "Hardware Keystore Encryption",
                    description = "All evidence files are encrypted using AES-256-GCM hardware-backed Android Keystore keys before being saved to app-private storage.",
                    accentColor = Color(0xFF0066FF)
                )
            }
            item {
                PrivacyDisclosureCard(
                    title = "User-Controlled Location",
                    description = "Location snapshots are captured only when explicitly triggered by you. Continuous or background location tracking is never used.",
                    accentColor = Color(0xFFFFB300)
                )
            }
            item {
                PrivacyDisclosureCard(
                    title = "Optional Google Integrations",
                    description = "Gmail reporting and Google Drive sync use OAuth 2.0 incremental authorization with minimum required scopes (gmail.send, drive.file).",
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PrivacyDisclosureCard(title: String, description: String, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = accentColor)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
        }
    }
}
