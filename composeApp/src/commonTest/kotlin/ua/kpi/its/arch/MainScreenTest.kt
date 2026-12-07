package ua.kpi.its.arch

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import ua.kpi.its.arch.di.appModule
import ua.kpi.its.arch.main.EditRoute
import ua.kpi.its.arch.main.MainScreen
import ua.kpi.its.arch.main.ResultRoute
import kotlin.test.*

class MainScreenTest : KoinTest {

    @BeforeTest
    fun before() {
        startKoin {
            modules(appModule)
        }
    }

    @AfterTest
    fun after() {
        stopKoin()
    }

    @Test
    fun navigationWorksCorrectlyTest() = runComposeUiTest {
        val backStack = NavBackStack<NavKey>(EditRoute)

        setContent {
            MainScreen(backStack = backStack)
        }

        runOnIdle {
            assertEquals(EditRoute, backStack.last())
        }

        onNodeWithTag(EditScreenTestTag.BaseSalaryInput.tag)
            .performTextInput("1000")

        onNodeWithTag(EditScreenTestTag.ExperienceInput.tag)
            .performTextInput("3")

        onNodeWithTag(EditScreenTestTag.GetSalaryButton.tag)
            .performClick()

        waitForIdle()

        runOnIdle {
            assertIs<ResultRoute>(backStack.last())
        }

        val expectedText = "Middle"

        onNodeWithTag(ResultScreenTestTag.ResultText.tag)
            .assertExists()
            .assertTextEquals(expectedText)
    }

    @Test
    fun navigationBackToEditScreenTest() = runComposeUiTest {
        val backStack = NavBackStack<NavKey>(EditRoute)

        setContent {
            MainScreen(backStack = backStack)
        }

        onNodeWithTag(EditScreenTestTag.BaseSalaryInput.tag)
            .performTextInput("1000")

        onNodeWithTag(EditScreenTestTag.ExperienceInput.tag)
            .performTextInput("3")

        onNodeWithTag(EditScreenTestTag.GetSalaryButton.tag)
            .performClick()

        waitForIdle()

        onNodeWithTag(ResultScreenTestTag.ReturnButton.tag)
            .performClick()

        waitForIdle()

        runOnIdle {
            assertEquals(EditRoute, backStack.last())
        }

        onNodeWithTag(EditScreenTestTag.BaseSalaryInput.tag)
            .assertExists()
            .assertTextEquals("1000")
    }
}
