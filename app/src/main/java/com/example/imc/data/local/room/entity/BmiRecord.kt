package com.example.imc.data.local.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_records")
data class BmiRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val weightKg: Float,
    val heightM: Float,
    val bmi: Float,
    val category: String,
    val timestamp: Long,
    val latitude: Double? = null,
    val longitude: Double? = null
)
