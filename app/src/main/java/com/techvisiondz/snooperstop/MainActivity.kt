package com.techvisiondz.snooperstop

import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techvisiondz.snooperstop.auth.google.GoogleAuthScreen
import com.techvisiondz.snooperstop.auth.google.GoogleAuthorizationViewModel
import com.techvisiondz.snooperstop.backup.BackupScreen
import com.techvisiondz.snooperstop.backup.BackupViewModel
import com.techvisiondz.snooperstop.data.local.IncidentEntity
import com.techvisiondz.snooperstop.evidence.EvidenceScreen
import com.techvisiondz.snooperstop.evidence.EvidenceViewModel
import com.techvisiondz.snooperstop.features.dashboard.DashboardViewModel
import com.techvisiondz.snooperstop.features.incidents.IncidentHistoryViewModel
import com.techvisiondz.snooperstop.help.HelpCenterScreen
import com.techvisiondz.snooperstop.location.LocationScreen
import com.techvisiondz.snooperstop.location.LocationViewModel
import com.techvisiondz.snooperstop.onboarding.OnboardingScreen
import com.techvisiondz.snooperstop.onboarding.OnboardingViewModel
import com.techvisiondz.snooperstop.reporting.GmailReportingScreen
import com.techvisiondz.snooperstop.reporting.IncidentReportViewModel
import com.techvisiondz.snooperstop.security.detection.SecurityMonitor
import com.techvisiondz.snooperstop.settings.SettingsHomeScreen
import com.techvisiondz.snooperstop.settings.SettingsViewModel
import com.techvisiondz.snooperstop.ui.theme.SnooperStopTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    private val adminActivationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
            val isDarkTheme = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            SnooperStopTheme(darkTheme = isDarkTheme) {
                val onboardingViewModel: OnboardingViewModel = viewModel()
                val isOnboardingCompleted by onboardingViewModel.isOnboardingCompleted.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isOnboardingCompleted) {
                        OnboardingScreen(
                            onComplete = { onboardingViewModel.completeOnboarding() },
                            onRequestActivateAdmin = { launchAdminActivation() }
                        )
                    } else {
                        MainScreen(
                            onRequestActivateAdmin = { launchAdminActivation() },
                            settingsViewModel = settingsViewModel
                        )
                    }
                }
            }
        }
    }

    private fun launchAdminActivation() {
        val securityMonitor = SecurityMonitor(this)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, securityMonitor.getAdminComponent())
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "SnooperStop requires Device Administrator permission to monitor failed lock-screen login attempts and protect your device.")
        }
        adminActivationLauncher.launch(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onRequestActivateAdmin: () -> Unit,
    settingsViewModel: SettingsViewModel
) {
    var selectedTab by remember { mutableStateOf(0) }
    val dashboardViewModel: DashboardViewModel = viewModel()
    val historyViewModel: IncidentHistoryViewModel = viewModel()
    val evidenceViewModel: EvidenceViewModel = viewModel()
    val locationViewModel: LocationViewModel = viewModel()
    val googleAuthViewModel: GoogleAuthorizationViewModel = viewModel()
    val reportViewModel: IncidentReportViewModel = viewModel()
    val backupViewModel: BackupViewModel = viewModel()

    val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val allIncidents by historyViewModel.incidents.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SnooperStop", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "History") },
                    label = { Text("Incidents") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Evidence") },
                    label = { Text("Evidence") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "Location") },
                    label = { Text("Location") },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Google") },
                    label = { Text("Google") },
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Email, contentDescription = "Gmail") },
                    label = { Text("Gmail") },
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Share, contentDescription = "Backup") },
                    label = { Text("Backup") },
                    selected = selectedTab == 6,
                    onClick = { selectedTab = 6 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = selectedTab == 7,
                    onClick = { selectedTab = 7 }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> DashboardScreen(state = dashboardState, onRequestActivateAdmin = onRequestActivateAdmin)
                1 -> IncidentHistoryScreen(
                    incidents = allIncidents,
                    onDeleteIncident = { historyViewModel.deleteIncident(it) },
                    onClearHistory = { historyViewModel.clearAllHistory() }
                )
                2 -> EvidenceScreen(viewModel = evidenceViewModel)
                3 -> LocationScreen(viewModel = locationViewModel)
                4 -> GoogleAuthScreen(viewModel = googleAuthViewModel)
                5 -> GmailReportingScreen(viewModel = reportViewModel)
                6 -> BackupScreen(viewModel = backupViewModel)
                7 -> SettingsHomeScreen(viewModel = settingsViewModel)
            }
        }
    }
}

@Composable
fun DashboardScreen(
    state: com.techvisiondz.snooperstop.features.dashboard.DashboardUiState,
    onRequestActivateAdmin: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (state.isDeviceAdminActive) Color(0xFF1B3B2B) else Color(0xFF3B1B1B)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (state.isDeviceAdminActive) "Protection Active" else "Protection Inactive",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDeviceAdminActive) Color(0xFF4CAF50) else Color(0xFFEF5350)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.isDeviceAdminActive)
                            "Device Administrator is active. SnooperStop is monitoring login attempts."
                        else
                            "Device Administrator permission is required to detect failed lock-screen attempts.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    if (!state.isDeviceAdminActive) {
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

        item {
            Text(
                text = "Security Statistics",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Failed Attempts",
                    value = state.failedAttempts.toString(),
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEF5350)
                )
                StatCard(
                    title = "Total Incidents",
                    value = state.totalIncidents.toString(),
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Recent Activity",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (state.recentIncidents.isEmpty()) {
            item {
                Text(
                    text = "No security incidents recorded yet.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(state.recentIncidents, key = { it.id }) { incident ->
                IncidentItem(incident = incident, onDelete = {})
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun IncidentHistoryScreen(
    incidents: List<IncidentEntity>,
    onDeleteIncident: (Long) -> Unit,
    onClearHistory: () -> Unit
) {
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
                text = "Incident History (${incidents.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (incidents.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Text("Clear All", color = Color(0xFFEF5350))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (incidents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "History is empty.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(incidents, key = { it.id }) { incident ->
                    IncidentItem(incident = incident, onDelete = { onDeleteIncident(incident.id) })
                }
            }
        }
    }
}

@Composable
fun IncidentItem(incident: IncidentEntity, onDelete: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val dateString = dateFormat.format(Date(incident.timestampUtc))
    val isFailed = incident.eventType == "FAILED"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isFailed) "Failed Login Attempt (#${incident.consecutiveFailures})" else "Successful Authentication",
                    fontWeight = FontWeight.Bold,
                    color = if (isFailed) Color(0xFFEF5350) else Color(0xFF4CAF50)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateString,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            if (incident.id != 0L) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
    }
}
