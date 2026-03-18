package com.brabhmacharya.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


data class CustomColors(
    val success: Color,
    val warning: Color,
    val info: Color,
)

val LocalCustomColors = staticCompositionLocalOf {
    CustomColors(
        success = LightColors.Success,
        warning = LightColors.Warning,
        info = LightColors.Info,
    )
}

val LocalSpacing = staticCompositionLocalOf { Spacing() }
val LocalShapes = staticCompositionLocalOf { Shapes() }