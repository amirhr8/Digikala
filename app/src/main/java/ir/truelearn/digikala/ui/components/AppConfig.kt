package ir.truelearn.digikala.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.viewmodel.DataStoreViewModel
import ir.truelearn.digikala.viewmodel.ProfileViewModel

@Composable
fun rememberAppLanguage(
    profileViewModel: ProfileViewModel = hiltViewModel(),
    dataStore: DataStoreViewModel = hiltViewModel(),
): String {
    var language by remember { mutableStateOf(Constants.USER_LANGUAGE) }
    LaunchedEffect(dataStore) {
        val session = dataStore.readSession()
        val phone = session[DataStoreViewModel.USER_PHONE_KEY]
        val password = session[DataStoreViewModel.USER_PASSWORD_KEY]
        val account = session[DataStoreViewModel.USER_ID_KEY]
        language = session[DataStoreViewModel.USER_LANGUAGE_KEY] ?: Constants.PERSIAN_LANG
        Constants.USER_LANGUAGE = language
        Constants.USER_PHONE = phone ?: "null"
        Constants.USER_TOKEN = session[DataStoreViewModel.USER_TOKEN_KEY] ?: "null"
        Constants.USER_ID = account ?: "null"
        Constants.USER_NAME = session[DataStoreViewModel.USER_NAME_KEY] ?: "null"
        if (phone.isNullOrBlank() || password.isNullOrBlank() || phone == "null" || password == "null") {
            return@LaunchedEffect
        }

        val result = profileViewModel.refreshToken(phone, password)
        if (result is NetworkResult.Success) {
            val user = result.data
            if (user != null && user.token.isNotBlank() && user.id == account &&
                Constants.USER_ID == account && Constants.USER_PHONE == phone
            ) {
                dataStore.saveSession(user, password, mapOf(
                    DataStoreViewModel.USER_ID_KEY to account,
                    DataStoreViewModel.USER_TOKEN_KEY to session[DataStoreViewModel.USER_TOKEN_KEY],
                    DataStoreViewModel.USER_PASSWORD_KEY to password,
                ))
            }
        }
    }
    return language
}
