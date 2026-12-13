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
import ir.truelearn.digikala.data.source.CatalogListingScope
import ir.truelearn.digikala.repository.CategoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive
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
    private val listingScope = CatalogListingScope.entries.find { it.name == savedState.get<String>("scope") }
    val productByCategoryList = savedState.getStateFlow("listingId", savedState.get<String>("categoryId").orEmpty())
        .flatMapLatest { id ->
            if (id.isBlank()) flowOf(PagingData.empty())
            else Pager(PagingConfig(pageSize = 5)) {
                ProductByCategoryDataSource(repository, id, listingScope)
            }.flow
        }.cachedIn(viewModelScope)

    private var language: String? = null

    fun selectLanguage(value: String) {
        if (language == value) return
        language = value
        refreshJob?.cancel()
        refreshJob = null
        loadCategories()
    }

    fun loadCategories() {
        if (refreshJob?.isActive == true) return
        val selectedLanguage = language
        refreshJob = viewModelScope.launch {
            _state.value = _state.value.copy(refreshing = true)
            try {
                val result = repository.getSubCategories()
                ensureActive()
                val groups = if (result is NetworkResult.Error && _state.value.groups.data != null)
                    NetworkResult.Error(result.message.orEmpty(), _state.value.groups.data, result.kind)
                else result
                _state.value = CategoryUiState(groups = groups)
            } finally {
                if (selectedLanguage == language) _state.value = _state.value.copy(refreshing = false)
            }
        }
    }

    fun selectCategory(id: String) {
        savedState["listingId"] = id
    }
}
