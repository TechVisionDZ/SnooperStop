package com.techvisiondz.snooperstop.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SecurityStatusCard(
    isProtectionActive: Boolean,
    onRequestActivateAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isProtectionActive) Color(0xFF1B3B2B) else Color(0xFF3B1B1B)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isProtectionActive) "Protection Active" else "Protection Inactive",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isProtectionActive) Color(0xFF4CAF50) else Color(0xFFEF5350)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isProtectionActive)
                    "Device Administrator is active. SnooperStop is monitoring lock-screen login attempts."
                else
                    "Device Administrator permission is required to detect failed lock-screen attempts.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            if (!isProtectionActive) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRequestActivateAdmin,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Activate Protection")
                }
            }
        }
    }
}
