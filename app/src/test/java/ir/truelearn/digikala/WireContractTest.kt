package ir.truelearn.digikala

import com.google.gson.JsonParser
import ir.truelearn.digikala.data.model.address.AddAddressRequest
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.checkout.ConfirmPurchase
import ir.truelearn.digikala.data.model.checkout.OrderDetail
import ir.truelearn.digikala.data.model.prfile.LoginRequest
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.model.prfile.SetUserNameRequest
import ir.truelearn.digikala.data.model.product_detail.NewComment
import ir.truelearn.digikala.data.model.purchase.PaymentRequest
import ir.truelearn.digikala.data.model.purchase.PaymentVerificationRequest
import ir.truelearn.digikala.data.remote.CheckoutApiInterface
import ir.truelearn.digikala.data.remote.AddressApiInterface
import ir.truelearn.digikala.data.remote.CommentApiInterface
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.remote.ProductDetailApiInterface
import ir.truelearn.digikala.data.remote.ProfileApiInterface
import ir.truelearn.digikala.data.remote.PurchaseApiInterface
import ir.truelearn.digikala.di.NetworkModule
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.util.Constants
import kotlinx.coroutines.test.runTest
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.net.InetAddress
import org.junit.Assert.*
import org.junit.Test

class WireContractTest {
    @Test
    fun loginSerializesCredentialsAndDeserializesSession() = runTest {
        val wire = Wire("""{"message":"ok","success":true,"data":{"phone":"fixture-phone","id":"u1","name":"Fixture","role":"buyer","token":"session-fixture"}}""")
        val result = ProfileRepository(wire.storefront.create(ProfileApiInterface::class.java))
            .login(LoginRequest("fixture-phone", "fixture-password"))

        assertTrue(result is NetworkResult.Success)
        assertEquals(LoginResponse("fixture-phone", "u1", "Fixture", "buyer", "session-fixture"), result.data)
        wire.assertStorefrontHeaders()
        wire.assertJsonPost("/api/v1/login", """{"phone":"fixture-phone","password":"fixture-password"}""")
    }

    @Test
    fun rejectedLoginAndMalformedJsonAreReportedAsErrors() = runTest {
        val input = LoginRequest("fixture-phone", "fixture-password")
        val rejected = Wire("""{"message":"invalid credentials","success":false}""", code = 401)
        val invalid = ProfileRepository(rejected.storefront.create(ProfileApiInterface::class.java)).login(input)
        assertTrue(invalid is NetworkResult.Error)
        assertTrue(invalid.message.orEmpty().contains("401"))
        assertNull(invalid.data)

        val malformed = Wire("{")
        val failed = ProfileRepository(malformed.storefront.create(ProfileApiInterface::class.java)).login(input)
        assertTrue(failed is NetworkResult.Error)
        assertNull(failed.data)
    }

    @Test
    fun orderHistoryUsesEncodedQueryTokenAndCanReturnAnEmptyList() = runTest {
        val wire = Wire("""{"message":"ok","success":true,"data":[]}""")
        val result = ProfileRepository(wire.storefront.create(ProfileApiInterface::class.java)).getUserOrders("fixture +/&")
        assertTrue(result is NetworkResult.Success)
        assertEquals(emptyList<Any>(), result.data)
        wire.assertStorefrontHeaders()
        assertEquals("GET", wire.request.method)
        assertEquals("/api/v1/getUserOrders", wire.request.url.encodedPath)
        assertEquals(setOf("token"), wire.request.url.queryParameterNames)
        assertEquals("fixture +/&", wire.request.url.queryParameter("token"))
        assertNull(wire.request.body)
    }

    @Test
    fun productDetailAcceptsExplicitNullAndAbsentOptionalFields() = runTest {
        val wire = Wire("""{"message":"ok","success":true,"data":{"_id":"p1","price":3000000000,"name":null}}""")
        val product = wire.storefront.create(ProductDetailApiInterface::class.java)
            .getProductById("p1").body()!!.data
        assertEquals("p1", product._id)
        assertEquals(3_000_000_000L, product.price)
        assertNull(product.name)
        assertNull(product.colors)
    }

    @Test
    fun profileAddressAndCommentWritesKeepSessionTokenInJson() = runTest {
        val success = """{"message":"ok","success":true,"data":"saved"}"""
        val profile = Wire(success)
        profile.storefront.create(ProfileApiInterface::class.java)
            .setUserName(SetUserNameRequest("session-fixture", "Fixture"))
        profile.assertJsonPost("/api/v1/setUserName", """{"token":"session-fixture","name":"Fixture"}""")

        val address = Wire(success)
        address.storefront.create(AddressApiInterface::class.java)
            .saveUserAddress(AddAddressRequest("session-fixture", "Unit 1", "00123", "fixture-phone", "Fixture"))
        address.assertJsonPost("/api/v1/saveUserAddress",
            """{"token":"session-fixture","address":"Unit 1","postalCode":"00123","phone":"fixture-phone","name":"Fixture"}""")

        val comment = Wire(success)
        comment.storefront.create(CommentApiInterface::class.java)
            .setNewComment(NewComment("session-fixture", "p1", 4, "Title", "Comment", "Fixture"))
        comment.assertJsonPost("/api/v1/setNewComment",
            """{"token":"session-fixture","productId":"p1","star":4,"title":"Title","description":"Comment","userName":"Fixture"}""")
    }

