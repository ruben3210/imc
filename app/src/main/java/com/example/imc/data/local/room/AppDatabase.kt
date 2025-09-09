package com.example.imc.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.imc.data.local.room.dao.BmiRecordDao
import com.example.imc.data.local.room.dao.UserDao
import com.example.imc.data.local.room.entity.BmiRecord
import com.example.imc.data.local.room.entity.User

@Database(entities = [User::class, BmiRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun bmiRecordDao(): BmiRecordDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "imc_db"
                ).build().also { INSTANCE = it }
            }
    }
}
