package ir.truelearn.digikala.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.core.session.sessionValue
import ir.truelearn.digikala.data.model.checkout.ConfirmPurchase
import ir.truelearn.digikala.data.model.purchase.*
import ir.truelearn.digikala.repository.BasketRepository
import ir.truelearn.digikala.repository.CheckoutRepository
import ir.truelearn.digikala.repository.PurchaseRepository
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.util.Money
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class PurchaseViewModel @Inject constructor(
    private val repository: PurchaseRepository,
    private val checkout: CheckoutRepository,
    private val basket: BasketRepository,
    private val sessionStore: SessionStore,
    private val store: PendingPaymentStore,
) : ViewModel() {
    private val _payment = MutableStateFlow<PendingPayment?>(null)
    internal val payment = _payment.asStateFlow()
    private val _browserAuthority = MutableStateFlow<String?>(null)
    internal val browserAuthority = _browserAuthority.asStateFlow()
    private val _returnedOrder = MutableStateFlow<PendingPayment?>(null)
    internal val returnedOrder = _returnedOrder.asStateFlow()

    internal fun startPurchase(orderId: String, toman: Long, cartFingerprint: String, expectedAccount: String) = viewModelScope.launch {
        store.operationLock.withLock {
            val current = store.read()
            if (current?.orderId == orderId) {
                if (current.account != account()) {
                    _payment.value = PendingPayment(orderId, toman, "", "", "", stage = PaymentStage.FAILED)
                    return@withLock
                }
                _payment.value = when (current.stage) {
                    PaymentStage.STARTING, PaymentStage.VERIFYING ->
                        current.copy(stage = PaymentStage.REVIEW_REQUIRED)
                    else -> current
                }
                return@withLock
            }

            val merchant = Constants.ZARINPAL_MERCHANT_ID
            val orderAmount = Money.toRial(toman)
            val account = account()
            val pending = PendingPayment(orderId, toman, orderAmount?.toString().orEmpty(),
                account.orEmpty(), merchantFingerprint(merchant), cartFingerprint = cartFingerprint)
            if (merchant.isBlank() || account == null || account != expectedAccount || token() == null || orderId.isBlank() ||
                orderAmount == null || orderAmount <= 0 ||
                current?.stage in setOf(PaymentStage.AWAITING_CALLBACK, PaymentStage.STARTING, PaymentStage.VERIFYING)
            ) {
                _payment.value = pending.copy(stage = PaymentStage.FAILED)
                return@withLock
            }
            if (!record(pending)) return@withLock
            try {
                val response = repository.startPurchase(PaymentRequest(
                    merchant_id = merchant, amount = pending.rial, callback_url = PAYMENT_CALLBACK_URL,
                    description = "خرید تستی از دیجی کالا",
                ))
                val authority: String? = response?.data?.takeIf { it.code == 100 }?.authority
                if (authority == null || !isPaymentAuthority(authority) || account() != account) {
                    record(pending.copy(stage = PaymentStage.FAILED))
                } else if (record(pending.copy(authority = authority, stage = PaymentStage.AWAITING_CALLBACK))) {
                    _browserAuthority.value = authority
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                record(pending.copy(stage = PaymentStage.REVIEW_REQUIRED))
            }
        }
    }

    internal fun receiveCallback(callback: PaymentCallback) = viewModelScope.launch {
        store.operationLock.withLock {
            val pending = store.read() ?: return@withLock
            val merchant = Constants.ZARINPAL_MERCHANT_ID
            val session = sessionStore.persistedIdentity()
            val account = session[SessionStore.USER_ID_KEY].sessionValue() ?: return@withLock
            val token = session[SessionStore.USER_TOKEN_KEY].sessionValue() ?: return@withLock
            if (merchant.isBlank() || !pending.accepts(callback, account, merchantFingerprint(merchant))) return@withLock
            _browserAuthority.value = null
            val next = pending.copy(stage = if (callback.paid) PaymentStage.VERIFYING else PaymentStage.CANCELLED)
            if (!record(next)) return@withLock
            _returnedOrder.value = next
            if (!callback.paid) return@withLock
            try {
                val confirmed = confirmReturnedPayment(
                    verify = {
                        repository.verifyPurchase(PaymentVerificationRequest(
                            merchant_id = merchant, authority = pending.authority, amount = pending.rial,
                        ))
                    },
                    confirm = { reference ->
                        account() == account && checkout.confirmVerifiedPurchase(
                            ConfirmPurchase(token = token, transactionId = reference.toString(), orderId = pending.orderId)
                        )
                    },
                )
                if (confirmed) {
                    if (record(pending.copy(stage = PaymentStage.CONFIRMED)) && account() == account) {
                        basket.clearPurchasedCart(pending.cartFingerprint)
                    }
                } else {
                    record(pending.copy(stage = PaymentStage.REVIEW_REQUIRED))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (_payment.value?.stage != PaymentStage.CONFIRMED) {
                    record(pending.copy(stage = PaymentStage.REVIEW_REQUIRED))
                }
            }
        }
    }

    internal fun consumeReturn() { _returnedOrder.value = null }

    internal fun browserOpened() { _browserAuthority.value = null }

    internal fun abandon(orderId: String) = viewModelScope.launch {
        store.operationLock.withLock {
            val pending = store.read()
            if (pending?.orderId == orderId && pending.stage == PaymentStage.AWAITING_CALLBACK) {
                _browserAuthority.value = null
                record(pending.copy(stage = PaymentStage.REVIEW_REQUIRED))
            }
        }
    }

    private suspend fun record(payment: PendingPayment): Boolean {
        val saved = store.save(payment)
        _payment.value = if (saved) payment else payment.copy(stage = PaymentStage.REVIEW_REQUIRED)
        return saved
    }

    private suspend fun account() = sessionStore.persistedIdentity()[SessionStore.USER_ID_KEY].sessionValue()

    private suspend fun token() = sessionStore.persistedIdentity()[SessionStore.USER_TOKEN_KEY].sessionValue()
}

private fun merchantFingerprint(merchant: String): String =
    MessageDigest.getInstance("SHA-256").digest(merchant.toByteArray()).joinToString("") { "%02x".format(it) }
