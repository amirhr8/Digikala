package ir.truelearn.digikala

import com.google.gson.JsonSyntaxException
import ir.truelearn.digikala.data.model.ResponseResult
import ir.truelearn.digikala.data.remote.FailureKind
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.remote.safeApiCall
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class ApiCallTest {
    @Test
    fun unauthorizedAndMalformedResponsesHaveSafeKinds() = runTest {
        val auth = safeApiCall<String> { Response.error(401, "fixture-secret".toResponseBody()) }
        assertEquals(FailureKind.Authentication, (auth as NetworkResult.Error).kind)
        assertFalse(auth.message.orEmpty().contains("fixture-secret"))
        val bad = safeApiCall<String> { throw JsonSyntaxException("fixture-secret") }
        assertEquals(FailureKind.Serialization, (bad as NetworkResult.Error).kind)
        assertFalse(bad.message.orEmpty().contains("fixture-secret"))
    }

    @Test
    fun strictEndpointsRequireBusinessSuccess() = runTest {
        val response = Response.success(ResponseResult("fixture", "value", false))
        val strict = safeApiCall(requireSuccess = true) { response }
        assertEquals(FailureKind.BusinessRule, (strict as NetworkResult.Error).kind)
        assertEquals("value", safeApiCall { response }.data)
    }

    @Test
    fun cancellationIsPropagated() = runTest {
        val cancellation = CancellationException("fixture")
        try {
            safeApiCall<String> { throw cancellation }
            fail("Expected cancellation to be propagated")
        } catch (e: CancellationException) {
            assertSame(cancellation, e)
        }
    }
}
