package ua.kpi.its.arch

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/**
 * ***********************************************************************
 * ***********************************************************************
 * ************************ NO NEED TO EDIT ******************************
 * ***********************************************************************
 * ***********************************************************************
 */

fun main() = application {
    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        width = 576.dp,
        height = 1024.dp,
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "Architecture Lab",
        state = windowState,
    ) {
        App()
    }
}