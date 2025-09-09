package com.example.imc.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.imc.data.local.room.entity.BmiRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface BmiRecordDao {

    @Insert
    suspend fun insert(record: BmiRecord): Long

    @Query("SELECT * FROM bmi_records WHERE username = :username ORDER BY timestamp DESC")
    fun getByUser(username: String): Flow<List<BmiRecord>>

    @Query("DELETE FROM bmi_records WHERE id = :id")
    suspend fun deleteById(id: Long)


}
