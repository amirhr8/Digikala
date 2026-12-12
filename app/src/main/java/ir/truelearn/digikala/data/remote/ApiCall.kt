package ir.truelearn.digikala.data.remote

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import ir.truelearn.digikala.data.model.ResponseResult
import java.io.EOFException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.Response

internal suspend fun <T> safeApiCall(
    requireSuccess: Boolean = false,
    apiCall: suspend () -> Response<ResponseResult<T>>,
): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (!response.isSuccessful) {
            val kind = when (response.code()) {
                401, 403 -> FailureKind.Authentication
                else -> FailureKind.Http
            }
            return NetworkResult.Error("Request failed (HTTP ${response.code()})", kind = kind)
        }

        val body = response.body()
            ?: return NetworkResult.Error("Invalid response", kind = FailureKind.Serialization)
        if (requireSuccess && !body.success) {
            return NetworkResult.Error("Request rejected", kind = FailureKind.BusinessRule)
        }
        NetworkResult.Success(body.message, body.data)
    } catch (e: CancellationException) {
        throw e
    } catch (_: JsonParseException) {
        NetworkResult.Error("Invalid response", kind = FailureKind.Serialization)
    } catch (_: MalformedJsonException) {
        NetworkResult.Error("Invalid response", kind = FailureKind.Serialization)
    } catch (_: EOFException) {
        NetworkResult.Error("Invalid response", kind = FailureKind.Serialization)
    } catch (_: IOException) {
        NetworkResult.Error("Request failed", kind = FailureKind.Network)
    } catch (_: Exception) {
        NetworkResult.Error("Request failed", kind = FailureKind.Unexpected)
    }
}
