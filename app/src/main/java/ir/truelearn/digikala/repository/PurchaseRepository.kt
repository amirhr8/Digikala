package ir.truelearn.digikala.repository


import ir.truelearn.digikala.data.model.purchase.PaymentRequest
import ir.truelearn.digikala.data.model.purchase.PaymentResponse
import ir.truelearn.digikala.data.model.purchase.PaymentVerificationRequest
import ir.truelearn.digikala.data.model.purchase.PaymentVerificationResponse
import ir.truelearn.digikala.data.remote.PurchaseApiInterface
import retrofit2.HttpException
import javax.inject.Inject

class PurchaseRepository @Inject constructor(
    private val api: PurchaseApiInterface
) {

    suspend fun startPurchase(paymentRequest: PaymentRequest): PaymentResponse? {
        val response = api.startPurchase(paymentRequest)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body()
    }

    suspend fun verifyPurchase(paymentVerificationRequest: PaymentVerificationRequest): PaymentVerificationResponse? {
        val response = api.verifyPurchase(paymentVerificationRequest)
        if (!response.isSuccessful) throw HttpException(response)
        return response.body()
    }
}
