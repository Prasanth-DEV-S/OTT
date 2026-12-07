package com.dealshot.app.presentation.mobile.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dealshot.app.data.preferences.PreferenceManager
import com.dealshot.app.data.preferences.UserPreferences
import com.dealshot.app.data.remote.ApiClient
import com.dealshot.app.data.remote.dto.ProfileDto
import com.dealshot.app.data.remote.repository.ProfileRepositoryImpl

@Composable
fun SelectProfileRoute(
    userPreferences: UserPreferences,
    onNavigateToHome: (ProfileDto) -> Unit,
    onNavigateToAddProfile: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember {
        ProfileRepositoryImpl(ApiClient.profileApiService)
    }
    val preferenceManager = remember {
        PreferenceManager(context)
    }

    val viewModel: SelectProfileViewModel = viewModel(
        factory = remember(userPreferences, repository, preferenceManager) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SelectProfileViewModel(repository, userPreferences, preferenceManager) as T
                }
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProfiles()
    }

    SelectProfileScreen(
        isLoading = state.isLoading,
        profiles = state.profiles,
        error = state.error,
        onProfileClick = { profile ->
            viewModel.selectProfile(profile) { selected ->
                onNavigateToHome(selected)
            }
        },
        onAddProfileClick = onNavigateToAddProfile,
        onRetryClick = {
            viewModel.loadProfiles()
        }
    )
}
