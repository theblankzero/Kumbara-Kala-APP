package com.kumbarakala.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.local.entity.BenefitEntity
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.data.local.entity.StoryCardEntity
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.data.repository.ArtisanRepository
import com.kumbarakala.data.repository.BenefitRepository
import com.kumbarakala.data.repository.ProductRepository
import com.kumbarakala.data.repository.StoryCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class HomeUiState(
        val artisan: ArtisanEntity? = null,
        val artisans: List<ArtisanEntity> = emptyList(),
        val recentCards: List<StoryCardEntity> = emptyList(),
        val benefits: List<BenefitEntity> = emptyList(),
        val featuredProducts: List<ProductEntity> = emptyList(),
        val trendingProducts: List<ProductEntity> = emptyList(),
        val allProducts: List<ProductEntity> = emptyList(),
        val isLoading: Boolean = true,
        val categories: List<String> =
                listOf(
                        "Water Pots",
                        "Clay Cookware",
                        "Tea Cups",
                        "Decorative Pots",
                        "Terracotta Lamps",
                        "Fermentation Pots",
                        "Indoor Planters",
                        "Ritual Pottery",
                        "Village Clay Art",
                        "Tribal Pottery",
                        "Clay Dinnerware",
                        "Handmade Bowls",
                        "Earthen Storage Containers",
                        "Clay Bottles",
                        "Traditional Kitchenware"
                ),
        val heroBannerIndex: Int = 0
)

@HiltViewModel
class HomeViewModel
@Inject
constructor(
        private val artisanRepository: ArtisanRepository,
        private val storyCardRepository: StoryCardRepository,
        private val benefitRepository: BenefitRepository,
        private val productRepository: ProductRepository,
        private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val artisanId = appPreferences.currentArtisanId.first()
            if (artisanId > 0) {
                launch {
                    artisanRepository.getArtisan(artisanId).collect { artisan ->
                        _uiState.value = _uiState.value.copy(artisan = artisan)
                    }
                }
                launch {
                    storyCardRepository.getByArtisan(artisanId).collect { cards ->
                        _uiState.value = _uiState.value.copy(recentCards = cards)
                    }
                }
            }
            launch {
                benefitRepository.getAllBenefits().collect { benefits ->
                    _uiState.value = _uiState.value.copy(benefits = benefits, isLoading = false)
                }
            }
            launch {
                artisanRepository.getFeaturedArtisans(20).collect { artisansList ->
                    _uiState.value = _uiState.value.copy(artisans = artisansList)
                }
            }
            launch {
                productRepository.getFeaturedProducts(10).collect { products ->
                    _uiState.value = _uiState.value.copy(featuredProducts = products)
                }
            }
            launch {
                productRepository.getTrendingProducts(10).collect { products ->
                    _uiState.value = _uiState.value.copy(trendingProducts = products)
                }
            }
            launch {
                productRepository.getAllProducts().collect { products ->
                    _uiState.value = _uiState.value.copy(allProducts = products)
                }
            }
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadData()
    }
}
