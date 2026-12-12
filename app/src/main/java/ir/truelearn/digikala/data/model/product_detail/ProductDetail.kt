package ir.truelearn.digikala.data.model.product_detail

import com.google.gson.JsonObject
import ir.truelearn.digikala.data.model.basket.CartItem
import ir.truelearn.digikala.data.model.basket.CartStatus

data class ProductDetail(
    val _id: String? = null,
    val name: String? = null,
    val seller: String? = null,
    val category: String? = null,
    val categoryId: String? = null,
    val price: Long? = null,
    val description: String? = null,
    val discountPercent: Int? = null,
    val star: Double? = null,
    val starCount: Int? = null,
    val viewCount: Int? = null,
    val commentCount: Int? = null,
    val questionCount: Int? = null,
    val agreeCount: Int? = null,
    val agreePercent: Int? = null,
    val imageSlider: List<SliderImage>? = null,
    val colors: List<ProductColor>? = null,
    val comments: List<Comment>? = null,
    val priceList: List<Price>? = null,
    val technicalFeatures: JsonObject? = null
)

internal fun ProductDetail.primaryImage(): String =
    imageSlider.orEmpty().firstNotNullOfOrNull { it?.image?.takeIf(String::isNotBlank) }.orEmpty()

internal fun ProductDetail.toBasketItem() = CartItem(
    itemId = _id.orEmpty(),
    name = name.orEmpty(),
    seller = seller.orEmpty(),
    price = price ?: 0,
    discountPercent = discountPercent ?: 0,
    image = primaryImage(),
    count = 1,
    cartStatus = CartStatus.CURRENT_CART,
)

data class SliderImage(
    val _id: String,
    val image: String,
    val productId: String
)

data class ProductColor(
    val _id: String,
    val color: String,
    val code: String
)

data class Price(
    val persianDate: String,
    val price: Long
)


data class Comment(
    val _id: String,
    val title: String,
    val description: String,
    val star: Int,
    val productId: String,
    val userId: String,
    val userName: String,
    val updatedAt: String,
    val createdAt: String,
    val __v: Int
)

