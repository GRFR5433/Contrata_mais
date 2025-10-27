package com.example.contrata.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserData): Long

    @Update
    suspend fun updateUser(user: UserData)

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserByIdFlow(id: Int): Flow<UserData>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserData?

    // Método novo para atualizar apenas a foto
    @Query("UPDATE users SET photoUri = :photoUri WHERE id = :userId")
    suspend fun updateUserPhoto(userId: Int, photoUri: String?)
}
