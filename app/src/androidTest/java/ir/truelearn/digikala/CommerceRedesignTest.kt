package ir.truelearn.digikala

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.data.model.address.UserAddress
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.purchase.PaymentStage
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.basket.*
import ir.truelearn.digikala.feature.checkout.*
import ir.truelearn.digikala.util.Money
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CommerceRedesignTest {
    @get:Rule val compose = createComposeRule()

    private val item = CartItem("current", "Sample headphones", "Sample seller", 3_000_000_000L, 15, "", 1, CartStatus.CURRENT_CART)
    private val later = item.copy(itemId = "saved", name = "Sample case", cartStatus = CartStatus.NEXT_CART)
    private val cart = BasketSnapshot(listOf(item), Money.cartDetails(listOf(item)))
    private val ready = CheckoutUiState(
        cart, UserAddress("Example address", "", "Example recipient", "", "", "", ""),
        shipping = 90_000, loadingAddress = false,
    )

    @Test
    fun basketControlsUseItemIdentityAndCarrySelectionAcrossTabs() {
        var open: String? = null
        var remove: String? = null
        var quantity: Pair<String, Int>? = null
        var move: Pair<String, CartStatus>? = null
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme {
                    BasketContent(
                        true, cart, BasketScreenState.Success(listOf(later)), 1, 1, NetworkResult.Loading(),
                        onSignIn = {}, onContinue = {}, onProduct = { open = it },
                        onQuantity = { id, count -> quantity = id to count },
                        onRemove = { remove = it.itemId }, onMove = { id, mode -> move = id to mode },
                        onLoadSuggestions = {}, onAdd = {},
                    )
                }
            }
        }
        compose.onNodeWithText(item.name).performClick()
        compose.onNodeWithContentDescription(label(R.string.ds_increase)).performClick()
        compose.onNodeWithContentDescription(label(R.string.basket_remove_item)).performClick()
        compose.onNodeWithText(label(R.string.save_to_next_list)).performClick()
        compose.runOnIdle {
            assertEquals(item.itemId, open)
            assertEquals(item.itemId to 2, quantity)
            assertEquals(item.itemId, remove)
            assertEquals(item.itemId to CartStatus.NEXT_CART, move)
        }
        compose.onNodeWithText(label(R.string.next_cart_list), substring = true).performClick()
        compose.onNodeWithText(label(R.string.purchase_process)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.basket_return_to_cart)).performClick()
        compose.runOnIdle { assertEquals(later.itemId to CartStatus.CURRENT_CART, move) }
        compose.onNodeWithText(label(R.string.delete_from_list)).performClick()
        compose.runOnIdle { assertEquals(later.itemId, remove) }
    }

    @Test
    fun emptyBasketLoadsRecommendationsAndRetryInvokesTheSameAction() {
        var requests = 0
        var signIns = 0
        compose.setContent {
            DigikalaTheme {
                BasketContent(
                    false, BasketSnapshot(emptyList(), null), BasketScreenState.Success(emptyList()),
                    0, 0, NetworkResult.Error("Synthetic failure"),
                    onSignIn = { signIns++ }, onContinue = {}, onProduct = {},
                    onQuantity = { _, _ -> }, onRemove = {}, onMove = { _, _ -> },
                    onLoadSuggestions = { requests++ }, onAdd = {},
                )
            }
        }
        compose.onNodeWithText(label(R.string.cart_is_empty)).assertIsDisplayed()
        compose.onNode(hasText(label(R.string.login_or_register)) and hasClickAction()).performClick()
        compose.onNodeWithText(label(R.string.basket_retry)).performClick()
        compose.runOnIdle {
            assertEquals(2, requests)
            assertEquals(1, signIns)
        }
    }

    @Test
    fun checkoutRendersExactLongTomanTotalAndDelegatesPaymentOnce() {
        val state = mutableStateOf(ready)
        var submits = 0
        renderCheckout(state, onSubmit = {
            submits++
            state.value = ready.copy(submitting = true)
        })
        compose.onAllNodesWithText("2,550,090,000", substring = true).onLast().assertIsDisplayed()
        compose.onNodeWithText(label(R.string.checkout_pay)).assertIsEnabled().performClick()
        compose.onNodeWithText(label(R.string.checkout_pay)).assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, submits) }
    }

    @Test
    fun checkoutBlocksMissingAddressShippingAndReviewStates() {
        val state = mutableStateOf(ready.copy(address = null, shipping = null))
        var addressActions = 0
        renderCheckout(state, onAddress = { addressActions++ })
        compose.onNodeWithText(label(R.string.add_address)).performClick()
        compose.onNodeWithText(label(R.string.checkout_pay)).assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(1, addressActions)
            state.value = ready.copy(shipping = null, shippingFailed = true)
        }
        compose.onNodeWithText(label(R.string.checkout_pay)).assertDoesNotExist()
        compose.runOnIdle { state.value = ready.copy(reviewRequired = true) }
        compose.onNodeWithText(label(R.string.checkout_pay)).assertDoesNotExist()
    }

    @Test
    fun deliverySheetConfirmsExistingMethodAndReturnsToCheckout() {
        renderCheckout(mutableStateOf(ready.copy(shipping = 0)))
        compose.onNodeWithText(label(R.string.checkout_delivery_details)).performClick()
        compose.onNodeWithText(label(R.string.checkout_delivery_done)).assertIsDisplayed().performClick()
        compose.onNodeWithText(label(R.string.checkout_delivery_done)).assertDoesNotExist()
        compose.onAllNodesWithText("2,550,000,000", substring = true).onLast().assertIsDisplayed()
        compose.onNodeWithText(label(R.string.checkout_pay)).assertIsEnabled()
    }

    @Test
    fun onlyConfirmedPaymentShowsSuccessAcrossStageChanges() {
        val stage = mutableStateOf<PaymentStage?>(null)
        var home = 0
        compose.setContent {
            DigikalaTheme {
                PaymentResultContent("SAMPLE-1", 2_550_090_000L, stage.value, onHome = { home++ })
            }
        }
        listOf(
            PaymentStage.AWAITING_CALLBACK to R.string.waiting_for_purchase,
            PaymentStage.VERIFYING to R.string.checkout_verifying,
            PaymentStage.CANCELLED to R.string.payment_cancelled,
            PaymentStage.FAILED to R.string.payment_unavailable,
            PaymentStage.REVIEW_REQUIRED to R.string.payment_review_required,
            PaymentStage.CONFIRMED to R.string.purchase_is_ok,
        ).forEach { (payment, title) ->
            compose.runOnIdle { stage.value = payment }
            compose.onNodeWithText(label(title)).assertIsDisplayed()
            if (payment != PaymentStage.CONFIRMED) {
                compose.onNodeWithText(label(R.string.purchase_is_ok)).assertDoesNotExist()
            }
        }
        compose.onNodeWithText(label(R.string.return_to_home_page)).performClick()
        compose.runOnIdle { assertEquals(1, home) }
    }

    private fun renderCheckout(
        state: androidx.compose.runtime.State<CheckoutUiState>,
        onAddress: () -> Unit = {},
        onSubmit: () -> Unit = {},
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme { CheckoutContent(state.value, {}, onAddress, onSubmit) }
            }
        }
    }

    private fun label(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
