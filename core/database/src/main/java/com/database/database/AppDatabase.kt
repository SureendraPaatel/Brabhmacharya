package com.database.database
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.database.converter.Converters

import com.database.dao.*
import com.database.entity.*
import com.database.dao.GoalDao
import com.database.dao.JournalDao
import com.database.dao.MilestoneDao
import com.database.dao.StreakDao
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        StreakEntity::class,
        JournalEntity::class,
        GoalEntity::class,
        MilestoneEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun streakDao(): StreakDao
    abstract fun journalDao(): JournalDao
    abstract fun goalDao(): GoalDao
    abstract fun milestoneDao(): MilestoneDao
    
    companion object {
        private const val DATABASE_NAME = "brahmacharya_database"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }
        
        private fun buildDatabase(context: Context): AppDatabase {
            // Get encryption passphrase (stored securely)
            val passphrase = getPassphrase(context)
            val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase.toCharArray()))
            
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .openHelperFactory(factory) // Enable encryption
                .fallbackToDestructiveMigration()
                .build()
        }
        
        private fun getPassphrase(context: Context): String {
            // In production, get this from encrypted SharedPreferences
            // or generate based on device-specific data
            val prefs = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
            return prefs.getString("db_passphrase", null) ?: run {
                val newPassphrase = generateSecurePassphrase()
                prefs.edit().putString("db_passphrase", newPassphrase).apply()
                newPassphrase
            }
        }
        
        private fun generateSecurePassphrase(): String {
            val charset = ('a'..'z') + ('A'..'Z') + ('0'..'9')
            return (1..32)
                .map { charset.random() }
                .joinToString("")
        }
    }
}
