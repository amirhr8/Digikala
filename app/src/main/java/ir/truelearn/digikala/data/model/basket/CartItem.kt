package ir.truelearn.digikala.data.model.basket

import java.security.MessageDigest
import androidx.room.Entity
import androidx.room.PrimaryKey
import ir.truelearn.digikala.util.Constants.SHOPPING_CART_TABLE

@Entity(tableName = SHOPPING_CART_TABLE)
data class CartItem(
    @PrimaryKey
    val itemId: String,
    val name: String,
    val seller: String,
    val price: Long,
    val discountPercent: Int,
    val image: String,
    val count: Int,
    val cartStatus: CartStatus
)

internal fun List<CartItem>.checkoutFingerprint(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    for (item in sortedBy(CartItem::itemId)) {
        digest.update("${item.itemId.length}:${item.itemId}:${item.count}:${item.price}:${item.discountPercent};".toByteArray())
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}
