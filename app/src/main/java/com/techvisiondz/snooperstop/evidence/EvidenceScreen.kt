package com.techvisiondz.snooperstop.evidence

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.snooperstop.data.local.EvidenceEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EvidenceScreen(viewModel: EvidenceViewModel) {
    val evidenceList by viewModel.evidenceList.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showConsentDialog by remember { mutableStateOf(false) }
    var verificationResult by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val stream = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
            viewModel.saveSampleEvidence(stream.toByteArray(), "Authorized Capture Session")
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
                text = "Evidence Vault (${evidenceList.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(
                onClick = { showConsentDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Capture")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Capture Evidence")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (verificationResult != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B3B2B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = verificationResult!!, color = Color(0xFF4CAF50), fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (evidenceList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No evidence captured. All evidence is AES-256-GCM encrypted locally.",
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
                items(evidenceList, key = { it.id }) { evidence ->
                    EvidenceItem(
                        evidence = evidence,
                        onVerify = {
                            scope.launch {
                                val isValid = viewModel.verifyIntegrity(evidence.id)
                                verificationResult = if (isValid) "Evidence #${evidence.id} SHA-256 integrity verified successfully." else "Integrity check failed for #${evidence.id}!"
                            }
                        },
                        onDelete = { viewModel.deleteEvidence(evidence.id) }
                    )
                }
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Consent & Privacy Notice") },
            text = {
                Text("SnooperStop strictly requires your explicit consent before any evidence capture session. No background surveillance or secret recording is performed.\n\nCaptured media will be encrypted locally using Android Keystore (AES-256-GCM). Do you wish to proceed?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConsentDialog = false
                        takePictureLauncher.launch(null)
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
fun EvidenceItem(evidence: EvidenceEntity, onVerify: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val dateStr = dateFormat.format(Date(evidence.createdAtUtc))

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
                    text = "${evidence.evidenceType} (${evidence.fileSizeBytes / 1024} KB)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Captured: $dateStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(text = "SHA-256: ${evidence.sha256Hash.take(16)}...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onVerify, modifier = Modifier.height(32.dp)) {
                    Text("Verify Integrity", fontSize = 12.sp)
                }
            }
        }
    }
}
