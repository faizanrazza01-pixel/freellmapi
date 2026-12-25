package com.jarvis.assistant.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File

/**
 * Camera screen for capturing photos for vision analysis.
 * Uses camera activity result API.
 */
@Composable
fun CameraScreen(
    onPhotoTaken: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            val photoFile = File(context.cacheDir, "photo.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "com.jarvis.assistant.fileprovider",
                photoFile
            )
            onPhotoTaken(uri)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Button(onClick = {
            val photoFile = File(context.cacheDir, "photo.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "com.jarvis.assistant.fileprovider",
                photoFile
            )
            launcher.launch(uri)
        }) {
            Text("Take Photo")
        }
    }
}

/**
 * Gallery image picker using ACTION_GET_CONTENT.
 */
@Composable
fun GalleryImagePicker(
    onImageSelected: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { onImageSelected(it) }
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = {
                launcher.launch("image/*")
            },
        ) {
            Text("Pick Image from Gallery")
        }
    }
}