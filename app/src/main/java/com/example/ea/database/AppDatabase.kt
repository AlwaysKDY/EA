package com.example.ea.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ea.database.dao.ConsultCommentDao
import com.example.ea.database.dao.DataPointDao
import com.example.ea.database.dao.DoctorDao
import com.example.ea.database.dao.PetDao
import com.example.ea.database.dao.PetPhotoDao
import com.example.ea.database.dao.RecordDao
import com.example.ea.database.dao.UserDao
import com.example.ea.model.ConsultComment
import com.example.ea.model.DataPointEntity
import com.example.ea.model.Doctor
import com.example.ea.model.Pet
import com.example.ea.model.PetPhoto
import com.example.ea.model.RecordEntity
import com.example.ea.model.User

@Database(
    entities = [
        User::class,
        RecordEntity::class,
        DataPointEntity::class,
        Pet::class,
        ConsultComment::class,
        PetPhoto::class,
        Doctor::class
    ],
    version = 5,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun recordDao(): RecordDao
    abstract fun dataPointDao(): DataPointDao
    abstract fun petDao(): PetDao
    abstract fun consultCommentDao(): ConsultCommentDao
    abstract fun petPhotoDao(): PetPhotoDao
    abstract fun doctorDao(): DoctorDao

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

