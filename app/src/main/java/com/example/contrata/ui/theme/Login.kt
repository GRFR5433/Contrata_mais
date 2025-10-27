package com.example.contrata.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.contrata.data.AppDatabase
import com.example.contrata.data.UserSession
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    navController: NavController,
    db: AppDatabase,
    userSession: UserSession
) {
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        errorMessage?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                scope.launch {
                    if (email.isBlank()) {
                        errorMessage = "Preencha o email"
                        return@launch
                    }

                    try {
                        val user = db.userDao().getUserByEmail(email)
                        if (user != null) {
                            // salva o id no UserSession
                            userSession.saveUserId(user.id)
                            navController.navigate("profile") {
                                popUpTo("login") { inclusive = true }
                            }
                        } else {
                            errorMessage = "Usuário não encontrado"
                        }
                    } catch (e: Exception) {
                        errorMessage = "Erro ao logar: ${e.message}"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Entrar", fontSize = 16.sp)
        }

        Spacer(Modifier.height(10.dp))

        TextButton(
            onClick = { navController.navigate("register") }
        ) {
            Text("Não tem conta? Cadastre-se")
        }
    }
}
