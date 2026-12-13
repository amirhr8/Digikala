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
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.model.category.Sub
import ir.truelearn.digikala.data.model.category.SubCategory
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.category.CatalogListing
import ir.truelearn.digikala.feature.category.CategoryBrowse
import ir.truelearn.digikala.feature.category.CategoryUiState
import ir.truelearn.digikala.ui.components.ApplyStorefrontBars
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.StorefrontNavigation
import kotlinx.coroutines.flow.flowOf
import java.util.Locale

class CatalogPreviewActivity : ComponentActivity() {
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
                    CatalogPreview(persian, state, narrow)
                }
            }
        }
    }
}

@Composable
private fun CatalogPreview(fa: Boolean, state: String, narrow: Boolean) {
    val colors = LocalShopColors.current
    val groups = remember(fa, state) { sampleCategories(fa, state) }
    var listing by rememberSaveable { mutableStateOf(state.startsWith("listing")) }
    var title by rememberSaveable { mutableStateOf(if (fa) "کالاهای دیجیتال" else "Digital products") }
    var count by rememberSaveable { mutableStateOf<Int?>(null) }
    val panes = rememberSaveableStateHolder()
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column((if (narrow) Modifier.widthIn(max = 320.dp) else Modifier).fillMaxSize()) {
                Surface(color = colors.selected) {
                    Text(if (fa) "پیش‌نمایش آزمایشی · دادهٔ ساختگی" else "Debug catalog · Synthetic data",
                        Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md, vertical = ShopSpace.xxs),
                        style = MaterialTheme.typography.labelSmall)
                }
                if (listing) {
                    val data = remember(fa, state) { flowOf(sampleProducts(fa, state)) }
                    CatalogListing(title, data.collectAsLazyPagingItems(), { listing = false }, {}, count = count,
                        artwork = { if (it.endsWith("1")) null else R.drawable.ds_sample_headphones })
                } else {
                    panes.SaveableStateProvider("categories") {
                        CategoryBrowse(groups, {}, { _, _, label, reported ->
                            title = label
                            count = reported
                            listing = true
                        }, modifier = Modifier.weight(1f), artwork = {
                            when (it) {
                                "audio" -> R.drawable.ds_sample_headphones
                                "market" -> R.drawable.giftcard
                                else -> null
                            }
                        })
                    }
                    StorefrontNavigation(Screen.Category.route, 0) {}
                }
            }
        }
    }
}

private fun sampleCategories(fa: Boolean, state: String): CategoryUiState {
    if (state == "category-loading") return CategoryUiState()
    if (state == "category-error") return CategoryUiState(NetworkResult.Error(""))
    fun label(first: String, second: String) = if (fa) first else second
    val digital = listOf(
        Sub("audio", 36, "", label("صوت و تصویر و تجهیزات استودیویی", "Audio and studio equipment")),
        Sub("computing", 18, "", label("لوازم جانبی کامپیوتر و دفتر کار", "Computer and desk accessories")),
        Sub("desk", 6, "", label("تجهیزات رومیزی", "Desk equipment")),
    )
    val mobile = listOf(Sub("phone", 9, "", label("لوازم جانبی تلفن همراه", "Phone accessories")))
    val market = listOf(Sub("market", 4, "", label("محصولات سوپرمارکتی", "Groceries")))
    val empty = emptyList<Sub>()
    val value = if (state == "category-empty") SubCategory(empty, empty, empty, empty, empty, empty, empty, empty, empty, empty, empty)
        else SubCategory(empty, digital, mobile, market, empty, empty, empty, empty, empty, empty, empty)
    return CategoryUiState(NetworkResult.Success("", value))
}

private fun sampleProducts(fa: Boolean, state: String): PagingData<StoreProduct> {
    fun label(first: String, second: String) = if (fa) first else second
    val sample = listOf(
        StoreProduct("catalog-0", label("هدفون بی‌سیم Studio 7 با صدای فراگیر و حذف نویز محیط", "Studio 7 wireless noise-canceling headphones"),
            label("فروشگاه آزمایشی", "Sample seller"), 3_000_000_000L, 15, "", 4.4),
        StoreProduct("catalog-1", label("چراغ مطالعهٔ رومیزی", "Desk reading lamp"), "", 7_490_000L, 0, "", 0.0),
        StoreProduct("catalog-2", label("هدفون سبک برای استفادهٔ روزمره", "Compact everyday headphones"),
            label("فروشندهٔ نمونه", "Sample shop"), 11_400_000L, 12, "", 4.1),
        StoreProduct("catalog-3", label("هدفون خانگی", "Home headphones"), "", 4_900_000L, 0, "", 0.0),
    )
    val error = LoadState.Error(IllegalStateException("Synthetic page failure"))
    val done = LoadState.NotLoading(true)
    val products = when (state) {
        "listing-empty", "listing-loading", "listing-error" -> emptyList()
        "listing-large" -> List(32) { index -> sample[index % sample.size].copy(_id = "large-$index") }
        else -> sample
    }
    return PagingData.from(products, sourceLoadStates = LoadStates(
        refresh = when (state) {
            "listing-loading" -> LoadState.Loading
            "listing-error" -> error
            else -> LoadState.NotLoading(false)
        },
        prepend = done,
        append = when (state) {
            "listing-append" -> LoadState.Loading
            "listing-append-error" -> error
            else -> done
        },
    ))
}
