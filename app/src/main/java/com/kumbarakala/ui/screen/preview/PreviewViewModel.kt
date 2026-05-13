package com.kumbarakala.ui.screen.preview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.StoryCardEntity
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.data.repository.ArtisanRepository
import com.kumbarakala.data.repository.StoryCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PreviewUiState(
    val card: StoryCardEntity? = null,
    val isLoading: Boolean = true,
    val isSaved: Boolean = false,
    val isShared: Boolean = false
)

@HiltViewModel
class PreviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val storyCardRepository: StoryCardRepository,
    private val artisanRepository: ArtisanRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val cardId: Long = savedStateHandle.get<String>("cardId")?.toLongOrNull() ?: -1L

    private val _uiState = MutableStateFlow(PreviewUiState())
    val uiState: StateFlow<PreviewUiState> = _uiState.asStateFlow()

    init {
        loadCard()
    }

    private fun loadCard() {
        viewModelScope.launch {
            val card = storyCardRepository.getById(cardId)
            _uiState.value = _uiState.value.copy(card = card, isLoading = false)
        }
    }

    fun markShared() {
        viewModelScope.launch {
            if (cardId > 0) {
                storyCardRepository.markShared(cardId)
                val artisanId = appPreferences.currentArtisanId.first()
                if (artisanId > 0) {
                    artisanRepository.incrementCardsShared(artisanId)
                }
                _uiState.value = _uiState.value.copy(isShared = true)
            }
        }
    }

    fun markSaved() {
        _uiState.value = _uiState.value.copy(isSaved = true)
    }
}
