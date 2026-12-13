package com.lazycoder.expensemonitor

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lazycoder.expensemonitor.data.local.AppDatabase
import com.lazycoder.expensemonitor.data.local.MIGRATION_6_7
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun migrate6To7ArchivesOldCategoriesAndLeavesTransactionsAlone() {
        helper.createDatabase(DB, 6).apply {
            execSQL("INSERT INTO categories (id, name, icon, type, isSystemDefined) VALUES ('cat-food', 'Food', 'cart.fill', 'EXPENSE', 1)")
            execSQL("INSERT INTO categories (id, name, icon, type, isSystemDefined) VALUES ('cat-salary', 'Salary', 'banknote.fill', 'INCOME', 1)")
            execSQL("INSERT INTO categories (id, name, icon, type, isSystemDefined) VALUES ('cat-debt-collection', 'Debt Collection', 'banknote.fill', 'INCOME', 1)")
            execSQL(
                "INSERT INTO transactions (id, title, amount, category, type, date, categoryIcon, lastModified) " +
                    "VALUES ('t1', 'Lunch', 120.0, 'Food', 'EXPENSE', 1000, 'cart.fill', 2000)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(DB, 7, true, MIGRATION_6_7)

        db.query("SELECT id, isArchived FROM categories ORDER BY id").use { cursor ->
            val archived = buildMap { while (cursor.moveToNext()) put(cursor.getString(0), cursor.getInt(1)) }
            assertEquals(mapOf("cat-debt-collection" to 1, "cat-food" to 1, "cat-salary" to 0), archived)
        }
        db.query("SELECT category, amount, lastModified, categoryId FROM transactions").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Food", cursor.getString(0))
            assertEquals(120.0, cursor.getDouble(1), 0.0)
            assertEquals(2000L, cursor.getLong(2))
            assertTrue(cursor.isNull(3))
        }
    }

    private companion object {
        const val DB = "migration-test.db"
    }
}
