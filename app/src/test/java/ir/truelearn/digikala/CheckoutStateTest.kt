package ir.truelearn.digikala

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.data.model.address.UserAddress
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.basket.checkoutFingerprint
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.checkout.CheckoutViewModel
import ir.truelearn.digikala.feature.checkout.createOrder
import ir.truelearn.digikala.repository.AddressRepository
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.repository.CheckoutRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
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
class CheckoutStateTest {
    private val item = CartItem("product", "Fixture", "Shop", 3_000_000_000, 10, "", 2, CartStatus.CURRENT_CART)
    private val first = UserAddress("first address", "", "First", "first-phone", "", "", "account")
    private val selected = first.copy(address = "selected address", name = "Selected", phone = "selected-phone")
    private val token = "fixture-token"

    @Before fun init() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun finish() = Dispatchers.resetMain()

    @Test
    fun selectedAddressAndBasketSnapshotAreUsedForOneSubmission() = runTest {
        val orders = mock(CheckoutRepository::class.java)
        val addresses = mock(AddressRepository::class.java)
        val basket = mock(BasketRepository::class.java)
        val items = MutableStateFlow(listOf(item))
        val session = SessionStore(SessionRegressionTest.MemoryPreferences())

        session.saveLogin(LoginResponse("fixture-phone", "account", "Fixture", "buyer", token), "fixture-password")
        session.setAddressIndex(1)
        `when`(basket.currentCartItems).thenReturn(items)
        `when`(addresses.getUserAddressList(token)).thenReturn(NetworkResult.Success("", listOf(first, selected)))
        `when`(orders.getShippingCost(selected.address)).thenReturn(NetworkResult.Success("", 100))
        val expected = createOrder(selected, listOf(item), 600_000_000, 5_400_000_100, token)
        val response = CompletableDeferred<NetworkResult<String>>()
        `when`(orders.setNewOrder(expected)).doSuspendableAnswer { response.await() }

        val state = CheckoutViewModel(orders, addresses, basket, session, SavedStateHandle())
        try {
            runCurrent()
            assertEquals(selected, state.state.value.address)
            assertEquals(5_400_000_100L, state.state.value.total)
            state.submit()
            state.submit()
            runCurrent()
            assertTrue(state.state.value.submitting)
            items.value = listOf(item.copy(count = 3))
            runCurrent()
            response.complete(NetworkResult.Success("", "order-fixture"))
            runCurrent()
            assertEquals(5_400_000_100L, state.state.value.receipt?.toman)
            assertEquals(listOf(item).checkoutFingerprint(), state.state.value.receipt?.fingerprint)
            verify(orders, times(1)).setNewOrder(expected)
            verify(orders, never()).getShippingCost(first.address)
            state.consumeReceipt(requireNotNull(state.state.value.receipt))
            assertNull(state.state.value.receipt)
        } finally {
            state.viewModelScope.cancel()
        }
    }

    @Test
    fun anInterruptedOrderIsNeverAutomaticallySubmittedAgain() = runTest {
        val orders = mock(CheckoutRepository::class.java)
        val addresses = mock(AddressRepository::class.java)
        val basket = mock(BasketRepository::class.java)
        `when`(basket.currentCartItems).thenReturn(MutableStateFlow(emptyList()))
        val session = SessionStore(SessionRegressionTest.MemoryPreferences())
        val viewModel = CheckoutViewModel(orders, addresses, basket, session,
            SavedStateHandle(mapOf("checkoutInFlight" to true)))
        try {
            runCurrent()
            viewModel.submit()
            runCurrent()
            assertTrue(viewModel.state.value.reviewRequired)
            verifyNoInteractions(orders)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
