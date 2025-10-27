package com.example.contrata.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

data class Service(val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)

// Função renomeada para evitar conflito
suspend fun savePhotoLocally(context: Context, uri: Uri, userId: Int): String? {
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
fun RegisterScreen(navController: NavController, db: AppDatabase, userSession: UserSession) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf<String?>(null) }
    var profession by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var savedPhotoPath by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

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

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { selectedPhotoUri = it }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(scrollState),
            contentAlignment = Alignment.TopCenter
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    "Crie sua conta",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )

                // Avatar
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(Color.Gray.copy(alpha = 0.2f))
                        .clickable { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center
                ) {
                    val painter = when {
                        !savedPhotoPath.isNullOrEmpty() -> rememberAsyncImagePainter("file://$savedPhotoPath")
                        selectedPhotoUri != null -> rememberAsyncImagePainter(selectedPhotoUri)
                        gender == "Feminino" -> painterResource(femaleAvatar)
                        else -> painterResource(maleAvatar)
                    }

                    Image(
                        painter = painter,
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Seleção de gênero
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GenderButton("Masculino", gender == "Masculino") { gender = "Masculino" }
                    GenderButton("Feminino", gender == "Feminino") { gender = "Feminino" }
                }

                // Nome e Email
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Dropdown de profissão
                ProfessionDropdown(
                    profession = profession,
                    onProfessionSelected = { profession = it },
                    services = services
                )

                AnimatedVisibility(errorMessage != null) {
                    Text(errorMessage ?: "", color = Color.Red, fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        scope.launch {
                            if (name.isBlank() || email.isBlank() || gender.isNullOrEmpty() || profession.isBlank()) {
                                errorMessage = "Preencha todos os campos e selecione seu gênero"
                                return@launch
                            }

                            loading = true

                            savedPhotoPath = selectedPhotoUri?.let { uri ->
                                savePhotoLocally(context, uri, System.currentTimeMillis().toInt())
                            }

                            val photo = savedPhotoPath ?: if (gender == "Masculino") maleAvatar.toString() else femaleAvatar.toString()

                            val user = UserData(
                                name = name,
                                email = email,
                                gender = gender,
                                profession = profession,
                                photoUri = photo
                            )

                            try {
                                val id = db.userDao().insertUser(user).toInt()
                                userSession.saveUserId(id)
                                navController.navigate("profile") {
                                    popUpTo("register") { inclusive = true }
                                }
                            } catch (e: Exception) {
                                errorMessage = "Erro ao cadastrar: ${e.message}"
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cadastrar", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun GenderButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val background = if (selected) Color.Black else Color.Transparent
    val contentColor = if (selected) Color.White else Color.Black
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = background, contentColor = contentColor),
        shape = RoundedCornerShape(12.dp)
    ) { Text(text) }
}

@Composable
fun ProfessionDropdown(
    profession: String,
    onProfessionSelected: (String) -> Unit,
    services: List<Service>
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = profession,
            onValueChange = {},
            readOnly = true,
            label = { Text("Profissão") },
            trailingIcon = {
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.clickable { expanded = !expanded }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            shape = RoundedCornerShape(12.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            services.forEach { service ->
                DropdownMenuItem(
                    text = { Text(service.name) },
                    onClick = {
                        onProfessionSelected(service.name)
                        expanded = false
                    },
                    leadingIcon = { Icon(service.icon, contentDescription = null, tint = service.color) }
                )
            }
        }
    }
}
