package com.database.test
import android.content.Context
import androidx.room.Room
import com.database.database.AppDatabase

object DatabaseTestUtil {
    
    fun createTestDatabase(context: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }
}
