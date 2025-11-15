package com.example.remindrx.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.remindrx.data.dao.BPReadingDao
import com.example.remindrx.data.dao.DoseLogDao
import com.example.remindrx.data.dao.MedicineDao
import com.example.remindrx.data.dao.MedicineReferenceDao
import com.example.remindrx.data.dao.ScheduleDao
import com.example.remindrx.data.dao.UserDao
import com.example.remindrx.data.model.BPReading
import com.example.remindrx.data.model.DoseLog
import com.example.remindrx.data.model.Medicine
import com.example.remindrx.data.model.MedicineReference
import com.example.remindrx.data.model.Schedule
import com.example.remindrx.data.model.User

@Database(
    entities = [
        User::class,
        Medicine::class,
        Schedule::class,
        DoseLog::class,
        BPReading::class,
        MedicineReference::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun medicineDao(): MedicineDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun doseLogDao(): DoseLogDao
    abstract fun bpReadingDao(): BPReadingDao
    abstract fun medicineReferenceDao(): MedicineReferenceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "remindrx_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

