package ua.kpi.its.arch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

/**
 * ***********************************************************************
 * ***********************************************************************
 * ************************ NO NEED TO EDIT ******************************
 * ***********************************************************************
 * ***********************************************************************
 */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}
