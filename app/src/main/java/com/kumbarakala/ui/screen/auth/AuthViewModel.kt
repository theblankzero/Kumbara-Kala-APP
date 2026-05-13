package com.kumbarakala.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.data.repository.ArtisanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoginMode: Boolean = true,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val village: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val artisanRepository: ArtisanRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(
            isLoginMode = !_uiState.value.isLoginMode,
            error = null
        )
    }

    fun updateEmail(email: String) { _uiState.value = _uiState.value.copy(email = email, error = null) }
    fun updatePassword(password: String) { _uiState.value = _uiState.value.copy(password = password, error = null) }
    fun updateName(name: String) { _uiState.value = _uiState.value.copy(name = name) }
    fun updateVillage(village: String) { _uiState.value = _uiState.value.copy(village = village) }
    fun updatePhone(phone: String) { _uiState.value = _uiState.value.copy(phone = phone) }

    fun login() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Please fill in all fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            val artisan = artisanRepository.login(state.email.trim(), state.password)
            if (artisan != null) {
                appPreferences.setLoggedIn(artisan.id)
                _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Invalid email or password"
                )
            }
        }
    }

    fun register() {
        val state = _uiState.value
        if (state.name.isBlank() || state.email.isBlank() || state.password.isBlank() || state.village.isBlank()) {
            _uiState.value = state.copy(error = "Please fill in all required fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            // Check if email exists
            val existing = artisanRepository.getByEmail(state.email.trim())
            if (existing != null) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Email already registered")
                return@launch
            }
            val artisan = ArtisanEntity(
                name = state.name.trim(),
                village = state.village.trim(),
                phone = state.phone.trim(),
                email = state.email.trim(),
                password = state.password
            )
            val id = artisanRepository.register(artisan)
            appPreferences.setLoggedIn(id)
            _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
        }
    }
}
