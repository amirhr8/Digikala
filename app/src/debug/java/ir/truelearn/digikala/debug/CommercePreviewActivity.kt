package ir.truelearn.digikala.debug

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.address.UserAddress
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.model.purchase.PaymentStage
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.basket.*
import ir.truelearn.digikala.feature.checkout.*
import ir.truelearn.digikala.ui.components.ApplyStorefrontBars
import ir.truelearn.digikala.util.Money
import java.util.Locale

class CommercePreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val persian = intent.getStringExtra("locale") != "en"
        val dark = intent.getBooleanExtra("dark", false)
        val narrow = intent.getBooleanExtra("narrow", false)
        val state = intent.getStringExtra("state").orEmpty()
        val font = intent.getFloatExtra("fontScale", 1f).takeIf { it.isFinite() }?.coerceIn(1f, 2f) ?: 1f
        val config = Configuration(resources.configuration).apply {
            setLocale(Locale.forLanguageTag(if (persian) "fa" else "en-US"))
            fontScale = font
        }
        val context = createConfigurationContext(config)
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalContext provides context, LocalConfiguration provides config,
                LocalLayoutDirection provides if (persian) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(density.density, font),
            ) {
                DigikalaTheme(dark) {
                    ApplyStorefrontBars(window)
                    Box(Modifier.fillMaxSize().background(LocalShopColors.current.background), contentAlignment = Alignment.TopCenter) {
                        Column((if (narrow) Modifier.widthIn(max = 320.dp) else Modifier).fillMaxSize()) {
                            Surface(color = LocalShopColors.current.selected) {
                                Text(
                                    if (persian) "پیش‌نمایش آزمایشی · دادهٔ ساختگی" else "Commerce preview · Synthetic data",
                                    Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md, vertical = ShopSpace.xxs),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            CommercePreview(persian, state)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommercePreview(fa: Boolean, state: String) {
    val context = LocalContext.current
    val productImage = "android.resource://${context.packageName}/${R.drawable.ds_sample_headphones}"
    val product = remember(fa, productImage) {
        CartItem(
            "sample", if (fa) "هدفون بی‌سیم استودیو مدل Air" else "Studio Air wireless headphones",
            if (fa) "فروشگاه آزمایشی صدا" else "Sample Audio Shop", 4_900_000L, 15, productImage, 2, CartStatus.CURRENT_CART,
        )
    }
    val saved = remember(fa) {
        product.copy(
            itemId = "saved", name = if (fa) "کیف محافظ هدفون" else "Headphone travel case",
            price = 890_000L, discountPercent = 0, image = "", count = 1, cartStatus = CartStatus.NEXT_CART,
        )
    }
    val items = if (state == "empty" || state == "guest") emptyList() else listOf(product)
    val cart = BasketSnapshot(items, Money.cartDetails(items))
    val address = UserAddress(
        if (fa) "تهران، خیابان نمونه، ساختمان آزمایشی، پلاک ۱۲" else "12 Sample Street, Example District, Tehran",
        "", if (fa) "گیرندهٔ نمونه" else "Example Recipient", "", "", "", "",
    )

    when {
        state.startsWith("result-") -> {
            val stage = when (state) {
                "result-confirmed" -> PaymentStage.CONFIRMED
                "result-cancelled" -> PaymentStage.CANCELLED
                "result-failed" -> PaymentStage.FAILED
                "result-review" -> PaymentStage.REVIEW_REQUIRED
                "result-verifying" -> PaymentStage.VERIFYING
                else -> PaymentStage.AWAITING_CALLBACK
            }
            PaymentResultContent("SAMPLE-8841", 8_420_000L, stage, onHome = {})
        }
        state in listOf("checkout", "delivery", "missing-address", "shipping-error", "submitting", "review", "free-shipping") -> {
            CheckoutContent(
                CheckoutUiState(
                    cart = cart,
                    address = address.takeUnless { state == "missing-address" },
                    shipping = when (state) {
                        "missing-address", "shipping-error" -> null
                        "free-shipping" -> 0
                        else -> 90_000
                    },
                    loadingAddress = false,
                    submitting = state == "submitting",
                    shippingFailed = state == "shipping-error",
                    reviewRequired = state == "review",
                ),
                onBack = {}, onAddress = {}, onSubmit = {},
                initiallyShowDelivery = state == "delivery",
            )
        }
        else -> {
            BasketContent(
                signedIn = state != "guest", current = cart.takeUnless { state == "loading" },
                saved = BasketScreenState.Success(listOf(saved)), currentCount = items.sumOf { it.count },
                savedCount = saved.count,
                suggestions = NetworkResult.Success(
                    "",
                    listOf(StoreProduct("suggested", product.name, product.seller, product.price, 15, product.image, 0.0)),
                ),
                onSignIn = {}, onContinue = {}, onProduct = {}, onQuantity = { _, _ -> },
                onRemove = {}, onMove = { _, _ -> }, onLoadSuggestions = {}, onAdd = {},
                initialTab = if (state == "saved") 1 else 0,
            )
        }
    }
}
