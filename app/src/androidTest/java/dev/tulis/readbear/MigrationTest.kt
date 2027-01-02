package dev.tulis.readbear

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.tulis.readbear.db.AppDatabase
import dev.tulis.readbear.db.MIGRATION_1_2
import dev.tulis.readbear.db.MIGRATION_2_3
import dev.tulis.readbear.db.MIGRATION_3_4
import dev.tulis.readbear.db.MIGRATION_4_5
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @Test
    fun migrateOldDatabase() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val databaseName = "migration-test.db"
        val databaseFile = context.getDatabasePath(databaseName)

        // Remove previous test database
        databaseFile.parentFile?.mkdirs()
        databaseFile.delete()

        // Copy old database
        context.assets.open("old-database.db").use { input ->
            databaseFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        // Open database and execute migrations
        val database = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            databaseName
        )
            .addMigrations(*arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5))
            .allowMainThreadQueries()
            .build()

        try {
            // Trigger database opening and migrations
            database.openHelper.writableDatabase

            // Database is now migrated
            println("Migration successful!")

            // Example: inspect migrated data
            database.openHelper.writableDatabase.query(
                "SELECT * FROM Book"
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    println(
                        "Book ID: ${cursor.getLong(0)}"
                    )
                }
            }

        } finally {
            database.close()
        }
    }
}