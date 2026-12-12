package ir.truelearn.digikala

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.data.model.purchase.PaymentCallback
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
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val fixture = "A".repeat(36)
        val valid = "truelearn://digikala?Authority=$fixture&Status=OK"
        assertEquals(PaymentCallback(fixture, true), PaymentCallback.parse(valid))
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var message: String
            scenario.onActivity { activity ->
                message = activity.getString(R.string.storefront_configuration_missing)
                val launchIntent = activity.intent
                try {
                    for (url in listOf("https://digikala", "truelearn://other.invalid", valid)) {
                        if (url != valid) assertNull(PaymentCallback.parse(url))
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url), context, MainActivity::class.java)
                        instrumentation.callActivityOnNewIntent(activity, intent)
                        assertNull(activity.intent.data)
                    }
                } finally {
                    activity.intent = launchIntent
                }
            }
            compose.onNodeWithText(message).assertIsDisplayed()
        }
    }
}
