package com.example.sneekicks.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.sneekicks.utils.copyUriToFile
import com.example.sneekicks.utils.saveBitmapToUri
import com.example.sneekicks.viewmodel.UserViewModel
import java.io.File

@Composable
fun ProfileScreen(
    userViewModel: UserViewModel,
    onLogin: () -> Unit = {},
    onRegister: () -> Unit = {}
) {
    val context = LocalContext.current

    val isLoggedIn by userViewModel.isLoggedIn.collectAsState()
    val user by userViewModel.currentUser.collectAsState()
    val loading by userViewModel.loading.collectAsState()
    val error by userViewModel.error.collectAsState()

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            val file = saveBitmapToUri(context, it)
            file?.let { f -> userViewModel.updateProfileImage(File(f.path)) }
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            copyUriToFile(context, it)?.let { f -> userViewModel.updateProfileImage(File(f.path)) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) takePictureLauncher.launch()
        else Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (loading) CircularProgressIndicator(modifier = Modifier.padding(16.dp))

        error?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        val profileUri = user?.profileImage?.toUri()
        if (profileUri != null) {
            AsyncImage(
                model = profileUri,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Perfil",
                modifier = Modifier.size(120.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoggedIn && user != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                    ) takePictureLauncher.launch()
                    else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }) {
                    Text("Tomar foto")
                }

                Button(onClick = { pickImageLauncher.launch("image/*") }) {
                    Text("Galería")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Hola, ${user!!.username}!", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Email: ${user!!.email}", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { userViewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar sesión")
            }

        } else {
            Text(text = "No has iniciado sesión", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            Button(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), onClick = onLogin) {
                Text("Iniciar sesión")
            }
            Button(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), onClick = onRegister) {
                Text("Registrarse")
            }
        }
    }
}
