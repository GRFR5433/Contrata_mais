package com.example.contrata.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.contrata.R
import com.example.contrata.data.AppDatabase
import com.example.contrata.data.UserSession
import kotlinx.coroutines.launch
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

suspend fun saveProfilePhoto(context: Context, uri: Uri, userId: Int): String? {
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
fun EditProfileScreen(
    navController: NavController,
    db: AppDatabase,
    userSession: UserSession
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val userId = userSession.getUserId() ?: return
    val userFlow = db.userDao().getUserByIdFlow(userId)
    val user by userFlow.collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var profession by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Masculino") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val maleAvatar = R.drawable.homem
    val femaleAvatar = R.drawable.mulher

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

    LaunchedEffect(user) {
        user?.let { u ->
            name = u.name
            profession = u.profession ?: ""
            gender = u.gender ?: "Masculino"
            photoUri = u.photoUri
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                saveProfilePhoto(context, it, userId)?.let { path ->
                    photoUri = path
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        val painter = when {
            !photoUri.isNullOrEmpty() -> rememberAsyncImagePainter("file://$photoUri")
            gender.equals("Feminino", ignoreCase = true) -> painterResource(femaleAvatar)
            else -> painterResource(maleAvatar)
        }

        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
                .background(Color.Gray.copy(alpha = 0.2f))
                .clickable {
                    launcher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = "Avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Nome
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nome de usuário") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dropdown Profissão
        ProfessionDropdown(profession, onProfessionSelected = { profession = it }, services = services)

        Spacer(modifier = Modifier.height(16.dp))

        // Gênero
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { gender = "Masculino" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gender.equals("Masculino", ignoreCase = true))
                        MaterialTheme.colorScheme.primary else Color.LightGray
                )
            ) { Text("Masculino", color = Color.White) }

            Button(
                onClick = { gender = "Feminino" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gender.equals("Feminino", ignoreCase = true))
                        MaterialTheme.colorScheme.primary else Color.LightGray
                )
            ) { Text("Feminino", color = Color.White) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botão salvar
        Button(
            onClick = {
                coroutineScope.launch {
                    loading = true
                    user?.let { u ->
                        db.userDao().updateUser(
                            u.copy(
                                name = name,
                                profession = profession,
                                gender = gender,
                                photoUri = photoUri
                            )
                        )
                    }
                    loading = false
                    navController.navigateUp()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !loading
        ) {
            Text(if (loading) "Salvando..." else "Salvar alterações")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profession(
    profession: String,
    onProfessionSelected: (String) -> Unit,
    services: List<Service>
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f)

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = profession,
            onValueChange = {},
            readOnly = true,
            label = { Text("Profissão") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier
                        .clickable { expanded = !expanded }
                        .rotate(arrowRotation)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            shape = RoundedCornerShape(16.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            services.forEach { service ->
                DropdownMenuItem(
                    text = { Text(service.name, color = Color.Black, fontSize = 16.sp) },
                    onClick = {
                        onProfessionSelected(service.name)
                        expanded = false
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(service.color.copy(alpha = 0.2f), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                service.icon,
                                contentDescription = null,
                                tint = service.color,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
            }
        }
    }
}
