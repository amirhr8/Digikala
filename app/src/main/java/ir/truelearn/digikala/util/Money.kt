package ir.truelearn.digikala.util

import ir.truelearn.digikala.data.model.basket.CartDetails
import ir.truelearn.digikala.data.model.basket.CartItem
import java.math.BigInteger

internal object Money {
    fun add(first: Long, second: Long): Long? =
        if (first < 0 || second < 0 || first > Long.MAX_VALUE - second) null else first + second

    fun multiply(amount: Long, quantity: Int): Long? =
        if (amount < 0 || quantity < 0 || (quantity != 0 && amount > Long.MAX_VALUE / quantity)) null
        else amount * quantity

    fun toRial(toman: Long): Long? = multiply(toman, 10)

    fun discountAmount(price: Long, percent: Int): Long? {
        if (price < 0 || percent > 100) return null
        if (percent <= 0) return 0
        return (price / 100) * percent + (price % 100) * percent / 100
    }

    fun discountPercent(discount: Long, total: Long): Int {
        if (total <= 0 || discount !in 0..total) return 0
        return BigInteger.valueOf(discount).multiply(BigInteger.valueOf(100))
            .divide(BigInteger.valueOf(total)).toInt()
    }

    fun cartDetails(items: List<CartItem>): CartDetails? {
        var count = 0
        var total = 0L
        var payable = 0L
        for (item in items) {
            if (item.count <= 0 || count > Int.MAX_VALUE - item.count) return null
            val discounted = DigitHelper.applyDiscount(item.price, item.discountPercent) ?: return null
            total = add(total, multiply(item.price, item.count) ?: return null) ?: return null
            payable = add(payable, multiply(discounted, item.count) ?: return null) ?: return null
            count += item.count
        }
        return CartDetails(count, total, total - payable, payable)
    }
}
