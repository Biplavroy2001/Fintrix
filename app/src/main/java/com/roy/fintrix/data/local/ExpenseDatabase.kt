package com.roy.fintrix.data.local

/**
 * created by ROY on 09/08/25
 */
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.roy.fintrix.data.model.ExpenseEntity
import androidx.room.TypeConverters

// Room database configuration for expense tracking
@Database(
    entities = [ExpenseEntity::class],  // Defines the entities included in the database
    version = 1,
    exportSchema = false // Disables schema export (for production)
)
@TypeConverters(Converters::class) // Enables custom type converters
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        // Volatile ensures INSTANCE is always up-to-date across threads
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null

        fun getDatabase(context: Context): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "expense_database" // Database file name
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}