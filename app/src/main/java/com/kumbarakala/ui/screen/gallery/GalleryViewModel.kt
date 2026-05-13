package com.kumbarakala.ui.screen.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GalleryUiState(
    val products: List<ProductEntity> = emptyList(),
    val categories: List<String> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    val pagedProducts: kotlinx.coroutines.flow.Flow<androidx.paging.PagingData<ProductEntity>> = 
        productRepository.getPagedProducts()

    fun getPagedProductsWithFilter(query: String, category: String) = 
        productRepository.getPagedProducts(query, category)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            launch {
                productRepository.getAllProducts().collect { products ->
                    _uiState.value = _uiState.value.copy(
                        products = products,
                        isLoading = false
                    )
                }
            }
            launch {
                productRepository.getAllCategories().collect { cats ->
                    _uiState.value = _uiState.value.copy(categories = cats)
                }
            }
        }
    }
}
