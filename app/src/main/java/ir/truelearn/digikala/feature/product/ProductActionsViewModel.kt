package ir.truelearn.digikala.feature.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.model.prfile.FavItem
import ir.truelearn.digikala.data.model.product_detail.ProductColor
import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.data.model.product_detail.primaryImage
import ir.truelearn.digikala.data.model.product_detail.toBasketItem
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.repository.FavoriteListRepository
import ir.truelearn.digikala.util.DigitHelper
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class ProductPrice(val current: Long, val original: Long?, val discount: Int?)

internal fun ProductDetail.validPrice(): ProductPrice? {
    val original = price ?: return null
    val current = DigitHelper.applyDiscount(original, discountPercent ?: 0) ?: return null
    return ProductPrice(current, original.takeIf { current < it }, discountPercent?.takeIf { current < original })
}

internal fun ProductDetail.variants(): List<ProductColor> =
    colors.orEmpty().filterNotNull().filter { !it._id.isNullOrBlank() }.distinctBy { it._id }

internal fun List<ProductColor>.selectedVariant(id: String?): ProductColor? =
    firstOrNull { it._id == id } ?: firstOrNull()

internal fun ProductDetail.purchaseItem(activeId: String) =
    takeIf { _id == activeId && activeId.isNotBlank() && validPrice() != null }?.toBasketItem()

internal fun ProductDetail.favoriteItem(activeId: String): FavItem? =
    takeIf { _id == activeId && activeId.isNotBlank() && validPrice() != null }?.let {
        FavItem(activeId, discountPercent ?: 0, primaryImage(), name.orEmpty(), price ?: return null,
            seller.orEmpty(), star ?: 0.0)
    }

internal enum class ProductActionStatus { Idle, Saving, Saved, Error }

@HiltViewModel
class ProductActionsViewModel @Inject constructor(
    private val basket: BasketRepository,
    private val favorites: FavoriteListRepository,
) : ViewModel() {
    private val _basketStatus = MutableStateFlow(ProductActionStatus.Idle)
    internal val basketStatus = _basketStatus.asStateFlow()
    private val _favoriteStatus = MutableStateFlow(ProductActionStatus.Idle)
    internal val favoriteStatus = _favoriteStatus.asStateFlow()

    fun quantity(id: String): Flow<Int?> =
        basket.getItemsCountInBasket(id).map<Int, Int?> { it }.catch { emit(null) }

    fun favorite(id: String): Flow<Boolean?> =
        favorites.isFavoriteItemExist(id).map<Boolean, Boolean?> { it }.catch { emit(null) }

    fun add(activeId: String, product: ProductDetail) {
        val item = product.purchaseItem(activeId) ?: return
        persist(_basketStatus) {
            if (basket.getItemsCountInBasket(activeId).first() <= 0) basket.insertCartItem(item)
            basket.getItemsCountInBasket(activeId).first() > 0
        }
    }

    fun changeFavorite(activeId: String, product: ProductDetail, selected: Boolean) {
        if (activeId.isBlank() || product._id != activeId) return
        val item = if (selected) product.favoriteItem(activeId) ?: return else null
        persist(_favoriteStatus) {
            if (item != null && !favorites.isFavoriteItemExist(activeId).first()) {
                favorites.addFavoriteItem(item)
            } else if (!selected) {
                favorites.allFavoriteItems.first().firstOrNull { it.id == activeId }?.let {
                    favorites.removeFavoriteItem(it)
                }
            }
            favorites.isFavoriteItemExist(activeId).first() == selected
        }
    }

    private fun persist(status: MutableStateFlow<ProductActionStatus>, write: suspend () -> Boolean) {
        val before = status.value
        if (before == ProductActionStatus.Saving || !status.compareAndSet(before, ProductActionStatus.Saving)) return
        viewModelScope.launch {
            status.value = try {
                if (write()) ProductActionStatus.Saved else ProductActionStatus.Error
            } catch (cancelled: CancellationException) {
                status.value = ProductActionStatus.Idle
                throw cancelled
            } catch (_: Exception) {
                ProductActionStatus.Error
            }
        }
    }
}
