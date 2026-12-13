package ir.truelearn.digikala.navigation

import java.net.URLEncoder
import ir.truelearn.digikala.data.source.CatalogListingScope

sealed class Screen(val route: String) {

    data object Splash : Screen("splash_screen")
    data object Home : Screen("home_screen")
    data object Category : Screen("category_screen")
    data object Basket : Screen("basket_screen")
    data object Profile : Screen("profile_screen")
    data object Checkout : Screen("checkout_screen")
    data object ConfirmPurchase : Screen("confirm_purchase_screen")
    data object ProductDetail : Screen("product_detail_screen")
    data object ProductDescription : Screen("product_description_screen")
    data object ProductTechnicalFeatures : Screen("product_technical_features")
    data object ProductPriceChart : Screen("product_price_chart")
    data object NewComment : Screen("new_comment_screen")
    data object AllComment : Screen("all_comment_screen")
    data object WebView : Screen("webView_screen")
    data object Setting : Screen("setting_screen")
    data object UserAccount : Screen("User_Account_Screen")
    data object FavoriteList : Screen("favorite_list_screen")
    data object ShowAddressScreen : Screen("show_address_screen")
    data object AddAddressScreen : Screen("add_address_screen")
    data object TabLayoutScreen: Screen("tab_layout_screen")
    data object SubCategoryScreen : Screen("sub_category_screen")

    fun withArgs(vararg args: Any): String {
        return buildString {
            append(route)
            args.forEach {
                append("/").append(encodeArgument(it.toString()))
            }
        }
    }

    fun withQuery(vararg arguments: Pair<String, String>): String =
        route + arguments.joinToString(prefix = "?", separator = "&") { (key, value) ->
            "${encodeArgument(key)}=${encodeArgument(value)}"
        }

}

internal fun encodeArgument(value: String): String =
    URLEncoder.encode(value, "UTF-8").replace("+", "%20")

internal fun String?.routeId(): String? = this?.takeIf { it.isNotBlank() && it.length <= 512 }

internal fun String?.addressOrigin(): Int? = this?.toIntOrNull()?.takeIf { it >= -1 }

internal fun String?.orderAmount(): Long? = this?.toLongOrNull()?.takeIf { it in 1..Long.MAX_VALUE / 10 }

internal fun paymentRoute(orderId: String, toman: Long, fingerprint: String = "", account: String = ""): String =
    Screen.ConfirmPurchase.withArgs(orderId, toman) +
        "?cart=${encodeArgument(fingerprint)}&account=${encodeArgument(account)}"

internal fun catalogListingRoute(id: String, scope: CatalogListingScope, title: String, count: Int?): String =
    Screen.SubCategoryScreen.withArgs(id) +
        "?scope=${scope.name}&title=${encodeArgument(title.take(160))}&count=${count ?: ""}"
