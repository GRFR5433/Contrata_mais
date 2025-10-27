package com.example.contrata.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.contrata.R
import com.example.contrata.data.AppDatabase
import com.example.contrata.data.UserData
import com.example.contrata.data.UserSession
import kotlinx.coroutines.launch
import java.io.File
import java.io.InputStream
import java.io.OutputStream

// Função renomeada para evitar conflito
suspend fun saveUserProfilePhoto(context: Context, uri: Uri, userId: Int): String? {
    return try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val directory = File(context.filesDir, "user_photos")
        if (!directory.exists()) directory.mkdir()
        val file = File(directory, "user_$userId.jpg")
        val outputStream: OutputStream = file.outputStream()
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    db: AppDatabase,
    userSession: UserSession,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val userId = userSession.getUserId() ?: run {
        LaunchedEffect(Unit) {
            navController.navigate("login") {
                popUpTo("profile") { inclusive = true }
            }
        }
        return
    }

    val userFlow = db.userDao().getUserByIdFlow(userId)
    val user by userFlow.collectAsState(initial = null)

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }
    var zoomedAvatar by remember { mutableStateOf(false) }
    var avatarScale by remember { mutableStateOf(0.8f) }
    var avatarAlpha by remember { mutableStateOf(0f) }
    var infoAlpha by remember { mutableStateOf(0f) }
    var buttonsAlpha by remember { mutableStateOf(0f) }

    val animatedAvatarScale by animateFloatAsState(targetValue = if (zoomedAvatar) 2.5f else avatarScale, tween(700))
    val animatedAvatarAlpha by animateFloatAsState(targetValue = if (zoomedAvatar) 1f else avatarAlpha, tween(700))
    val animatedInfoAlpha by animateFloatAsState(targetValue = infoAlpha, tween(700))
    val animatedButtonsAlpha by animateFloatAsState(targetValue = buttonsAlpha, tween(700))

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                saveUserProfilePhoto(context, it, userId)?.let { path ->
                    selectedPhotoUri = path
                    db.userDao().updateUserPhoto(userId, path)
                }
            }
        }
    }

    LaunchedEffect(user) {
        user?.let {
            selectedPhotoUri = it.photoUri
            avatarScale = 1f
            avatarAlpha = 1f
            infoAlpha = 1f
            buttonsAlpha = 1f
        }
    }

    Scaffold(
        containerColor = Color(0xFF0D47A1),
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
                var selectedItem by remember { mutableStateOf("profile") }
                items.forEach { (key, label, icon) ->
                    NavigationBarItem(
                        selected = selectedItem == key,
                        onClick = { selectedItem = key; navController.navigate(key) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .padding(bottom = paddingValues.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            user?.let { currentUser ->
                if (zoomedAvatar) Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { zoomedAvatar = false }
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.verticalScroll(scrollState)
                ) {
                    AvatarSection(
                        currentUser,
                        selectedPhotoUri,
                        animatedAvatarScale,
                        animatedAvatarAlpha,
                        zoomedAvatar
                    ) { zoomedAvatar = !zoomedAvatar }

                    AnimatedVisibility(visible = !zoomedAvatar) {
                        ActionButtons(userId, db, launcher) { selectedPhotoUri = null }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.alpha(animatedInfoAlpha)
                    ) {
                        InfoItem("Nome", currentUser.name.ifEmpty { "Não informado" })
                        InfoItem("Profissão", currentUser.profession?.ifEmpty { "Não informada" } ?: "Não informada")
                        InfoItem("Gênero", currentUser.gender ?: "Não informado")
                    }

                    Spacer(Modifier.height(20.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.alpha(animatedButtonsAlpha)
                    ) {
                        Button(
                            onClick = { navController.navigate("edit_profile") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                        ) {
                            Text("Editar Perfil", color = Color(0xFF0D47A1), fontSize = 20.sp)
                        }

                        OutlinedButton(
                            onClick = { userSession.clearUserId(); onLogout() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f))
                        ) {
                            Text("Sair da Conta", color = Color.White, fontSize = 20.sp)
                        }
                    }
                }
            } ?: run {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 4.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Carregando perfil...",
                        color = Color.White,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun AvatarSection(
    user: UserData,
    selectedPhotoUri: String?,
    animatedAvatarScale: Float,
    animatedAvatarAlpha: Float,
    zoomedAvatar: Boolean,
    onClickAvatar: () -> Unit
) {
    val painter = when {
        !selectedPhotoUri.isNullOrEmpty() -> rememberAsyncImagePainter("file://$selectedPhotoUri")
        user.gender.equals("Feminino", ignoreCase = true) -> painterResource(R.drawable.mulher)
        else -> painterResource(R.drawable.homem)
    }

    Box(
        modifier = Modifier
            .size(180.dp)
            .clip(CircleShape)
            .background(Color.Gray.copy(alpha = 0.2f))
            .scale(animatedAvatarScale)
            .alpha(animatedAvatarAlpha)
            .clickable { onClickAvatar() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = "Avatar",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ActionButtons(
    userId: Int,
    db: AppDatabase,
    launcher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    onPhotoRemoved: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.weight(1f).height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Alterar Foto", color = Color(0xFF0D47A1), fontSize = 20.sp)
        }
        OutlinedButton(
            onClick = {
                onPhotoRemoved()
                coroutineScope.launch { db.userDao().updateUserPhoto(userId, null) }
            },
            modifier = Modifier.weight(1f).height(64.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(2.dp, Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Remover Foto", fontSize = 20.sp)
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 16.sp, color = Color.White.copy(alpha = 0.7f))
        Text(value, fontSize = 24.sp, color = Color.White, textAlign = TextAlign.Center)
    }
}
