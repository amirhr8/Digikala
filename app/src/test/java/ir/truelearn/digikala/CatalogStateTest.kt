package ir.truelearn.digikala

import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.product.ProductDetailViewModel
import ir.truelearn.digikala.repository.ProductDetailRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.doSuspendableAnswer

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogStateTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsOnlyTheCurrentProductAndDeduplicatesTheSameRoute() = runTest {
        val repository = mock(ProductDetailRepository::class.java)
        val old = CompletableDeferred<NetworkResult<ProductDetail>>()
        `when`(repository.getProductById("old")).doSuspendableAnswer { old.await() }
        `when`(repository.getProductById("new")).thenReturn(
            NetworkResult.Success("fixture", ProductDetail(_id = "new", categoryId = "category")),
        )
        `when`(repository.getSimilarProducts("category")).thenReturn(NetworkResult.Success("", emptyList()))
        val viewModel = ProductDetailViewModel(repository)
        viewModel.load("old")
        runCurrent()
        assertTrue(viewModel.state.value.product is NetworkResult.Loading)
        viewModel.load("new")
        viewModel.load("new")
        runCurrent()
        old.complete(NetworkResult.Success("fixture", ProductDetail(_id = "old")))
        runCurrent()
        assertEquals("new", viewModel.state.value.product.data?._id)
        assertEquals(emptyList<Any>(), viewModel.state.value.similar.data)
        verify(repository, times(1)).getProductById("new")
        verify(repository, times(1)).getSimilarProducts("category")
    }
}
