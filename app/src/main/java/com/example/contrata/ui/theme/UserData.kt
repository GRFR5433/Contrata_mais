package com.example.contrata.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserData(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val profession: String? = null,
    val email: String,
    val photoUri: String? = null,
    val gender: String?
)
