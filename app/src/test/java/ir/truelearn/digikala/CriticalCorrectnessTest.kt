package ir.truelearn.digikala

import ir.truelearn.digikala.data.model.product_detail.ProductDetail
import ir.truelearn.digikala.data.model.product_detail.SliderImage
import ir.truelearn.digikala.data.model.product_detail.primaryImage
import ir.truelearn.digikala.data.model.product_detail.toBasketItem
import ir.truelearn.digikala.data.model.purchase.*
import ir.truelearn.digikala.ui.screens.home.isTrustedStorefrontUrl
import ir.truelearn.digikala.util.DigitHelper
import ir.truelearn.digikala.util.Money
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CriticalCorrectnessTest {
    private val authority = "A".repeat(36)

    @Test
    fun imageFreeProductRetainsIdentityAndCanBeAddedToBasket() {
        for (images in listOf(null, emptyList(), listOf(SliderImage("image", "", "product")))) {
            val product = ProductDetail(_id = "product", price = 3_000_000_000, imageSlider = images)
            assertEquals("", product.primaryImage())
            assertEquals("product", product.toBasketItem().itemId)
            assertEquals("", product.toBasketItem().image)
            assertEquals(3_000_000_000L, product.toBasketItem().price)
            assertEquals(1, product.toBasketItem().count)
        }
    }

    @Test
    fun primaryImageUsesFirstAvailableImage() {
        val image = "https://example.invalid/item.png"
        val product = ProductDetail(imageSlider = listOf(
            SliderImage("empty", "", "product"),
            SliderImage("available", image, "product"),
        ))
        assertEquals(image, product.primaryImage())
    }

    @Test
    fun priceDisplaySupportsLongAndPersianDigits() {
        assertEquals("۰", DigitHelper.digitByLocateAndSeparator("0"))
        assertEquals("۱۲۳,۴۵۶", DigitHelper.digitByLocateAndSeparator("123456"))
        assertEquals("۲,۱۴۷,۴۸۳,۶۴۷", DigitHelper.digitByLocateAndSeparator(Int.MAX_VALUE.toString()))
        assertEquals("۳,۰۰۰,۰۰۰,۰۰۰", DigitHelper.digitByLocateAndSeparator("۳,۰۰۰,۰۰۰,۰۰۰"))
        assertEquals("۳,۰۰۰,۰۰۰,۰۰۰", DigitHelper.digitBySeparator("۳۰۰۰۰۰۰۰۰۰"))
        assertEquals("9,223,372,036,854,775,807", DigitHelper.digitBySeparator(Long.MAX_VALUE.toString()))
        assertEquals("—", DigitHelper.digitBySeparator("9223372036854775808"))
        assertEquals("—", DigitHelper.digitBySeparator("invalid"))
    }

    @Test
    fun discountRoundingAndConversionPreserveExistingUnits() {
        assertEquals(91L, DigitHelper.applyDiscount(101, 10))
        assertEquals(0L, DigitHelper.applyDiscount(0, 100))
        assertEquals(0L, DigitHelper.applyDiscount(Long.MAX_VALUE, 100))
        assertEquals(10, Money.discountPercent(1, 10))
        assertEquals(0, Money.discountPercent(0, 0))
        assertEquals(30_000_000_000L, Money.toRial(3_000_000_000))
        assertNull(Money.toRial(Long.MAX_VALUE))
        assertNull(Money.toRial(-1))
        assertNull(DigitHelper.applyDiscount(100, 101))
    }

    @Test
    fun largeCartTotalsAndOverflowAreExplicit() {
        val item = ProductDetail(_id = "a", price = 3_000_000_000, discountPercent = 10)
            .toBasketItem().copy(count = 100_000)
        val totals = requireNotNull(Money.cartDetails(listOf(item, item.copy(itemId = "b"))))
        assertEquals(600_000_000_000_000L, totals.totalPrice)
        assertEquals(540_000_000_000_000L, totals.payablePrice)
        assertEquals(60_000_000_000_000L, totals.totalDiscount)
        assertNull(Money.cartDetails(listOf(item.copy(price = Long.MAX_VALUE))))
        assertNull(Money.cartDetails(listOf(item.copy(price = Long.MAX_VALUE, count = 1), item)))
        assertNull(Money.cartDetails(listOf(item.copy(count = -1))))
        assertNull(Money.add(Long.MAX_VALUE, 1))
    }

    @Test
    fun callbackValidatesDestinationAndUnambiguousParameters() {
        assertEquals(PaymentCallback(authority, true),
            PaymentCallback.parse("truelearn://digikala?Authority=$authority&Status=OK"))
        assertEquals(PaymentCallback(authority, false),
            PaymentCallback.parse("truelearn://digikala?Status=NOK&Authority=$authority"))
        listOf(
            "https://digikala?Authority=$authority&Status=OK",
            "truelearn://example.invalid?Authority=$authority&Status=OK",
            "truelearn://digikala/path?Authority=$authority&Status=OK",
            "truelearn://digikala?Status=OK",
            "truelearn://digikala?Authority=malformed&Status=OK",
            "truelearn://digikala?Authority=$authority&Status=OK&Status=NOK",
            "truelearn://digikala?Authority=$authority&Status=unknown",
            "truelearn://digikala?Authority=$authority&Status=OK#fragment",
        ).forEach { assertNull(PaymentCallback.parse(it)) }
    }

    @Test
    fun callbackIsBoundToOnePendingAuthorityAndAccount() {
        val pending = PendingPayment("order", 12L, "120", "account", "merchant",
            authority, PaymentStage.AWAITING_CALLBACK)
        val callback = PaymentCallback(authority, true)
        assertTrue(pending.accepts(callback, "account", "merchant"))
        assertFalse(pending.accepts(callback.copy(authority = "B".repeat(36)), "account", "merchant"))
        assertFalse(pending.accepts(callback, "other-account", "merchant"))
        assertFalse(pending.accepts(callback, "account", "other-merchant"))
        for (stage in PaymentStage.entries - PaymentStage.AWAITING_CALLBACK) {
            assertFalse(pending.copy(stage = stage).accepts(callback, "account", "merchant"))
        }
        assertFalse(PendingPayment("order", 12, "120", "account", "merchant")
            .accepts(callback, "account", "merchant"))
    }

    @Test
    fun verificationAndBackendConfirmationBothMustSucceed() = runTest {
        val confirmedReferences = mutableListOf<Long>()
        val confirm: suspend (Long) -> Boolean = { confirmedReferences.add(it) }
        assertFalse(confirmReturnedPayment({ response(-1, 99) }, confirm))
        assertFalse(confirmReturnedPayment({ response(100, 0) }, confirm))
        assertFalse(confirmReturnedPayment({ null }, confirm))
        assertTrue(confirmedReferences.isEmpty())
        assertFalse(confirmReturnedPayment({ response(100, 99) }) { false })
        assertTrue(confirmReturnedPayment({ response(100, 99) }, confirm))
        assertTrue(confirmReturnedPayment({ response(101, 100) }, confirm))
        assertEquals(listOf(99L, 100L), confirmedReferences)
    }

    @Test
    fun networkFailureDoesNotReachBackendConfirmation() = runTest {
        try {
            confirmReturnedPayment({ throw IOException("fixture network error") }) {
                fail("No authoritative verification was received")
                false
            }
            fail("Expected the verification failure to reach the payment coordinator")
        } catch (_: IOException) {
            // Expected. The coordinator records this outcome for review.
        }
    }

    @Test
    fun storefrontNavigationOnlyAcceptsTrustedHttpsHosts() {
        assertTrue(isTrustedStorefrontUrl("https://www.digikala.com/faq/"))
        assertTrue(isTrustedStorefrontUrl("https://truelearn.ir/contact/"))
        assertFalse(isTrustedStorefrontUrl("http://www.digikala.com/faq/"))
        assertFalse(isTrustedStorefrontUrl("https://www.digikala.com.example.invalid/"))
        assertFalse(isTrustedStorefrontUrl("https://example.invalid@www.digikala.com/"))
        assertFalse(isTrustedStorefrontUrl("https://www.digikala.com:444/"))
        assertFalse(isTrustedStorefrontUrl("file:///fixture"))
    }

    private fun response(code: Int, ref: Long) = PaymentVerificationResponse(
        PaymentVerificationData(emptyList(), code, "fixture", "", "", ref, "", 0, "", ""),
        emptyList(),
    )
}
