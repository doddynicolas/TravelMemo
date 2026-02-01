package com.travelmemo.presentation.screens

import android.net.Uri
import android.widget.Toast
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.travelmemo.presentation.MemoryViewModel
import com.travelmemo.util.CameraManager
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    viewModel: MemoryViewModel,
    onMemorySaved: () -> Unit
) {
    val context = LocalContext.current
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var description by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    val isLoading by viewModel.isLoading.collectAsState()

    val outputDirectory = remember {
        File(context.filesDir, "photos").apply { mkdirs() }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Capture Memory") })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            CameraManager.CameraPreview(
                modifier = Modifier.fillMaxSize()
            ) { capture ->
                imageCapture = capture
            }

            FloatingActionButton(
                onClick = {
                    imageCapture?.let { capture ->
                        CameraManager.takePhoto(
                            imageCapture = capture,
                            outputDirectory = outputDirectory,
                            executor = ContextCompat.getMainExecutor(context),
                            onImageSaved = { uri ->
                                capturedUri = uri
                                showDialog = true
                            },
                            onError = { exception ->
                                Toast.makeText(context, "Photo capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp)
            ) {
                Text("Snap")
            }

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }

    if (showDialog && capturedUri != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Description") },
            text = {
                Column {
                    Text("Location and Weather will be fetched automatically.")
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    capturedUri?.let { uri ->
                        viewModel.captureMemory(
                            photoUri = uri,
                            description = description,
                            onSuccess = {
                                showDialog = false
                                description = ""
                                onMemorySaved()
                            },
                            onError = { error ->
                                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
