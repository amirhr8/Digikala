package ir.truelearn.digikala

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.util.Constants
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupRegressionTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Before
    fun requireBlankConfiguration() {
        check(BuildConfig.X_API_KEY.isEmpty() && BuildConfig.KEY.isEmpty() &&
            BuildConfig.IV.isEmpty() && BuildConfig.ZARINPAL_MERCHANT_ID.isEmpty()
        ) { "Run the startup tests with blank client configuration." }
    }

    @Test
    fun missingConfigurationDisplaysLocalizedMessageEvenAfterRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var message: String
            scenario.onActivity { message = it.getString(R.string.storefront_configuration_missing) }
            compose.onNodeWithText(message).assertIsDisplayed()
            scenario.recreate()
            compose.onNodeWithText(message).assertIsDisplayed()
        }
    }

    @Test
    fun callbackEntryPointAcceptsItsSchemeAndHostAndIgnoresOthers() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val initialFlag = Constants.isFromPurchase
        val initialUrl = Constants.afterPurchaseUrl
        try {
            Constants.isFromPurchase = false
            Constants.afterPurchaseUrl = ""
            for (url in listOf<String?>(null, "https://digikala", "truelearn://other.invalid")) {
                val intent = Intent(context, MainActivity::class.java).setData(url?.let(Uri::parse))
                ActivityScenario.launch<MainActivity>(intent).use { scenario ->
                    scenario.onActivity {
                        assertFalse(Constants.isFromPurchase)
                        assertEquals("", Constants.afterPurchaseUrl)
                    }
                }
            }

            val callback = "truelearn://digikala?Authority=fixture&Status=OK"
            val intent = Intent(context, MainActivity::class.java).setData(Uri.parse(callback))
            ActivityScenario.launch<MainActivity>(intent).use { scenario ->
                scenario.onActivity {
                    assertTrue(Constants.isFromPurchase)
                    assertEquals(callback, Constants.afterPurchaseUrl)
                }
            }
        } finally {
            Constants.isFromPurchase = initialFlag
            Constants.afterPurchaseUrl = initialUrl
        }
    }
}
