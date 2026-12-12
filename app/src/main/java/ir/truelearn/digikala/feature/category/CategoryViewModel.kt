package ir.truelearn.digikala.feature.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.category.SubCategory
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.source.ProductByCategoryDataSource
import ir.truelearn.digikala.repository.CategoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryUiState(
    val groups: NetworkResult<SubCategory> = NetworkResult.Loading(),
    val refreshing: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repository: CategoryRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val _state = MutableStateFlow(CategoryUiState())
    val state = _state.asStateFlow()
    private var refreshJob: Job? = null
    val productByCategoryList = savedState.getStateFlow("listingId", "")
        .flatMapLatest { id ->
            if (id.isBlank()) flowOf(PagingData.empty())
            else Pager(PagingConfig(pageSize = 5)) {
                ProductByCategoryDataSource(repository, id)
            }.flow
        }.cachedIn(viewModelScope)

    fun loadCategories() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _state.value = _state.value.copy(refreshing = true)
            try {
                _state.value = CategoryUiState(groups = repository.getSubCategories())
            } finally {
                _state.value = _state.value.copy(refreshing = false)
            }
        }
    }

    fun selectCategory(id: String) {
        savedState["listingId"] = id
    }
}
