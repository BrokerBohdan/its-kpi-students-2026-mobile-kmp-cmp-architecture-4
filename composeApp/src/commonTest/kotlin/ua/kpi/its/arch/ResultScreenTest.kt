package ua.kpi.its.arch

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import ua.kpi.its.arch.di.appModule
import ua.kpi.its.arch.result.ResultScreen
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class ResultScreenTest : KoinTest {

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
    fun displayCorrectTextForValueTest() = runComposeUiTest {
        val value = 1500.0 // Очікується "Middle"

        setContent {
            ResultScreen(value = value, onClick = {})
        }

        // Перевіряємо, що відображається текст "Middle"
        onNodeWithTag(ResultScreenTestTag.ResultText.tag)
            .assertExists()
            .assertTextEquals("Middle")
    }

    @Test
    fun toggleBetweenTextAndNumberTest() = runComposeUiTest {
        val value = 1500.0

        setContent {
            ResultScreen(value = value, onClick = {})
        }

        // Спочатку відображається "Middle"
        onNodeWithTag(ResultScreenTestTag.ResultText.tag)
            .assertTextEquals("Middle")

        onNodeWithTag(ResultScreenTestTag.ResultImage.tag)
            .performClick()

        onNodeWithTag(ResultScreenTestTag.ResultText.tag)
            .assertTextEquals("1500.0")

        onNodeWithTag(ResultScreenTestTag.ResultImage.tag)
            .performClick()

        onNodeWithTag(ResultScreenTestTag.ResultText.tag)
            .assertTextEquals("Middle")
    }

    @Test
    fun returnButtonNavigatesBackTest() = runComposeUiTest {
        var navigateBackCalled = false

        setContent {
            ResultScreen(value = 1500.0, onClick = { navigateBackCalled = true })
        }

        onNodeWithTag(ResultScreenTestTag.ReturnButton.tag)
            .performClick()

        assert(navigateBackCalled)
    }
}