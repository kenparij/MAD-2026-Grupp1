package com.example.townexplorer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.townexplorer.ui.theme.Error
import com.example.townexplorer.ui.theme.PurpleGrey40
import java.io.File

/**
 * Displays the user's profile, quest progress, legal policies, and account actions
 */
@Composable
fun ProfileScreen(
    displayName: String?,
    email: String,
    avatarFile: File? = null,
    avatarVersion: Long = 0L,
    completedQuests: Int = 0,
    totalQuests: Int = 0,
    onAvatarSelected: (Uri) -> Unit = {},
    onLogOut: () -> Unit = {}
) {
    var showLogOutDialog by rememberSaveable { mutableStateOf(false) }
    val progress = if (totalQuests > 0) completedQuests.toFloat() / totalQuests.toFloat() else 0f
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }
    var legalDialogText by remember { mutableStateOf<String?>(null) }

    // Android Photo Picker (`PickVisualMedia`) in Jetpack Compose:
    //      Source: https://developer.android.com/training/data-storage/shared/photopicker#compose
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onAvatarSelected(uri)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 44.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Clickable profile picture with a camera icon
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier
                    .size(120.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
            ) {
                if (avatarFile != null) {
                    AsyncImage(
                        // Coil will refresh the picture immediately - if the file is overwritten
                        //      Source: https://coil-kt.github.io/coil/compose/#asyncimage
                        model = "${avatarFile.absolutePath}?v=$avatarVersion",
                        contentDescription = "Profile Picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile Picture",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Small camera icon in the bottom right corner
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Change Profile Picture",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Username
            Text(
                text = displayName ?: "Explorer",
                style = MaterialTheme.typography.titleLarge
            )

            // User Email
            Text(
                text = email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Quest Progress Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Quest Progress",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completed: $completedQuests / $totalQuests",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        trackColor = PurpleGrey40
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Log out button
            OutlinedButton(
                onClick = { showLogOutDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Log out",
                    color = Error,
                )
            }
        }

        // Terms of Service and Privacy Policy
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    legalDialogTitle = "Terms of Service"
                    legalDialogText = LegalText.termsOfService
                }
            ) {
                Text("Terms of Service", style = MaterialTheme.typography.bodySmall)
            }

            TextButton(
                onClick = {
                    legalDialogTitle = "Privacy Policy"
                    legalDialogText = LegalText.privacyPolicy
                }
            ) {
                Text("Privacy Policy", style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    // Log out confirmation dialog
    if (showLogOutDialog) {
        AlertDialog(
            onDismissRequest = { showLogOutDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Log out") },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogOutDialog = false
                    onLogOut()
                }) {
                    Text("Log out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogOutDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    // Displays the scrollable Legal Dialog when clicked
    val title = legalDialogTitle
    val text = legalDialogText
    if (title != null && text != null) {
        LegalTextDialog(
            title = title,
            text = text,
            onDismiss = {
                legalDialogTitle = null
                legalDialogText = null
            }
        )
    }
}

/**
 * Scrollable pop-up dialog for reading legal documents
 */
@Composable
fun LegalTextDialog(
    title: String,
    text: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxHeight(0.6f)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewProfileScreen() {
    MaterialTheme {
        ProfileScreen(
            displayName = "John Doe",
            email = "john.doe@example.com",
            completedQuests = 3,
            totalQuests = 6,
            onLogOut = {}
        )
    }
}
