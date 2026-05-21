package com.grayy.ehustle.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.grayy.ehustle.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit
) {

    val user by viewModel.user.collectAsState()
    val imageUrl by viewModel.imageUrl.collectAsState()

    val launcher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            uri?.let {
                viewModel
                    .uploadProfileImage(it)
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B)
                    )
                )
            )
            .padding(20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Spacer(
            modifier = Modifier.height(40.dp)
        )

        Box {

            Card(
                shape = CircleShape,
                modifier =
                    Modifier.size(150.dp)
            ) {

                if (imageUrl.isNotEmpty()) {

                    Image(
                        painter =
                            rememberAsyncImagePainter(
                                imageUrl
                            ),

                        contentDescription =
                            null,

                        modifier =
                            Modifier.fillMaxSize(),

                        contentScale =
                            ContentScale.Crop
                    )

                } else {

                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize(),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            Icons.Default.Person,
                            contentDescription =
                                null,

                            modifier =
                                Modifier.size(
                                    70.dp
                                )
                        )
                    }
                }
            }

            FloatingActionButton(
                onClick = {
                    launcher.launch(
                        "image/*"
                    )
                },

                modifier =
                    Modifier.align(
                        Alignment.BottomEnd
                    )
            ) {

                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription =
                        null
                )
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text =
                user?.email
                    ?: "No Email",

            color = Color.White,

            style =
                MaterialTheme
                    .typography
                    .headlineSmall
        )

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Button(
            onClick = onLogout,
            modifier =
                Modifier.fillMaxWidth()
        ) {

            Icon(
                Icons.Default.Logout,
                contentDescription = null
            )

            Spacer(
                modifier =
                    Modifier.width(8.dp)
            )

            Text("Logout")
        }
    }
}