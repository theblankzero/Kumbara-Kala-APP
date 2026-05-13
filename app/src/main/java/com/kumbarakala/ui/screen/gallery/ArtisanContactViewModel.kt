package com.kumbarakala.ui.screen.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.repository.ArtisanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ArtisanContactUiState(val artisan: ArtisanEntity? = null, val isLoading: Boolean = true)

@HiltViewModel
class ArtisanContactViewModel
@Inject
constructor(private val artisanRepository: ArtisanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtisanContactUiState())
    val uiState: StateFlow<ArtisanContactUiState> = _uiState.asStateFlow()

    fun loadArtisan(artisanId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            artisanRepository.getArtisan(artisanId).collect { artisan ->
                _uiState.value = _uiState.value.copy(artisan = artisan, isLoading = false)
            }
        }
    }
}
