package ir.truelearn.digikala.data.model.purchase

import java.net.URI

internal const val PAYMENT_CALLBACK_URL = "truelearn://digikala"

internal data class PaymentCallback(val authority: String, val paid: Boolean) {
    companion object {
        fun parse(url: String): PaymentCallback? {
            val uri = runCatching { URI(url) }.getOrNull() ?: return null
            if (uri.scheme != "truelearn" || uri.rawAuthority != "digikala" ||
                !uri.rawPath.isNullOrEmpty() || uri.rawFragment != null
            ) return null
            val parameters = uri.rawQuery?.split('&') ?: return null
            if (parameters.size != 2) return null
            val values = parameters.associate { it.substringBefore('=') to it.substringAfter('=', "") }
            val authority = values["Authority"]?.takeIf(::isPaymentAuthority) ?: return null
            return when (values["Status"]) {
                "OK" -> PaymentCallback(authority, true)
                "NOK" -> PaymentCallback(authority, false)
                else -> null
            }
        }
    }
}

internal fun isPaymentAuthority(value: String): Boolean =
    value.length == 36 && value.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' }


internal suspend fun confirmReturnedPayment(
    verify: suspend () -> PaymentVerificationResponse?,
    confirm: suspend (Long) -> Boolean,
): Boolean {
    val reference = verify().paymentReference() ?: return false
    return confirm(reference)
}

internal fun PaymentVerificationResponse?.paymentReference(): Long? =
    this?.data?.takeIf { it.code == 100 || it.code == 101 }?.ref_id?.takeIf { it > 0 }
