package ir.truelearn.digikala

import ir.truelearn.digikala.data.remote.AddressApiInterface
import ir.truelearn.digikala.data.remote.BasketApiInterface
import ir.truelearn.digikala.data.remote.CategoryApiInterface
import ir.truelearn.digikala.data.remote.CheckoutApiInterface
import ir.truelearn.digikala.data.remote.CommentApiInterface
import ir.truelearn.digikala.data.remote.HomeApiInterface
import ir.truelearn.digikala.data.remote.ProductDetailApiInterface
import ir.truelearn.digikala.data.remote.ProfileApiInterface
import ir.truelearn.digikala.data.remote.PurchaseApiInterface
import java.lang.reflect.Method
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import kotlin.coroutines.Continuation
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

class RetrofitContractTest {
    @Test
    fun allServiceDeclarationsMatchTheReviewedSnapshot() {
        val services = listOf(
            AddressApiInterface::class.java, BasketApiInterface::class.java,
            CategoryApiInterface::class.java, CheckoutApiInterface::class.java,
            CommentApiInterface::class.java, HomeApiInterface::class.java,
            ProductDetailApiInterface::class.java, ProfileApiInterface::class.java,
            PurchaseApiInterface::class.java
        )
        val expected = checkNotNull(javaClass.getResourceAsStream("/retrofit-contract.txt"))
            .bufferedReader().use { it.readLines() }
        val actual = services.flatMap { it.declaredMethods.toList() }
            .map(::contract).sorted()
        assertEquals(expected, actual)
    }

    private fun contract(method: Method): String {
        val verbAndPath = when (val annotation = method.annotations.single()) {
            is GET -> "GET ${annotation.value}"
            is POST -> "POST ${annotation.value}"
            else -> error("Review new Retrofit method annotation: $annotation")
        }
        val types = method.genericParameterTypes
        val continuation = types.last() as ParameterizedType
        check(continuation.rawType == Continuation::class.java)
        val parameters = method.parameterAnnotations.dropLast(1).mapIndexed { index, annotations ->
            val type = describe(types[index])
            when (val annotation = annotations.single()) {
                is Query -> if (annotation.encoded) "encoded-query:${annotation.value}:$type"
                            else "query:${annotation.value}:$type"
                is Body -> "body:$type"
                else -> error("Review new Retrofit parameter annotation: $annotation")
            }
        }.joinToString(",").ifEmpty { "-" }
        return "${method.declaringClass.simpleName}.${method.name} | $verbAndPath | " +
            "$parameters | ${describe(continuation.actualTypeArguments.single())}"
    }

    private fun describe(type: Type): String = when (type) {
        java.lang.Integer::class.java -> "Int"
        is Class<*> -> type.simpleName
        is ParameterizedType -> type.actualTypeArguments.joinToString(
            separator = ",", prefix = "${describe(type.rawType)}<", postfix = ">"
        ) { describe(it) }
        is WildcardType -> describe(type.lowerBounds.firstOrNull() ?: type.upperBounds.single())
        else -> error("Review unsupported contract type: $type")
    }
}
