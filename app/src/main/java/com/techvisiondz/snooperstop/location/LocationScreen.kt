package com.techvisiondz.snooperstop.location

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LocationScreen(viewModel: LocationViewModel) {
    val context = LocalContext.current
    val locations by viewModel.locations.collectAsStateWithLifecycle()
    var showConsentDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var revealedIds by remember { mutableStateOf(setOf<Long>()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.captureAndSaveLocation(0L, true) { success ->
                statusMessage = if (success) "Location snapshot captured & encrypted successfully." else "Failed to obtain current location."
            }
        } else {
            statusMessage = "Location permission denied. Feature is optional."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Location Context (${locations.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(
                onClick = { showConsentDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = "Capture")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Capture Location")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (statusMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusMessage!!,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (locations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No location snapshots recorded. Location collection is strictly optional and consent-based.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(locations, key = { it.id }) { snapshot ->
                    val isRevealed = revealedIds.contains(snapshot.id)
                    val coords = if (isRevealed) viewModel.decrypt(snapshot) else null

                    LocationItem(
                        snapshot = snapshot,
                        coords = coords,
                        isRevealed = isRevealed,
                        onToggleReveal = {
                            revealedIds = if (isRevealed) revealedIds - snapshot.id else revealedIds + snapshot.id
                        },
                        onOpenMap = {
                            val decrypted = viewModel.decrypt(snapshot)
                            if (decrypted != null) {
                                val uri = Uri.parse("geo:${decrypted.first},${decrypted.second}?q=${decrypted.first},${decrypted.second}")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                context.startActivity(intent)
                            }
                        },
                        onDelete = { viewModel.deleteLocation(snapshot.id) }
                    )
                }
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Location Context Consent") },
            text = {
                Text("SnooperStop allows optional, user-authorized location capture to document incident context. Coordinates are encrypted at rest using Android Keystore (AES-256-GCM).\n\nDo you want to capture your current location?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConsentDialog = false
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                ) {
                    Text("Grant Consent & Capture")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun LocationItem(
    snapshot: LocationSnapshotEntity,
    coords: Pair<Double, Double>?,
    isRevealed: Boolean,
    onToggleReveal: () -> Unit,
    onOpenMap: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val dateStr = dateFormat.format(Date(snapshot.capturedAtUtc))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Precision: ${snapshot.precision} (${snapshot.accuracyMeters.toInt()}m accuracy)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Captured: $dateStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(text = "Provider: ${snapshot.provider}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(8.dp))

            if (isRevealed && coords != null) {
                Text(text = "Lat: ${coords.first}", fontSize = 13.sp, color = Color(0xFF4CAF50))
                Text(text = "Lon: ${coords.second}", fontSize = 13.sp, color = Color(0xFF4CAF50))
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenMap, modifier = Modifier.height(32.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Open Map", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onToggleReveal, modifier = Modifier.height(32.dp)) {
                        Text("Hide Coordinates", fontSize = 12.sp)
                    }
                }
            } else {
                OutlinedButton(onClick = onToggleReveal, modifier = Modifier.height(32.dp)) {
                    Text("Reveal Encrypted Coordinates", fontSize = 12.sp)
                }
            }
        }
    }
}
