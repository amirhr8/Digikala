package ir.truelearn.digikala.debug

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.model.home.AmazingItem
import ir.truelearn.digikala.data.model.home.MainCategory
import ir.truelearn.digikala.data.model.home.Slider
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.home.HomeArtwork
import ir.truelearn.digikala.feature.home.HomeScreen
import ir.truelearn.digikala.feature.home.HomeUiState
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.StorefrontNavigation
import ir.truelearn.digikala.ui.components.ApplyStorefrontBars
import java.util.Locale

class HomePreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val persian = intent.getStringExtra("locale") != "en"
        val dark = intent.getBooleanExtra("dark", false)
        val narrow = intent.getBooleanExtra("narrow", false)
        val font = intent.getFloatExtra("fontScale", 1f).takeIf { it.isFinite() }?.coerceIn(1f, 2f) ?: 1f
        val scenario = intent.getStringExtra("state").orEmpty()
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
                LocalDensity provides Density(density.density, font),
                LocalLayoutDirection provides if (persian) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                DigikalaTheme(dark) {
                    ApplyStorefrontBars(window)
                    HomePreview(persian, scenario, narrow)
                }
            }
        }
    }
}

@Composable
private fun HomePreview(persian: Boolean, scenario: String, narrow: Boolean) {
    val colors = LocalShopColors.current
    val state = remember(scenario, persian) { sampleState(scenario, persian) }
    var selected by rememberSaveable { mutableStateOf(Screen.Home.route) }
    val count = when (scenario) { "empty" -> 0; "partial" -> 140; else -> 3 }
    Surface(color = colors.elevated, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Scaffold(
                modifier = if (narrow) Modifier.widthIn(max = 320.dp).fillMaxHeight() else Modifier.fillMaxSize(),
                containerColor = colors.background,
                topBar = {
                    Surface(color = colors.selected) {
                        Text(if (persian) "پیش‌نمایش آزمایشی · دادهٔ ساختگی" else "Debug home · Synthetic data",
                            Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md, vertical = ShopSpace.xxs),
                            style = MaterialTheme.typography.labelSmall)
                    }
                },
                bottomBar = { StorefrontNavigation(selected, count) { selected = it } },
            ) { padding ->
                HomeScreen(state, {}, {}, {}, {}, Modifier.padding(padding).consumeWindowInsets(padding), fixtureArtwork)
            }
        }
    }
}

private val fixtureArtwork = HomeArtwork(
    banner = { id ->
        when (id) {
            "missing" -> null
            "hero-1", "proposal-2", "center-1" -> R.drawable.home_sample_edit
            else -> R.drawable.home_sample_sound
        }
    },
    category = { id ->
        when (id) {
            "audio" -> R.drawable.ds_sample_headphones
            "digital" -> R.drawable.category_outline
            "market" -> R.drawable.cart_outline
            "gifts" -> R.drawable.giftcard
            else -> null
        }
    },
    product = { id -> R.drawable.ds_sample_headphones.takeUnless { id == "lamp" } },
)

private fun sampleState(scenario: String, fa: Boolean): HomeUiState {
    fun <T> loaded(items: List<T>): NetworkResult<List<T>> = NetworkResult.Success("", items)
    fun <T> failed(): NetworkResult<List<T>> = NetworkResult.Error("")
    if (scenario == "loading") return HomeUiState()
    fun label(faValue: String, en: String) = if (fa) faValue else en
    fun banner(id: String) = Slider(id, "", "", "", 0)
    val products = listOf(
        StoreProduct("sound", label("هدفون بی‌سیم استودیو مدل Studio 7 با صدای فراگیر و حذف نویز", "Studio 7 wireless noise-canceling headphones"), "",
            3_000_000_000L, 15, "", 0.0),
        StoreProduct("lamp", label("چراغ مطالعهٔ رومیزی", "Desk reading lamp"), "", 7_490_000L, 0, "", 0.0),
        StoreProduct("compact", label("هدفون سبک برای استفادهٔ روزمره", "Compact everyday headphones"), "", 11_400_000L, 12, "", 0.0),
    )
    val offers = products.map { AmazingItem(it._id, it.name, it.seller, it.price, it.discountPercent, it.image) }
    val fail = scenario == "error"
    val blank = scenario == "empty"
    if (fail || blank) {
        fun <T> outcome(): NetworkResult<List<T>> = if (fail) failed() else loaded(emptyList())
        return HomeUiState(slider = outcome(), amazingItems = outcome(), superMarketItems = outcome(),
            banners = outcome(), categories = outcome(), centerBannerItems = outcome(), bestSellerItems = outcome(),
            mostVisitedItems = outcome(), mostFavoriteItems = outcome(), mostDiscountedItems = outcome())
    }
    val partial = scenario == "partial"
    return HomeUiState(
        slider = loaded(listOf(banner("hero-0"), banner("hero-1"), banner("missing"))),
        categories = loaded(listOf(
            MainCategory("audio", label("صوت و تصویر", "Audio"), ""),
            MainCategory("digital", label("کالای دیجیتال", "Digital"), ""),
            MainCategory("market", label("سوپرمارکت", "Market"), ""),
            MainCategory("gifts", label("هدیه و سرگرمی", "Gifts"), ""),
            MainCategory("other", label("خانه و آشپزخانه", "Home & kitchen"), ""),
        )),
        amazingItems = loaded(offers),
        banners = loaded(listOf(banner("proposal-1"), banner("proposal-2"))),
        superMarketItems = loaded(if (partial) emptyList() else offers.reversed()),
        centerBannerItems = loaded(listOf(banner("center-1"), banner("center-2"), banner("center-3"))),
        bestSellerItems = loaded(products),
        mostVisitedItems = if (partial) failed() else loaded(products.reversed()),
        mostFavoriteItems = loaded(products.drop(1)),
        mostDiscountedItems = loaded(products.filter { it.discountPercent > 0 }),
    ).let { state ->
        if (scenario == "missing") state.copy(slider = loaded(listOf(banner("missing")))) else state
    }
}

@Preview(name = "Home RTL", locale = "fa", widthDp = 390, heightDp = 820)
@Preview(name = "Home narrow at 150%", locale = "en", widthDp = 320, heightDp = 740, fontScale = 1.5f)
@Composable
private fun SeeHome() {
    val persian = LocalLayoutDirection.current == LayoutDirection.Rtl
    DigikalaTheme(dark = false) { HomePreview(persian, "", narrow = false) }
}
