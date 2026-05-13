package com.kumbarakala.ui.screen.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.data.repository.ArtisanRepository
import com.kumbarakala.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductDetailUiState(
        val product: ProductEntity? = null,
        val artisan: ArtisanEntity? = null,
        val isLoading: Boolean = true
)

@HiltViewModel
class ProductDetailViewModel
@Inject
constructor(
        private val productRepository: ProductRepository,
        private val artisanRepository: ArtisanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    fun loadProduct(productId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val product = productRepository.getById(productId)
            _uiState.value = _uiState.value.copy(product = product, isLoading = false)

            // Load artisan details
            if (product != null && product.artisanId > 0) {
                artisanRepository.getArtisan(product.artisanId).collect { artisan ->
                    _uiState.value = _uiState.value.copy(artisan = artisan)
                }
            }
        }
    }
}
