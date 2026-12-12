package ir.truelearn.digikala.feature.basket

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.basket.CartDetails
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.category.SubCategory
import ir.truelearn.digikala.data.model.home.AmazingItem
import ir.truelearn.digikala.data.model.home.MainCategory
import ir.truelearn.digikala.data.model.home.Slider
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.repository.CategoryRepository
import ir.truelearn.digikala.repository.HomeRepository
import ir.truelearn.digikala.feature.basket.BasketScreenState
import ir.truelearn.digikala.util.Money
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject


data class BasketSnapshot(val items: List<CartItem>, val totals: CartDetails?)

@HiltViewModel
class BasketViewModel @Inject constructor(private val repository: BasketRepository) : ViewModel() {


    private val _suggested = MutableStateFlow<NetworkResult<List<StoreProduct>>>(NetworkResult.Loading())
    val suggestedList = _suggested.asStateFlow()
    private var suggestionsJob: Job? = null

    val currentCart = repository.currentCartItems
        .map { items -> BasketSnapshot(items, Money.cartDetails(items)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val nextCartItems = repository.nextCartItems
        .map<List<CartItem>, BasketScreenState<List<CartItem>>> { BasketScreenState.Success(it) }
        .catch { emit(BasketScreenState.Error(IllegalStateException("Basket unavailable"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BasketScreenState.Loading)

    val currentCartItemsCount = repository.currentCartItemsCount
    val nextCartItemsCount = repository.nextCartItemsCount

    fun getSuggestedItems() {
        if (suggestionsJob?.isActive == true || _suggested.value is NetworkResult.Success) return
        suggestionsJob = viewModelScope.launch { _suggested.value = repository.getSuggestedItems() }
    }

    fun insertCartItem(item: CartItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertCartItem(item)
        }
    }


    fun removeCartItem(item: CartItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFromCart(item)
        }
    }

    fun deleteAllItems() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAllItems()
        }
    }

    fun changeCartItemCount(id: String, newCount: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.changeCartItemCount(id, newCount)
        }
    }

    fun changeCartItemStatus(id: String, newStatus: CartStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.changeCartItemStatus(id, newStatus)
        }
    }

    fun getItemsCountInBasket(itemId: String): Flow<Int> =
        repository.getItemsCountInBasket(itemId)

    fun isItemExistInBasket(itemId: String): Flow<Boolean> =
        repository.isItemExistInBasket(itemId)

}