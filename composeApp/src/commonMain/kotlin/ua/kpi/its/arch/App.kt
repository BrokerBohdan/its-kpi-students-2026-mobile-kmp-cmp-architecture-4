package ua.kpi.its.arch

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration
import ua.kpi.its.arch.di.appModule
import ua.kpi.its.arch.main.MainScreen

private val AppColors = lightColorScheme(
    primary = Color(0xFF315DA8),
    onPrimary = Color.White,
    secondary = Color(0xFF52677F),
    background = Color(0xFFF5F7FB),
    surface = Color.White,
    onSurface = Color(0xFF1B1B1F),
    error = Color(0xFFBA1A1A),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    ),
)

@Composable
fun App() {
    KoinApplication(
        configuration = koinConfiguration {
            modules(appModule)
        },
    ) {
        MaterialTheme(
            colorScheme = AppColors,
            shapes = AppShapes,
            typography = AppTypography,
        ) {

            /**
             * ***********************************************************************
             * ***********************************************************************
             * *************** NO NEED TO EDIT AFTER THIS POINT **********************
             * ***********************************************************************
             * ***********************************************************************
             */
            MainScreen()
        }
    }
}
