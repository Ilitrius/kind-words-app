package app.rpkindwords.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prüft Migration 1 -> 2 und 2 -> 3: Bestandsdaten bleiben, kiko_state entsteht passend zum Schema 2. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun migrate1To2_keepsMessages_andCreatesKikoTable() {
        helper.createDatabase(dbName, 1).apply {
            execSQL(
                "INSERT INTO messages (id, language, category, text, source, favorite, hidden, updatedAt) " +
                    "VALUES ('m1', 'de', 'love', 'Du bist toll', 'USER', 1, 0, 42)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 2, true, AppDatabase.MIGRATION_1_2)

        db.query("SELECT text, favorite, updatedAt FROM messages WHERE id = 'm1'").use {
            assertEquals(1, it.count)
            it.moveToFirst()
            assertEquals("Du bist toll", it.getString(0))
            assertEquals(1, it.getInt(1))
            assertEquals(42L, it.getLong(2))
        }
        db.query("SELECT COUNT(*) FROM kiko_state").use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
        db.execSQL("INSERT INTO kiko_state VALUES (1, 0, 0, 0, 0, 0, 0, 0)")
        db.close()
    }

    @Test
    fun migrate2To3_keepsKikoState_andAddsStreakColumns() {
        helper.createDatabase(dbName, 2).apply {
            execSQL("INSERT INTO kiko_state VALUES (1, 2, 55, 7, 9, 1, 2, 0)")
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 3, true, AppDatabase.MIGRATION_2_3)

        db.query("SELECT xp, level, streakDays, lastStreakDay, graceUsed FROM kiko_state WHERE id = 1").use {
            assertEquals(1, it.count)
            it.moveToFirst()
            assertEquals(55, it.getInt(0))
            assertEquals(2, it.getInt(1))
            assertEquals(0, it.getInt(2))
            assertEquals(0L, it.getLong(3))
            assertEquals(0, it.getInt(4))
        }
        db.close()
    }
}
