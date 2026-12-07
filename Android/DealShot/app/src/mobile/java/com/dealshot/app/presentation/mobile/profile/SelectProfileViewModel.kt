package com.dealshot.app.presentation.mobile.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dealshot.app.data.preferences.PreferenceManager
import com.dealshot.app.data.preferences.UserPreferences
import com.dealshot.app.data.remote.dto.ProfileDto
import com.dealshot.app.data.remote.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SelectProfileUiState(
    val isLoading: Boolean = true,
    val profiles: List<ProfileDto> = emptyList(),
    val error: String? = null
)

class SelectProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val userPreferences: UserPreferences,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SelectProfileUiState())
    val uiState: StateFlow<SelectProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfiles()
    }

    fun loadProfiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val list = profileRepository.getProfiles()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profiles = list,
                        error = null
                    )
                }
            } catch (e: Exception) {
                Log.e("SelectProfileViewModel", "Failed to fetch profiles", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Unable to load profiles. Please try again."
                    )
                }
            }
        }
    }

    fun selectProfile(profile: ProfileDto, onSuccess: (ProfileDto) -> Unit) {
        viewModelScope.launch {
            try {
                userPreferences.saveActiveProfileId(profile.profileId)
                userPreferences.saveProfileData(
                    name = profile.name,
                    email = profile.email.orEmpty(),
                    avatar = profile.effectiveAvatar
                )
                preferenceManager.saveString("active_profile_id", profile.profileId)
                preferenceManager.saveString("active_profile_name", profile.name)
                preferenceManager.saveString("active_profile_avatar", profile.effectiveAvatar)

                // Trigger background API call to select profile
                runCatching { profileRepository.selectProfile(profile.profileId) }

                onSuccess(profile)
            } catch (e: Exception) {
                Log.w("SelectProfileViewModel", "Error selecting profile", e)
                onSuccess(profile)
            }
        }
    }
}
