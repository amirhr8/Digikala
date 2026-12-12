package ir.truelearn.digikala.repository

import ir.truelearn.digikala.data.model.checkout.ConfirmPurchase
import ir.truelearn.digikala.data.model.checkout.OrderDetail
import ir.truelearn.digikala.data.remote.*
import javax.inject.Inject

class CheckoutRepository @Inject constructor(private val api: CheckoutApiInterface) : BaseApiResponse() {

    suspend fun getShippingCost(address: String): NetworkResult<Int> =
        safeApiCall {
           api.getShippingCost(address)
        }


    suspend fun setNewOrder(cartOrderDetail: OrderDetail): NetworkResult<String> =
        safeApiCall(requireSuccess = true) { api.setNewOrder(cartOrderDetail) }

    suspend fun confirmVerifiedPurchase(confirmPurchase: ConfirmPurchase): Boolean {
        val response = api.confirmPurchase(confirmPurchase)
        return response.isSuccessful && response.body()?.success == true
    }
}
