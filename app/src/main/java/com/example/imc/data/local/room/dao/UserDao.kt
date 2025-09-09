package com.example.imc.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.imc.data.local.room.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: User)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun get(username: String): User?

    @Query("SELECT * FROM users")
    fun getAllFlow(): Flow<List<User>>
}
