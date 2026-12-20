package `in`.wizhy.calculator.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [HistoryEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class WizhyDatabase : RoomDatabase() {
  abstract fun historyDao(): HistoryDao

  companion object {
    @Volatile private var INSTANCE: WizhyDatabase? = null

    fun getInstance(context: Context): WizhyDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                WizhyDatabase::class.java,
                "wizhy_calculator.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
