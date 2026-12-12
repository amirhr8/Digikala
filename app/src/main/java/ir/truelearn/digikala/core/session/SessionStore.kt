package ir.truelearn.digikala.core.session

import ir.truelearn.digikala.data.datastore.DataStoreRepository
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.util.Constants
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SessionState(
    val initialized: Boolean = false,
    val account: String? = null,
    val token: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val language: String = Constants.PERSIAN_LANG,
    val addressIndex: Int? = null,
) {
    val signedIn: Boolean get() = token != null

    override fun toString(): String = "SessionState(initialized=$initialized, signedIn=$signedIn)"
}

internal class RefreshCredentials(
    val account: String,
    val phone: String,
    val password: String,
    val expected: Map<String, String?>,
)

@Singleton
class SessionStore @Inject constructor(private val preferences: DataStoreRepository) {
    private val lock = Mutex()
    private val _state = MutableStateFlow(SessionState())
    val state = _state.asStateFlow()

    internal suspend fun restore(): RefreshCredentials? = lock.withLock {
        val fields = preferences.getStrings(KEYS + USER_LANGUAGE_KEY)
        _state.value = SessionState(
            initialized = true,
            account = fields[USER_ID_KEY].sessionValue(),
            token = fields[USER_TOKEN_KEY].sessionValue(),
            name = fields[USER_NAME_KEY].sessionValue(),
            phone = fields[USER_PHONE_KEY].sessionValue(),
            language = fields[USER_LANGUAGE_KEY]?.takeIf {
                it == Constants.PERSIAN_LANG || it == Constants.ENGLISH_LANG
            } ?: Constants.PERSIAN_LANG,
            addressIndex = fields[USER_ADDRESS_KEY]?.toIntOrNull()?.takeIf { it >= 0 },
        )
        val account = _state.value.account ?: return@withLock null
        val phone = _state.value.phone ?: return@withLock null
        val password = fields[USER_PASSWORD_KEY].sessionValue() ?: return@withLock null
        RefreshCredentials(account, phone, password, mapOf(
            USER_ID_KEY to account,
            USER_TOKEN_KEY to fields[USER_TOKEN_KEY],
            USER_PASSWORD_KEY to password,
        ))
    }

    suspend fun saveLogin(user: LoginResponse, password: String): Boolean =
        save(user, password, emptyMap())

    internal suspend fun saveRefresh(user: LoginResponse, credential: RefreshCredentials): Boolean =
        user.id == credential.account && save(user, credential.password, credential.expected)

    private suspend fun save(user: LoginResponse, password: String, expected: Map<String, String?>): Boolean =
        lock.withLock {
            if (user.token.isBlank() || user.id.isBlank()) return@withLock false
            val saved = preferences.replaceStrings(expected, mapOf(
                USER_TOKEN_KEY to user.token,
                USER_ID_KEY to user.id,
                USER_PHONE_KEY to user.phone,
                USER_PASSWORD_KEY to password,
                USER_NAME_KEY to user.name,
            ))
            if (saved) _state.value = _state.value.copy(
                initialized = true, account = user.id, token = user.token, phone = user.phone,
                name = user.name.sessionValue(),
            )
            saved
        }

    suspend fun clear() = lock.withLock {
        preferences.putStrings(KEYS.associateWith { null })
        _state.value = SessionState(initialized = true, language = _state.value.language)
    }

    suspend fun setLanguage(value: String) = lock.withLock {
        preferences.putString(USER_LANGUAGE_KEY, value)
        _state.value = _state.value.copy(language = value)
    }

    suspend fun setAddressIndex(index: Int) = lock.withLock {
        if (!_state.value.signedIn || index < 0) return@withLock
        preferences.putString(USER_ADDRESS_KEY, index.toString())
        _state.value = _state.value.copy(addressIndex = index)
    }

    suspend fun setName(account: String?, name: String) = lock.withLock {
        if (account == null || account != _state.value.account) return@withLock
        preferences.putString(USER_NAME_KEY, name)
        _state.value = _state.value.copy(name = name)
    }

    internal suspend fun persistedIdentity(): Map<String, String?> =
        preferences.getStrings(setOf(USER_ID_KEY, USER_TOKEN_KEY))

    internal companion object {
        const val USER_LANGUAGE_KEY = "USER_LANGUAGE_KEY"
        const val USER_TOKEN_KEY = "USER_TOKEN_KEY"
        const val USER_ID_KEY = "USER_ID_KEY"
        const val USER_PHONE_KEY = "USER_PHONE_KEY"
        const val USER_PASSWORD_KEY = "USER_PASSWORD_KEY"
        const val USER_NAME_KEY = "USER_NAME_KEY"
        const val USER_ADDRESS_KEY = "USER_ADDRESS_KEY"
        private val KEYS = setOf(USER_TOKEN_KEY, USER_ID_KEY, USER_PHONE_KEY, USER_PASSWORD_KEY, USER_NAME_KEY, USER_ADDRESS_KEY)
    }
}

internal fun String?.sessionValue() = this?.takeIf { it.isNotBlank() && it != "null" }
