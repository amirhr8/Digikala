package ir.truelearn.digikala.data.model.purchase

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject
import javax.inject.Singleton

internal enum class PaymentStage {
    STARTING, AWAITING_CALLBACK, VERIFYING, CONFIRMED, CANCELLED, FAILED, REVIEW_REQUIRED
}

internal data class PendingPayment(
    val orderId: String,
    val toman: Long,
    val rial: String,
    val account: String,
    val merchant: String,
    val authority: String = "",
    val stage: PaymentStage = PaymentStage.STARTING,
    val cartFingerprint: String = "",
) {
    fun accepts(callback: PaymentCallback, account: String, merchant: String): Boolean =
        stage == PaymentStage.AWAITING_CALLBACK && authority == callback.authority &&
            this.account == account && this.merchant == merchant
}

@Singleton
class PendingPaymentStore @Inject constructor(@ApplicationContext context: Context) {
    internal val operationLock = Mutex()
    private val preferences = context.getSharedPreferences("pending_payment", Context.MODE_PRIVATE)

    internal suspend fun read(): PendingPayment? = withContext(Dispatchers.IO) {
        val order = preferences.getString("order", null) ?: return@withContext null
        PendingPayment(
            orderId = order,
            toman = preferences.getLong("toman", 0),
            rial = preferences.getString("rial", "").orEmpty(),
            account = preferences.getString("account", "").orEmpty(),
            merchant = preferences.getString("merchant", "").orEmpty(),
            authority = preferences.getString("authority", "").orEmpty(),
            stage = PaymentStage.entries.firstOrNull { it.name == preferences.getString("stage", null) }
                ?: PaymentStage.REVIEW_REQUIRED,
            cartFingerprint = preferences.getString("cart_fingerprint", "").orEmpty(),
        )
    }

    internal suspend fun save(payment: PendingPayment): Boolean = withContext(Dispatchers.IO) {
        preferences.edit().putString("order", payment.orderId).putLong("toman", payment.toman)
            .putString("rial", payment.rial).putString("account", payment.account)
            .putString("merchant", payment.merchant).putString("authority", payment.authority)
            .putString("stage", payment.stage.name)
            .putString("cart_fingerprint", payment.cartFingerprint).commit()
    }
}
