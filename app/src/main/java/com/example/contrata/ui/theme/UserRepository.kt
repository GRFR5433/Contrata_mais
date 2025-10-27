package com.example.contrata.data

import kotlinx.coroutines.flow.Flow

class UserRepository(private val dao: UserDao) {

    // Inserir usuário
    suspend fun insertUser(user: UserData): Long = dao.insertUser(user)

    // Atualizar usuário
    suspend fun updateUser(user: UserData) = dao.updateUser(user)

    // Buscar usuário por ID como Flow
    fun getUserByIdFlow(id: Int): Flow<UserData> = dao.getUserByIdFlow(id)

    // Buscar usuário por email (login)
    suspend fun getUserByEmail(email: String): UserData? = dao.getUserByEmail(email)
}
