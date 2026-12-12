package ir.truelearn.digikala

import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.addressOrigin
import ir.truelearn.digikala.navigation.orderAmount
import ir.truelearn.digikala.navigation.paymentRoute
import ir.truelearn.digikala.navigation.routeId
import org.junit.Assert.*
import org.junit.Test

class RouteArgumentsTest {
    @Test
    fun encodesIndividualPathAndQueryArguments() {
        assertEquals("product_detail_screen/id%2Fwith%20space%3F",
            Screen.ProductDetail.withArgs("id/with space?"))
        assertEquals("webView_screen?url=https%3A%2F%2Fexample.invalid%2F%3Fa%3D1%26b%3D2",
            Screen.WebView.withQuery("url" to "https://example.invalid/?a=1&b=2"))
        assertEquals("confirm_purchase_screen/order%2F1/3000000000?cart=fixture&account=account%3F",
            paymentRoute("order/1", 3_000_000_000, "fixture", "account?"))
    }

    @Test
    fun rejectsInvalidIdsAmountsAndAddressOrigins() {
        assertEquals("fixture", "fixture".routeId())
        assertNull(" ".routeId())
        assertNull("x".repeat(513).routeId())
        assertEquals(-1, "-1".addressOrigin())
        assertNull("-2".addressOrigin())
        assertNull("x".addressOrigin())
        assertEquals(3_000_000_000L, "3000000000".orderAmount())
        assertNull(Long.MAX_VALUE.toString().orderAmount())
        assertNull("0".orderAmount())
    }
}
