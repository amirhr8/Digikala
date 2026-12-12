package ir.truelearn.digikala

import androidx.navigation.NavHostController
import ir.truelearn.digikala.data.datastore.DataStoreRepository
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.ui.screens.profile.ProfileScreenState
import ir.truelearn.digikala.ui.screens.profile.logOut
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.viewmodel.BasketViewModel
import ir.truelearn.digikala.viewmodel.DataStoreViewModel
import ir.truelearn.digikala.viewmodel.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

@OptIn(ExperimentalCoroutinesApi::class)
class SessionRegressionTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun sessionCanBeReadByANewViewModelAndLogoutClearsStoredIdentity() = runTest {
        val repository = MemoryPreferences()
        val session = DataStoreViewModel(repository)
        assertNull(session.getUserToken())
        assertNull(session.getUserPassword())
        assertEquals("fa", session.getUserLanguage())

        session.saveUserToken("session-fixture")
        session.saveUserId("u1")
        session.saveUserName("Fixture")
        session.saveUserPhoneNumber("fixture-phone")
        session.saveUserPassword("fixture-password")
        session.saveUserAddressIndex("2")
        runCurrent()
        val reopenedSession = DataStoreViewModel(repository)
        assertEquals("session-fixture", reopenedSession.getUserToken())
        assertEquals("fixture-password", reopenedSession.getUserPassword())

        val navigation = mock(NavHostController::class.java)
        val profile = ProfileViewModel(mock(ProfileRepository::class.java))
        val basket = mock(BasketViewModel::class.java)
        val originalToken = Constants.USER_TOKEN
        try {
            Constants.USER_TOKEN = "session-fixture"
            logOut(navigation, reopenedSession, profile, basket)
            runCurrent()
            assertEquals("null", Constants.USER_TOKEN)
            assertEquals(listOf(null, null, null, null, null, null), listOf(
                session.getUserToken(), session.getUserId(), session.getUserName(),
                session.getUserPhoneNumber(), session.getUserPassword(), session.getUserAddressIndex()
            ))
            assertEquals(ProfileScreenState.LOGIN_STATE, profile.screenState)
            verify(basket).deleteAllItems()
            verify(navigation).navigate(Screen.Profile.route)
        } finally {
            Constants.USER_TOKEN = originalToken
        }
    }

    @Test
    fun aStaleRefreshCannotWriteAfterLogout() = runTest {
        val repository = MemoryPreferences()
        val session = DataStoreViewModel(repository)
        session.saveUserToken("fixture-before-logout")
        runCurrent()
        val expected = mapOf(DataStoreViewModel.USER_TOKEN_KEY to "fixture-before-logout")
        session.clearSession()
        assertFalse(repository.replaceStrings(expected, mapOf(DataStoreViewModel.USER_TOKEN_KEY to "fixture-new")))
        assertNull(session.getUserToken())
    }

    private class MemoryPreferences : DataStoreRepository {
        private val strings = mutableMapOf<String, String>()
        override suspend fun putString(key: String, value: String) { strings[key] = value }
        override suspend fun getString(key: String): String? = strings[key]
        override suspend fun putStrings(values: Map<String, String?>) {
            for ((key, value) in values) if (value == null) strings.remove(key) else strings[key] = value
        }
        override suspend fun replaceStrings(expected: Map<String, String?>, values: Map<String, String?>): Boolean {
            if (!expected.all { (key, value) -> strings[key] == value }) return false
            putStrings(values)
            return true
        }
        override suspend fun getStrings(keys: Set<String>) = keys.associateWith { strings[it] }
        override suspend fun putInt(key: String, value: Int) = error("Unexpected integer write")
        override suspend fun getInt(key: String): Int? = error("Unexpected integer read")
    }
}
