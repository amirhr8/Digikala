package ir.truelearn.digikala

import androidx.navigation.NavHostController
import ir.truelearn.digikala.core.session.SessionStore
import ir.truelearn.digikala.data.model.prfile.LoginResponse
import ir.truelearn.digikala.data.datastore.DataStoreRepository
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.repository.ProfileRepository
import ir.truelearn.digikala.feature.settings.logOut
import ir.truelearn.digikala.feature.basket.BasketViewModel
import ir.truelearn.digikala.feature.profile.ProfileViewModel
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
    fun sessionCanBeReopenedAndLogoutClearsStoredIdentity() = runTest {
        val preferences = MemoryPreferences()
        val session = SessionStore(preferences)
        assertNull(session.restore())
        assertNull(session.state.value.token)
        assertEquals("fa", session.state.value.language)
        val user = LoginResponse("fixture-phone", "u1", "Fixture", "buyer", "session-fixture")
        assertTrue(session.saveLogin(user, "fixture-password"))
        session.setAddressIndex(2)

        val reopened = SessionStore(preferences)
        assertEquals("fixture-password", reopened.restore()?.password)
        assertEquals("session-fixture", reopened.state.value.token)
        assertEquals(2, reopened.state.value.addressIndex)

        val navigation = mock(NavHostController::class.java)
        val profile = ProfileViewModel(mock(ProfileRepository::class.java), reopened)
        val basket = mock(BasketViewModel::class.java)
        logOut(navigation, profile, basket)
        runCurrent()

        assertFalse(reopened.state.value.signedIn)
        assertFalse(profile.signIn.value.showPassword)
        val signedOut = SessionStore(preferences)
        assertNull(signedOut.restore())
        assertEquals(listOf(null, null, null, null, null), listOf(
            signedOut.state.value.token, signedOut.state.value.account, signedOut.state.value.name,
            signedOut.state.value.phone, signedOut.state.value.addressIndex,
        ))
        verify(basket).deleteAllItems()
        verify(navigation).navigate(Screen.Profile.route)
    }

    @Test
    fun aStaleRefreshCannotWriteAfterLogout() = runTest {
        val preferences = MemoryPreferences()
        val session = SessionStore(preferences)
        val user = LoginResponse("fixture-phone", "u1", "Fixture", "buyer", "fixture-before-logout")
        session.saveLogin(user, "fixture-password")
        val refresh = requireNotNull(session.restore())
        session.clear()
        assertFalse(session.saveRefresh(user.copy(token = "fixture-after-logout"), refresh))
        assertNull(session.state.value.token)
        assertNull(SessionStore(preferences).restore())
    }

    internal class MemoryPreferences : DataStoreRepository {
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
