package com.example.contrata.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.contrata.data.UserSession
import com.example.contrata.screens.AnimatedTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    userSession: UserSession,
    isDarkThemeGlobal: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val scrollState = rememberScrollState()

    val backgroundColor by animateColorAsState(
        targetValue = if (isDarkThemeGlobal) Color(0xFF121212) else Color(0xFFF4F7FB),
        animationSpec = tween(500)
    )
    val cardColor by animateColorAsState(
        targetValue = if (isDarkThemeGlobal) Color(0xFF1E1E1E) else Color.White,
        animationSpec = tween(500)
    )
    val titleColor by animateColorAsState(
        targetValue = if (isDarkThemeGlobal) Color.White else Color(0xFF0D47A1),
        animationSpec = tween(500)
    )
    val textColor by animateColorAsState(
        targetValue = if (isDarkThemeGlobal) Color.White else Color.Black,
        animationSpec = tween(500)
    )

    Scaffold(
        topBar = { AnimatedTopBar(title = "Configurações") },
        bottomBar = {
            BottomNavigationBar(
                selectedItem = "settings",
                navController = navController,
                isDarkThemeGlobal = isDarkThemeGlobal
            )
        },
        containerColor = backgroundColor
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
                .padding(bottom = paddingValues.calculateBottomPadding()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            SectionTitle("Geral", titleColor)

            ModernSettingsItem(
                icon = Icons.Default.Notifications,
                text = "Notificações",
                iconTint = Color(0xFF0D47A1),
                textColor = textColor,
                backgroundColor = cardColor
            ) {}

            ThemeSwitcher(
                isDarkThemeGlobal,
                onThemeChange,
                cardColor,
                textColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            ModernSettingsItem(
                icon = Icons.Default.ExitToApp,
                text = "Sair da Conta",
                iconTint = Color.Red,
                textColor = Color.Red,
                backgroundColor = cardColor
            ) {
                userSession.clearUserId()
                navController.navigate("login") {
                    popUpTo("settings") { inclusive = true }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String, color: Color) {
    Text(
        text = title,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
fun ModernSettingsItem(
    icon: ImageVector,
    text: String,
    iconTint: Color = Color(0xFF0D47A1),
    textColor: Color = Color.Black,
    backgroundColor: Color = Color.White,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.97f else 1f, tween(150))
    val elevation by androidx.compose.animation.core.animateFloatAsState(if (pressed) 16f else 8f, tween(150))

    Card(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .height(70.dp)
            .padding(vertical = 8.dp)
            .scale(scale)
            .shadow(elevation.dp, RoundedCornerShape(20.dp))
            .clickable {
                pressed = true
                onClick()
                pressed = false
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(icon, contentDescription = text, tint = iconTint, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(20.dp))
            Text(
                text = text,
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ThemeSwitcher(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    cardBackgroundColor: Color,
    textColor: Color
) {
    ModernSettingsItem(
        icon = Icons.Default.Palette,
        text = "Tema: ${if (isDarkTheme) "Escuro" else "Claro"}",
        iconTint = Color(0xFF0D47A1),
        textColor = textColor,
        backgroundColor = cardBackgroundColor
    ) {
        onThemeChange(!isDarkTheme)
    }
}

@Composable
fun BottomNavigationBar(
    selectedItem: String,
    navController: NavController,
    isDarkThemeGlobal: Boolean
) {
    val backgroundColor = if (isDarkThemeGlobal) Color(0xFF1E1E1E) else Color.White
    val contentColor = if (isDarkThemeGlobal) Color.White else Color(0xFF0D47A1)

    NavigationBar(
        containerColor = backgroundColor,
        contentColor = contentColor
    ) {
        val items = listOf(
            Triple("home", "Início", Icons.Filled.Home),
            Triple("profile", "Perfil", Icons.Filled.Person),
            Triple("settings", "Configurações", Icons.Filled.Settings)
        )
        items.forEach { (key, label, icon) ->
            NavigationBarItem(
                selected = selectedItem == key,
                onClick = { navController.navigate(key) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
