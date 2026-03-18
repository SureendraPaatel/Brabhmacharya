package com.brabhmacharya.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// ============================================================================
//  COLOR PALETTE - Modern, Calm, Cool
// ============================================================================

// Light Theme Colors - Soft, Calming, Modern
object LightColors {
    // Primary - Soft Saffron/Orange (Traditional but modern)
    val Primary = Color(0xFFFFA726)            // Soft Orange
    val OnPrimary = Color(0xFFFFFFFF)          // White text on primary
    val PrimaryContainer = Color(0xFFFFE0B2)   // Very light orange
    val OnPrimaryContainer = Color(0xFF6D3800)  // Dark orange for text
    
    // Secondary - Calm Blue (Cool and peaceful)
    val Secondary = Color(0xFF64B5F6)          // Calm Blue
    val OnSecondary = Color(0xFFFFFFFF)        // White text
    val SecondaryContainer = Color(0xFFE1F5FE) // Very light blue
    val OnSecondaryContainer = Color(0xFF01579B) // Dark blue for text
    
    // Tertiary - Mint Green (Success, Growth)
    val Tertiary = Color(0xFF81C784)           // Mint Green
    val OnTertiary = Color(0xFFFFFFFF)         // White text
    val TertiaryContainer = Color(0xFFC8E6C9)  // Very light green
    val OnTertiaryContainer = Color(0xFF1B5E20) // Dark green for text
    
    // Error - Soft Red (Not harsh)
    val Error = Color(0xFFEF5350)              // Soft Red
    val OnError = Color(0xFFFFFFFF)            // White text
    val ErrorContainer = Color(0xFFFFCDD2)     // Light red
    val OnErrorContainer = Color(0xFFB71C1C)   // Dark red for text
    
    // Background - Light Sky Blue (Calm, Cool)
    val Background = Color(0xFFF5F9FF)         // Very light blue-white
    val OnBackground = Color(0xFF1C1B1F)       // Almost black for text
    
    // Surface - Soft Gray/White
    val Surface = Color(0xFFFFFFFF)            // Pure white cards
    val OnSurface = Color(0xFF1C1B1F)          // Almost black for text
    val SurfaceVariant = Color(0xFFF5F5F5)     // Light gray
    val OnSurfaceVariant = Color(0xFF49454F)   // Medium gray for text
    
    // Outline - Soft borders
    val Outline = Color(0xFFE0E0E0)            // Light gray border
    val OutlineVariant = Color(0xFFF5F5F5)     // Even lighter border
    
    // Inverse colors (for snackbars, etc.)
    val InverseSurface = Color(0xFF313033)     // Dark surface
    val InverseOnSurface = Color(0xFFF4EFF4)   // Light text
    val InversePrimary = Color(0xFFFFB74D)     // Lighter orange
    
    // Custom semantic colors
    val Success = Color(0xFF66BB6A)            // Success green
    val Warning = Color(0xFFFFB300)            // Warning amber
    val Info = Color(0xFF42A5F5)               // Info blue
    
    // Scrim (for dialogs overlay)
    val Scrim = Color(0x80000000)              // Semi-transparent black
}

// Dark Theme Colors - Deep, Calm, Easy on eyes
object DarkColors {
    // Primary - Deep Saffron
    val Primary = Color(0xFFFFB74D)            // Lighter saffron for dark mode
    val OnPrimary = Color(0xFF3E2723)          // Dark brown text
    val PrimaryContainer = Color(0xFF6D3800)   // Dark orange container
    val OnPrimaryContainer = Color(0xFFFFE0B2) // Light orange text
    
    // Secondary - Soft Purple/Blue
    val Secondary = Color(0xFF7E57C2)          // Soft Purple
    val OnSecondary = Color(0xFFFFFFFF)        // White text
    val SecondaryContainer = Color(0xFF4A148C) // Deep purple container
    val OnSecondaryContainer = Color(0xFFE1BEE7) // Light purple text
    
    // Tertiary - Soft Teal
    val Tertiary = Color(0xFF4DB6AC)           // Soft Teal
    val OnTertiary = Color(0xFF003D3A)         // Very dark teal
    val TertiaryContainer = Color(0xFF00695C) // Dark teal container
    val OnTertiaryContainer = Color(0xFFB2DFDB) // Light teal text
    
    // Error
    val Error = Color(0xFFEF5350)              // Soft Red
    val OnError = Color(0xFF690005)            // Very dark red
    val ErrorContainer = Color(0xFF93000A)     // Dark red container
    val OnErrorContainer = Color(0xFFFFDAD6)   // Light red text
    