    @Test
    fun checkoutSerializesShippingOrderAndConfirmation() = runTest {
        val shipping = Wire("""{"message":"ok","success":true,"data":50}""")
        val cost = shipping.storefront.create(CheckoutApiInterface::class.java).getShippingCost("Unit 1 & 2")
        assertEquals(50, cost.body()!!.data)
        assertEquals("GET", shipping.request.method)
        assertEquals("/api/v1/getShippingCost", shipping.request.url.encodedPath)
        assertEquals("Unit 1 & 2", shipping.request.url.queryParameter("address"))

        val order = Wire("""{"message":"ok","success":true,"data":"order-fixture"}""")
        val item = CartItem("p1", "Fixture item", "Fixture seller", 100, 10, "", 2, CartStatus.CURRENT_CART)
        val created = order.storefront.create(CheckoutApiInterface::class.java)
            .setNewOrder(OrderDetail("session-fixture", "Unit 1", 20, 230, "Fixture", "fixture-phone", listOf(item)))
        assertEquals("order-fixture", created.body()!!.data)
        order.assertJsonPost("/api/v1/setNewOrder", """
            {"token":"session-fixture","orderAddress":"Unit 1","orderTotalDiscount":20,"orderTotalPrice":230,
             "orderUserName":"Fixture","orderUserPhone":"fixture-phone","orderProducts":[
               {"itemId":"p1","name":"Fixture item","seller":"Fixture seller","price":100,
                "discountPercent":10,"image":"","count":2,"cartStatus":"CURRENT_CART"}]}
        """)

        val confirmation = Wire("""{"message":"ok","success":true,"data":"confirmed"}""")
        confirmation.storefront.create(CheckoutApiInterface::class.java)
            .confirmPurchase(ConfirmPurchase("order-fixture", "session-fixture", "3000000000"))
        confirmation.assertJsonPost("/api/v1/confirmPurchase",
            """{"orderId":"order-fixture","token":"session-fixture","transactionId":"3000000000"}""")
    }

    @Test
    fun paymentRequestsUseGatewayJsonWithoutStorefrontHeaders() = runTest {
        val start = Wire("""{"data":{"authority":"authority-fixture","fee":0,"fee_type":"fixture","code":100,"message":"ok"},"errors":[]}""")
        val started = start.payment.create(PurchaseApiInterface::class.java)
            .startPurchase(PaymentRequest("merchant-fixture", "2300", "truelearn://digikala", "Fixture"))
        assertEquals("authority-fixture", started.body()!!.data.authority)
        start.assertGatewayHeaders()
        start.assertJsonPost("/pg/v4/payment/request.json",
            """{"merchant_id":"merchant-fixture","amount":"2300","callback_url":"truelearn://digikala","description":"Fixture"}""")

        val verify = Wire("""{"data":{"code":100,"message":"Paid","ref_id":3000000000,"wages":[],"fee":0},"errors":[]}""")
        val verified = verify.payment.create(PurchaseApiInterface::class.java)
            .verifyPurchase(PaymentVerificationRequest("merchant-fixture", "authority-fixture", "2300"))
        assertEquals(3_000_000_000L, verified.body()!!.data.ref_id)
        verify.assertGatewayHeaders()
        verify.assertJsonPost("/pg/v4/payment/verify.json",
            """{"merchant_id":"merchant-fixture","authority":"authority-fixture","amount":"2300"}""")
    }

    @Test
    fun gatewayHttpRejectionDoesNotDeserializeAsPaymentSuccess() = runTest {
        val wire = Wire("""{"data":[],"errors":{"code":-50,"message":"Fixture rejection"}}""", code = 422)
        val response = wire.payment.create(PurchaseApiInterface::class.java)
            .verifyPurchase(PaymentVerificationRequest("merchant-fixture", "authority-fixture", "2300"))
        assertEquals(422, response.code())
        assertFalse(response.isSuccessful)
        assertNull(response.body())
        assertTrue(response.errorBody()!!.use { it.string() }.contains("Fixture rejection"))
    }

    private class Wire(json: String, code: Int = 200) {
        lateinit var request: Request
            private set

        init {
            check(Constants.API_KEY.isEmpty()) { "Run the wire tests with blank client configuration." }
        }

        private val client = NetworkModule.createOkHttp { Constants.PERSIAN_LANG }.newBuilder()
            .dns(object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    error("The wire tests must never resolve an external host")
            })
            .addInterceptor { chain ->
                request = chain.request()
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                    .code(code).message("Fixture response")
                    .body(json.toResponseBody("application/json".toMediaType())).build()
            }.build()
        val storefront = NetworkModule.provideRetrofit(client)
        val payment = NetworkModule.providePurchaseRetrofit(client)

        fun assertStorefrontHeaders() {
            assertEquals("https", request.url.scheme)
            assertEquals("truelearn-digikala.iran.liara.run", request.url.host)
            assertEquals(listOf(""), request.headers("x-api-key"))
            assertEquals(listOf(Constants.PERSIAN_LANG), request.headers("lang"))
            assertNull(request.header("Authorization"))
        }

        fun assertGatewayHeaders() {
            assertEquals("https", request.url.scheme)
            assertEquals("api.zarinpal.com", request.url.host)
            assertNull(request.header("x-api-key"))
            assertNull(request.header("lang"))
            assertNull(request.header("Authorization"))
        }

        fun assertJsonPost(path: String, expected: String) {
            assertEquals("POST", request.method)
            assertEquals(path, request.url.encodedPath)
            assertNull(request.url.query)
            val body = checkNotNull(request.body)
            assertEquals("application/json; charset=UTF-8".toMediaType(), body.contentType())
            val buffer = Buffer()
            body.writeTo(buffer)
            assertEquals(JsonParser.parseString(expected), JsonParser.parseString(buffer.readUtf8()))
        }
    }
}
