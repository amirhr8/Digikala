package ir.truelearn.digikala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.truelearn.digikala.data.datastore.DataStoreRepository
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.util.Constants.PERSIAN_LANG
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class DataStoreViewModel @Inject constructor(
    private val repository: DataStoreRepository
) : ViewModel() {


    companion object {
        const val USER_LANGUAGE_KEY = "USER_LANGUAGE_KEY"
        const val USER_TOKEN_KEY = "USER_TOKEN_KEY"
        const val USER_ID_KEY = "USER_ID_KEY"
        const val USER_PHONE_KEY = "USER_PHONE_KEY"
        const val USER_PASSWORD_KEY = "USER_PASSWORD_KEY"
        const val USER_NAME_KEY = "USER_NAME_KEY"
        const val USER_ADDRESS_KEY = "USER_ADDRESS_KEY"

    }

    suspend fun readSession(): Map<String, String?> = repository.getStrings(setOf(
        USER_LANGUAGE_KEY, USER_TOKEN_KEY, USER_ID_KEY, USER_PHONE_KEY, USER_PASSWORD_KEY, USER_NAME_KEY,
    ))

    suspend fun saveSession(
        user: LoginResponse,
        password: String,
        expected: Map<String, String?> = emptyMap(),
    ): Boolean {
        val saved = repository.replaceStrings(expected, mapOf(
            USER_TOKEN_KEY to user.token,
            USER_ID_KEY to user.id,
            USER_PHONE_KEY to user.phone,
            USER_PASSWORD_KEY to password,
            USER_NAME_KEY to user.name,
        ))
        if (saved) {
            Constants.USER_TOKEN = user.token
            Constants.USER_ID = user.id
            Constants.USER_PHONE = user.phone
            Constants.USER_NAME = user.name ?: "null"
        }
        return saved
    }

    suspend fun clearSession() {
        repository.putStrings(mapOf(
            USER_TOKEN_KEY to null,
            USER_ID_KEY to null,
            USER_PHONE_KEY to null,
            USER_PASSWORD_KEY to null,
            USER_NAME_KEY to null,
            USER_ADDRESS_KEY to null,
        ))
        Constants.USER_TOKEN = "null"
        Constants.USER_ID = "null"
        Constants.USER_PHONE = "null"
        Constants.USER_NAME = "null"
    }

    fun saveUserLanguage(value: String) {
        viewModelScope.launch {
            repository.putString(USER_LANGUAGE_KEY, value)
        }
    }

    fun getUserLanguage(): String = runBlocking {
        repository.getString(USER_LANGUAGE_KEY) ?: PERSIAN_LANG
    }

    fun saveUserToken(value: String) {
        viewModelScope.launch {
            repository.putString(USER_TOKEN_KEY, value)
        }
    }

    fun getUserToken(): String? = runBlocking {
        repository.getString(USER_TOKEN_KEY)
    }

    fun saveUserId(value: String) {
        viewModelScope.launch {
            repository.putString(USER_ID_KEY, value)
        }
    }

    fun getUserId(): String? = runBlocking {
        repository.getString(USER_ID_KEY)
    }

    fun saveUserPhoneNumber(value: String) {
        viewModelScope.launch {
            repository.putString(USER_PHONE_KEY, value)
        }
    }

    fun getUserPhoneNumber(): String? = runBlocking {
        repository.getString(USER_PHONE_KEY)
    }


    fun saveUserPassword(value: String) {
        viewModelScope.launch {
            repository.putString(USER_PASSWORD_KEY, value)
        }
    }

    fun getUserPassword(): String? = runBlocking {
        repository.getString(USER_PASSWORD_KEY)
    }


    fun saveUserName(value: String) {
        viewModelScope.launch {
            repository.putString(USER_NAME_KEY, value)
        }
    }

    fun getUserName(): String? = runBlocking {
        repository.getString(USER_NAME_KEY)
    }

    fun saveUserAddressIndex(value: String) {
        viewModelScope.launch {
            repository.putString(USER_ADDRESS_KEY, value)
        }
    }

    fun getUserAddressIndex(): String? = runBlocking {
        repository.getString(USER_ADDRESS_KEY)
    }
}