    // Background - Deep Navy/Blue (Calm, not pure black)
    val Background = Color(0xFF1A1C2E)         // Deep blue-black
    val OnBackground = Color(0xFFE6E1E5)       // Light gray text
    
    // Surface - Midnight Blue
    val Surface = Color(0xFF252736)            // Midnight blue cards
    val OnSurface = Color(0xFFE6E1E5)          // Light gray text
    val SurfaceVariant = Color(0xFF313345)     // Lighter blue-gray
    val OnSurfaceVariant = Color(0xFFCAC4D0)   // Medium gray text
    
    // Outline
    val Outline = Color(0xFF3D3F51)            // Medium gray border
    val OutlineVariant = Color(0xFF2D2F3E)     // Darker border
    
    // Inverse colors
    val InverseSurface = Color(0xFFE6E1E5)     // Light surface
    val InverseOnSurface = Color(0xFF313033)   // Dark text
    val InversePrimary = Color(0xFFFF6F00)     // Deep orange
    
    // Custom semantic colors
    val Success = Color(0xFF66BB6A)            // Success green
    val Warning = Color(0xFFFFB300)            // Warning amber
    val Info = Color(0xFF42A5F5)               // Info blue
    
    // Scrim
    val Scrim = Color(0xCC000000)              // Darker scrim for dark mode
}

// ============================================================================
// 🎨 COLOR SCHEMES
// ============================================================================

val LightColorScheme = lightColorScheme(
    primary = LightColors.Primary,
    onPrimary = LightColors.OnPrimary,
    primaryContainer = LightColors.PrimaryContainer,
    onPrimaryContainer = LightColors.OnPrimaryContainer,
    secondary = LightColors.Secondary,
    onSecondary = LightColors.OnSecondary,
    secondaryContainer = LightColors.SecondaryContainer,
    onSecondaryContainer = LightColors.OnSecondaryContainer,
    tertiary = LightColors.Tertiary,
    onTertiary = LightColors.OnTertiary,
    tertiaryContainer = LightColors.TertiaryContainer,
    onTertiaryContainer = LightColors.OnTertiaryContainer,
    error = LightColors.Error,
    onError = LightColors.OnError,
    errorContainer = LightColors.ErrorContainer,
    onErrorContainer = LightColors.OnErrorContainer,
    background = LightColors.Background,
    onBackground = LightColors.OnBackground,
    surface = LightColors.Surface,
    onSurface = LightColors.OnSurface,
    surfaceVariant = LightColors.SurfaceVariant,
    onSurfaceVariant = LightColors.OnSurfaceVariant,
    outline = LightColors.Outline,
    outlineVariant = LightColors.OutlineVariant,
    inverseSurface = LightColors.InverseSurface,
    inverseOnSurface = LightColors.InverseOnSurface,
    inversePrimary = LightColors.InversePrimary,
    scrim = LightColors.Scrim,
)

val DarkColorScheme = darkColorScheme(
    primary = DarkColors.Primary,
    onPrimary = DarkColors.OnPrimary,
    primaryContainer = DarkColors.PrimaryContainer,
    onPrimaryContainer = DarkColors.OnPrimaryContainer,
    secondary = DarkColors.Secondary,
    onSecondary = DarkColors.OnSecondary,
    secondaryContainer = DarkColors.SecondaryContainer,
    onSecondaryContainer = DarkColors.OnSecondaryContainer,
    tertiary = DarkColors.Tertiary,
    onTertiary = DarkColors.OnTertiary,
    tertiaryContainer = DarkColors.TertiaryContainer,
    onTertiaryContainer = DarkColors.OnTertiaryContainer,
    error = DarkColors.Error,
    onError = DarkColors.OnError,
    errorContainer = DarkColors.ErrorContainer,
    onErrorContainer = DarkColors.OnErrorContainer,
    background = DarkColors.Background,
    onBackground = DarkColors.OnBackground,
    surface = DarkColors.Surface,
    onSurface = DarkColors.OnSurface,
    surfaceVariant = DarkColors.SurfaceVariant,
    onSurfaceVariant = DarkColors.OnSurfaceVariant,
    outline = DarkColors.Outline,
    outlineVariant = DarkColors.OutlineVariant,
    inverseSurface = DarkColors.InverseSurface,
    inverseOnSurface = DarkColors.InverseOnSurface,
    inversePrimary = DarkColors.InversePrimary,
    scrim = DarkColors.Scrim,
)