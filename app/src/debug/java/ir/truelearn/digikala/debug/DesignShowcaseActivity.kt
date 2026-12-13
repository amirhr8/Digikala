package ir.truelearn.digikala.debug

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import java.util.Locale

class DesignShowcaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rtl = intent.getStringExtra("locale") != "en"
        val dark = intent.getBooleanExtra("dark", false)
        val font = intent.getFloatExtra("fontScale", 1f).takeIf { it.isFinite() }?.coerceIn(0.85f, 2f) ?: 1f
        val page = intent.getIntExtra("page", 0).coerceIn(0, 4)
        val config = Configuration(resources.configuration).apply {
            setLocale(Locale.forLanguageTag(if (rtl) "fa" else "en-US"))
            fontScale = font
        }
        val localized = createConfigurationContext(config)
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalContext provides localized,
                LocalConfiguration provides config,
                LocalDensity provides androidx.compose.ui.unit.Density(density.density, font),
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                DigikalaTheme(dark) { Showcase(page, dark) }
            }
        }
        updateBars(dark)
    }

    @Suppress("DEPRECATION")
    private fun updateBars(dark: Boolean) {
        val surface = if (dark) android.graphics.Color.rgb(33, 30, 39) else android.graphics.Color.WHITE
        window.statusBarColor = surface
        window.navigationBarColor = if (android.os.Build.VERSION.SDK_INT >= 26) surface else android.graphics.Color.BLACK
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

@Composable
private fun words(fa: String, en: String): String = if (LocalLayoutDirection.current == LayoutDirection.Rtl) fa else en

@Composable
private fun Showcase(initialPage: Int, dark: Boolean) {
    var page by rememberSaveable { mutableIntStateOf(initialPage) }
    val sections = listOf(
        words("هویت بصری", "Foundations"), words("محصولات", "Products"), words("مسیریابی", "Navigation"),
        words("فرم‌ها", "Forms"), words("وضعیت‌ها", "Feedback"),
    )
    val c = LocalShopColors.current
    Surface(color = c.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Surface(color = c.surface) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = ShopSpace.md, vertical = ShopSpace.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm),
                    ) {
                        Box(Modifier.size(4.dp, 36.dp).background(c.brand, MaterialTheme.shapes.extraSmall))
                        Column(Modifier.weight(1f)) {
                            Text(words("کارگاه طراحی فروشگاه", "Storefront design lab"), style = MaterialTheme.typography.titleLarge)
                            Text(words("نمونهٔ آزمایشی · دادهٔ ساختگی", "Debug showcase · Synthetic data"), style = MaterialTheme.typography.bodySmall, color = c.muted)
                        }
                        Surface(color = c.selected, shape = MaterialTheme.shapes.small) {
                            Text(
                                if (dark) words("تیره", "Dark") else words("روشن", "Light"),
                                Modifier.padding(horizontal = ShopSpace.xs, vertical = ShopSpace.xxs),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    ShopTabs(sections, page) { page = it }
                    HorizontalDivider(color = c.border)
                }
            }
            key(page) {
                Box(Modifier.fillMaxWidth().weight(1f).imePadding(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth()
                            .verticalScroll(rememberScrollState()).padding(ShopSpace.md),
                        verticalArrangement = Arrangement.spacedBy(ShopSpace.md),
                    ) {
                        when (page) {
                            0 -> FoundationPage()
                            1 -> ProductsPage()
                            2 -> NavigationPage()
                            3 -> FormsPage()
                            else -> FeedbackPage()
                        }
                        Spacer(Modifier.height(ShopSpace.lg))
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationPage() {
    val c = LocalShopColors.current
    Panel(words("رنگ‌های کاربردی", "Semantic colors")) {
        val colors = listOf(
            words("هویت", "Brand") to c.brand, words("اقدام", "Action") to c.action,
            words("تأکید", "Accent") to c.accent, words("سطح", "Surface") to c.elevated,
            words("متن", "Ink") to c.ink, words("خط", "Border") to c.border,
            words("موفق", "Success") to c.success, words("خطا", "Error") to c.error,
            words("هشدار", "Warning") to c.warning, words("اطلاعات", "Info") to c.info,
        )
        colors.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
                pair.forEach { (label, color) ->
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                        Box(
                            Modifier.size(28.dp).background(color, MaterialTheme.shapes.extraSmall)
                                .border(ShopDimensions.border, c.border, MaterialTheme.shapes.extraSmall),
                        )
                        Text(label, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    Panel(words("مقیاس نوشتار", "Typography scale")) {
        Text(words("انتخاب برای خانه", "Considered for home"), style = MaterialTheme.typography.headlineSmall)
        Text(words("تیتر بخش", "Section title"), style = MaterialTheme.typography.titleLarge)
        Text(words("طراحی، کاربرد و جزئیات محصول", "Product details and everyday use"), style = MaterialTheme.typography.bodyMedium)
        Text(words("وزیرمتن · فارسی و لاتین · ۱۲۳", "Vazirmatn · Persian and Latin · 123"), style = MaterialTheme.typography.labelMedium, color = c.muted)
    }
    Panel(words("فاصله و گوشه‌ها", "Spacing & corners")) {
        listOf(4, 8, 12, 16, 20, 24, 32, 48).chunked(4).forEach { sizes ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                sizes.forEach { size ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(size.dp, 8.dp).background(c.accent, MaterialTheme.shapes.extraSmall))
                        Text(size.toString(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            listOf(MaterialTheme.shapes.small, MaterialTheme.shapes.medium, MaterialTheme.shapes.large).forEach { shape ->
                Box(Modifier.size(ShopDimensions.touch).background(c.selected, shape).border(ShopDimensions.border, c.outline, shape))
            }
        }
    }
}

@Composable
private fun ProductsPage() {
    val fa = LocalLayoutDirection.current == LayoutDirection.Rtl
    val product = sampleProduct(fa)
    var favorite by rememberSaveable { mutableStateOf(false) }
    var selectedColor by rememberSaveable { mutableStateOf(0) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val singleColumn = maxWidth < 310.dp || LocalDensity.current.fontScale > 1.25f
        Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
            ShopSectionHeader(words("نمایش کالا", "Merchandising"))
            ShopProductCard(product, ProductCardKind.Promotional, Modifier.fillMaxWidth())
            if (singleColumn) {
                ShopProductCard(product, ProductCardKind.Vertical, Modifier.fillMaxWidth())
                ShopProductCard(sampleProduct(fa, missingImage = true), ProductCardKind.Grid, Modifier.fillMaxWidth())
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    ShopProductCard(product, ProductCardKind.Vertical, Modifier.weight(1f))
                    ShopProductCard(sampleProduct(fa, missingImage = true), ProductCardKind.Grid, Modifier.weight(1f))
                }
            }
            ShopProductCard(product, ProductCardKind.Horizontal, Modifier.fillMaxWidth(), favorite = favorite, onFavorite = { favorite = it })
            ShopProductCard(product.copy(discount = null, originalPrice = null), ProductCardKind.Bestseller, Modifier.fillMaxWidth())
            Panel(words("رنگ و موجودی", "Variants & availability")) {
                Row(horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    ShopSwatch(words("آبی", "Blue"), Color(0xFF315B77), selectedColor == 0) { selectedColor = 0 }
                    ShopSwatch(words("گلبهی", "Rose"), Color(0xFFDB8EA1), selectedColor == 1) { selectedColor = 1 }
                }
                ShopAvailability(words("موجود · نمونه", "Available · Example"))
            }
        }
    }
}

@Composable
private fun NavigationPage() {
    val c = LocalShopColors.current
    var selected by rememberSaveable { mutableStateOf("home") }
    Panel(words("سربرگ و جستجو", "Header & search")) {
        ShopTopBar(words("گشت‌وگذار", "Browse"), onBack = {}) {
            ShopIconButton(Icons.Default.Search, words("جستجو", "Search"), {})
        }
        ShopSearchHeader(words("نام کالا یا دسته‌بندی", "Product or category"))
    }
    Panel(words("دسته‌بندی", "Categories")) {
        val icon = painterResource(R.drawable.basket)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            ShopCategory(words("خانه", "Home"), icon, CategoryKind.Circle, {}, Modifier.weight(1f))
            ShopCategory(words("دیجیتال", "Digital"), icon, CategoryKind.Grid, {}, Modifier.weight(1f))
        }
        ShopCategory(words("همه کالاها", "All products"), icon, CategoryKind.Shortcut, {}, Modifier.fillMaxWidth())
        ShopCategory(words("لوازم جانبی", "Accessories"), icon, CategoryKind.Subcategory, {}, Modifier.fillMaxWidth())
    }
    Panel(words("ناوبری فروشگاه", "Store navigation")) {
        ShopNavigationBar(listOf(
            ShopNavigationEntry("home", words("خانه", "Home"), painterResource(R.drawable.home_outline)),
            ShopNavigationEntry("category", words("دسته‌ها", "Catalog"), painterResource(R.drawable.category_outline)),
            ShopNavigationEntry("bag", words("سبد", "Basket"), painterResource(R.drawable.cart_outline), words("۲", "2")),
            ShopNavigationEntry("profile", words("حساب", "Account"), painterResource(R.drawable.user_outline)),
        ), selected) { selected = it }
        Text(words("چیدمان با جهت زبان تغییر می‌کند.", "Navigation follows the reading direction."), color = c.muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun FormsPage() {
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var filter by rememberSaveable { mutableStateOf(true) }
    var consent by rememberSaveable { mutableStateOf(false) }
    var notified by rememberSaveable { mutableStateOf(true) }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    Panel(words("دکمه‌ها و انتخاب", "Actions & selection")) {
        ShopButton(words("ادامه", "Continue"), {}, Modifier.fillMaxWidth())
        ShopButton(words("انتخاب نشانی", "Choose address"), {}, Modifier.fillMaxWidth(), kind = ShopButtonKind.Secondary)
        ShopButton(words("جزئیات", "Details"), {}, kind = ShopButtonKind.Outlined)
        ShopButton(words("بازگشت", "Back"), {}, kind = ShopButtonKind.Text)
        ShopButton(words("در حال بررسی", "Checking"), {}, loading = true)
        ShopButton(words("غیرفعال", "Disabled"), {}, enabled = false)
        QuantitySelector(quantity, { quantity = it }, minimum = 1, maximum = 5)
        ShopSelectionChip(words("ارسال عادی", "Standard delivery"), true, {})
        ShopFilterChip(words("فقط موجود", "In stock"), filter, { filter = it })
        ShopSelection(words("ارسال عادی", "Standard delivery"), true, {}, ShopSelectionKind.Radio)
        ShopSelection(words("ذخیرهٔ انتخاب", "Remember choice"), consent, { consent = it }, ShopSelectionKind.Checkbox)
        ShopSelection(words("اعلان‌ها", "Notifications"), notified, { notified = it }, ShopSelectionKind.Switch)
    }
    Panel(words("نمونهٔ حساب و نشانی", "Account & address fixture")) {
        ShopField(name, { name = it }, words("نام", "Name"), Modifier.fillMaxWidth())
        ShopField(phone, { phone = it }, words("تلفن", "Phone"), Modifier.fillMaxWidth(), ShopFieldKind.Phone,
            error = if (phone.isBlank()) words("شماره را وارد کنید.", "Enter a phone number.") else null)
        ShopField(password, { password = it }, words("رمز عبور", "Password"), Modifier.fillMaxWidth(), ShopFieldKind.Password)
        ShopField(address, { address = it }, words("نشانی", "Address"), Modifier.fillMaxWidth(), ShopFieldKind.Address)
    }
}

@Composable
private fun FeedbackPage() {
    var dialog by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }
    var snack by rememberSaveable { mutableStateOf(false) }
    Panel(words("بارگذاری", "Loading")) {
        ShopSkeleton(Modifier.fillMaxWidth())
        ShopLoading(Modifier.align(Alignment.CenterHorizontally))
    }
    Panel(words("نتیجه و بازیابی", "Status & recovery")) {
        ShopFeedback(words("سبد خالی است", "Your basket is empty"), kind = FeedbackKind.Empty)
        ShopFeedback(
            words("بارگذاری ناموفق بود", "Could not load products"),
            body = words("اتصال را بررسی کنید.", "Check the connection."),
            kind = FeedbackKind.Error,
            action = words("تلاش دوباره", "Retry"), onAction = { snack = true },
        )
        ShopFeedback(words("به اینترنت متصل نیستید", "You’re offline"), kind = FeedbackKind.Offline)
        ShopFeedback(words("تنظیمات فروشگاه موجود نیست", "Storefront setup is missing"), kind = FeedbackKind.Configuration)
        ShopButton(words("نمایش تأیید", "Show confirmation"), { dialog = true }, kind = ShopButtonKind.Outlined)
        ShopButton(words("نمایش برگه", "Show bottom sheet"), { sheet = true }, kind = ShopButtonKind.Outlined)
        if (snack) ShopSnackbar(words("تلاش نمونه انجام شد", "Demo retry handled"), words("بستن", "Dismiss"), { snack = false })
    }
    if (dialog) ShopConfirmation(
        words("حذف از فهرست", "Remove from list"), words("این فقط یک پیش‌نمایش است.", "This is a preview only."),
        words("تأیید", "Confirm"), words("لغو", "Cancel"), { dialog = false; snack = true }, { dialog = false },
    )
    if (sheet) ShopBottomSheet({ sheet = false }) {
        Box(Modifier.fillMaxWidth().padding(ShopSpace.xl)) {
            Text(words("برگهٔ نمونه · بدون اقدام واقعی", "Sample sheet · No live actions"))
        }
        Spacer(Modifier.height(ShopSpace.section))
    }
}

@Composable
private fun Panel(title: String, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalShopColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(), color = c.surface, shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(ShopDimensions.border, c.border),
    ) {
        Column(Modifier.padding(ShopSpace.md), verticalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
            ShopSectionHeader(title)
            content()
        }
    }
}

private fun sampleProduct(fa: Boolean, missingImage: Boolean = false) = ShopProduct(
    title = if (missingImage) {
        if (fa) "چراغ مطالعهٔ نمونه" else "Sample reading lamp"
    } else {
        if (fa) "هدفون بی‌سیم استودیو" else "Studio wireless headphones"
    },
    price = if (missingImage) 7_490_000L else 3_000_000_000L,
    originalPrice = if (missingImage) null else 3_750_000_000L,
    discount = if (missingImage) null else 20,
    rating = if (missingImage) null else if (fa) "۴٫۶" else "4.6",
    seller = if (missingImage) null else if (fa) "فروشندهٔ آزمایشی" else "Sample seller",
    image = if (missingImage) null else R.drawable.ds_sample_headphones,
)

class ProductPreviewStates : PreviewParameterProvider<ShopProduct> {
    override val values = sequenceOf(sampleProduct(true), sampleProduct(true, missingImage = true))
}

@Preview(name = "Persian RTL", locale = "fa", showBackground = true, widthDp = 390)
@Preview(name = "English LTR, large font", locale = "en", showBackground = true, widthDp = 340, fontScale = 1.5f)
@Composable
private fun ProductStatePreview(@PreviewParameter(ProductPreviewStates::class) product: ShopProduct) {
    DigikalaTheme(dark = false) { ShopProductCard(product, ProductCardKind.Horizontal, Modifier.fillMaxWidth()) }
}

@Preview(name = "Showcase dark", locale = "en", showBackground = true, widthDp = 420, heightDp = 800)
@Composable
private fun DarkPreview() {
    DigikalaTheme(dark = true) { Showcase(0, dark = true) }
}
