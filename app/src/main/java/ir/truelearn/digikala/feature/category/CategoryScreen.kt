package ir.truelearn.digikala.feature.category

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.data.model.category.Sub
import ir.truelearn.digikala.data.model.category.SubCategory
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.source.CatalogListingScope
import ir.truelearn.digikala.navigation.catalogListingRoute
import ir.truelearn.digikala.navigation.routeId
import ir.truelearn.digikala.util.DigitHelper

@Composable
fun CategoryScreen(navController: NavHostController, viewModel: CategoryViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalSession.current.language
    LaunchedEffect(language, viewModel) { viewModel.selectLanguage(language) }
    CategoryBrowse(state, viewModel::loadCategories, onOpen = { key, scope, label, count ->
        navController.navigate(catalogListingRoute(key, scope, label, count)) { launchSingleTop = true }
    })
}

private data class CategoryGroup(val key: String, @StringRes val title: Int, val children: List<Sub>)

private fun SubCategory.groups() = listOf(
    CategoryGroup("tool", R.string.industrial_tools_and_equipment, tool.orEmpty()),
    CategoryGroup("digital", R.string.digital_goods, digital.orEmpty()),
    CategoryGroup("mobile", R.string.mobile, mobile.orEmpty()),
    CategoryGroup("fashion", R.string.fashion_and_clothing, fashion.orEmpty()),
    CategoryGroup("supermarket", R.string.supermarket_product, supermarket.orEmpty()),
    CategoryGroup("native", R.string.native_and_local_products, native.orEmpty()),
    CategoryGroup("toy", R.string.toys_children_and_babies, toy.orEmpty()),
    CategoryGroup("beauty", R.string.beauty_and_health, beauty.orEmpty()),
    CategoryGroup("home", R.string.home_and_kitchen, home.orEmpty()),
    CategoryGroup("book", R.string.books_and_stationery, book.orEmpty()),
    CategoryGroup("sport", R.string.sports_and_travel, sport.orEmpty()),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryBrowse(
    state: CategoryUiState,
    onRetry: () -> Unit,
    onOpen: (String, CatalogListingScope, String, Int?) -> Unit,
    modifier: Modifier = Modifier,
    artwork: (String) -> Int? = { null },
) {
    val colors = LocalShopColors.current
    val groups = remember(state.groups.data) { state.groups.data?.groups().orEmpty() }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = groups.firstOrNull { it.key == selectedKey }
        ?: groups.firstOrNull { it.children.isNotEmpty() } ?: groups.firstOrNull()
    val scroll = rememberSaveableStateHolder()
    Surface(modifier.fillMaxSize(), color = colors.background) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ShopTopBar(stringResource(R.string.category))
            PullToRefreshBox(
                isRefreshing = state.refreshing && state.groups !is NetworkResult.Loading,
                onRefresh = onRetry,
                modifier = Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth().weight(1f),
            ) {
                if (selected == null) {
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(ShopSpace.md)) {
                        item {
                            when (state.groups) {
                                is NetworkResult.Loading -> ShopSkeleton(Modifier.fillMaxWidth())
                                is NetworkResult.Error -> CatalogNotice(R.string.catalog_category_error, onRetry)
                                is NetworkResult.Success -> ShopFeedback(stringResource(R.string.catalog_empty_category))
                            }
                        }
                    }
                } else {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val wide = maxWidth >= 600.dp
                        val content: @Composable (Modifier) -> Unit = { pane ->
                            scroll.SaveableStateProvider(selected.key) {
                                CategoryChildren(selected, artwork, onOpen, pane,
                                    failed = state.groups is NetworkResult.Error, onRetry = onRetry)
                            }
                        }
                        if (wide) {
                            Row(Modifier.fillMaxSize()) {
                                LazyColumn(Modifier.width(180.dp).fillMaxHeight().selectableGroup(),
                                    contentPadding = PaddingValues(ShopSpace.xs),
                                    verticalArrangement = Arrangement.spacedBy(ShopSpace.xxs)) {
                                    items(groups, key = { it.key }) { group ->
                                        CategoryChoice(stringResource(group.title), group == selected,
                                            { selectedKey = group.key }, Modifier.fillMaxWidth())
                                    }
                                }
                                VerticalDivider(color = colors.border)
                                content(Modifier.weight(1f))
                            }
                        } else {
                            Column {
                                LazyRow(Modifier.fillMaxWidth().selectableGroup(),
                                    contentPadding = PaddingValues(horizontal = ShopSpace.md, vertical = ShopSpace.xs),
                                    horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                                    items(groups, key = { it.key }) { group ->
                                        CategoryChoice(stringResource(group.title), group == selected, { selectedKey = group.key })
                                    }
                                }
                                HorizontalDivider(color = colors.border)
                                content(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChoice(label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalShopColors.current
    Surface(modifier, shape = MaterialTheme.shapes.small,
        color = if (selected) colors.selected else colors.surface,
        border = BorderStroke(ShopDimensions.border, if (selected) colors.action else colors.border)) {
        Box(Modifier.selectable(selected, role = Role.Tab, onClick = onSelect)
            .heightIn(min = ShopDimensions.touch).padding(horizontal = ShopSpace.sm, vertical = ShopSpace.xs),
            contentAlignment = Alignment.CenterStart) {
            Text(label, color = if (selected) colors.action else colors.ink, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun CategoryChildren(
    group: CategoryGroup,
    artwork: (String) -> Int?,
    onOpen: (String, CatalogListingScope, String, Int?) -> Unit,
    modifier: Modifier,
    failed: Boolean,
    onRetry: () -> Unit,
) {
    val title = stringResource(group.title)
    val width = if (LocalDensity.current.fontScale > 1.25f) 154.dp else 128.dp
    val children = remember(group.children) { group.children.filter { it._id.routeId() != null }.distinctBy { it._id } }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(width),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(ShopSpace.md),
        horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs),
        verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
    ) {
        item("header", span = { GridItemSpan(maxLineSpan) }) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val inline = maxWidth >= 340.dp && LocalDensity.current.fontScale <= 1.25f
                val openAll = { onOpen(group.key, CatalogListingScope.Category, title, null) }
                if (inline) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                        ShopButton(stringResource(R.string.see_all), openAll, kind = ShopButtonKind.Outlined)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                        ShopButton(stringResource(R.string.see_all), openAll, kind = ShopButtonKind.Outlined)
                    }
                }
            }
        }
        if (children.isEmpty()) item("empty", span = { GridItemSpan(maxLineSpan) }) {
            ShopFeedback(stringResource(R.string.catalog_empty_category))
        }
        items(children, key = { it._id }) { child ->
            SubcategoryTile(child, artwork(child._id)) {
                onOpen(child._id, CatalogListingScope.Subcategory, child.name.orEmpty(), child.count.takeIf { it > 0 })
            }
        }
        if (failed) item("error", span = { GridItemSpan(maxLineSpan) }) {
            CatalogNotice(R.string.catalog_category_error, onRetry)
        }
    }
}

@Composable
private fun SubcategoryTile(child: Sub, image: Int?, onClick: () -> Unit) {
    val colors = LocalShopColors.current
    val fallback = painterResource(R.drawable.product_image_placeholder)
    Surface(onClick, shape = MaterialTheme.shapes.small, color = colors.surface,
        border = BorderStroke(ShopDimensions.border, colors.border)) {
        Column(Modifier.padding(ShopSpace.sm), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            Surface(color = colors.elevated, shape = MaterialTheme.shapes.small) {
                Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                    val model = image ?: child.image?.takeIf(String::isNotBlank)
                    if (model == null) {
                        Icon(painterResource(R.drawable.category_outline), null, modifier = Modifier.size(ShopDimensions.icon),
                            tint = colors.accent)
                    } else {
                        AsyncImage(model, null, Modifier.fillMaxSize(), placeholder = fallback, error = fallback,
                            fallback = fallback, contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                    }
                }
            }
            Text(child.name.orEmpty(), style = MaterialTheme.typography.titleSmall, minLines = 2,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val count = child.count.takeIf { it > 0 }?.let { localizedCatalogCount(it) }.orEmpty()
                Text(count, Modifier.weight(1f), color = colors.muted, style = MaterialTheme.typography.labelSmall)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.accent)
            }
        }
    }
}

@Composable
internal fun localizedCatalogCount(count: Int): String {
    val digits = if (LocalLayoutDirection.current == LayoutDirection.Rtl)
        DigitHelper.digitByLocateAndSeparator(count.toString()) else DigitHelper.digitBySeparator(count.toString())
    return stringResource(R.string.catalog_item_count, digits)
}

@Composable
internal fun CatalogNotice(@StringRes message: Int, onRetry: () -> Unit) {
    ShopFeedback(stringResource(message), kind = FeedbackKind.Error,
        action = stringResource(R.string.retry_request), onAction = onRetry)
}
