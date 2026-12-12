package ir.truelearn.digikala.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import android.net.Uri
import ir.truelearn.digikala.feature.checkout.PurchaseViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.ui.screens.*
import ir.truelearn.digikala.feature.basket.BasketScreen
import ir.truelearn.digikala.feature.category.CategoryScreen
import ir.truelearn.digikala.feature.category.SubCategoryScreen
import ir.truelearn.digikala.feature.checkout.CheckoutScreen
import ir.truelearn.digikala.feature.checkout.ConfirmPurchaseScreen
import ir.truelearn.digikala.feature.home.HomeScreen
import ir.truelearn.digikala.feature.home.WebPageScreen
import ir.truelearn.digikala.feature.product.*
import ir.truelearn.digikala.feature.address.AddAddressScreen
import ir.truelearn.digikala.feature.favorites.FavoriteListScreen
import ir.truelearn.digikala.feature.profile.ProfileScreen
import ir.truelearn.digikala.feature.settings.SettingScreen
import ir.truelearn.digikala.feature.address.ShowAddressScreen
import ir.truelearn.digikala.feature.profile.UserAccountScreen
import ir.truelearn.digikala.feature.orders.TabLayoutScreen
import ir.truelearn.digikala.ui.screens.splash.SplashScreen

@Composable
fun SetupNavGraph(navController: NavHostController, purchaseViewModel: PurchaseViewModel) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(route = Screen.Category.route) {
            CategoryScreen(navController = navController)
        }

        composable(route = Screen.Basket.route) {
            BasketScreen(navController = navController)
        }

        composable(route = Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }

        composable(route = Screen.Checkout.route) {
            CheckoutScreen(navController = navController)
        }

        composable(route = Screen.ConfirmPurchase.route + "/{orderId}/{orderPrice}?cart={cart}&account={account}",
            arguments = listOf(
                navArgument("orderId") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                },
                navArgument("cart") { defaultValue = "" },
                navArgument("account") { defaultValue = "" },
                navArgument("orderPrice") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("orderId")?.let { orderId ->
                it.arguments!!.getString("orderPrice")?.let { orderPrice ->
                    ConfirmPurchaseScreen(
                        navController = navController,
                        orderId = orderId,
                        orderPrice = orderPrice,
                        purchaseViewModel = purchaseViewModel,
                        cartFingerprint = it.arguments?.getString("cart").orEmpty(),
                        expectedAccount = it.arguments?.getString("account").orEmpty()
                    )
                }
            }


        }




        composable(route = Screen.NewComment.route + "?productId={productId}&productName={productName}&imageUrl={imageUrl}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                },
                navArgument("productName") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                },
                navArgument("imageUrl") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("productId")?.let { productId ->
                it.arguments!!.getString("productName")?.let { productName ->
                    it.arguments!!.getString("imageUrl")?.let { imageUrl ->
                        NewCommentScreen(
                            navController = navController,
                            productId = productId,
                            productName = productName,
                            imageUrl = imageUrl
                        )
                    }
                }
            }


        }


        composable(route = Screen.ProductDetail.route + "/{productId}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("productId")?.let { productId ->
                ProductDetailScreen(
                    navController = navController,
                    productId = productId
                )
            }

        }

        composable(route = Screen.AllComment.route + "/{productId}/{commentsCount}/{pageName}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                },
                navArgument("commentsCount") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                },
                navArgument("pageName") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("productId")?.let { productId ->
                it.arguments!!.getString("commentsCount")?.let { commentsCount ->
                    it.arguments!!.getString("pageName")?.let { pageName ->
                        AllProductCommentsScreen(
                            navController = navController,
                            productId = productId,
                            commentsCount = commentsCount,
                            pageName = pageName
                        )
                    }
                }
            }

        }

        composable(route = Screen.ProductDescription.route + "/{description}",
            arguments = listOf(
                navArgument("description") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("description")?.let { description ->
                ProductDescriptionScreen(
                    navController = navController,
                    description = description
                )
            }

        }

        composable(route = Screen.ProductTechnicalFeatures.route + "/{jsonString}",
            arguments = listOf(
                navArgument("jsonString") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("jsonString")?.let { jsonString ->
                ProductTechnicalFeaturesScreen(
                    navController = navController,
                    jsonString = jsonString
                )
            }

        }


        composable(route = Screen.ProductPriceChart.route + "?jsonString={jsonString}",
            arguments = listOf(
                navArgument("jsonString") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("jsonString")?.let { jsonString ->
                ProductPriceChartScreen(
                    navController = navController,
                    jsonString = jsonString
                )
            }

        }


        composable(
            route = Screen.WebView.route + "?url={url}",
            arguments = listOf(navArgument("url") {
                type = NavType.StringType
                defaultValue = ""
                nullable = true
            })
        ) {
            val url = it.arguments?.getString("url")
            url?.let {
                WebPageScreen(navController = navController, url = url)
            }
        }


        composable(route = Screen.Setting.route) {
            SettingScreen(navController = navController)
        }

        composable(route = Screen.UserAccount.route) {
            UserAccountScreen(navController = navController)
        }

        composable(route = Screen.FavoriteList.route) {
            FavoriteListScreen(navController = navController)
        }

        composable(route = Screen.ShowAddressScreen.route + "/{isFromBasket}",
            arguments = listOf(
                navArgument("isFromBasket") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("isFromBasket")?.let { isFromBasket ->
                ShowAddressScreen(
                    navController = navController,
                    isFromBasket = isFromBasket.toInt()
                )
            }

        }

        composable(route = Screen.AddAddressScreen.route) {
            AddAddressScreen(navController = navController)
        }


        composable(route = Screen.TabLayoutScreen.route + "?orders={orders}",
            arguments = listOf(
                navArgument("orders") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("orders")?.let { orders ->
                TabLayoutScreen(
                    navController = navController,
                    orders = orders
                )
            }

        }


        composable(route = Screen.SubCategoryScreen.route + "/{categoryId}",
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.StringType
                    defaultValue = " "
                    nullable = true
                }
            )
        ) {
            it.arguments!!.getString("categoryId")?.let { categoryId ->
                SubCategoryScreen(
                    navController = navController,
                    categoryId = categoryId
                )
            }

        }


    }
    LaunchedEffect(navController, purchaseViewModel) {
        purchaseViewModel.returnedOrder.collect { payment ->
            if (payment == null) return@collect
            val entry = navController.currentBackStackEntry
            if (entry?.arguments?.getString("orderId") != payment.orderId) {
                navController.navigate(Screen.ConfirmPurchase.withArgs(Uri.encode(payment.orderId), payment.toman)) {
                    launchSingleTop = true
                    if (entry?.destination?.route == Screen.Splash.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
            purchaseViewModel.consumeReturn()
        }
    }

}