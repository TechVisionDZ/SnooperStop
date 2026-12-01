package com.techvisiondz.snooperstop.permissions

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.techvisiondz.snooperstop.security.detection.SecurityMonitor

data class PermissionStateItem(
    val name: String,
    val description: String,
    val isGranted: Boolean
)

class PermissionStatusRepository(private val context: Context) {

    fun getPermissionStates(): List<PermissionStateItem> {
        val securityMonitor = SecurityMonitor(context)
        val isAdminActive = securityMonitor.isDeviceAdminActive()

        val isLocationGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return listOf(
            PermissionStateItem(
                name = "Device Administrator",
                description = "Monitors failed lock-screen PIN/Password login attempts.",
                isGranted = isAdminActive
            ),
            PermissionStateItem(
                name = "Location Permission",
                description = "Allows explicit location capture when triggered by the user.",
                isGranted = isLocationGranted
            )
        )
    }
}
