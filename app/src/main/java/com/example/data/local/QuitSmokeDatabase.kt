package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BookmarkedTip
import com.example.data.model.CigaretteBrand
import com.example.data.model.SmokeLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CigaretteBrand::class, SmokeLog::class, BookmarkedTip::class],
    version = 1,
    exportSchema = false
)
abstract class QuitSmokeDatabase : RoomDatabase() {
    abstract fun quitSmokeDao(): QuitSmokeDao

    companion object {
        @Volatile
        private var INSTANCE: QuitSmokeDatabase? = null

        fun getInstance(context: Context): QuitSmokeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): QuitSmokeDatabase {
            return Room.databaseBuilder(
                context,
                QuitSmokeDatabase::class.java,
                "quitsmoke.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.quitSmokeDao()?.let { dao ->
                                if (dao.getBrandCount() == 0) {
                                    dao.insertBrands(BrandSeeds.defaultBangladeshBrands)
                                }
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}
