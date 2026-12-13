package ir.truelearn.digikala.debug

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.model.product_detail.*
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.product.*
import ir.truelearn.digikala.ui.components.ApplyStorefrontBars
import java.util.Locale

class ProductPreviewActivity : ComponentActivity() {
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
                LocalContext provides context,
                LocalConfiguration provides config,
                LocalLayoutDirection provides if (persian) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(density.density, font),
            ) {
                DigikalaTheme(dark) {
                    ApplyStorefrontBars(window)
                    ProductPreview(persian, state, narrow)
                }
            }
        }
    }
}

@Composable
private fun ProductPreview(fa: Boolean, state: String, narrow: Boolean) {
    val colors = LocalShopColors.current
    val product = remember(fa, state) { sampleProduct(fa, state) }
    val related = remember(fa) {
        listOf(
            StoreProduct("related-0", if (fa) "هدفون سبک روزمره" else "Everyday headphones", "", 4_900_000L, 15, "", 4.1),
            StoreProduct("related-missing", if (fa) "کیف محافظ هدفون" else "Headphone case", "", 890_000L, 0, "", 0.0),
        )
    }
    val result = when (state) {
        "loading" -> NetworkResult.Loading()
        "error" -> NetworkResult.Error("Synthetic failure")
        else -> NetworkResult.Success("", product)
    }
    var page by rememberSaveable { mutableStateOf(if (state in setOf("description", "history")) state else "details") }
    var favorite by rememberSaveable { mutableStateOf(state == "in-basket") }
    var quantity by rememberSaveable { mutableIntStateOf(if (state == "in-basket") 2 else 0) }
    val panes = rememberSaveableStateHolder()
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column((if (narrow) Modifier.widthIn(max = 320.dp) else Modifier).fillMaxSize()) {
                Surface(color = colors.selected) {
                    Text(if (fa) "پیش‌نمایش آزمایشی · دادهٔ ساختگی" else "Debug product · Synthetic data",
                        Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md, vertical = ShopSpace.xxs),
                        style = MaterialTheme.typography.labelSmall)
                }
                when (page) {
                    "history" -> ProductHistoryScreen(product.priceList.orEmpty()) { page = "details" }
                    "description" -> ProductDescriptionPage(product.description.orEmpty()) { page = "details" }
                    else -> panes.SaveableStateProvider("details") {
                        ProductDetails(
                            ProductUiState(result, NetworkResult.Success("", related), "sample"), "sample",
                            PurchaseUi(quantity), FavoriteUi(favorite),
                            onBack = {}, onRetry = {}, onBasket = {}, onAdd = { quantity = 1 },
                            onFavorite = { favorite = it }, onShare = {},
                            onDescription = { page = "description" }, onSpecs = {}, onHistory = { page = "history" },
                            onReviews = {}, onWriteReview = {}, onRelated = {},
                            artwork = { id ->
                                when (id) {
                                    "gallery-1", "related-0" -> R.drawable.ds_sample_headphones
                                    "gallery-2" -> R.drawable.pd_sample_detail
                                    else -> null
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun sampleProduct(fa: Boolean, state: String): ProductDetail {
    fun label(first: String, second: String) = if (fa) first else second
    val images = when (state) {
        "missing" -> emptyList()
        "single" -> listOf(SliderImage("gallery-1", "", "sample"))
        else -> listOf(SliderImage("gallery-1", "", "sample"), SliderImage("gallery-2", "", "sample"))
    }
    val variants = if (state == "single") emptyList() else listOf(
        ProductColor("navy", label("آبی تیره", "Deep navy"), "#28465F"),
        ProductColor("rose", label("صورتی خاکی", "Dusty rose"), "#C88188"),
        ProductColor("other", label("خاکستری با نام طولانی", "Extended gray color name"), "invalid"),
    )
    return ProductDetail(
        _id = if (state == "unavailable") "unknown" else "sample",
        name = label("هدفون بی‌سیم Studio 7 با صدای فراگیر و حذف نویز محیط", "Studio 7 wireless noise-canceling headphones for everyday listening"),
        seller = label("فروشگاه آزمایشی آوا", "Sample Audio Shop"),
        category = label("صوت و تصویر", "Audio and studio"),
        price = if (state == "invalid") -1L else 3_000_000_000L,
        description = label(
            "این محصول آزمایشی برای بررسی چیدمان متن طولانی و ترکیب نوشتار فارسی و Studio 7 استفاده می‌شود.\n\n"
                + "تصاویر، قیمت‌ها و دیدگاه‌های این صفحه فقط برای نمایش رفتار رابط در دسترس هستند. "
                + "برای خواندن این بخش می‌توانید اندازهٔ قلم را افزایش دهید و متن را در صفحه‌ای باریک‌تر بررسی کنید.",
            "This sample checks multiline product text and mixed-script titles.\n\n"
                + "Images, prices and reviews on this page demonstrate interface behavior. Increase the font size to inspect the full description on narrow screens.",
        ),
        discountPercent = if (state == "single") 0 else 15,
        star = 4.4, commentCount = 2,
        imageSlider = images, colors = variants,
        technicalFeatures = JsonObject().apply {
            addProperty(label("نوع اتصال", "Connection"), label("بی‌سیم و کابلی", "Wireless and wired"))
            addProperty(label("رابط", "Interface"), "Bluetooth / USB-C")
            addProperty(label("اقلام همراه", "Included accessories"), label("کیف محافظ و کابل شارژ", "Carry case and charging cable"))
        },
        comments = listOf(
            Comment("review-1", label("صدای واضح", "Clear sound"), label("دیدگاه آزمایشی برای بررسی خوانایی و فاصلهٔ خطوط.", "Synthetic review for checking readability and line spacing."),
                5, "sample", "test", label("کاربر آزمایشی", "Sample reviewer"), "2026-10-12", "2026-10-12", 0),
            Comment("review-2", label("استفادهٔ روزمره", "Everyday use"), label("متن دیدگاه دوم صرفاً برای نمایش نمونه است.", "A second synthetic review for the preview."),
                4, "sample", "test", label("خریدار نمونه", "Sample customer"), "2026-10-10", "2026-10-10", 0),
        ),
        priceList = listOf(Price("1405/09/20", 3_000_000_000L), Price("1405/08/18", 2_900_000_000L), Price("1405/07/21", 2_700_000_000L)),
    )
}
