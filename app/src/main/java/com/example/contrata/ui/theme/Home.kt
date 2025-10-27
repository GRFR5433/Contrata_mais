package com.example.contrata.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.contrata.data.AppDatabase
import com.example.contrata.data.UserSession

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, db: AppDatabase, userSession: UserSession) {
    val userId = userSession.getUserId() ?: return
    val selectedItem = remember { mutableStateOf("home") }

    val services = listOf(
        Service("Pedreiro", Icons.Default.Construction, Color(0xFF795548)),
        Service("Eletricista", Icons.Default.Bolt, Color(0xFFFFC107)),
        Service("Encanador", Icons.Default.WaterDrop, Color(0xFF03A9F4)),
        Service("Pintor", Icons.Default.Brush, Color(0xFF9C27B0)),
        Service("Jardineiro", Icons.Default.Eco, Color(0xFF4CAF50)),
        Service("Marceneiro", Icons.Default.Handyman, Color(0xFF8D6E63)),
        Service("Diarista", Icons.Default.CleaningServices, Color(0xFF2196F3)),
        Service("Gesseiro", Icons.Default.HomeRepairService, Color(0xFF607D8B)),
        Service("Montador de Móveis", Icons.Default.Build, Color(0xFF3F51B5)),
        Service("Chaveiro", Icons.Default.VpnKey, Color(0xFF009688))
    )

    Scaffold(
        topBar = { AnimatedTopBar(title = "Contrata+") },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White.copy(alpha = 0.95f),
                contentColor = Color(0xFF0D47A1)
            ) {
                val items = listOf(
                    Triple("home", "Início", Icons.Filled.Home),
                    Triple("profile", "Perfil", Icons.Filled.Person),
                    Triple("settings", "Configurações", Icons.Filled.Settings)
                )
                items.forEach { (key, label, icon) ->
                    NavigationBarItem(
                        selected = selectedItem.value == key,
                        onClick = { selectedItem.value = key; navController.navigate(key) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        },
        containerColor = Color(0xFFF4F7FB)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFE3F2FD))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    "Serviços disponíveis",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D47A1),
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(services) { service ->
                        AnimatedCard(service) {
                            navController.navigate("service_signup/${service.name}")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimatedTopBar(title: String) {
    var alpha by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) { alpha = 1f }
    val animatedAlpha by animateFloatAsState(targetValue = alpha, animationSpec = tween(1000))

    TopAppBar(
        title = {
            Text(
                title,
                color = Color.White.copy(alpha = animatedAlpha),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D47A1))
    )
}

@Composable
fun AnimatedCard(service: Service, onClick: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = tween(500, easing = FastOutSlowInEasing)
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500, easing = LinearEasing)
    )

    LinkedInStyleCard(service, onClick, scale, alpha)
}

@Composable
fun LinkedInStyleCard(
    service: Service,
    onClick: () -> Unit,
    scale: Float = 1f,
    alpha: Float = 1f
) {
    var pressed by remember { mutableStateOf(false) }
    val animatedScale by animateFloatAsState(if (pressed) scale * 0.97f else scale, tween(200))
    val elevation by animateFloatAsState(if (pressed) 24f else 12f, tween(200))

    val gradient = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        gradient.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }
    val brush = Brush.linearGradient(
        colors = listOf(
            service.color.copy(alpha = 0.3f + gradient.value * 0.3f),
            Color.White.copy(alpha = 0.8f)
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .scale(animatedScale)
            .alpha(alpha)
            .shadow(elevation.dp, RoundedCornerShape(28.dp))
            .clickable {
                pressed = true
                onClick()
            },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        LaunchedEffect(pressed) {
            if (pressed) {
                kotlinx.coroutines.delay(150)
                pressed = false
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = service.icon,
                    contentDescription = service.name,
                    modifier = Modifier.size(70.dp),
                    tint = service.color
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    service.name,
                    color = Color(0xFF0D47A1),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Declarada apenas uma vez
data class HomeService(
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)
