package com.techvisiondz.snooperstop.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.techvisiondz.snooperstop.backup.BackupHistoryEntity
import com.techvisiondz.snooperstop.location.LocationSnapshotEntity
import com.techvisiondz.snooperstop.reporting.IncidentReportHistoryEntity

@Database(entities = [IncidentEntity::class, EvidenceEntity::class, LocationSnapshotEntity::class, IncidentReportHistoryEntity::class, BackupHistoryEntity::class], version = 5, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
    abstract fun evidenceDao(): EvidenceDao
    abstract fun locationDao(): com.techvisiondz.snooperstop.location.LocationSnapshotDao
    abstract fun reportDao(): com.techvisiondz.snooperstop.reporting.IncidentReportHistoryDao
    abstract fun backupDao(): com.techvisiondz.snooperstop.backup.BackupHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `evidence` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `incidentId` INTEGER NOT NULL,
                        `evidenceType` TEXT NOT NULL,
                        `fileName` TEXT NOT NULL,
                        `mimeType` TEXT NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `createdAtUtc` INTEGER NOT NULL,
                        `sha256Hash` TEXT NOT NULL,
                        `encryptionVersion` TEXT NOT NULL,
                        `consentGranted` INTEGER NOT NULL,
                        `description` TEXT,
                        `storageStatus` TEXT NOT NULL
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_evidence_incidentId` ON `evidence` (`incidentId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_evidence_createdAtUtc` ON `evidence` (`createdAtUtc`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `location_snapshots` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `incidentId` INTEGER NOT NULL,
                        `capturedAtUtc` INTEGER NOT NULL,
                        `encryptedLatitude` TEXT NOT NULL,
                        `latitudeIv` TEXT NOT NULL,
                        `encryptedLongitude` TEXT NOT NULL,
                        `longitudeIv` TEXT NOT NULL,
                        `accuracyMeters` REAL NOT NULL,
                        `provider` TEXT NOT NULL,
                        `precision` TEXT NOT NULL,
                        `consentGranted` INTEGER NOT NULL
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_location_snapshots_incidentId` ON `location_snapshots` (`incidentId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_location_snapshots_capturedAtUtc` ON `location_snapshots` (`capturedAtUtc`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `report_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `incidentId` INTEGER NOT NULL,
                        `recipient` TEXT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `createdAtUtc` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `gmailMessageId` TEXT,
                        `errorDetails` TEXT,
                        `hasLocation` INTEGER NOT NULL,
                        `attachmentCount` INTEGER NOT NULL
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_report_history_incidentId` ON `report_history` (`incidentId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_report_history_createdAtUtc` ON `report_history` (`createdAtUtc`)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `backup_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `backupId` TEXT NOT NULL,
                        `remoteFileId` TEXT,
                        `fileName` TEXT NOT NULL,
                        `fileSize` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAtUtc` INTEGER NOT NULL,
                        `errorDetails` TEXT
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_backup_history_backupId` ON `backup_history` (`backupId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_backup_history_createdAtUtc` ON `backup_history` (`createdAtUtc`)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "snooperstop_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
