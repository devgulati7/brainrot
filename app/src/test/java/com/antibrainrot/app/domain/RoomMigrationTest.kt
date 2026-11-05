package com.antibrainrot.app.domain

import androidx.sqlite.db.SupportSQLiteDatabase
import com.antibrainrot.app.data.database.AntiBrainrotDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class RoomMigrationTest {

    @Test
    fun testMigration1To2AltersTablesWithDefaults() {
        val executedStatements = mutableListOf<String>()

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedStatements.add(args[0].toString())
            }
            null
        } as SupportSQLiteDatabase

        assertEquals(1, AntiBrainrotDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, AntiBrainrotDatabase.MIGRATION_1_2.endVersion)

        // Execute migration
        AntiBrainrotDatabase.MIGRATION_1_2.migrate(fakeDb)

        assertEquals(2, executedStatements.size)

        val usageSessionAlter = executedStatements.firstOrNull { it.contains("usage_sessions") }
        assertTrue(
            "usage_sessions table must add isBrowserSession column with default value 1",
            usageSessionAlter != null &&
                usageSessionAlter.contains("ADD COLUMN isBrowserSession INTEGER NOT NULL DEFAULT 1")
        )

        val platformConfigAlter = executedStatements.firstOrNull { it.contains("platform_configs") }
        assertTrue(
            "platform_configs table must add lastBlockedTimestamp column with default value 0",
            platformConfigAlter != null &&
                platformConfigAlter.contains("ADD COLUMN lastBlockedTimestamp INTEGER NOT NULL DEFAULT 0")
        )
    }
}
