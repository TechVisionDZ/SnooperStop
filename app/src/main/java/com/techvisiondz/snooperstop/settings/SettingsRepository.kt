package com.techvisiondz.snooperstop.settings

import android.content.Context
import android.content.SharedPreferences
import com.techvisiondz.snooperstop.data.local.AppDatabase
import kotlinx.coroutines.flow.first

data class StorageStats(
    val incidentCount: Int,
    val evidenceCount: Int,
    val evidenceTotalSizeBytes: Long,
    val reportHistoryCount: Int,
    val backupHistoryCount: Int
)

class SettingsRepository(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("snooperstop_prefs", Context.MODE_PRIVATE)
    private val database = AppDatabase.getDatabase(context)

    companion object {
        private const val KEY_THEME_MODE = "theme_mode" // "SYSTEM", "LIGHT", "DARK"
    }

    fun getThemeMode(): String {
        return prefs.getString(KEY_THEME_MODE, "SYSTEM") ?: "SYSTEM"
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
    }

    suspend fun getStorageStats(): StorageStats {
        val incidents = database.incidentDao().observeAllIncidents().first().size
        val evidenceList = database.evidenceDao().observeAllEvidence().first()
        val reports = database.reportDao().observeAllReports().first().size
        val backups = database.backupDao().observeAllBackups().first().size

        val totalSizeBytes = evidenceList.sumOf { it.fileSizeBytes }

        return StorageStats(
            incidentCount = incidents,
            evidenceCount = evidenceList.size,
            evidenceTotalSizeBytes = totalSizeBytes,
            reportHistoryCount = reports,
            backupHistoryCount = backups
        )
    }
}
