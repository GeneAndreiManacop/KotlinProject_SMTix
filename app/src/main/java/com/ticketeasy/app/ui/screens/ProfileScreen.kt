package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.R
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.ProfileUiState

/** Displays and allows editing of user profile and settings. */
@Composable
fun ProfileScreen(
    paddingValues: PaddingValues,
    viewModel: AuthViewModel,
    onLogout: () -> Unit,
    onNavigateToFavorites: () -> Unit
) {
    val state by viewModel.profileState.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        if (state.isEditing) {
            EditProfileContent(
                state = state,
                viewModel = viewModel
            )
        } else {
            ProfileContent(
                state = state,
                isDarkMode = isDarkMode,
                onLogout = onLogout,
                onNavigateToFavorites = onNavigateToFavorites,
                onEditClick = { viewModel.startEditing() },
                onDarkModeToggle = { viewModel.toggleDarkMode(it) }
            )
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun ProfileContent(
    state: ProfileUiState,
    isDarkMode: Boolean,
    onLogout: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onEditClick: () -> Unit,
    onDarkModeToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = state.user?.fullName ?: "Guest",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = state.user?.email ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        
        if (state.user != null) {
            Text(
                text = stringResource(R.string.label_age) + ": ${state.user!!.age} | " + stringResource(R.string.label_mobile_number) + ": ${state.user!!.mobileNumber}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        ProfileItem(icon = Icons.Default.Edit, label = stringResource(R.string.action_edit_profile), onClick = onEditClick)
        ProfileItem(icon = Icons.Default.Favorite, label = stringResource(R.string.title_favorites), onClick = onNavigateToFavorites)
        
        ProfileItem(
            icon = Icons.Default.Settings,
            label = stringResource(R.string.label_dark_mode),
            trailingContent = {
                Switch(checked = isDarkMode, onCheckedChange = onDarkModeToggle)
            }
        )
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        
        ProfileItem(
            icon = Icons.AutoMirrored.Filled.Send,
            label = stringResource(R.string.action_logout),
            onClick = onLogout,
            tint = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun EditProfileContent(
    state: ProfileUiState,
    viewModel: AuthViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.action_edit_profile),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = state.editFullName,
            onValueChange = { viewModel.onEditNameChange(it) },
            label = { Text(stringResource(R.string.label_full_name)) },
            modifier = Modifier.fillMaxWidth(),
            isError = state.editFullNameError != null,
            supportingText = state.editFullNameError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.editAge,
            onValueChange = { viewModel.onEditAgeChange(it) },
            label = { Text(stringResource(R.string.label_age)) },
            modifier = Modifier.fillMaxWidth(),
            isError = state.editAgeError != null,
            supportingText = state.editAgeError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.editEmail,
            onValueChange = { viewModel.onEditEmailChange(it) },
            label = { Text(stringResource(R.string.label_email)) },
            modifier = Modifier.fillMaxWidth(),
            isError = state.editEmailError != null,
            supportingText = state.editEmailError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.editMobileNumber,
            onValueChange = { viewModel.onEditMobileChange(it) },
            label = { Text(stringResource(R.string.label_mobile_number)) },
            modifier = Modifier.fillMaxWidth(),
            isError = state.editMobileNumberError != null,
            supportingText = state.editMobileNumberError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.saveProfile() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.action_save_changes))
        }

        TextButton(
            onClick = { viewModel.cancelEditing() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.action_cancel))
        }
        
        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun ProfileItem(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)? = null,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = tint,
                modifier = Modifier.weight(1f)
            )
            if (trailingContent != null) {
                trailingContent()
            } else if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
