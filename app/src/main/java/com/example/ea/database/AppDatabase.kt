package com.example.ea.database

import android.content.Context
import androidx.room.*
import com.example.ea.database.dao.*
import com.example.ea.model.*
import java.util.Date

@Database(
    entities = [
        User::class,
        RecordEntity::class,
        DataPointEntity::class,
        Pet::class,
        ConsultComment::class // 如果你启用了评论模块
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class) // 如果你有 Date、List 类型字段
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun recordDao(): RecordDao
    abstract fun dataPointDao(): DataPointDao
    abstract fun petDao(): PetDao
    abstract fun consultCommentDao(): ConsultCommentDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ea_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time
}
