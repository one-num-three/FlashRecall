package com.example.flashrecall.ui.components

import android.Manifest
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.flashrecall.data.PhotoRepository
import com.example.flashrecall.ui.theme.FlashRecallTheme
import com.example.flashrecall.ui.theme.OrangeAccent
import com.example.flashrecall.ui.theme.OrangeLight
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionScreen(repository: PhotoRepository, content: @Composable () -> Unit) {
        val permissions =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        listOf(Manifest.permission.READ_MEDIA_IMAGES)
                } else {
                        listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                }

        val permissionState = rememberMultiplePermissionsState(permissions)

        if (permissionState.allPermissionsGranted) {
                // Init sync
                LaunchedEffect(Unit) {
                        // Run sync in IO
                        CoroutineScope(Dispatchers.IO).launch { repository.syncPhotos() }
                }
                content()
        } else {
                FlashRecallTheme {
                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .background(MaterialTheme.colorScheme.background)
                                                .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                Surface(
                                        shape = CircleShape,
                                        color = OrangeLight.copy(alpha = 0.5f),
                                        modifier = Modifier.size(120.dp)
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                        imageVector =
                                                                Icons.Default
                                                                        .AccountBox, // Placeholder
                                                        // for Gallery
                                                        contentDescription = "Photos",
                                                        tint = OrangeAccent,
                                                        modifier = Modifier.size(64.dp)
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                Text(
                                        text = "Access Your Photos",
                                        style =
                                                MaterialTheme.typography.headlineMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                ),
                                        color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                        text =
                                                "FlashRecall needs access to your photo library to help you clean and organize them.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.secondary,
                                        textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(48.dp))

                                Button(
                                        onClick = {
                                                permissionState.launchMultiplePermissionRequest()
                                        },
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = OrangeAccent,
                                                        contentColor = Color.White
                                                ),
                                        shape = RoundedCornerShape(24.dp),
                                        modifier = Modifier.fillMaxWidth().height(56.dp)
                                ) {
                                        Text(
                                                "Grant Access",
                                                style =
                                                        MaterialTheme.typography.titleMedium.copy(
                                                                fontWeight = FontWeight.Bold
                                                        )
                                        )
                                }
                        }
                }
        }
}
