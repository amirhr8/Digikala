package ir.truelearn.digikala

import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.data.model.product_detail.NewComment
import ir.truelearn.digikala.data.model.product_detail.ProductColor
import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.feature.product.*
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.CommentRepository
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.repository.FavoriteListRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailsPolicyTest {
    @Test
    fun largePriceAndMissingImageUseTheExistingBasketRepresentation() {
        val product = ProductDetail(_id = "p", name = "Fixture", seller = "Seller", price = 3_000_000_000L, discountPercent = 15)
        assertEquals(2_550_000_000L, product.validPrice()?.current)
        val item = requireNotNull(product.purchaseItem("p"))
        assertEquals("p", item.itemId)
        assertEquals(3_000_000_000L, item.price)
        assertEquals(15, item.discountPercent)
        assertEquals("Seller", item.seller)
        assertEquals("", item.image)
        assertEquals(1, item.count)
        assertNull(product.purchaseItem("different"))
        assertNull(ProductDetail(_id = "p").purchaseItem("p"))
        assertNull(product.copy(discountPercent = 101).purchaseItem("p"))
        assertNull(product.copy(price = -1).purchaseItem("p"))
    }

    @Test
    fun restoredSelectionCanOnlyResolveAColorFromTheCurrentProduct() {
        val first = ProductDetail(_id = "first", colors = listOf(ProductColor("old", "Navy", "#112233")))
        val second = ProductDetail(_id = "second", colors = listOf(
            ProductColor("", "Invalid", ""), ProductColor("new", "Rose", "#FFBBC0")))
        assertEquals("old", first.variants().selectedVariant("old")?._id)
        assertEquals("new", second.variants().selectedVariant("old")?._id)
        assertNull(second.copy(colors = null).variants().selectedVariant("old"))
    }

    @Test
    fun rapidAddRequestsOnlyWriteOnceAndWaitForStorage() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val basket = mock(BasketRepository::class.java)
            val favorites = mock(FavoriteListRepository::class.java)
            val quantity = MutableStateFlow(0)
            `when`(basket.getItemsCountInBasket("p")).thenReturn(quantity)
            val product = ProductDetail(_id = "p", price = 3_000_000_000L)
            val item = requireNotNull(product.purchaseItem("p"))
            doAnswer { quantity.value = 1; Unit }.`when`(basket).insertCartItem(item)
            val vm = ProductActionsViewModel(basket, favorites)
            vm.add("wrong", product)
            assertEquals(ProductActionStatus.Idle, vm.basketStatus.value)
            vm.add("p", product)
            vm.add("p", product)
            assertEquals(ProductActionStatus.Saving, vm.basketStatus.value)
            advanceUntilIdle()
            verify(basket, times(1)).insertCartItem(item)
            assertEquals(ProductActionStatus.Saved, vm.basketStatus.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun favoriteOperationDoesNotReportSuccessWithoutAPersistedChange() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val basket = mock(BasketRepository::class.java)
            val favorites = mock(FavoriteListRepository::class.java)
            `when`(favorites.isFavoriteItemExist("p")).thenReturn(flowOf(false))
            val product = ProductDetail(_id = "p", price = 10L)
            val vm = ProductActionsViewModel(basket, favorites)
            vm.changeFavorite("p", product, true)
            vm.changeFavorite("p", product, true)
            advanceUntilIdle()
            verify(favorites, times(1)).addFavoriteItem(requireNotNull(product.favoriteItem("p")))
            assertEquals(ProductActionStatus.Error, vm.favoriteStatus.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun reviewRequiresExistingAcknowledgementAndSuppressesRepeatedWrites() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = mock(CommentRepository::class.java)
            val session = mock(SessionStore::class.java)
            val review = NewComment("synthetic-token", "p", 4, "Title", "Body", "Fixture")
            `when`(repository.setNewComment(review)).thenReturn(NetworkResult.Success("Not accepted", ""))
            val vm = CommentViewModel(repository, session)
            vm.setNewComment(review)
            vm.setNewComment(review)
            advanceUntilIdle()
            verify(repository, times(1)).setNewComment(review)
            assertTrue(vm.newCommentResult.value is NetworkResult.Error)
            assertFalse(vm.submitting.value)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
