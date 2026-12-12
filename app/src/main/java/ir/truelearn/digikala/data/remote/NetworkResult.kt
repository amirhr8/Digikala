package ir.truelearn.digikala.data.remote

sealed class NetworkResult<T>(
    val message: String? = null,
    val data: T? = null
) {
    class Success<T>(message: String, data: T) : NetworkResult<T>(message, data)
    class Error<T>(
        message: String,
        data: T? = null,
        val kind: FailureKind = FailureKind.Unexpected,
    ) : NetworkResult<T>(message, data)
    class Loading<T> : NetworkResult<T>()
}

enum class FailureKind { Network, Http, Authentication, Serialization, BusinessRule, Storage, InvalidInput, MissingConfiguration, Unexpected }
