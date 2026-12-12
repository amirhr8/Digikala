package ir.truelearn.digikala.feature.checkout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.feature.basket.BasketSnapshot
import ir.truelearn.digikala.data.model.address.UserAddress
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.checkoutFingerprint
import ir.truelearn.digikala.data.model.checkout.OrderDetail
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.repository.AddressRepository
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.repository.CheckoutRepository
import ir.truelearn.digikala.util.Money
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckoutReceipt(val orderId: String, val toman: Long, val fingerprint: String, val account: String)

data class CheckoutUiState(
    val cart: BasketSnapshot? = null,
    val address: UserAddress? = null,
    val addressIndex: Int = 0,
    val shipping: Int? = null,
    val loadingAddress: Boolean = true,
    val submitting: Boolean = false,
    val receipt: CheckoutReceipt? = null,
    val reviewRequired: Boolean = false,
    val shippingFailed: Boolean = false,
    val orderFailed: Boolean = false,
) {
    val total: Long? get() {
        val payable = cart?.totals?.payablePrice ?: return null
        val shippingAmount = shipping ?: return null
        return Money.add(payable, shippingAmount.toLong())?.takeIf { it > 0 && Money.toRial(it) != null }
    }

    val canSubmit get() = total != null && !cart?.items.isNullOrEmpty() &&
        address != null && !submitting && receipt == null && !reviewRequired
}

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val repository: CheckoutRepository,
    private val addressRepository: AddressRepository,
    basketRepository: BasketRepository,
    private val session: SessionStore,
    private val saved: SavedStateHandle,
) : ViewModel() {
    private val restoredReceipt = saved.get<ArrayList<String>>("checkoutReceipt")?.let { fields ->
        if (fields.size != 4) null else fields[1].toLongOrNull()?.let { CheckoutReceipt(fields[0], it, fields[2], fields[3]) }
    }
    private val _state = MutableStateFlow(CheckoutUiState(
        receipt = restoredReceipt,
        reviewRequired = saved.get<Boolean>("checkoutInFlight") == true && restoredReceipt == null,
    ))
    val state = _state.asStateFlow()
    private var submission: Job? = null
    private var pricedSession: Pair<String?, Int?>? = null

    init {
        viewModelScope.launch {
            basketRepository.currentCartItems.collect { items ->
                _state.update { it.copy(cart = BasketSnapshot(items, Money.cartDetails(items))) }
            }
        }
        viewModelScope.launch {
            session.state.map { it.token to it.addressIndex }.distinctUntilChanged().collectLatest { selection ->
                pricedSession = null
                val (token, preferredIndex) = selection
                _state.update { it.copy(address = null, shipping = null, loadingAddress = token != null, shippingFailed = false) }
                if (token == null) return@collectLatest
                val listResult = addressRepository.getUserAddressList(token)
                ensureActive()
                val addresses = listResult.data.orEmpty()
                val index = preferredIndex?.takeIf { it in addresses.indices } ?: 0
                val selected = addresses.getOrNull(index)
                _state.update { it.copy(address = selected, addressIndex = index) }
                if (selected == null) {
                    _state.update { it.copy(loadingAddress = false, shippingFailed = listResult is NetworkResult.Error) }
                    return@collectLatest
                }

                val shipping = repository.getShippingCost(selected.address)
                ensureActive()
                pricedSession = selection
                _state.update {
                    it.copy(
                        shipping = shipping.data?.takeIf { amount -> amount >= 0 },
                        loadingAddress = false,
                        shippingFailed = shipping !is NetworkResult.Success || shipping.data == null || shipping.data < 0,
                    )
                }
            }
        }
    }

    fun submit() {
        if (submission?.isActive == true) return
        val snapshot = _state.value
        val identity = session.state.value
        val token = identity.token ?: return
        val account = identity.account ?: return
        val address = snapshot.address ?: return
        val cart = snapshot.cart ?: return
        val amount = snapshot.total ?: return
        if (!snapshot.canSubmit || pricedSession != (token to identity.addressIndex)) return
        val order = createOrder(address, cart.items, cart.totals?.totalDiscount ?: return, amount, token)
        val fingerprint = cart.items.checkoutFingerprint()
        saved["checkoutInFlight"] = true
        _state.update { it.copy(submitting = true, orderFailed = false) }
        submission = viewModelScope.launch {
            val result = repository.setNewOrder(order)
            ensureActive()
            val id = result.data?.takeIf(String::isNotBlank)
            if (result is NetworkResult.Success && id != null && session.state.value.account == account) {
                val receipt = CheckoutReceipt(id, amount, fingerprint, account)
                saved["checkoutReceipt"] = arrayListOf(receipt.orderId, receipt.toman.toString(), receipt.fingerprint, receipt.account)
                _state.update { it.copy(receipt = receipt) }
            } else {
                val definitiveRejection = (result as? NetworkResult.Error)?.kind ==
                    ir.truelearn.digikala.data.remote.FailureKind.BusinessRule
                _state.update { it.copy(orderFailed = definitiveRejection, reviewRequired = !definitiveRejection) }
                if (definitiveRejection) saved["checkoutInFlight"] = false
            }
            _state.update { it.copy(submitting = false) }
        }
    }

    fun consumeReceipt(receipt: CheckoutReceipt) {
        if (_state.value.receipt != receipt) return
        saved.remove<ArrayList<String>>("checkoutReceipt")
        saved["checkoutInFlight"] = false
        _state.update { it.copy(receipt = null) }
    }
}

internal fun createOrder(address: UserAddress, items: List<CartItem>, discount: Long, amount: Long, token: String) =
    OrderDetail(
        orderAddress = address.address, orderProducts = items, orderTotalDiscount = discount, orderTotalPrice = amount,
        orderUserPhone = address.phone, orderUserName = address.name, token = token,
    )
