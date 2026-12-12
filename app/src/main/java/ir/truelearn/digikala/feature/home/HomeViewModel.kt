package ir.truelearn.digikala.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.home.*
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.HomeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val refreshing: Boolean = false,
    val slider: NetworkResult<List<Slider>> = NetworkResult.Loading(),
    val amazingItems: NetworkResult<List<AmazingItem>> = NetworkResult.Loading(),
    val superMarketItems: NetworkResult<List<AmazingItem>> = NetworkResult.Loading(),
    val banners: NetworkResult<List<Slider>> = NetworkResult.Loading(),
    val categories: NetworkResult<List<MainCategory>> = NetworkResult.Loading(),
    val centerBannerItems: NetworkResult<List<Slider>> = NetworkResult.Loading(),
    val bestSellerItems: NetworkResult<List<StoreProduct>> = NetworkResult.Loading(),
    val mostVisitedItems: NetworkResult<List<StoreProduct>> = NetworkResult.Loading(),
    val mostFavoriteItems: NetworkResult<List<StoreProduct>> = NetworkResult.Loading(),
    val mostDiscountedItems: NetworkResult<List<StoreProduct>> = NetworkResult.Loading(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: HomeRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()
    private var refreshJob: Job? = null

    private var language: String? = null
    private var refreshGeneration = 0

    fun selectLanguage(value: String) {
        if (language == value) return
        language = value
        refreshGeneration++
        refreshJob?.cancel()
        refreshJob = null
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        val generation = ++refreshGeneration
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(refreshing = true) }
            try {
                coroutineScope {
                    launch {
                        val result = repository.getSlider()
                        ensureActive()
                        _state.update { it.copy(slider = result) }
                    }
                    launch {
                        val result = repository.getAmazingItems()
                        ensureActive()
                        _state.update { it.copy(amazingItems = result) }
                    }
                    launch {
                        val result = repository.getAmazingSuperMarketItems()
                        ensureActive()
                        _state.update { it.copy(superMarketItems = result) }
                    }
                    launch {
                        val result = repository.getProposalBanners()
                        ensureActive()
                        _state.update { it.copy(banners = result) }
                    }
                    launch {
                        val result = repository.getCategories()
                        ensureActive()
                        _state.update { it.copy(categories = result) }
                    }
                    launch {
                        val result = repository.getCenterBanners()
                        ensureActive()
                        _state.update { it.copy(centerBannerItems = result) }
                    }
                    launch {
                        val result = repository.getBestSellerItems()
                        ensureActive()
                        _state.update { it.copy(bestSellerItems = result) }
                    }
                    launch {
                        val result = repository.getMostVisitedItems()
                        ensureActive()
                        _state.update { it.copy(mostVisitedItems = result) }
                    }
                    launch {
                        val result = repository.getMostFavoriteItems()
                        ensureActive()
                        _state.update { it.copy(mostFavoriteItems = result) }
                    }
                    launch {
                        val result = repository.getMostDiscountedItems()
                        ensureActive()
                        _state.update { it.copy(mostDiscountedItems = result) }
                    }
                }
            } finally {
                if (generation == refreshGeneration) _state.update { it.copy(refreshing = false) }
            }
        }
    }
}
