package com.kumbarakala.ui.screen.create

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.BenefitEntity
import com.kumbarakala.data.local.entity.StoryCardEntity
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.data.remote.GeminiHealthService
import com.kumbarakala.data.repository.ArtisanRepository
import com.kumbarakala.data.repository.BenefitRepository
import com.kumbarakala.data.repository.StoryCardRepository
import com.kumbarakala.util.CardBitmapGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

data class CreateUiState(
    val selectedCategory: String = "",
    val productTitle: String = "",
    val customDescription: String = "",
    val imageUri: Uri? = null,
    val benefits: List<BenefitEntity> = emptyList(),
    val selectedBenefits: List<String> = emptyList(),
    val aiBenefits: List<String> = emptyList(),
    val isLoadingBenefits: Boolean = false,
    val artisanName: String = "",
    val artisanVillage: String = "",
    val artisanPhone: String = "",
    val isGenerating: Boolean = false,
    val generatedCardId: Long? = null,
    val generatedBitmapPath: String? = null,
    val categories: List<String> = listOf(
        "Water Pots", "Clay Cookware", "Terracotta Lamps",
        "Decorative Pots", "Clay Tea Cups", "Fermentation Pots",
        "Indoor Garden Pots", "Village Pottery", "Ritual Clay Art", "Tribal Pottery"
    )
)

@HiltViewModel
class CreateViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val benefitRepository: BenefitRepository,
    private val storyCardRepository: StoryCardRepository,
    private val artisanRepository: ArtisanRepository,
    private val appPreferences: AppPreferences,
    private val geminiHealthService: GeminiHealthService
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateUiState())
    val uiState: StateFlow<CreateUiState> = _uiState.asStateFlow()

    init {
        loadArtisanInfo()
    }

    private fun loadArtisanInfo() {
        viewModelScope.launch {
            val artisanId = appPreferences.currentArtisanId.first()
            if (artisanId > 0) {
                artisanRepository.getArtisan(artisanId).collect { artisan ->
                    artisan?.let {
                        _uiState.value = _uiState.value.copy(
                            artisanName = it.name,
                            artisanVillage = it.village,
                            artisanPhone = it.phone
                        )
                    }
                }
            }
        }
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category, isLoadingBenefits = true)
        // Load DB benefits for category
        viewModelScope.launch {
            benefitRepository.getBenefitsByCategory(category).collect { benefits ->
                _uiState.value = _uiState.value.copy(
                    benefits = benefits,
                    selectedBenefits = benefits.map { it.benefitText }
                )
            }
        }
        // Fetch AI-generated health benefits via Gemini
        fetchAiHealthBenefits(category)
    }

    private fun fetchAiHealthBenefits(category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingBenefits = true)
            val title = _uiState.value.productTitle.ifEmpty { category }
            val aiBenefits = withContext(Dispatchers.IO) {
                geminiHealthService.generateHealthBenefits(category, title)
            }
            _uiState.value = _uiState.value.copy(
                aiBenefits = aiBenefits.take(4),
                isLoadingBenefits = false
            )
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(productTitle = title)
    }

    fun updateDescription(desc: String) {
        _uiState.value = _uiState.value.copy(customDescription = desc)
    }

    fun setImageUri(uri: Uri?) {
        _uiState.value = _uiState.value.copy(imageUri = uri)
    }

    fun toggleBenefit(benefit: String) {
        val current = _uiState.value.selectedBenefits.toMutableList()
        if (current.contains(benefit)) current.remove(benefit)
        else current.add(benefit)
        _uiState.value = _uiState.value.copy(selectedBenefits = current)
    }

    fun generateCard() {
        val state = _uiState.value
        if (state.selectedCategory.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = state.copy(isGenerating = true)

            // Combine selected benefits + AI benefits (take 4 total)
            val allBenefits = (state.selectedBenefits + state.aiBenefits).distinct().take(4)

            val bitmap = withContext(Dispatchers.Default) {
                CardBitmapGenerator.generateStoryCard(
                    context = context,
                    category = state.selectedCategory,
                    title = state.productTitle.ifEmpty { state.selectedCategory },
                    benefits = allBenefits,
                    artisanName = state.artisanName,
                    village = state.artisanVillage,
                    phone = state.artisanPhone,
                    description = state.customDescription,
                    imageUri = state.imageUri
                )
            }

            val filePath = withContext(Dispatchers.IO) {
                saveBitmapToFile(bitmap)
            }

            val artisanId = appPreferences.currentArtisanId.first()
            val card = StoryCardEntity(
                imagePath = filePath,
                artisanId = artisanId,
                category = state.selectedCategory,
                title = state.productTitle.ifEmpty { state.selectedCategory },
                benefitsUsed = allBenefits.joinToString("|")
            )
            val cardId = storyCardRepository.insert(card)

            if (artisanId > 0) {
                artisanRepository.incrementCardsGenerated(artisanId)
            }

            _uiState.value = _uiState.value.copy(
                isGenerating = false,
                generatedCardId = cardId,
                generatedBitmapPath = filePath
            )
        }
    }

    private fun saveBitmapToFile(bitmap: Bitmap): String {
        val dir = File(context.filesDir, "story_cards")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "card_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        return file.absolutePath
    }
}
