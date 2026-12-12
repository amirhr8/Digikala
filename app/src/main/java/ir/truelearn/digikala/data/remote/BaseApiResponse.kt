package ir.truelearn.digikala.data.remote

import ir.truelearn.digikala.data.model.ResponseResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

abstract class BaseApiResponse {

    suspend fun <T> safeApiCall(
        requireSuccess: Boolean = false,
        apiCall: suspend () -> Response<ResponseResult<T>>,
    ): NetworkResult<T> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiCall()
                if (response.isSuccessful) {
                    val body = response.body()
                    body?.let {
                        if (requireSuccess && !it.success) return@withContext error("Request rejected")
                        return@withContext NetworkResult.Success(it.message, it.data)
                    }
                }
                return@withContext error("code : ${response.code()} , message : ${response.message()}")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                return@withContext error("Request failed")
            }
        }


    private fun <T> error(errorMessage: String): NetworkResult<T> =
        NetworkResult.Error("Api call failed : $errorMessage")
}

