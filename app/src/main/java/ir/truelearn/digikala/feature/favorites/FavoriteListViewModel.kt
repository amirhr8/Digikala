package ir.truelearn.digikala.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.prfile.FavItem
import ir.truelearn.digikala.repository.FavoriteListRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteListViewModel @Inject constructor(
    private val repository: FavoriteListRepository
) : ViewModel() {

    val allFavoriteItems = repository.allFavoriteItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addFavoriteItem(favItem: FavItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addFavoriteItem(favItem)
        }
    }

    fun removeFavoriteItem(favItem: FavItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFavoriteItem(favItem)
        }
    }

    fun clearFavoriteList() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearFavoriteList()
        }
    }

    fun isFavoriteItemExist(itemId: String): Flow<Boolean> =
        repository.isFavoriteItemExist(itemId)


}