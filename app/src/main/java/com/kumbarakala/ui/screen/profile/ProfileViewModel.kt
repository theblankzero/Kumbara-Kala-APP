package com.kumbarakala.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.data.repository.ArtisanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val artisan: ArtisanEntity? = null,
    val totalCards: Int = 0,
    val sharedCards: Int = 0,
    val isEditing: Boolean = false,
    val editName: String = "",
    val editVillage: String = "",
    val editPhone: String = "",
    val editBio: String = "",
    val editHeritage: String = "",
    val isDarkMode: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val artisanRepository: ArtisanRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
        viewModelScope.launch {
            appPreferences.isDarkMode.collect { isDark ->
                _uiState.value = _uiState.value.copy(isDarkMode = isDark)
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val artisanId = appPreferences.currentArtisanId.first()
            if (artisanId > 0) {
                artisanRepository.getArtisan(artisanId).collect { artisan ->
                    artisan?.let {
                        _uiState.value = _uiState.value.copy(
                            artisan = it, totalCards = it.totalCardsGenerated,
                            sharedCards = it.totalCardsShared, editName = it.name,
                            editVillage = it.village, editPhone = it.phone,
                            editBio = it.bio, editHeritage = it.heritageStory
                        )
                    }
                }
            }
        }
    }

    fun toggleEdit() {
        val state = _uiState.value
        if (state.isEditing) {
            viewModelScope.launch {
                state.artisan?.let { artisan ->
                    artisanRepository.updateProfile(artisan.copy(
                        name = state.editName, village = state.editVillage,
                        phone = state.editPhone, bio = state.editBio,
                        heritageStory = state.editHeritage,
                        updatedAt = System.currentTimeMillis()
                    ))
                }
            }
        }
        _uiState.value = state.copy(isEditing = !state.isEditing)
    }

    fun updateName(v: String) { _uiState.value = _uiState.value.copy(editName = v) }
    fun updateVillage(v: String) { _uiState.value = _uiState.value.copy(editVillage = v) }
    fun updatePhone(v: String) { _uiState.value = _uiState.value.copy(editPhone = v) }
    fun updateBio(v: String) { _uiState.value = _uiState.value.copy(editBio = v) }
    fun updateHeritage(v: String) { _uiState.value = _uiState.value.copy(editHeritage = v) }

    fun toggleDarkMode() {
        viewModelScope.launch {
            appPreferences.setDarkMode(!_uiState.value.isDarkMode)
        }
    }

    fun logout() {
        viewModelScope.launch { appPreferences.logout() }
    }
}
