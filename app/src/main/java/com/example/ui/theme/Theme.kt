package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PokoExtendedColors(
    val isDark: Boolean,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val glassHighlightTop: Color,
    val lime: Color,
    val onLime: Color,
    val income: Color,
    val expense: Color,
    val ambientBlobOne: Color,
    val ambientBlobTwo: Color,
    val navBarGlass: Color,
)

val LocalPokoColors = staticCompositionLocalOf {
    PokoExtendedColors(
        isDark = false,
        glassFill = Color(0xCCFFFFFF),
        glassFillStrong = Color(0xEBFFFFFF),
        glassBorder = Color(0x99FFFFFF),
        glassHighlightTop = Color(0xFFFFFFFF),
        lime = LimeAccent,
        onLime = InkDark,
        income = IncomeGreenLight,
        expense = ExpenseRoseLight,
        ambientBlobOne = Color(0x44B59EFF),
        ambientBlobTwo = Color(0x3DC5F84F),
        navBarGlass = Color(0xDCF7F4FC),
    )
}

private val PokoLightScheme = lightColorScheme(
    primary = LilacPrimary,
    onPrimary = Color.White,
    primaryContainer = LilacContainer,
    onPrimaryContainer = OnLilacContainer,
    secondary = LimeDeep,
    onSecondary = Color.White,
    secondaryContainer = LimeContainer,
    onSecondaryContainer = InkDark,
    tertiary = CatCoffee,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineLight,
    error = ExpenseRoseLight,
    onError = Color.White,
)

private val PokoDarkScheme = darkColorScheme(
    primary = LilacDarkPrimary,
    onPrimary = NightBackground,
    primaryContainer = LilacDarkContainer,
    onPrimaryContainer = OnLilacDarkContainer,
    secondary = LimeDarkAccent,
    onSecondary = InkDark,
    secondaryContainer = Color(0xFF2B3A0E),
    onSecondaryContainer = LimeDarkAccent,
    tertiary = Color(0xFFD5B8FF),
    onTertiary = NightBackground,
    background = NightBackground,
    onBackground = InkLight,
    surface = NightSurface,
    onSurface = InkLight,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = InkLightMuted,
    outline = OutlineDark,
    error = ExpenseRoseDark,
    onError = NightBackground,
)

val PokoShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PokoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PokoDarkScheme else PokoLightScheme
    val extendedColors = if (darkTheme) {
        PokoExtendedColors(
            isDark = true,
            glassFill = Color(0xB8221B3D),
            glassFillStrong = Color(0xE0251D44),
            glassBorder = Color(0x38D5C7FF),
            glassHighlightTop = Color(0x45FFFFFF),
            lime = LimeDarkAccent,
            onLime = InkDark,
            income = IncomeGreenDark,
            expense = ExpenseRoseDark,
            ambientBlobOne = Color(0x3D6B47F5),
            ambientBlobTwo = Color(0x20C5F84F),
            navBarGlass = Color(0xD91E1838),
        )
    } else {
        PokoExtendedColors(
            isDark = false,
            glassFill = Color(0xCCFFFFFF),
            glassFillStrong = Color(0xEBFFFFFF),
            glassBorder = Color(0xD9FFFFFF),
            glassHighlightTop = Color(0xFFFFFFFF),
            lime = LimeAccent,
            onLime = InkDark,
            income = IncomeGreenLight,
            expense = ExpenseRoseLight,
            ambientBlobOne = Color(0x45B7A1FF),
            ambientBlobTwo = Color(0x3DC5F84F),
            navBarGlass = Color(0xE6FFFFFF),
        )
    }

    CompositionLocalProvider(LocalPokoColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PokoTypography,
            shapes = PokoShapes,
            content = content,
        )
    }
}
