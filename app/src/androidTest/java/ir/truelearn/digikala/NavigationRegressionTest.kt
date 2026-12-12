package ir.truelearn.digikala

import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.openTopLevel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationRegressionTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun topLevelDestinationsRestoreStateAndAvoidDuplicateEntries() {
        lateinit var navigation: NavHostController
        compose.setContent {
            navigation = rememberNavController()
            NavHost(navigation, startDestination = Screen.Home.route) {
                composable(Screen.Home.route) { Text("Home fixture") }
                composable(Screen.Category.route) { Text("Category fixture") }
                composable(Screen.Basket.route) {
                    var count by rememberSaveable { mutableIntStateOf(0) }
                    Button(onClick = { count++ }) { Text("Basket fixture $count") }
                }
            }
        }
        compose.runOnIdle { navigation.openTopLevel(Screen.Basket.route) }
        compose.onNodeWithText("Basket fixture 0").performClick()
        compose.runOnIdle { navigation.openTopLevel(Screen.Category.route) }
        compose.onNodeWithText("Category fixture").assertIsDisplayed()
        compose.runOnIdle { navigation.openTopLevel(Screen.Basket.route) }
        compose.onNodeWithText("Basket fixture 1").assertIsDisplayed()
        compose.runOnIdle {
            val entryId = navigation.currentBackStackEntry?.id
            navigation.openTopLevel(Screen.Basket.route)
            assertEquals(entryId, navigation.currentBackStackEntry?.id)
        }
    }
}
