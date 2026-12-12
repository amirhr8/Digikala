package ir.truelearn.digikala.feature.category

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.ui.components.OurLoading

@Composable
fun SubCategorySection(
    navController: NavHostController,
    result: NetworkResult<ir.truelearn.digikala.data.model.category.SubCategory>
) {

    val categories = result.data
    val loading = result is NetworkResult.Loading
    val toolList = categories?.tool.orEmpty()
    val digitalList = categories?.digital.orEmpty()
    val mobileList = categories?.mobile.orEmpty()
    val supermarketList = categories?.supermarket.orEmpty()
    val fashionList = categories?.fashion.orEmpty()
    val nativeList = categories?.native.orEmpty()
    val toyList = categories?.toy.orEmpty()
    val beautyList = categories?.beauty.orEmpty()
    val homeList = categories?.home.orEmpty()
    val bookList = categories?.book.orEmpty()
    val sportList = categories?.sport.orEmpty()

    if (loading) {
        val config = LocalConfiguration.current
        OurLoading(config.screenHeightDp.dp, true)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            CategoryItem(
                navController = navController,
                categoryId = "tool",
                stringResource(id = R.string.industrial_tools_and_equipment),
                toolList
            )
            CategoryItem(
                navController = navController,
                categoryId = "digital",
                title = stringResource(id = R.string.digital_goods),
                subList = digitalList
            )
            CategoryItem(
                navController = navController,
                categoryId = "mobile",
                title = stringResource(id = R.string.mobile),
                subList = mobileList
            )
            CategoryItem(
                navController = navController,
                categoryId = "fashion",
                title = stringResource(id = R.string.fashion_and_clothing),
                subList = fashionList
            )
            CategoryItem(
                navController = navController,
                categoryId = "supermarket",
                title = stringResource(id = R.string.supermarket_product),
                subList = supermarketList
            )
            CategoryItem(
                navController = navController,
                categoryId = "native",
                title = stringResource(id = R.string.native_and_local_products),
                subList = nativeList
            )
            CategoryItem(
                navController = navController,
                categoryId = "toy",
                title = stringResource(id = R.string.toys_children_and_babies),
                subList = toyList
            )
            CategoryItem(
                navController = navController,
                categoryId = "beauty",
                title = stringResource(id = R.string.beauty_and_health),
                subList = beautyList
            )
            CategoryItem(
                navController = navController,
                categoryId = "home",
                title = stringResource(id = R.string.home_and_kitchen),
                subList = homeList
            )
            CategoryItem(
                navController = navController,
                categoryId = "book",
                title = stringResource(id = R.string.books_and_stationery),
                subList = bookList
            )
            CategoryItem(
                navController = navController,
                categoryId = "sport",
                title = stringResource(id = R.string.sports_and_travel),
                subList = sportList
            )
        }
    }


}
