package com.example.contrata

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import com.example.contrata.data.AppDatabase
import com.example.contrata.data.UserSession
import com.example.contrata.navigation.NavGraph
import com.example.contrata.ui.theme.ContrataTheme

class MainActivity : ComponentActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa o banco Room
        db = AppDatabase.getDatabase(applicationContext)

        // Inicializa o UserSession
        val userSession = UserSession(applicationContext)

        setContent {
            ContrataTheme {
                Surface {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        db = db,
                        userSession = userSession
                    )
                }
            }
        }
    }
}
