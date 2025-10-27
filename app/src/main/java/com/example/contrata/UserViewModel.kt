package com.example.contrata.data

import androidx.lifecycle.*
import kotlinx.coroutines.launch
import androidx.lifecycle.asLiveData


class UserViewModel(private val repository: UserRepository) : ViewModel() {

    private val _loggedUser = MutableLiveData<UserData?>()
    val loggedUser: LiveData<UserData?> = _loggedUser

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Login apenas pelo email
    fun login(email: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email.trim())
            if (user != null) {
                _loggedUser.postValue(user)
                _errorMessage.postValue(null)
            } else {
                _errorMessage.postValue("Usuário não encontrado")
            }
        }
    }

    // Observar usuário por ID como LiveData
    fun getUserByIdFlow(id: Int): LiveData<UserData> {
        return repository.getUserByIdFlow(id).asLiveData()
    }
}
