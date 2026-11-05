package com.antibrainrot.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.antibrainrot.app.data.database.dao.BlockedAttemptDao
import com.antibrainrot.app.data.database.dao.FilterRuleDao
import com.antibrainrot.app.data.database.dao.FocusSessionDao
import com.antibrainrot.app.data.database.dao.PlatformConfigDao
import com.antibrainrot.app.data.database.dao.UsageSessionDao
import com.antibrainrot.app.data.database.entity.BlockedAttemptEntity
import com.antibrainrot.app.data.database.entity.FilterRuleEntity
import com.antibrainrot.app.data.database.entity.FocusSessionEntity
import com.antibrainrot.app.data.database.entity.PlatformConfigEntity
import com.antibrainrot.app.data.database.entity.UsageSessionEntity
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.filtering.scripts.DefaultRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        PlatformConfigEntity::class,
        FilterRuleEntity::class,
        FocusSessionEntity::class,
        UsageSessionEntity::class,
        BlockedAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AntiBrainrotDatabase : RoomDatabase() {

    abstract fun platformConfigDao(): PlatformConfigDao
    abstract fun filterRuleDao(): FilterRuleDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun usageSessionDao(): UsageSessionDao
    abstract fun blockedAttemptDao(): BlockedAttemptDao

    companion object {
        @Volatile
        private var INSTANCE: AntiBrainrotDatabase? = null

        private val seedMutex = Mutex()

        @Volatile
        private var isSeeded = false

        /**
         * Explicit migrations to safely preserve user settings, focus sessions, and statistics.
         * Destructive fallback is intentionally removed to guarantee zero user data loss.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE usage_sessions ADD COLUMN isBrowserSession INTEGER NOT NULL DEFAULT 1")
                database.execSQL("ALTER TABLE platform_configs ADD COLUMN lastBlockedTimestamp INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AntiBrainrotDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AntiBrainrotDatabase::class.java,
                    "anti_brainrot_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun prepopulateDatabase(db: AntiBrainrotDatabase) {
            if (isSeeded) return
            seedMutex.withLock {
                if (isSeeded) return

                // 1. Seed missing platform configs without overwriting existing user settings
                val initialConfigs = PlatformId.values().map { platformId ->
                    PlatformConfigEntity(
                        platformId = platformId.id,
                        enabled = true,
                        filteringEnabled = true,
                        dailyLimitMinutes = 45
                    )
                }
                db.platformConfigDao().insertIgnore(initialConfigs)

                // 2. Seed missing filter rules and safely migrate updated default rules
                val defaultRules = DefaultRules.createInitialRules()
                val existingRuleIds = db.filterRuleDao().getAllRuleIds().toSet()

                // Insert missing default rules with IGNORE
                val missingRules = defaultRules
                    .filter { it.ruleId !in existingRuleIds }
                    .map { FilterRuleEntity.fromDomain(it) }
                if (missingRules.isNotEmpty()) {
                    db.filterRuleDao().insertRulesIgnore(missingRules)
                }

                // For existing default rules, check if newer version exists
                for (rule in defaultRules) {
                    if (rule.ruleId in existingRuleIds) {
                        val existing = db.filterRuleDao().getRuleById(rule.ruleId)
                        if (existing != null && rule.version > existing.version) {
                            // Upgrade rule value and description, preserving user's enabled preference
                            db.filterRuleDao().updateRule(
                                existing.copy(
                                    ruleValue = rule.ruleValue,
                                    version = rule.version,
                                    description = rule.description
                                )
                            )
                        }
                    }
                }

                isSeeded = true
            }
        }

        // For unit tests
        fun resetSeededFlagForTesting() {
            isSeeded = false
        }
    }
}
