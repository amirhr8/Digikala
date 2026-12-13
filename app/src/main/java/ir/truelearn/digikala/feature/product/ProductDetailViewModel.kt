package ir.truelearn.digikala.feature.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.ProductDetailRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductUiState(
    val product: NetworkResult<ProductDetail> = NetworkResult.Loading(),
    val similar: NetworkResult<List<StoreProduct>> = NetworkResult.Loading(),
    val requestedId: String? = null,
)

@HiltViewModel
class ProductDetailViewModel @Inject constructor(private val repository: ProductDetailRepository) : ViewModel() {
    private val _state = MutableStateFlow(ProductUiState())
    val state = _state.asStateFlow()
    private var productId: String? = null
    private var loadJob: Job? = null

    fun load(id: String) {
        if (id.isBlank() || id == productId) return
        productId = id
        loadJob?.cancel()
        _state.value = ProductUiState(requestedId = id)
        loadJob = viewModelScope.launch {
            val result = repository.getProductById(id)
            ensureActive()
            _state.update { it.copy(product = result) }
            val category = result.data?.takeIf { it._id.isNullOrBlank() || it._id == id }
                ?.categoryId?.takeIf(String::isNotBlank)
            val similar = if (category != null) repository.getSimilarProducts(category)
                else NetworkResult.Success("", emptyList())
            ensureActive()
            _state.update { it.copy(similar = similar) }
        }
    }

    fun retry() {
        val id = productId ?: return
        if (loadJob?.isActive == true && _state.value.product is NetworkResult.Loading) return
        productId = null
        load(id)
    }
}
