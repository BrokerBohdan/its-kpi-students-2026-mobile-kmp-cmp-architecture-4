package ua.kpi.its.arch.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import ua.kpi.its.arch.edit.EditScreen
import ua.kpi.its.arch.result.ResultScreen

@Serializable
sealed interface Route : NavKey

@Serializable
data object EditRoute : Route

@Serializable
data class ResultRoute(val value: Double) : Route

private val config = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(EditRoute::class, EditRoute.serializer())
            subclass(ResultRoute::class, ResultRoute.serializer())
        }
    }
}

@Composable
fun MainScreen(
    backStack: NavBackStack<NavKey> = rememberNavBackStack(config, EditRoute)
) {
    NavDisplay(
        backStack = backStack,
        modifier = Modifier.fillMaxSize(),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<EditRoute> {
                EditScreen(
                    onClick = { salary ->
                        backStack.add(ResultRoute(salary))
                    }
                )
            }

            entry<ResultRoute> { key ->
                ResultScreen(
                    value = key.value,
                    onClick = {
                        backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}
