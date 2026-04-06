package com.brabhmacharya.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Hoisted top-level val — allocated once at class-load time, never re-allocated
 * on recomposition. Creating Typography inline inside @Composable was causing
 * 15 TextStyle allocations per frame during heavy recomposition.
 */
private val AppMaterialTypography = Typography(
    displayLarge = AppTypography.displayLarge,
    displayMedium = AppTypography.displayMedium,
    displaySmall = AppTypography.displaySmall,
    headlineLarge = AppTypography.headlineLarge,
    headlineMedium = AppTypography.headlineMedium,
    headlineSmall = AppTypography.headlineSmall,
    titleLarge = AppTypography.titleLarge,
    titleMedium = AppTypography.titleMedium,
    titleSmall = AppTypography.titleSmall,
    bodyLarge = AppTypography.bodyLarge,
    bodyMedium = AppTypography.bodyMedium,
    bodySmall = AppTypography.bodySmall,
    labelLarge = AppTypography.labelLarge,
    labelMedium = AppTypography.labelMedium,
    labelSmall = AppTypography.labelSmall,
)

private val LightCustomColors = CustomColors(
    success = LightColors.Success,
    warning = LightColors.Warning,
    info = LightColors.Info,
)

private val DarkCustomColors = CustomColors(
    success = DarkColors.Success,
    warning = DarkColors.Warning,
    info = DarkColors.Info,
)

private val DefaultSpacing = Spacing()
private val DefaultShapes = Shapes()

@Composable
fun BrahmacharyaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = remember(darkTheme, dynamicColor) {
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }
    }
    val customColors = if (darkTheme) DarkCustomColors else LightCustomColors

    CompositionLocalProvider(
        LocalCustomColors provides customColors,
        LocalSpacing provides DefaultSpacing,
        LocalShapes provides DefaultShapes,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppMaterialTypography,
            content = content
        )
    }
}

// ============================================================================
//  THEME ACCESSORS - Use these in your composables
// ============================================================================

object BrahmaCharyaTheme {
    val colors: CustomColors
        @Composable
        get() = LocalCustomColors.current

    val spacing: Spacing
        @Composable
        get() = LocalSpacing.current

    val shapes: Shapes
        @Composable
        get() = LocalShapes.current
}

// ============================================================================
// USAGE EXAMPLES
// ============================================================================

/*
// In your composables, use like this:

@Composable
fun MyScreen() {
    // Access Material colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background

    // Access custom colors
    val successColor = BrahmaCharyaTheme.colors.success
    val warningColor = BrahmaCharyaTheme.colors.warning

    // Access spacing
    val smallPadding = BrahmaCharyaTheme.spacing.small
    val mediumPadding = BrahmaCharyaTheme.spacing.medium

    // Access shapes
    val cardShape = BrahmaCharyaTheme.shapes.medium
    val buttonShape = BrahmaCharyaTheme.shapes.large

    // Access typography
    val titleStyle = MaterialTheme.typography.titleLarge
    val bodyStyle = MaterialTheme.typography.bodyMedium

    Column(
        modifier = Modifier
            .padding(BrahmaCharyaTheme.spacing.medium)
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = BrahmaCharyaTheme.shapes.large
            )
    ) {
        Text(
            text = "Hello",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

 */