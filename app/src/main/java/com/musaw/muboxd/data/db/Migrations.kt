package com.musaw.muboxd.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 -> v2 adds the offline notes queue.
 *
 * Hand-written on purpose: the database is built with destructive fallback, so without this
 * an upgrade would silently drop the whole library and every rating.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `notes` (
                `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                `title` TEXT NOT NULL,
                `rating` INTEGER,
                `created_at` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }
}
